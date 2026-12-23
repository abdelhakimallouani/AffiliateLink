package ma.youcode.affiliatelink.security.config;

import lombok.RequiredArgsConstructor;
import ma.youcode.affiliatelink.security.error.RestAccessDeniedHandler;
import ma.youcode.affiliatelink.security.error.RestAuthenticationEntryPoint;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

        private final JwtAuthenticationConverter jwtAuthenticationConverter;
        private final RestAuthenticationEntryPoint authenticationEntryPoint;
        private final RestAccessDeniedHandler accessDeniedHandler;

        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

                return http

                                .csrf(AbstractHttpConfigurer::disable)

                                .sessionManagement(session -> session.sessionCreationPolicy(
                                                SessionCreationPolicy.STATELESS))

                                .authorizeHttpRequests(auth -> auth

                                                // Public endpoints
                                                .requestMatchers(
                                                                HttpMethod.POST,
                                                                "/api/auth/login",
                                                                "/api/auth/refresh",
                                                                "/api/auth/logout",
                                                                "/api/publishers",
                                                                "/api/advertisers")
                                                .permitAll()

                                                .requestMatchers("/r/**").permitAll()
                                                .requestMatchers(HttpMethod.POST, "/api/postbacks")
                                                .hasRole("ADVERTISER")

                                                // Admin
                                                .requestMatchers("/api/admins/**")
                                                .hasRole("ADMIN")

                                                // Advertiser
                                                .requestMatchers("/api/advertisers/**")
                                                .hasRole("ADVERTISER")

                                                // Publisher
                                                .requestMatchers("/api/publishers/**")
                                                .hasRole("PUBLISHER")

                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/v1/dashboard/publisher")
                                                .hasRole("PUBLISHER")

                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/v1/dashboard/advertiser")
                                                .hasRole("ADVERTISER")

                                                .requestMatchers(
                                                                "/actuator/health",
                                                                "/actuator/health/**",
                                                                "/actuator/metrics",
                                                                "/actuator/metrics/**")
                                                .permitAll()

                                                .requestMatchers("/actuator/info").hasRole("ADMIN")

                                                // All other endpoints
                                                .anyRequest().authenticated())

                                // .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt ->
                                // jwt.jwtAuthenticationConverter(
                                // jwtAuthenticationConverter)))

                                .exceptionHandling(exception -> exception
                                                .authenticationEntryPoint(authenticationEntryPoint)
                                                .accessDeniedHandler(accessDeniedHandler))
                                .oauth2ResourceServer(oauth2 -> oauth2
                                                .authenticationEntryPoint(authenticationEntryPoint)
                                                .jwt(jwt -> jwt
                                                                .jwtAuthenticationConverter(
                                                                                jwtAuthenticationConverter)))

                                .build();
        }

        @Bean
        public AuthenticationManager authenticationManager(
                        UserDetailsService userDetailsService,
                        PasswordEncoder passwordEncoder) {

                DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);

                provider.setPasswordEncoder(passwordEncoder);

                return new ProviderManager(provider);
        }
}