package ma.youcode.affiliatelink.security.error;

import ma.youcode.affiliatelink.common.exception.InvalidTokenException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;

@Component
@Slf4j
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

        private final HandlerExceptionResolver resolver;

        public RestAuthenticationEntryPoint(
                        @Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver) {
                this.resolver = resolver;
        }

        @Override
        public void commence(
                        HttpServletRequest request,
                        HttpServletResponse response,
                        AuthenticationException authException) {
                log.warn("event=AUTHENTICATION_FAILED");
                resolver.resolveException(
                                request,
                                response,
                                null,
                                new InvalidTokenException(
                                                "JWT token is invalid, expired or modified."));
        }
}
