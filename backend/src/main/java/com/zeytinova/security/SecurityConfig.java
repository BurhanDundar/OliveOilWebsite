package com.zeytinova.security;

import jakarta.servlet.DispatcherType;
import java.util.List;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationProvider;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.oauth2.server.resource.web.access.BearerTokenAccessDeniedHandler;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Güvenlik yapılandırmasının tek noktası. Varsayılan olarak her şey kapalıdır (deny by default);
 * yalnızca açıkça listelenen uç noktalar açılır.
 */
@Configuration
@EnableConfigurationProperties(SecurityProperties.class)
class SecurityConfig {

    private static final String ROLE_CLAIM = "role";
    private static final String PAYMENT_CALLBACK_PATH = "/api/v1/payments/callback";

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, JwtDecoder jwtDecoder, SecurityProperties properties)
            throws Exception {
        return http
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf
                        .csrfTokenRepository(csrfTokenRepository(properties))
                        .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler())
                        // Ödeme sağlayıcısı müşteriyi başka bir alan adından POST ile geri gönderir; çerez/CSRF taşıyamaz.
                        // Bu uç gelen değere güvenmez, sonucu sağlayıcıdan sorgular (PaymentCallbackController).
                        .ignoringRequestMatchers(PAYMENT_CALLBACK_PATH))
                .addFilterBefore(new RateLimitFilter(properties.authRequestsPerMinute()), CsrfFilter.class)
                .addFilterAfter(new CsrfCookieFilter(), CsrfFilter.class)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                // oauth2ResourceServer() kullanılmaz: bearer token'lı isteklerde CSRF korumasını otomatik kapatır.
                // Token'ı çerezden aldığımız için CSRF koruması gerekli; JWT doğrulaması aşağıda elle bağlanır.
                .addFilterBefore(cookieJwtFilter(jwtDecoder), AuthorizationFilter.class)
                .exceptionHandling(handling -> handling
                        .authenticationEntryPoint(new BearerTokenAuthenticationEntryPoint())
                        .accessDeniedHandler(new BearerTokenAccessDeniedHandler()))
                .authorizeHttpRequests(requests -> requests
                        // Container hata yönlendirmesi (/error) özgün durum kodunu (ör. 403) maskelemesin.
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/products", "/api/v1/products/*", "/actuator/health").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/register", "/api/v1/auth/login",
                                "/api/v1/auth/refresh", "/api/v1/auth/logout").permitAll()
                        .requestMatchers(HttpMethod.POST, PAYMENT_CALLBACK_PATH).permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/auth/me").authenticated()
                        .requestMatchers("/api/v1/payments/fake/**").authenticated()
                        .requestMatchers(AdminWebConfig.ADMIN_PATH).hasRole("ADMIN")
                        .requestMatchers("/api/v1/cart", "/api/v1/cart/**", "/api/v1/orders", "/api/v1/orders/**")
                        .authenticated()
                        .anyRequest().denyAll())
                .build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource(SecurityProperties properties) {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(properties.allowedOrigins());
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE"));
        configuration.setAllowedHeaders(List.of("Content-Type", "X-XSRF-TOKEN"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // Ödeme sağlayıcısının form POST'u kendi alan adından gelir (Origin başlığı taşır); yalnızca bu yola izin verilir
        // ve çerez kabul edilmez.
        CorsConfiguration callback = new CorsConfiguration();
        callback.setAllowedOriginPatterns(List.of("*"));
        callback.setAllowedMethods(List.of("POST"));
        callback.setAllowCredentials(false);
        source.registerCorsConfiguration(PAYMENT_CALLBACK_PATH, callback);
        // Sıra önemlidir: ilk eşleşen kayıt uygulanır, özel yol genel olandan önce gelmelidir.
        source.registerCorsConfiguration("/api/**", configuration);

        return source;
    }

    /** XSRF-TOKEN çerezini JavaScript okuyabilir (HttpOnly değil); değeri X-XSRF-TOKEN başlığıyla geri gönderir. */
    private CookieCsrfTokenRepository csrfTokenRepository(SecurityProperties properties) {
        CookieCsrfTokenRepository repository = CookieCsrfTokenRepository.withHttpOnlyFalse();
        repository.setCookieCustomizer(cookie -> cookie
                .secure(properties.cookieSecure())
                .sameSite(properties.cookieSameSite()));
        return repository;
    }

    private BearerTokenAuthenticationFilter cookieJwtFilter(JwtDecoder jwtDecoder) {
        JwtAuthenticationProvider provider = new JwtAuthenticationProvider(jwtDecoder);
        provider.setJwtAuthenticationConverter(jwtAuthenticationConverter());

        BearerTokenAuthenticationFilter filter = new BearerTokenAuthenticationFilter(new ProviderManager(provider));
        filter.setBearerTokenResolver(new CookieBearerTokenResolver());
        filter.setAuthenticationEntryPoint(new BearerTokenAuthenticationEntryPoint());
        return filter;
    }

    private JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter authorities = new JwtGrantedAuthoritiesConverter();
        authorities.setAuthoritiesClaimName(ROLE_CLAIM);
        authorities.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authorities);
        return converter;
    }
}
