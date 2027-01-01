package com.jos.ant.shared.infrastructure.config;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;

@Configuration
public class BearerTokenConfig
{
    @Bean
    public BearerTokenResolver cookieOrHeaderBearerTokenResolver()
    {
        DefaultBearerTokenResolver defaultBearerTokenResolver = new DefaultBearerTokenResolver();
        defaultBearerTokenResolver.setAllowUriQueryParameter( Boolean.FALSE );

        return ( HttpServletRequest request ) -> {
            String headerToken = defaultBearerTokenResolver.resolve( request );
            if ( headerToken != null ) return headerToken;
            Cookie[] cookies = request.getCookies();
            if ( cookies == null ) return null;
            for ( Cookie cookie : cookies )
            {
                if ( "ACCESS_TOKEN".equals( cookie.getName() ) && !cookie.getValue().isBlank() ) return cookie.getValue();
            }
            return null;
        };
    }
}
