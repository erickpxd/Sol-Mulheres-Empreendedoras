package com.sol.exception;

import com.sol.entity.EnrollmentStatus;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handlesResourceNotFound() {
        var response = handler.handleResourceNotFound(new ResourceNotFoundException("missing"), request("/missing"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody().message()).isEqualTo("missing");
        assertThat(response.getBody().path()).isEqualTo("/missing");
    }

    @Test
    void handlesBusinessAndConflictErrors() {
        var business = handler.handleBusinessException(new BusinessException("invalid flow"), request("/flow"));
        var conflict = handler.handleConflict(new ConflictException("duplicated"), request("/conflict"));

        assertThat(business.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(business.getBody().message()).isEqualTo("invalid flow");
        assertThat(conflict.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(conflict.getBody().message()).isEqualTo("duplicated");
    }

    @Test
    void handlesAuthenticationAndAuthorizationErrors() {
        var unauthorized = handler.handleBadCredentials(new BadCredentialsException("bad"), request("/auth"));
        var forbidden = handler.handleAccessDenied(new AccessDeniedException("denied"), request("/admin"));

        assertThat(unauthorized.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(unauthorized.getBody().message()).isEqualTo("Invalid credentials");
        assertThat(forbidden.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(forbidden.getBody().message()).isEqualTo("Access denied");
    }

    @Test
    void handlesDataIntegrityViolationAsConflict() {
        var response = handler.handleDataIntegrityViolation(
                new DataIntegrityViolationException("unique violation"),
                request("/users")
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody().message()).isEqualTo("Request conflicts with existing data");
    }

    @Test
    void handlesTypeMismatchAsBadRequestWithField() {
        var response = handler.handleMethodArgumentTypeMismatch(
                new MethodArgumentTypeMismatchException(
                        "INVALID",
                        EnrollmentStatus.class,
                        "status",
                        null,
                        null
                ),
                request("/admin/enrollments")
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().fields()).singleElement()
                .satisfies(field -> {
                    assertThat(field.field()).isEqualTo("status");
                    assertThat(field.message()).isEqualTo("Invalid value for parameter");
                });
    }

    @Test
    void handlesMalformedBodyAndUnexpectedError() {
        var malformed = handler.handleHttpMessageNotReadable(
                new HttpMessageNotReadableException("malformed"),
                request("/body")
        );
        var unexpected = handler.handleException(new IllegalStateException("boom"), request("/boom"));

        assertThat(malformed.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(malformed.getBody().message()).isEqualTo("Malformed request body");
        assertThat(unexpected.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(unexpected.getBody().message()).isEqualTo("Unexpected internal error");
    }

    private MockHttpServletRequest request(String uri) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI(uri);
        return request;
    }
}
