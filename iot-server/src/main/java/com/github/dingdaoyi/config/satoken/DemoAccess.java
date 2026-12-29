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
            "GET /demo/access", "POST /demo/login", "GET /demo/workflow", "POST /demo/workflow",
            "GET /dashboard/statistics", "POST /device/page",
            "GET /alarm/statistics", "POST /alarm/page", "GET /alarm/{id}"
    );

    private static final Set<String> WORKFLOW = Set.of(
            "GET /product/type", "GET /product/type/{id}", "GET /product", "GET /product/{id}",
            "GET /manufacturer", "POST /product/page",
            "POST /product", "PUT /product", "POST /device", "PUT /device",
            "GET /device/{id}", "GET /device/{id}/children",
            "GET /device/data/property/last/{deviceKey}"
    );
    static final String WORKFLOW_ID = "public-demo-workflow";

    private final boolean enabled;
    private final boolean workflow;

    public boolean workflow() {
        return enabled && workflow;
    }

    public static boolean isPublicCredential(String username, String password) {
        return "admin".equals(username) && "123456".equals(password);
    }

    public static boolean isTrialKey(String key) {
        return key != null && key.matches("trial-[A-Za-z0-9_-]{1,44}");
    }

    public static boolean isWorkflowVisitor() {
        return WORKFLOW_ID.equals(StpUtil.getLoginIdDefaultNull());
    }

    public static boolean isPublicSession(Object loginId) {
        return isVisitor(loginId) || WORKFLOW_ID.equals(loginId);
    }

    public DemoAccess(@Value("${simple-iot.demo.public-access:false}") boolean enabled,
                      @Value("${simple-iot.demo.workflow:false}") boolean workflow) {
        this.enabled = enabled;
        this.workflow = workflow;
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
        if (!isPublicSession(StpUtil.getLoginIdDefaultNull())) {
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
        if (!isPublicSession(loginId)) {
            return true;
        }
        Object mapping = request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        String endpoint = request.getMethod() + " " + mapping;
        if (enabled && (WORKFLOW_ID.equals(loginId)
                ? workflow && (READS.contains(endpoint) || WORKFLOW.contains(endpoint))
                : READS.contains(endpoint))) {
            return true;
        }
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json");
        response.getWriter().write("{\"code\":403,\"msg\":\"Operation disabled in the public demo\",\"success\":false}");
        return false;
    }
}
