
package ma.youcode.affiliatelink.security.error;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.servlet.HandlerExceptionResolver;

import static org.mockito.Mockito.*;

class RestAccessDeniedHandlerTest {

    private HandlerExceptionResolver resolver;
    private RestAccessDeniedHandler accessDeniedHandler;

    @BeforeEach
    void setUp() {
        resolver = mock(HandlerExceptionResolver.class);
        accessDeniedHandler = new RestAccessDeniedHandler(resolver);
    }

    @Test
    void shouldDelegateAccessDeniedExceptionToResolver() {

        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);

        AccessDeniedException exception = new AccessDeniedException("Access denied");

        accessDeniedHandler.handle(request, response, exception);

        verify(resolver, times(1)).resolveException(
                request,
                response,
                null,
                exception);
    }
}
