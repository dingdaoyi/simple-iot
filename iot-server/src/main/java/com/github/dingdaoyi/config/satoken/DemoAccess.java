package com.github.dingdaoyi.config.satoken;

import cn.dev33.satoken.stp.StpUtil;
import com.github.dingdaoyi.model.PageQuery;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;

import java.io.IOException;
import java.util.List;
import java.util.Set;

@Component
public class DemoAccess implements HandlerInterceptor {
    static final String LOGIN_ID = "public-demo-visitor";

    // Use Spring's resolved handler pattern; unreviewed endpoints are denied, including GETs.
    private static final Set<String> READS = Set.of(
            "GET /demo/access", "POST /demo/login",
            "GET /dashboard/statistics", "POST /device/page",
            "GET /alarm/statistics", "POST /alarm/page", "GET /alarm/{id}"
    );

    private final boolean enabled;

    public DemoAccess(@Value("${simple-iot.demo.public-access:false}") boolean enabled) {
        this.enabled = enabled;
    }

    public boolean enabled() {
        return enabled;
    }

    public static boolean isVisitor(Object loginId) {
        return LOGIN_ID.equals(loginId);
    }

    public static boolean isCurrentVisitor() {
        return isVisitor(StpUtil.getLoginIdDefaultNull());
    }

    public static boolean restrictPage(PageQuery query) {
        if (!isCurrentVisitor()) {
            return false;
        }
        query.setPage(Math.clamp(query.getPage(), 1, 1000));
        query.setSize(Math.clamp(query.getSize(), 1, 100));
        query.setSortFields(List.of());
        return true;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        return check(StpUtil.getLoginIdDefaultNull(), request, response);
    }

    boolean check(Object loginId, HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (!isVisitor(loginId)) {
            return true;
        }
        Object mapping = request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        if (enabled && READS.contains(request.getMethod() + " " + mapping)) {
            return true;
        }
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json");
        response.getWriter().write("{\"code\":403,\"msg\":\"Read-only demo\",\"success\":false}");
        return false;
    }
}
