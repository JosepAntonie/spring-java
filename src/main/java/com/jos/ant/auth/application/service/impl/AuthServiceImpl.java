package com.jos.ant.auth.application.service.impl;

import com.jos.ant.auth.domain.port.in.AuthService;
import com.jos.ant.auth.domain.port.out.KeycloakClientPort;
import com.jos.ant.auth.domain.model.AuthCookie;
import com.jos.ant.auth.domain.model.AuthSession;
import com.jos.ant.auth.infrastructure.adapter.out.keycloak.dto.AuthAuthorizeResponse;
import com.jos.ant.auth.infrastructure.adapter.out.keycloak.dto.AuthTokenResponse;
import com.jos.ant.auth.infrastructure.adapter.out.keycloak.dto.AuthUserInfoResponse;
import com.jos.ant.auth.infrastructure.adapter.out.keycloak.dto.AuthValidateResponse;
import com.jos.ant.auth.infrastructure.properties.AuthProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Log4j2
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService
{
    private static final String ACCESS_TOKEN = "ACCESS_TOKEN";
    private static final String REFRESH_TOKEN = "REFRESH_TOKEN";
    private static final String TOKEN_ID = "TOKEN_ID";
    private static final String CODE_VERIFIER = "CODE_VERIFIER";
    private final KeycloakClientPort keycloakClientPort;
    private final AuthProperties authProperties;

    public AuthSession getAuthorize()
    {
        log.info( "{} -> getAuthorize", getClass().getSimpleName() );
        AuthAuthorizeResponse authAuthorizeResponse = keycloakClientPort.getAuthorize();
        return new AuthSession( authAuthorizeResponse.redirectUri(), Collections.singletonList( new AuthCookie( CODE_VERIFIER, authAuthorizeResponse.codeVerifier(), 300 ) ) );
    }

    public AuthSession getToken( String codeVerifier, String code )
    {
        log.info( "{} -> getToken", getClass().getSimpleName() );
        AuthTokenResponse authTokenResponse = keycloakClientPort.getToken( codeVerifier, code );
        AuthValidateResponse authValidateResponse = keycloakClientPort.getValidate( authTokenResponse.accessToken() );
        if ( Boolean.TRUE.equals( authValidateResponse.active() ) )
        {
            AuthCookie accessToken = new AuthCookie( ACCESS_TOKEN, authTokenResponse.accessToken(), authTokenResponse.expiresIn() );
            AuthCookie refreshToken = new AuthCookie( REFRESH_TOKEN, authTokenResponse.refreshToken(), 2592000 );
            AuthCookie tokenId = new AuthCookie( TOKEN_ID, authTokenResponse.tokenId(), 2592000 );
            return new AuthSession( authProperties.dashboardRedirectUri(), List.of( accessToken, refreshToken, tokenId ) );
        }
        else return new AuthSession( authProperties.loginRedirectUri(), Collections.emptyList() );
    }

    public AuthUserInfoResponse getUserInfo( String accessToken )
    {
        log.info( "{} -> getUserInfo", getClass().getSimpleName() );
        return keycloakClientPort.getUserInfo( accessToken );
    }

    public void getRevoke( String accessToken )
    {
        log.info( "{} -> getRevoke", getClass().getSimpleName() );
        keycloakClientPort.getRevoke( accessToken );
    }

    public AuthSession getLogout( String tokenId )
    {
        log.info( "{} -> getLogout", getClass().getSimpleName() );
        return new AuthSession( keycloakClientPort.getLogout( tokenId ), Collections.emptyList() );
    }

    public AuthSession getLogin()
    {
        log.info( "{} -> getLogin", getClass().getSimpleName() );

        return new AuthSession( authProperties.loginRedirectUri(), List.of(
                new AuthCookie( ACCESS_TOKEN, "", 0 ),
                new AuthCookie( REFRESH_TOKEN, "", 0 ),
                new AuthCookie( TOKEN_ID, "", 0 ),
                new AuthCookie( CODE_VERIFIER, "", 0 )
        ) );
    }
}
