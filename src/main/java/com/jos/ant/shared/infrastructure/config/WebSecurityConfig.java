package com.jos.ant.shared.infrastructure.config;

import com.jos.ant.shared.infrastructure.security.JwtAccessDeniedHandler;
import com.jos.ant.shared.infrastructure.security.JwtAuthenticationEntryPoint;
import com.jos.ant.shared.infrastructure.security.SpaCsrfTokenRequestHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.time.Duration;
import java.util.List;

@Log4j2
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class WebSecurityConfig
{
    private final BearerTokenResolver cookieOrHeaderBearerTokenResolver;
    private final Converter<Jwt, AbstractAuthenticationToken> keycloakJwtAuthenticationConverter;

    @Bean
    public SecurityFilterChain securityFilterChain( HttpSecurity httpSecurity, CookieCsrfTokenRepository cookieCsrfTokenRepository )
    {
        log.info( "{} -> securityFilterChain", getClass().getSimpleName() );
        httpSecurity.csrf( csrf -> csrf.csrfTokenRepository( cookieCsrfTokenRepository ).csrfTokenRequestHandler( new SpaCsrfTokenRequestHandler() ) )
                .cors( cors -> cors.configurationSource( corsConfigurationSource() ) )
                .sessionManagement( sessionManagement -> sessionManagement
                        .sessionCreationPolicy( SessionCreationPolicy.STATELESS ) )
                .authorizeHttpRequests( authorizeRequests -> authorizeRequests
                        .requestMatchers( HttpMethod.GET, "/api/auth/authorize", "/api/auth/token" ).permitAll()
                        .requestMatchers( "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html" ).permitAll()
                        .anyRequest().fullyAuthenticated() )
                .oauth2ResourceServer( oauth2ResourceServer -> oauth2ResourceServer
                        .bearerTokenResolver( cookieOrHeaderBearerTokenResolver )
                        .jwt( jwt -> jwt.jwtAuthenticationConverter( keycloakJwtAuthenticationConverter ) ) )
                .exceptionHandling( exceptionHandling -> exceptionHandling
                        .authenticationEntryPoint( new JwtAuthenticationEntryPoint() )
                        .accessDeniedHandler( new JwtAccessDeniedHandler() ) );
        return httpSecurity.build();
    }

    @Bean
    public CookieCsrfTokenRepository cookieCsrfTokenRepository()
    {
        log.info( "{} -> csrfTokenRepository", getClass().getSimpleName() );
        CookieCsrfTokenRepository cookieCsrfTokenRepository = CookieCsrfTokenRepository.withHttpOnlyFalse();
        cookieCsrfTokenRepository.setCookieCustomizer( customizer -> customizer.maxAge( Duration.ofMinutes( 30 ) ).path( "/" ).secure( Boolean.TRUE ).sameSite( "Lax" ) );
        return cookieCsrfTokenRepository;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource()
    {
        log.info( "{} -> corsConfigurationSource", getClass().getSimpleName() );
        CorsConfiguration  corsConfiguration = new CorsConfiguration();
        corsConfiguration.setAllowedOrigins( List.of( "http://localhost:3001", "http://localhost:8080" ) );
        corsConfiguration.setAllowedMethods( List.of( HttpMethod.GET.toString(), HttpMethod.POST.toString(), HttpMethod.PUT.toString(), HttpMethod.DELETE.toString(), HttpMethod.OPTIONS.toString() ) );
        corsConfiguration.setAllowedHeaders( List.of( "X-CSRF-TOKEN", HttpHeaders.AUTHORIZATION, HttpHeaders.CONTENT_TYPE ) );
        corsConfiguration.setAllowCredentials( Boolean.TRUE );

        UrlBasedCorsConfigurationSource urlBasedCorsConfigurationSource = new UrlBasedCorsConfigurationSource();
        urlBasedCorsConfigurationSource.registerCorsConfiguration( "/**", corsConfiguration );
        return urlBasedCorsConfigurationSource;
    }
}
