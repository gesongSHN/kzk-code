package com.company.kzk.security;

/**
 * 文件作用：只在 dev Profile 下识别本地演示 Token。
 *
 * 流程：
 * 1. 读取 Authorization: Bearer ...
 * 2. 与本地固定演示凭证比较。
 * 3. 匹配时建立 Authentication，并放入 SecurityContext。
 * 4. 后续 Controller/方法权限即可读取当前演示用户身份。
 *
 * 安全边界：固定 Token 仅用于本地开发，不得部署到公司环境或生产环境。
 */
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@Profile("dev")
public class DevTokenFilter extends OncePerRequestFilter {

    public static final String DEV_TOKEN = "kzk-local-dev-token";
    public static final String DEV_USER_ID = "demo-admin-001";

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        String authorization = request.getHeader("Authorization");

        if (authorization != null && authorization.startsWith("Bearer ")) {
            String token = authorization.substring(7);

            if (DEV_TOKEN.equals(token)) {
                var authentication = new UsernamePasswordAuthenticationToken(
                    DEV_USER_ID,
                    null,
                    List.of(
                        new SimpleGrantedAuthority("ROLE_SUPER_ADMIN"),
                        new SimpleGrantedAuthority("system:*")
                    )
                );
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }

        filterChain.doFilter(request, response);
    }
}
