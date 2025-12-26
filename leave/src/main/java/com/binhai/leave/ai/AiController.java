package com.binhai.leave.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;
import java.time.format.DateTimeParseException;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 简单的 AI 请假解析封装，支持本地 Ollama (默认 http://localhost:11434)
 * 以及 DeepSeek SaaS（需设置环境变量 DEEPSEEK_API_KEY）。
 * 默认优先使用 DeepSeek，失败再降级到本地 Ollama。
 */
@RestController
@RequestMapping("/ai/leave")
public class AiController {

    private static final String DEFAULT_OLLAMA_BASE = "http://localhost:11434";
    private static final String DEFAULT_MODEL = "qwen2.5:0.5b";
    private static final String DEEPSEEK_BASE = "https://api.deepseek.com";
    private static final String DEEPSEEK_MODEL = "deepseek-chat";

    private final WebClient webClient;
    private final WebClient deepSeekClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AiController(WebClient.Builder builder) {
        this.webClient = builder.baseUrl(DEFAULT_OLLAMA_BASE).build();
        this.deepSeekClient = builder.baseUrl(DEEPSEEK_BASE).build();
    }

    @PostMapping("/parse")
    public Map<String, Object> parse(@RequestBody AiParseRequest request) {
        Map<String, Object> resp = new HashMap<>();
        if (request == null || !StringUtils.hasText(request.getText())) {
            resp.put("result", "fail");
            resp.put("message", "text 不能为空");
            return resp;
        }

        String prompt = buildPrompt(request.getText().trim());
        // 优先 DeepSeek，失败降级 Ollama
        AiParsedResult parsed = callDeepSeek(prompt, request.getText());
        if (parsed == null) {
            parsed = callOllama(prompt, request.getText());
        }
        sanitizePeriodsForCurrentMonth(parsed, request.getText());
        if (parsed != null) {
            resp.put("result", "success");
            resp.put("data", parsed);
        } else {
            resp.put("result", "fail");
            resp.put("message", "AI 调用失败");
            resp.put("need_confirm", true);
        }
        return resp;
    }

    private String buildPrompt(String userText) {
        String today = LocalDate.now().format(DateTimeFormatter.ISO_DATE);
        return """
你是请假单解析助手，请从用户的中文自然语言中提取请假要素，严格输出 JSON，今天是 %s。
JSON 模板：
{
  "type": "事假/产假/病假/婚假/丧假/其他",
  "start": "YYYY-MM-DD HH:mm:ss 或 null",
  "end": "YYYY-MM-DD HH:mm:ss 或 null",
  "days": 数值或 null,
  "reason": "字符串",
  "confidence": 0-1 的小数,
  "periods": [
    { "type": "事假", "start": "YYYY-MM-DD HH:mm:ss", "end": "YYYY-MM-DD HH:mm:ss", "reason": "字符串" }
  ]
}
规则：
- 未给时间，默认 09:00:00 ~ 18:00:00。
- “明天/后天/大后天” 基于今天顺延 1/2/3 天；“下周一…下周日” 基于今天计算下一周。
- 若用户描述为规律性/重复（如“本月每周一”），请展开为具体多段 periods，起止时间都要给全；若缺少截止时间，可默认近4周（4个自然周）。
- 无法确定的字段置为 null。
- 只输出 JSON，不要多余文字。

示例1：
用户输入：我想明天请一天病假，发烧需要休息
返回：
{"type":"病假","start":"%s 09:00:00","end":"%s 18:00:00","days":1,"reason":"我想明天请一天病假，发烧需要休息","confidence":0.7}

示例2：
用户输入：下周一到周三请婚假
返回：
{"type":"婚假","start":"%s","end":"%s","days":3,"reason":"下周一到周三请婚假","confidence":0.7}

请解析下面的用户输入：%s
""".formatted(
                today, // 今天日期
                today, today, // 示例1 start/end
                today, today, // 示例2 start/end
                userText
        );
    }

    private AiParsedResult callDeepSeek(String prompt, String fallbackReason) {
        String apiKey = System.getenv("DEEPSEEK_API_KEY");
        if (!StringUtils.hasText(apiKey)) {
            return null;
        }
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("model", DEEPSEEK_MODEL);
            Map<String, Object> message = new HashMap<>();
            message.put("role", "user");
            message.put("content", prompt);
            body.put("messages", new Object[]{message});
            body.put("temperature", 0.2);
            body.put("max_tokens", 512);

            DeepSeekResponse resp = deepSeekClient.post()
                    .uri("/chat/completions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .header("Authorization", "Bearer " + apiKey)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(DeepSeekResponse.class)
                    .timeout(Duration.ofSeconds(15))
                    .block();

            if (resp == null || resp.getChoices() == null || resp.getChoices().length == 0) return null;
            String content = resp.getChoices()[0].getMessage().getContent();
            if (!StringUtils.hasText(content)) return null;
            return parseResponse(content, fallbackReason);
        } catch (Exception e) {
            return null;
        }
    }

    private AiParsedResult callOllama(String prompt, String fallbackReason) {
        OllamaRequest body = new OllamaRequest();
        body.setModel(DEFAULT_MODEL);
        body.setPrompt(prompt);
        body.setStream(false);
        body.setFormat("json");
        body.setTemperature(0.2);
        body.setMax_tokens(512);

        try {
            OllamaResponse aiResp = webClient.post()
                    .uri("/api/generate")
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(OllamaResponse.class)
                    .timeout(Duration.ofSeconds(15))
                    .block();

            if (aiResp == null || !StringUtils.hasText(aiResp.getResponse())) {
                return null;
            }

            return parseResponse(aiResp.getResponse(), fallbackReason);
        } catch (Exception e) {
            return null;
        }
    }

    @PostMapping("/enhance")
    public Map<String, Object> enhanceReason(@RequestBody AiParseRequest request) {
        Map<String, Object> resp = new HashMap<>();
        if (request == null || !StringUtils.hasText(request.getText())) {
            resp.put("result", "fail");
            resp.put("message", "text 不能为空");
            return resp;
        }
        String prompt = buildEnhancePrompt(request.getText().trim());
        String enhanced = callDeepSeekText(prompt);
        if (!StringUtils.hasText(enhanced)) {
            enhanced = callOllamaText(prompt);
        }
        // 本地兜底：若 AI 未返回，给出简短礼貌措辞
        if (!StringUtils.hasText(enhanced)) {
            enhanced = "因" + request.getText().trim() + "，申请请假，请批准。";
        }
        resp.put("result", "success");
        resp.put("reason", enhanced.trim());
        return resp;
    }

    private String buildEnhancePrompt(String text) {
        return """
请将下面的请假理由在保持事实的前提下，用简洁礼貌的中文润色，长度不超过60字，避免夸张、避免新增无事实依据的信息，只输出润色后的文本本身，不要引号和解释：
原文：%s
润色：""".formatted(text);
    }

    private String callDeepSeekText(String prompt) {
        String apiKey = System.getenv("DEEPSEEK_API_KEY");
        if (!StringUtils.hasText(apiKey)) {
            return null;
        }
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("model", DEEPSEEK_MODEL);
            Map<String, Object> message = new HashMap<>();
            message.put("role", "user");
            message.put("content", prompt);
            body.put("messages", new Object[]{message});
            body.put("temperature", 0.3);
            body.put("max_tokens", 120);

            DeepSeekResponse resp = deepSeekClient.post()
                    .uri("/chat/completions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .header("Authorization", "Bearer " + apiKey)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(DeepSeekResponse.class)
                    .timeout(Duration.ofSeconds(15))
                    .block();

            if (resp == null || resp.getChoices() == null || resp.getChoices().length == 0) return null;
            String content = resp.getChoices()[0].getMessage().getContent();
            return StringUtils.hasText(content) ? content : null;
        } catch (Exception e) {
            return null;
        }
    }

    private String callOllamaText(String prompt) {
        OllamaRequest body = new OllamaRequest();
        body.setModel(DEFAULT_MODEL);
        body.setPrompt(prompt);
        body.setStream(false);
        body.setFormat("text");
        body.setTemperature(0.3);
        body.setMax_tokens(120);

        try {
            OllamaResponse aiResp = webClient.post()
                    .uri("/api/generate")
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(OllamaResponse.class)
                    .timeout(Duration.ofSeconds(15))
                    .block();

            if (aiResp == null || !StringUtils.hasText(aiResp.getResponse())) {
                return null;
            }
            return aiResp.getResponse();
        } catch (Exception e) {
            return null;
        }
    }

    private AiParsedResult parseResponse(String responseText, String fallbackReason) {
        AiParsedResult result = new AiParsedResult();
        result.setReason(fallbackReason);
        result.setNeed_confirm(true);
        result.setConfidence(0.3);

        try {
            JsonNode node = objectMapper.readTree(responseText);
            if (node.hasNonNull("type")) {
                result.setType(node.get("type").asText());
            }
            if (node.hasNonNull("start")) {
                result.setStart(node.get("start").asText());
            }
            if (node.hasNonNull("end")) {
                result.setEnd(node.get("end").asText());
            }
            if (node.has("days") && node.get("days").isNumber()) {
                result.setDays(node.get("days").asDouble());
            }
            if (node.hasNonNull("reason")) {
                result.setReason(node.get("reason").asText());
            }
            if (node.has("confidence") && node.get("confidence").isNumber()) {
                result.setConfidence(node.get("confidence").asDouble());
            }

            // periods 解析
            if (node.has("periods") && node.get("periods").isArray()) {
                List<Period> ps = new ArrayList<>();
                for (JsonNode p : node.get("periods")) {
                    Period period = new Period();
                    if (p.hasNonNull("type")) period.setType(p.get("type").asText());
                    if (p.hasNonNull("start")) period.setStart(p.get("start").asText());
                    if (p.hasNonNull("end")) period.setEnd(p.get("end").asText());
                    if (p.hasNonNull("reason")) period.setReason(p.get("reason").asText());
                    ps.add(period);
                }
                result.setPeriods(ps);
                // 若主体字段为空，尝试用第一个 period 填充
                if (result.getStart() == null && !ps.isEmpty()) result.setStart(ps.get(0).getStart());
                if (result.getEnd() == null && !ps.isEmpty()) result.setEnd(ps.get(0).getEnd());
                if (result.getType() == null && !ps.isEmpty()) result.setType(ps.get(0).getType());
            }

            boolean missingCore = !StringUtils.hasText(result.getStart())
                    || !StringUtils.hasText(result.getEnd())
                    || !StringUtils.hasText(result.getType());
            result.setNeed_confirm(missingCore || (result.getConfidence() != null && result.getConfidence() < 0.5));
            if (result.getConfidence() == null) {
                result.setConfidence(missingCore ? 0.3 : 0.6);
            }
        } catch (Exception e) {
            // 解析失败，保持兜底
        }

        return result;
    }

    // --- DTOs ---
    public static class AiParseRequest {
        private String text;
        private String locale;

        public String getText() {
            return text;
        }

        public void setText(String text) {
            this.text = text;
        }

        public String getLocale() {
            return locale;
        }

        public void setLocale(String locale) {
            this.locale = locale;
        }
    }

    public static class OllamaRequest {
        private String model;
        private String prompt;
        private Boolean stream;
        private String format;
        private Double temperature;
        private Integer max_tokens;

        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }

        public String getPrompt() {
            return prompt;
        }

        public void setPrompt(String prompt) {
            this.prompt = prompt;
        }

        public Boolean getStream() {
            return stream;
        }

        public void setStream(Boolean stream) {
            this.stream = stream;
        }

        public String getFormat() {
            return format;
        }

        public void setFormat(String format) {
            this.format = format;
        }

        public Double getTemperature() {
            return temperature;
        }

        public void setTemperature(Double temperature) {
            this.temperature = temperature;
        }

        public Integer getMax_tokens() {
            return max_tokens;
        }

        public void setMax_tokens(Integer max_tokens) {
            this.max_tokens = max_tokens;
        }
    }

    public static class OllamaResponse {
        private String response;
        private Boolean done;

        public String getResponse() {
            return response;
        }

        public void setResponse(String response) {
            this.response = response;
        }

        public Boolean getDone() {
            return done;
        }

        public void setDone(Boolean done) {
            this.done = done;
        }
    }

    // --- DeepSeek DTOs ---
    public static class DeepSeekResponse {
        private DeepSeekChoice[] choices;

        public DeepSeekChoice[] getChoices() {
            return choices;
        }

        public void setChoices(DeepSeekChoice[] choices) {
            this.choices = choices;
        }
    }

    public static class DeepSeekChoice {
        private DeepSeekMessage message;

        public DeepSeekMessage getMessage() {
            return message;
        }

        public void setMessage(DeepSeekMessage message) {
            this.message = message;
        }
    }

    public static class DeepSeekMessage {
        private String role;
        private String content;

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }
    }

    public static class AiParsedResult {
        private String type;
        private String start;
        private String end;
        private Double days;
        private String reason;
        private Double confidence;
        private Boolean need_confirm;
        private List<Period> periods;

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getStart() {
            return start;
        }

        public void setStart(String start) {
            this.start = start;
        }

        public String getEnd() {
            return end;
        }

        public void setEnd(String end) {
            this.end = end;
        }

        public Double getDays() {
            return days;
        }

        public void setDays(Double days) {
            this.days = days;
        }

        public String getReason() {
            return reason;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }

        public Double getConfidence() {
            return confidence;
        }

        public void setConfidence(Double confidence) {
            this.confidence = confidence;
        }

        public Boolean getNeed_confirm() {
            return need_confirm;
        }

        public void setNeed_confirm(Boolean need_confirm) {
            this.need_confirm = need_confirm;
        }

        public List<Period> getPeriods() {
            return periods;
        }

        public void setPeriods(List<Period> periods) {
            this.periods = periods;
        }
    }

    public static class Period {
        private String type;
        private String start;
        private String end;
        private String reason;

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getStart() {
            return start;
        }

        public void setStart(String start) {
            this.start = start;
        }

        public String getEnd() {
            return end;
        }

        public void setEnd(String end) {
            this.end = end;
        }

        public String getReason() {
            return reason;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }
    }

    // 若用户描述包含“本月/这个月”，对 periods 做月内截断，避免跨月
    private void sanitizePeriodsForCurrentMonth(AiParsedResult result, String rawText) {
        if (result == null || result.getPeriods() == null || result.getPeriods().isEmpty()) return;
        String text = rawText == null ? "" : rawText;
        if (!(text.contains("本月") || text.contains("这个月"))) return;

        LocalDate now = LocalDate.now();
        LocalDate firstDay = now.withDayOfMonth(1);
        LocalDate lastDay = now.withDayOfMonth(now.lengthOfMonth());
        LocalDateTime monthStart = LocalDateTime.of(firstDay, LocalTime.MIN);
        LocalDateTime monthEnd = LocalDateTime.of(lastDay, LocalTime.MAX);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        List<Period> kept = new ArrayList<>();
        for (Period p : result.getPeriods()) {
            if (p == null || p.getStart() == null || p.getEnd() == null) continue;
            try {
                LocalDateTime s = LocalDateTime.parse(p.getStart(), dtf);
                LocalDateTime e = LocalDateTime.parse(p.getEnd(), dtf);
                if (e.isBefore(monthStart) || s.isAfter(monthEnd)) {
                    continue; // 完全在月外
                }
                if (s.isBefore(monthStart)) s = monthStart;
                if (e.isAfter(monthEnd)) e = monthEnd;
                p.setStart(dtf.format(s));
                p.setEnd(dtf.format(e));
                kept.add(p);
            } catch (DateTimeParseException ex) {
                // 跳过解析失败的段
            }
        }
        result.setPeriods(kept);
        if (!kept.isEmpty()) {
            result.setStart(kept.get(0).getStart());
            result.setEnd(kept.get(0).getEnd());
            if (result.getType() == null) result.setType(kept.get(0).getType());
        }
    }
}

