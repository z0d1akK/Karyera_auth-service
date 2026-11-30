package com.zodiakk.authservice.common.exception.handler;

import com.zodiakk.authservice.auth.exception.ExpiredJwtTokenException;
import com.zodiakk.authservice.auth.exception.InvalidCredentialsException;
import com.zodiakk.authservice.auth.exception.InvalidJwtTokenException;
import com.zodiakk.authservice.auth.exception.InvalidRefreshTokenException;
import com.zodiakk.authservice.common.dto.response.ApiErrorResponse;
import com.zodiakk.authservice.common.exception.ErrorMessages;
import com.zodiakk.authservice.common.exception.UnauthorizedException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    @DisplayName("maps InvalidJwtTokenException to INVALID_JWT_TOKEN")
    void invalidJwtTokenUsesDedicatedCode() {
        ResponseEntity<ApiErrorResponse> response = handler.handleUnauthorized(new InvalidJwtTokenException());

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isEqualTo("INVALID_JWT_TOKEN");
        assertThat(response.getBody().getMessage()).isEqualTo(ErrorMessages.INVALID_JWT_TOKEN);
    }

    @Test
    @DisplayName("keeps dedicated codes for other unauthorized exceptions")
    void otherUnauthorizedExceptionsKeepDedicatedCodes() {
        assertThat(handler.handleUnauthorized(new InvalidCredentialsException()).getBody().getCode())
                .isEqualTo("INVALID_CREDENTIALS");
        assertThat(handler.handleUnauthorized(new InvalidRefreshTokenException()).getBody().getCode())
                .isEqualTo("INVALID_REFRESH_TOKEN");
        assertThat(handler.handleUnauthorized(new ExpiredJwtTokenException()).getBody().getCode())
                .isEqualTo("EXPIRED_JWT_TOKEN");
        UnauthorizedException other = new UnauthorizedException(ErrorMessages.UNAUTHORIZED) {};
        assertThat(handler.handleUnauthorized(other).getBody().getCode())
                .isEqualTo("UNAUTHORIZED");
    }
}
