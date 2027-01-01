package com.jos.ant.auth.domain.port.in;

import com.jos.ant.auth.domain.model.AuthSession;
import com.jos.ant.auth.infrastructure.adapter.out.keycloak.dto.AuthUserInfoResponse;

public interface AuthService
{
    AuthSession getAuthorize();
    AuthSession getToken( String codeVerifier, String code );
    AuthUserInfoResponse getUserInfo( String accessToken );
    void getRevoke( String accessToken );
    AuthSession getLogout( String tokenId );
    AuthSession getLogin();
}
