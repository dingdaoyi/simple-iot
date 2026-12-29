package com.github.dingdaoyi.config.satoken;

import cn.dev33.satoken.stp.StpUtil;
import com.github.dingdaoyi.model.query.LoginQuery;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.RequestBody;
import cn.dev33.satoken.stp.parameter.SaLoginParameter;
import com.github.dingdaoyi.core.base.BaseResult;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;

import java.util.Map;

@RestController
@RequestMapping("/demo")
@RequiredArgsConstructor
public class DemoLoginController {
    private final DemoAccess demoAccess;

    @GetMapping("/access")
    public BaseResult<Boolean> access() {
        return BaseResult.success(demoAccess.enabled());
    }

    @GetMapping("/workflow")
    public BaseResult<Boolean> workflow() {
        return BaseResult.success(demoAccess.workflow());
    }

    @PostMapping("/workflow")
    public ResponseEntity<BaseResult<Map<String, Object>>> workflowLogin(@RequestBody @Valid LoginQuery credentials) {
        if (!demoAccess.workflow()) {
            return ResponseEntity.notFound().build();
        }
        if (!DemoAccess.isPublicCredential(credentials.getUsername(), credentials.getPassword())) {
            return ResponseEntity.badRequest().body(BaseResult.fail("演示账号或密码错误"));
        }
        return session(DemoAccess.WORKFLOW_ID, false);
    }

    @PostMapping("/login")
    public ResponseEntity<BaseResult<Map<String, Object>>> login() {
        if (!demoAccess.enabled()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return session(DemoAccess.LOGIN_ID, true);
    }

    private ResponseEntity<BaseResult<Map<String, Object>>> session(String loginId, boolean readOnly) {
        String token = StpUtil.getStpLogic().createLoginSession(loginId,
                new SaLoginParameter().setTimeout(1800).setIsShare(false).setMaxLoginCount(300));
        var tokenInfo = Map.of("tokenName", StpUtil.getTokenName(), "tokenValue", token);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(BaseResult.success(Map.of("tokenInfo", tokenInfo, "readOnly", readOnly, "demo", true)));
    }
}
