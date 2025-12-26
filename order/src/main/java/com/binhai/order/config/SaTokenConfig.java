package com.binhai.order.config;

import cn.dev33.satoken.filter.SaServletFilter;
import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class SaTokenConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册拦截器
        //StpUtil.checkLogin()验证当前用户是否登录
        // （1）看你的请求中有没有带令牌；（2）如果带了令牌，则验证令牌是否合法；（3）如果令牌不合法，则返回错误信息。
        registry.addInterceptor(new SaInterceptor(handle -> StpUtil.checkLogin()))
                .addPathPatterns("/**")//拦截什么请求
                .excludePathPatterns("");//放过的请求
    }
    // 确保过滤器顺序
    @Bean
    public FilterRegistrationBean<SaServletFilter> saTokenContextFilter() {
        FilterRegistrationBean<SaServletFilter> registration =
                new FilterRegistrationBean<>();
        registration.setFilter(new SaServletFilter());
        registration.addUrlPatterns("/*");
        registration.setOrder(-100); // 设置较低的order值，确保优先执行
        return registration;
    }
}
