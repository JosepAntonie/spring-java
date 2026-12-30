package com.jos.ant.auth.infrastructure.adapter.in.rest;

import com.jos.ant.auth.domain.port.in.AuthService;
import com.jos.ant.auth.domain.model.AuthCookie;
import com.jos.ant.auth.domain.model.AuthSession;
import com.jos.ant.auth.infrastructure.adapter.in.rest.impl.AuthRestImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class AuthRestTest
{
    private AuthRest authRest;
    private AuthService authService;

    @BeforeEach
    void setUp()
    {
        authService = mock( AuthService.class );
        authRest = new AuthRestImpl( authService );
    }

    @Test
    void getAuthorized()
    {
        when( authService.getAuthorize() ).thenReturn( new AuthSession( "http://localhost:8080/auth", Collections.emptyList() ) );
        assertNotNull( authRest.getAuthorize() );
    }

    @Test
    void getToken()
    {
        when( authService.getToken( anyString(), anyString() ) ).thenReturn( getAuthSession() );
        assertNotNull( authRest.getToken( "verifier", "code" ) );

        when( authService.getToken( anyString(), anyString() ) ).thenReturn( getAuthSessionWithAccessTokenAndRefreshToken() );
        assertNotNull( authRest.getToken( "verifier", "code" ) );
    }
    private AuthSession getAuthSessionWithAccessTokenAndRefreshToken()
    {
        return new AuthSession( "http://localhost:8080/auth", List.of( new AuthCookie( "ACCESS_TOKEN", "", 0 ), new AuthCookie( "REFRESH_TOKEN", "", 0 ), new AuthCookie( "TOKEN_ID", "", 0 ) ) );
    }

    private AuthSession getAuthSession()
    {
        return new AuthSession( "http://localhost:8080/auth", Collections.emptyList() );
    }

    @Test
    void getUserInfo()
    {
        when( authService.getUserInfo( anyString() ) ).thenReturn( null );
        assertNotNull( authRest.getUserInfo( "accessToken" ) );
    }

    @Test
    void getRevoke()
    {
        assertNotNull( authRest.getRevoke( "accessToken" ) );
        verify( authService, times( 1 ) ).getRevoke( "accessToken" );
    }

    @Test
    void getLogout()
    {
        when( authService.getLogout( anyString() ) ).thenReturn( new AuthSession( "http://localhost:8080/auth", Collections.emptyList() ) );
        assertNotNull( authRest.getLogout( "token-id" ) );
    }

    @Test
    void getLogin()
    {
        when( authService.getLogin() ).thenReturn( getAuthSession() );
        assertNotNull( authRest.getLogin() );
    }
}
