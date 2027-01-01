package com.jos.ant.auth.application.service.impl;

import com.jos.ant.auth.domain.port.in.AuthService;
import com.jos.ant.auth.domain.port.out.KeycloakClientPort;
import com.jos.ant.auth.infrastructure.adapter.out.keycloak.dto.AuthAuthorizeResponse;
import com.jos.ant.auth.infrastructure.adapter.out.keycloak.dto.AuthTokenResponse;
import com.jos.ant.auth.infrastructure.adapter.out.keycloak.dto.AuthUserInfoResponse;
import com.jos.ant.auth.infrastructure.adapter.out.keycloak.dto.AuthValidateResponse;
import com.jos.ant.auth.infrastructure.properties.AuthProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest
{
    private AuthService authService;
    private KeycloakClientPort keycloakClientPort;
    private AuthProperties authProperties;

    @BeforeEach
    void setUp()
    {
        this.keycloakClientPort = mock( KeycloakClientPort.class );
        this.authProperties = mock( AuthProperties.class );
        this.authService = new AuthServiceImpl(keycloakClientPort, authProperties );
    }

    @Test
    void getAuthorize()
    {
        when( keycloakClientPort.getAuthorize() ).thenReturn( new AuthAuthorizeResponse( "", "" ) );
        assertNotNull( authService.getAuthorize() );
    }

    @Test
    void getToken()
    {
        AuthTokenResponse authTokenResponseMock = mock( AuthTokenResponse.class );
        when( keycloakClientPort.getToken( anyString(), anyString() ) ).thenReturn( authTokenResponseMock );
        when( authTokenResponseMock.accessToken() ).thenReturn( "accessToken" );

        AuthValidateResponse authValidateResponseMock = mock( AuthValidateResponse.class );
        when( keycloakClientPort.getValidate( anyString() ) ).thenReturn( authValidateResponseMock );
        when( authValidateResponseMock.active() ).thenReturn( Boolean.FALSE );

        when( authProperties.loginRedirectUri() ).thenReturn( "http://localhost:8080/auth/login" );
        assertNotNull( authService.getToken( "verifier", "code" ) );

        when( authValidateResponseMock.active() ).thenReturn( Boolean.TRUE );
        when( keycloakClientPort.getUserInfo( anyString() ) ).thenReturn( null );
        when( authProperties.dashboardRedirectUri() ).thenReturn( "http://localhost:8080" );
        assertNotNull( authService.getToken( "verifier", "code" ) );

    }

    @Test
    void getUserInfo()
    {
        AuthUserInfoResponse authUserInfoResponseMock = mock( AuthUserInfoResponse.class );
        when( keycloakClientPort.getUserInfo( anyString() ) ).thenReturn( authUserInfoResponseMock );
        assertNotNull( authService.getUserInfo( anyString() ) );
    }

    @Test
    void getRevoke()
    {
        authService.getRevoke( "test" );
        verify(keycloakClientPort, times( 1 ) ).getRevoke( anyString() );
    }

    @Test
    void getLogout()
    {
        when( keycloakClientPort.getLogout( anyString() ) ).thenReturn( "http://localhost:8080/auth/logout" );
        assertNotNull( authService.getLogout( "token-id" ) );
    }

    @Test
    void getLogin()
    {
        when( authProperties.loginRedirectUri() ).thenReturn( "http://localhost:8080/auth/login" );
        assertNotNull( authService.getLogin() );
    }
}
