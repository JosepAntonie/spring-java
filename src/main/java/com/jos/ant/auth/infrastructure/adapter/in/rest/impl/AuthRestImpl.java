package com.jos.ant.auth.infrastructure.adapter.in.rest.impl;

import com.jos.ant.auth.domain.port.in.AuthService;
import com.jos.ant.auth.domain.model.AuthCookie;
import com.jos.ant.auth.domain.model.AuthSession;
import com.jos.ant.auth.infrastructure.adapter.out.keycloak.dto.AuthUserInfoResponse;
import com.jos.ant.auth.infrastructure.adapter.in.rest.AuthRest;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Log4j2
@RestController
@RequiredArgsConstructor
@RequestMapping( "/api/auth" )
public class AuthRestImpl implements AuthRest
{
    private final AuthService authService;

    @GetMapping( "/authorize" )
    public ResponseEntity<Void> getAuthorize()
    {
        log.info( "REST API -> getAuthorize" );
        return ResponseEntity.status( HttpStatus.FOUND ).headers( buildHeaders( authService.getAuthorize() ) ).build();
    }

    @GetMapping( "/token" )
    public ResponseEntity<Void> getToken( @CookieValue( "CODE_VERIFIER" ) String codeVerifier, @RequestParam( value = "code" ) String code )
    {
        log.debug( "REST API -> getToken" );
        return ResponseEntity.status( HttpStatus.FOUND ).headers( buildHeaders( authService.getToken( codeVerifier, code ) ) ).build();
    }

    @GetMapping( "/user-info" )
    public ResponseEntity<AuthUserInfoResponse> getUserInfo( @CookieValue( "ACCESS_TOKEN" ) String accessToken )
    {
        log.info( "REST API -> getUserInfo" );
        return ResponseEntity.status( HttpStatus.OK ).body( authService.getUserInfo( accessToken ) );
    }

    @GetMapping( "/revoke" )
    public ResponseEntity<Void> getRevoke( @CookieValue( "ACCESS_TOKEN" ) String accessToken )
    {
        log.info( "REST API -> getRevoke" );
        authService.getRevoke( accessToken );
        return ResponseEntity.status( HttpStatus.OK ).build();
    }

    @GetMapping( "/logout" )
    public ResponseEntity<Void> getLogout( @CookieValue( "TOKEN_ID" ) String tokenId )
    {
        log.info( "REST API -> getLogout" );
        return ResponseEntity.status( HttpStatus.FOUND ).headers( buildHeaders( authService.getLogout( tokenId ) ) ).build();
    }

    @GetMapping( "/login" )
    public ResponseEntity<Void> getLogin()
    {
        log.info( "REST API -> getLogin" );
        return ResponseEntity.status( HttpStatus.FOUND ).headers( buildHeaders( authService.getLogin() ) ).build();
    }

    private HttpHeaders buildHeaders( AuthSession authSession )
    {
        HttpHeaders headers = new HttpHeaders();
        headers.add( HttpHeaders.LOCATION, authSession.redirectUri() );
        authSession.cookies().forEach(cookie -> headers.add( HttpHeaders.SET_COOKIE, buildResponseCookie( cookie ).toString() ) );
        return headers;
    }

    private ResponseCookie buildResponseCookie( AuthCookie authCookie )
    {
        return ResponseCookie.from( authCookie.cookieName(), authCookie.cookieValue() ).httpOnly( Boolean.TRUE ).secure( Boolean.TRUE ).sameSite( "None" ).path( "/" ).maxAge( authCookie.expiresIn() ).build();
    }
}
