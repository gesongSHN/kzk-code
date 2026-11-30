package com.company.kzk.config;

/**
 * 文件作用：配置 Spring Security 的开发环境安全规则。
 *
 * 设计说明：
 * - 仅 dev Profile 注册本配置，避免演示登录规则进入生产环境。
 * - /api/dev/login 允许匿名访问，其余 API 必须经过认证。
 * - 使用 API 方式返回 401/403，不使用默认表单登录重定向到 HTML 登录页。
 * - DevTokenFilter 负责识别本地演示 Token 并建立 SecurityContext。
 */
import com.company.kzk.security.DevTokenFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

@Configuration
@Profile("dev")
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain devSecurityFilterChain(
            HttpSecurity http,
            DevTokenFilter devTokenFilter) throws Exception {

        AuthenticationEntryPoint unauthorized = (request, response, exception) -> {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(
                "{\"code\":401,\"message\":\"未认证或开发凭证无效\",\"data\":null}"
            );
        };

        AccessDeniedHandler forbidden = (request, response, exception) -> {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(
                "{\"code\":403,\"message\":\"没有访问该接口的权限\",\"data\":null}"
            );
        };

        http
            // 当前开发版使用 Authorization Bearer 演示 Token；无浏览器 Session。
            .csrf(csrf -> csrf.disable())
            .cors(Customizer.withDefaults())
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .formLogin(form -> form.disable())
            .httpBasic(basic -> basic.disable())
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(unauthorized)
                .accessDeniedHandler(forbidden))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/dev/login", "/error").permitAll()
                .anyRequest().authenticated())
            .addFilterBefore(devTokenFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
