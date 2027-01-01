package com.jos.ant.shared.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Configuration
public class JwtAuthenticationConverterConfig
{
    @Bean
    public Converter<Jwt, AbstractAuthenticationToken> keycloakJwtAuthenticationConverter()
    {
        return jwt -> {
            Object rawAuthorities = jwt.getClaims().get("authorities");
            List<GrantedAuthority> authorities;
            if ( rawAuthorities instanceof Collection<?> items )
            {
                authorities = items.stream().filter( String.class::isInstance ).map( String.class::cast )
                        .map( SimpleGrantedAuthority::new ).map( GrantedAuthority.class::cast ).toList();
            }
            else authorities = Collections.emptyList();

            String principalName = jwt.getClaimAsString( "preferred_username" );
            if (principalName == null || principalName.isBlank()) principalName = jwt.getSubject() != null ? jwt.getSubject() : "";

            JwtAuthenticationToken auth = new JwtAuthenticationToken( jwt, authorities, principalName );
            auth.setAuthenticated( Boolean.TRUE );
            return auth;
        };
    }
}
