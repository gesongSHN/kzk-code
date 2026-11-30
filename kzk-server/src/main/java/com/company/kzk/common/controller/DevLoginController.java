package com.company.kzk.common.controller;

/**
 * 文件作用：提供本地开发专用的演示登录接口。
 *
 * 该接口不校验公司账号密码，也不实现公司 SSO。
 * 返回固定演示 Token，供 DevTokenFilter 在本地 dev 环境识别。
 * @Profile("dev") 确保非 dev 环境不会注册此 Controller。
 */
import com.company.kzk.common.response.ApiResult;
import java.util.Map;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("dev")
@RequestMapping("/api/dev")
public class DevLoginController {

    @PostMapping("/login")
    public ApiResult<Map<String, String>> login() {
        return ApiResult.ok(Map.of(
            "token", "kzk-local-dev-token",
            "externalUserId", "demo-admin-001"
        ));
    }
}
