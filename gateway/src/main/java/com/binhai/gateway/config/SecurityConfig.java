package com.binhai.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;
/**
 * spring security配置
 * 
 * @author LHJ
 * spring boot3.x使用了gateway-server-webflux
 * 配置安全信息时要用EnableWebFluxSecurity和SecurityWebFilterChain
 * 跨域问题要在SecurityWebFilterChain中设置CorsConfigurationSource
 * 这里配置了跨域请求，微服务中只需要在网关设置跨域就可以，子服务不需要设置
 */
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

	@Bean
	public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http,
				CorsConfigurationSource corsConfigurationSource) {
		http.csrf(csrf -> csrf.disable());//禁用 csrf
		http.headers(headers -> headers.frameOptions(frameOptions -> frameOptions.disable()));
		//设置跨域配置
		http.cors(cors -> cors.configurationSource(corsConfigurationSource));
		return http.build();
	}

	@Bean
	public CorsConfigurationSource corsConfigurationSource() {
		CorsConfiguration config = new CorsConfiguration();
		config.setAllowCredentials(true);
		config.addAllowedOriginPattern("*");
		config.addAllowedHeader("*");
		config.addAllowedMethod("*");
		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", config);
		return source;
	}


}