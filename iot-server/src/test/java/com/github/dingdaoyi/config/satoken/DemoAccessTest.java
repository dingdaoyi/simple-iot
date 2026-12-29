package com.github.dingdaoyi.config.satoken;

import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.servlet.HandlerMapping;

import static org.assertj.core.api.Assertions.assertThat;

class DemoAccessTest {

    @ParameterizedTest
    @CsvSource({
            "GET, /dashboard/statistics", "GET, /alarm/statistics", "POST, /device/page",
            "POST, /alarm/page", "GET, /alarm/{id}", "GET, /demo/access", "POST, /demo/login"
    })
    void guestCanUseOnlyTheReviewedReadEndpoints(String method, String mapping) throws Exception {
        assertThat(check(true, DemoAccess.LOGIN_ID, method, mapping)).isEqualTo(200);
    }

    @ParameterizedTest
    @CsvSource({
            "POST, /protocol/test/decode", "POST, /rule-chain/debug", "PUT, /device",
            "GET, /device/{id}", "GET, /device/export", "GET, /email-config/{id}",
            "POST, /user/changePassword", "GET, /ws/iot", "POST, /webhook/{key}",
            "DELETE, /alarm/{id}", "GET, /device/page", "GET, "
    })
    void guestCannotUseAdminOrUnreviewedEndpoints(String method, String mapping) throws Exception {
        assertThat(check(true, DemoAccess.LOGIN_ID, method, mapping)).isEqualTo(HttpServletResponse.SC_FORBIDDEN);
        assertThat(check(false, DemoAccess.LOGIN_ID, method, mapping)).isEqualTo(HttpServletResponse.SC_FORBIDDEN);
        assertThat(check(true, 1, method, mapping)).isEqualTo(200);
    }

    @ParameterizedTest
    @CsvSource({
            "POST, /product, 200", "PUT, /product, 200", "POST, /device, 200", "PUT, /device, 200",
            "DELETE, /device/{id}, 403", "DELETE, /product/{id}, 403", "POST, /protocol, 403",
            "POST, /rule-chain/debug, 403", "PUT, /rule-chain/{id}/enable, 403",
            "POST, /service/{deviceKey}/{identifier}, 403", "POST, /user/changePassword, 403"
    })
    void workflowModeAllowsOnlySafeEndpoints(String method, String mapping, int status) throws Exception {
        assertThat(check(true, DemoAccess.WORKFLOW_ID, method, mapping)).isEqualTo(status);
        assertThat(check(false, DemoAccess.WORKFLOW_ID, method, mapping)).isEqualTo(403);
    }

    private int check(boolean enabled, Object loginId, String method, String mapping) throws Exception {
        var request = new MockHttpServletRequest(method, "/iot/test");
        if (mapping != null) {
            request.setAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE, mapping);
        }
        var response = new MockHttpServletResponse();
        new DemoAccess(enabled, true).check(loginId, request, response);
        return response.getStatus();
    }
}
