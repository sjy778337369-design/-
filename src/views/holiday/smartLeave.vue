<template>
  <div class="smart-leave">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>🤖 智能请假</span>
          <el-tag type="success">AI 助手</el-tag>
        </div>
      </template>

      <!-- 智能输入区域 -->
      <div class="smart-input-area">
        <el-alert
          title="使用说明"
          type="info"
          :closable="false"
          show-icon
          style="margin-bottom: 20px;"
        >
          <template #default>
            请用自然语言描述您的请假需求，例如：<br/>
            • "我想请明天的事假，因为家里有事"<br/>
            • "下周一到周三请病假，身体不舒服需要休息"<br/>
            • "12月20日请一天婚假"
          </template>
        </el-alert>

        <el-input
          v-model="inputText"
          type="textarea"
          :rows="4"
          placeholder="请输入您的请假需求，如：我想明天请一天事假，因为需要去医院看病..."
          maxlength="500"
          show-word-limit
        />

        <div class="action-buttons">
          <el-button type="primary" @click="parseLeaveRequest" :loading="parsing" size="large">
            <el-icon><MagicStick /></el-icon> 智能解析
          </el-button>
          <el-button @click="clearInput" size="large">
            <el-icon><Delete /></el-icon> 清空
          </el-button>
        </div>
      </div>

      <!-- 解析结果预览 -->
      <el-divider v-if="showResult">
        <el-icon><CaretBottom /></el-icon> 解析结果
      </el-divider>

<div v-if="showResult" class="parse-result">
  <div class="result-head">
    <div class="result-title">
      <el-icon><CaretBottom /></el-icon>
      <span>解析结果</span>
    </div>
    <el-tag type="info" size="small">共 {{ periods.length }} 条</el-tag>
  </div>

  <el-alert
    title="请确认每一段的起止时间、类型与原因，可直接编辑表格。"
    type="warning"
    :closable="false"
    show-icon
    style="margin-bottom: 12px;"
  />

  <el-table :data="periods" border size="small" style="margin-bottom: 12px;" empty-text="暂无解析结果">
    <el-table-column type="index" label="#" width="50" />
    <el-table-column label="类型" width="140">
      <template #default="{ row }">
        <el-select v-model="row.type" placeholder="类型" style="width: 100%">
          <el-option label="事假" :value="0"></el-option>
          <el-option label="产假" :value="1"></el-option>
          <el-option label="病假" :value="2"></el-option>
          <el-option label="婚假" :value="3"></el-option>
          <el-option label="丧假" :value="4"></el-option>
        </el-select>
      </template>
    </el-table-column>
    <el-table-column label="开始时间" width="220">
      <template #default="{ row }">
        <el-date-picker v-model="row.starttime" type="datetime" format="YYYY-MM-DD HH:mm:ss" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%;" />
      </template>
    </el-table-column>
    <el-table-column label="结束时间" width="220">
      <template #default="{ row }">
        <el-date-picker v-model="row.endtime" type="datetime" format="YYYY-MM-DD HH:mm:ss" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%;" />
      </template>
    </el-table-column>
    <el-table-column label="原因">
      <template #default="{ row }">
        <el-input v-model="row.reason" placeholder="请输入原因" />
      </template>
    </el-table-column>
  </el-table>

  <div class="action-footer">
    <el-button type="primary" plain :loading="smarting" @click="smartCompleteAll">
      智能补全
    </el-button>
    <el-button type="success" @click="handleSubmit" size="large" style="width: 150px;">
      <el-icon><Check /></el-icon> 确认提交
    </el-button>
    <el-button @click="resetForm" size="large" style="width: 150px;">
      <el-icon><Refresh /></el-icon> 重新解析
    </el-button>
  </div>
