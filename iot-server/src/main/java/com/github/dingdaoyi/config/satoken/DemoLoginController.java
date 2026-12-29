package com.github.dingdaoyi.config.satoken;

import cn.dev33.satoken.stp.StpUtil;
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

    @PostMapping("/login")
    public ResponseEntity<BaseResult<Map<String, Object>>> login() {
        if (!demoAccess.enabled()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        String token = StpUtil.getStpLogic().createLoginSession(DemoAccess.LOGIN_ID,
                new SaLoginParameter().setTimeout(1800).setIsShare(false).setMaxLoginCount(300));
        var tokenInfo = Map.of("tokenName", StpUtil.getTokenName(), "tokenValue", token);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(BaseResult.success(Map.of("tokenInfo", tokenInfo, "readOnly", true)));
    }
}
