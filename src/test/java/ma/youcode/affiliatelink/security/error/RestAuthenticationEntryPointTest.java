
package ma.youcode.affiliatelink.security.error;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.youcode.affiliatelink.common.exception.InvalidTokenException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.servlet.HandlerExceptionResolver;

import static org.mockito.Mockito.*;

class RestAuthenticationEntryPointTest {

    private HandlerExceptionResolver resolver;
    private RestAuthenticationEntryPoint entryPoint;

    @BeforeEach
    void setUp() {
        resolver = mock(HandlerExceptionResolver.class);
        entryPoint = new RestAuthenticationEntryPoint(resolver);
    }

    @Test
    void shouldDelegateInvalidTokenExceptionToResolver() {

        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);

        BadCredentialsException authException = new BadCredentialsException("Invalid JWT");

        entryPoint.commence(request, response, authException);

        verify(resolver, times(1)).resolveException(
                eq(request),
                eq(response),
                isNull(),
                argThat(exception -> exception instanceof InvalidTokenException
                        && exception.getMessage().equals("JWT token is invalid, expired or modified.")));
    }
}