</div>
    </el-card>

    <!-- 最近请假记录 -->
    <el-card class="box-card" style="margin-top: 20px;">
      <template #header>
        <span>📋 最近请假记录</span>
      </template>
      <el-table :data="recentLeaves" border style="width: 100%;" v-loading="loading" max-height="300">
        <el-table-column prop="id" label="ID" width="60"></el-table-column>
        <el-table-column label="类型" width="80">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.type)" size="small">
              {{ getTypeText(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="starttime" label="开始时间" width="160"></el-table-column>
        <el-table-column prop="endtime" label="结束时间" width="160"></el-table-column>
        <el-table-column prop="reason" label="原因" :show-overflow-tooltip="true"></el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag v-if="row.state === 0" type="warning" size="small">待审批</el-tag>
            <el-tag v-else-if="row.state === 1" type="success" size="small">已同意</el-tag>
            <el-tag v-else-if="row.state === 2" type="danger" size="small">已驳回</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { MagicStick, Delete, CaretBottom, Check, Refresh } from '@element-plus/icons-vue'
import axios from '@/utils/request.js'
import { getToken } from '@/utils/cookieData.js'

const inputText = ref('')
const parsing = ref(false)
const smarting = ref(false)
const showResult = ref(false)
const loading = ref(false)
const formRef = ref()
const recentLeaves = ref([])
const periods = ref([]) // 批量段列表
const isMulti = computed(() => periods.value.length > 0)

const form = reactive({
  type: null,
  starttime: '',
  endtime: '',
  reason: ''
})

const rules = {
  type: [{ required: true, message: '请选择请假类型', trigger: 'change' }],
  starttime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endtime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  reason: [{ required: true, message: '请输入请假原因', trigger: 'blur' }]
}

// 计算请假天数
const calculateDays = computed(() => {
  if (!form.starttime || !form.endtime) return 0
  const start = new Date(form.starttime)
  const end = new Date(form.endtime)
  const diff = end - start
  return Math.max(1, Math.ceil(diff / (1000 * 60 * 60 * 24)))
})

const typeTextMap = { 0: '事假', 1: '产假', 2: '病假', 3: '婚假', 4: '丧假' }
const typeValueMap = { '事假': 0, '产假': 1, '病假': 2, '婚假': 3, '丧假': 4, '其他': 0 }

// 本地兜底解析（原有规则）
const localParseFallback = () => {
  const text = inputText.value.toLowerCase()

  if (text.includes('病假') || text.includes('生病') || text.includes('身体') || text.includes('医院') || text.includes('看病')) {
    form.type = 2
  } else if (text.includes('婚假') || text.includes('结婚')) {
    form.type = 3
  } else if (text.includes('产假') || text.includes('生育') || text.includes('怀孕')) {
    form.type = 1
  } else if (text.includes('丧假') || text.includes('丧事') || text.includes('去世')) {
    form.type = 4
  } else {
    form.type = 0 // 默认事假
  }

  const today = new Date()
  let startDate = new Date(today)
  let endDate = new Date(today)

  if (text.includes('明天')) {
    startDate.setDate(today.getDate() + 1)
    endDate.setDate(today.getDate() + 1)
  } else if (text.includes('后天')) {
    startDate.setDate(today.getDate() + 2)
    endDate.setDate(today.getDate() + 2)
  } else if (text.includes('下周一')) {
    const dayOfWeek = today.getDay()
    const daysUntilNextMonday = (8 - dayOfWeek) % 7 || 7
    startDate.setDate(today.getDate() + daysUntilNextMonday)
    endDate.setDate(startDate.getDate())
  } else {
    const dateMatch = text.match(/(\d{1,2})月(\d{1,2})[日号]/)
    if (dateMatch) {
      startDate.setMonth(parseInt(dateMatch[1]) - 1)
      startDate.setDate(parseInt(dateMatch[2]))
      endDate = new Date(startDate)
    }
  }

  const daysMatch = text.match(/(\d+)\s*天/)
  if (daysMatch) {
    const days = parseInt(daysMatch[1])
    endDate.setDate(startDate.getDate() + days - 1)
  }

  const toMatch = text.match(/到[^\d]*(\d{1,2})月?(\d{1,2})?[日号]?|到[^\d]*(周[一二三四五六日])/)
  if (toMatch) {
    if (toMatch[1] && toMatch[2]) {
      endDate.setMonth(parseInt(toMatch[1]) - 1)
      endDate.setDate(parseInt(toMatch[2]))
    }
  }

  startDate.setHours(9, 0, 0)
  endDate.setHours(18, 0, 0)

  form.starttime = formatDate(startDate)
  form.endtime = formatDate(endDate)
  form.reason = inputText.value

  showResult.value = true
  parsing.value = false
  ElMessage.success('已使用本地规则解析，请确认信息')
}

// 智能解析请假请求（优先调用后端 AI，失败兜底本地规则）
const parseLeaveRequest = () => {
  if (!inputText.value.trim()) {
    ElMessage.warning('请输入请假需求描述')
    return
  }

  parsing.value = true

  axios({
    url: '/leave/ai/leave/parse',
    method: 'post',
    data: { text: inputText.value },
    headers: { 'Content-Type': 'application/json' },
    timeout: 30000 // AI 启动/生成可能稍慢，放宽超时
  }).then((res) => {
    if (res?.result === 'success' && res.data) {
      const data = res.data

      // 多段 periods
      if (Array.isArray(data.periods) && data.periods.length > 0) {
        periods.value = data.periods.map(p => ({
          type: typeValueMap[p.type] ?? form.type ?? 0,
          starttime: p.start || '',
          endtime: p.end || '',
          reason: p.reason || data.reason || inputText.value
        }))
      } else {
        periods.value = []
      }

      // 类型映射
      if (data.type && typeValueMap[data.type]) {
        form.type = typeValueMap[data.type]
      }

      if (data.start) form.starttime = data.start
      if (data.end) form.endtime = data.end
      form.reason = data.reason || inputText.value

      showResult.value = true
      const needConfirm = data.need_confirm === true || (!form.starttime && periods.value.length === 0) || (!form.endtime && periods.value.length === 0) || form.type === null
      if (needConfirm) {
        ElMessage.warning('AI 解析完成，请补全/确认关键信息')
      } else {
        ElMessage.success('AI 解析完成，请确认信息')
      }
    } else {
      ElMessage.warning('AI 解析失败，已切换本地规则')
      localParseFallback()
    }
  }).catch((error) => {
    if (error?.code === 'ECONNABORTED') {
      ElMessage.warning('AI 响应超时，请稍后再试，已使用本地规则解析')
    } else {
      ElMessage.warning('AI 服务不可用，已使用本地规则解析')
    }
    localParseFallback()
  }).finally(() => {
    parsing.value = false
  })
}

// 格式化日期
const formatDate = (date) => {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

// 清空输入
const clearInput = () => {
  inputText.value = ''
  showResult.value = false
  resetForm()
}

// 重置表单
const resetForm = () => {
  form.type = null
  form.starttime = ''
  form.endtime = ''
  form.reason = ''
  showResult.value = false
}

// 提交请假
const handleSubmit = () => {
  // 多段时跳过单表单校验，允许仅编辑表格
  if (isMulti.value) {
    submitMulti()
    return
  }
  formRef.value.validate((valid) => {
    if (valid) submitSingle()
  })
}

const submitSingle = async () => {
  try {
    await axios({
      url: '/leave/holiday/saveOrUpdateInfo',
      method: 'post',
      data: {
        type: form.type,
        starttime: form.starttime,
        endtime: form.endtime,
        reason: form.reason
      },
      headers: {
        'Content-Type': 'application/json',
        'X-Token': getToken()
      }
    })
    ElMessage.success('请假申请提交成功！')
    clearInput()
    loadRecentLeaves()
  } catch (error) {
    ElMessage.error('请求失败：' + (error.message || '网络错误'))
  }
}

const submitMulti = async () => {
  if (!periods.value.length) {
    ElMessage.warning('暂无可提交的多段记录')
    return
  }
  try {
    for (const p of periods.value) {
      await axios({
        url: '/leave/holiday/saveOrUpdateInfo',
        method: 'post',
        data: {
          type: p.type ?? form.type ?? 0,
          starttime: p.starttime,
          endtime: p.endtime,
          reason: p.reason || form.reason || inputText.value
        },
        headers: {
          'Content-Type': 'application/json',
          'X-Token': getToken()
        }
      })
    }
    ElMessage.success('多段请假提交成功！')
    clearInput()
    loadRecentLeaves()
  } catch (error) {
    ElMessage.error('提交失败：' + (error.message || '网络错误'))
  }
}

// 简易本地类型推断
const inferTypeLocally = (text) => {
  const t = text.toLowerCase()
  if (t.includes('病假') || t.includes('生病') || t.includes('身体') || t.includes('医院') || t.includes('看病')) return 2
  if (t.includes('婚假') || t.includes('结婚')) return 3
  if (t.includes('产假') || t.includes('生育') || t.includes('怀孕')) return 1
  if (t.includes('丧假') || t.includes('丧事') || t.includes('去世')) return 4
  return 0
}

// 智能补全：仅润色原因，逐条独立；携带日期上下文便于精细化
const smartCompleteAll = () => {
  smarting.value = true

  const buildContextText = (reason, start, end) => {
    const base = reason || inputText.value || ''
    const timePart = [start ? `开始时间：${start}` : '', end ? `结束时间：${end}` : ''].filter(Boolean).join('，')
    // 明确要求只围绕本段时间生成，避免串段信息
    return `请为本段请假生成一句礼貌且不超过60字的理由，仅描述该段时间，不要提及其他日期或其他请假段。${timePart ? `${timePart}。` : ''}基础原因：${base}`
  }

  // 如果有多段，则逐条润色，不改类型
  if (periods.value.length) {
    const requests = periods.value.map((p) => {
      const rawReason = (p.reason || form.reason || inputText.value || '').trim()
      const text = buildContextText(rawReason, p.starttime, p.endtime).trim()
      if (!text) return Promise.resolve({ status: 'empty' })
      return axios({
        url: '/leave/ai/leave/enhance',
        method: 'post',
        data: { text },
        headers: { 'Content-Type': 'application/json' },
        timeout: 30000
      }).then((res) => ({ status: 'fulfilled', res })).catch((err) => ({ status: 'rejected', err }))
    })

    Promise.all(requests).then((results) => {
      results.forEach((r, idx) => {
        if (r.status === 'fulfilled' && r.res?.result === 'success' && r.res.reason) {
          periods.value[idx].reason = r.res.reason.trim()
        }
      })
      ElMessage.success('已对每一条记录的原因完成润色，请确认')
    }).catch(() => {
      ElMessage.warning('润色失败，请稍后重试')
    }).finally(() => {
      smarting.value = false
    })
    return
  }

  // 单段情况：只润色原因，不改类型
  const sourceText = (form.reason || inputText.value || '').trim()
  if (!sourceText) {
    ElMessage.warning('请先输入请假描述')
    smarting.value = false
    return
  }

  axios({
    url: '/leave/ai/leave/enhance',
    method: 'post',
    data: { text: sourceText },
    headers: { 'Content-Type': 'application/json' },
    timeout: 30000
  }).then((res) => {
    if (res?.result === 'success' && res.reason) {
      form.reason = res.reason.trim()
      ElMessage.success('已润色请假原因，请确认')
    } else {
      form.reason = form.reason || sourceText
      ElMessage.warning('AI 未返回润色结果，已保留原文')
    }
  }).catch(() => {
    form.reason = form.reason || sourceText
    ElMessage.warning('AI 服务不可用，已保留原文')
  }).finally(() => {
    smarting.value = false
  })
}

// 加载最近请假记录
const loadRecentLeaves = () => {
  loading.value = true
  axios({
    url: '/leave/holiday/selectMyApplyHolidays',
    method: 'post',
    data: {},
    headers: {
      'Content-Type': 'application/json',
      'X-Token': getToken()
    }
  }).then((res) => {
    if (Array.isArray(res)) {
      recentLeaves.value = res.slice(0, 5)
    }
  }).finally(() => {
    loading.value = false
  })
}

// 获取请假类型文本
const getTypeText = (type) => {
  return typeTextMap[type] || '未知'
}

// 获取请假类型标签样式
const getTypeTagType = (type) => {
  const typeMap = { 0: 'primary', 1: 'success', 2: 'warning', 3: 'danger', 4: 'info' }
  return typeMap[type] || 'info'
}

onMounted(() => {
  loadRecentLeaves()
})
</script>

<style scoped>
.smart-leave {
  padding: 20px;
  min-height: calc(100vh - 84px);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.smart-input-area {
  margin-bottom: 20px;
}

.action-buttons {
  margin-top: 15px;
  display: flex;
  gap: 10px;
  justify-content: center;
}

.parse-result {
  background-color: #f5f7fa;
  padding: 20px;
  border-radius: 8px;
}

.label-row {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  color: #303133;
}

.action-footer {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  flex-wrap: wrap;
}
</style>

