package com.jos.ant.auth.domain.port.out;

import com.jos.ant.auth.infrastructure.adapter.out.keycloak.dto.AuthAuthorizeResponse;
import com.jos.ant.auth.infrastructure.adapter.out.keycloak.dto.AuthTokenResponse;
import com.jos.ant.auth.infrastructure.adapter.out.keycloak.dto.AuthUserInfoResponse;
import com.jos.ant.auth.infrastructure.adapter.out.keycloak.dto.AuthValidateResponse;

import java.security.PublicKey;

public interface KeycloakClientPort
{
    PublicKey getPublicKey( String keyId );
    AuthAuthorizeResponse getAuthorize();
    AuthTokenResponse getToken( String codeVerifier, String code );
    AuthValidateResponse getValidate( String accessToken );
    AuthUserInfoResponse getUserInfo( String accessToken );
    void getRevoke( String accessToken );
    String getLogout(String tokenId );
}
