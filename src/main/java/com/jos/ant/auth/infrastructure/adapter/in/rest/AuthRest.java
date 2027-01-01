package com.jos.ant.auth.infrastructure.adapter.in.rest;

import com.jos.ant.auth.infrastructure.adapter.out.keycloak.dto.AuthUserInfoResponse;
import org.springframework.http.ResponseEntity;

public interface AuthRest
{
    ResponseEntity<Void> getLogin();
    ResponseEntity<Void> getAuthorize();
    ResponseEntity<Void> getToken( String codeVerifier, String code );
    ResponseEntity<AuthUserInfoResponse> getUserInfo( String accessToken );
    ResponseEntity<Void> getRevoke( String accessToken );
    ResponseEntity<Void> getLogout( String tokenId );
}
