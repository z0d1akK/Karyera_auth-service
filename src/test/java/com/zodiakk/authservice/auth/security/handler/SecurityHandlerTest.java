package com.zodiakk.authservice.auth.security.handler;

import com.zodiakk.authservice.common.exception.ErrorMessages;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.InsufficientAuthenticationException;

import static org.assertj.core.api.Assertions.assertThat;

class SecurityHandlerTest {

    @Test
    @DisplayName("authentication entry point includes UNAUTHORIZED code")
    void entryPointIncludesCode() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();

        new CustomAuthenticationEntryPoint().commence(
                new MockHttpServletRequest(),
                response,
                new InsufficientAuthenticationException("missing")
        );

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(response.getContentAsString())
                .contains("\"code\":\"UNAUTHORIZED\"")
                .contains(ErrorMessages.UNAUTHORIZED);
    }

    @Test
    @DisplayName("access denied handler includes ACCESS_DENIED code")
    void accessDeniedHandlerIncludesCode() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();

        new CustomAccessDeniedHandler().handle(
                new MockHttpServletRequest(),
                response,
                new AccessDeniedException("no")
        );

        assertThat(response.getStatus()).isEqualTo(403);
        assertThat(response.getContentAsString())
                .contains("\"code\":\"ACCESS_DENIED\"")
                .contains(ErrorMessages.ACCESS_DENIED);
    }
}
