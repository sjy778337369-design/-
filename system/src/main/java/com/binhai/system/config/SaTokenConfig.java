package com.binhai.system.config;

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
        registry.addInterceptor(new SaInterceptor(handle -> StpUtil.checkLogin()))
                .addPathPatterns("/**")//拦截什么请求
                .excludePathPatterns("/user/login");//放过的请求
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
