package com.jos.ant.shared.infrastructure.config;

import com.jos.ant.shared.infrastructure.security.JwtFilter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.DefaultSecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class WebSecurityConfigTest
{
    private WebSecurityConfig webSecurityConfig;

    @BeforeEach
    void setUp()
    {
        webSecurityConfig = new WebSecurityConfig( mock( JwtFilter.class ) );
    }

    @Test
    void securityFilterChain()
    {
        HttpSecurity httpSecurity = mock( HttpSecurity.class, RETURNS_DEEP_STUBS );
        DefaultSecurityFilterChain expectedChain = mock( DefaultSecurityFilterChain.class );
        CookieCsrfTokenRepository cookieCsrfTokenRepository = webSecurityConfig.cookieCsrfTokenRepository();

        when( httpSecurity.build() ).thenReturn( expectedChain );
        assertNotNull( webSecurityConfig.securityFilterChain( httpSecurity, cookieCsrfTokenRepository ) );
        verify( httpSecurity ).build();
    }

    @Test
    void csrfTokenRepository()
    {
        assertNotNull( webSecurityConfig.cookieCsrfTokenRepository() );
    }

    @Test
    void corsConfigurationSource()
    {
        assertNotNull( webSecurityConfig.corsConfigurationSource() );
    }
}
