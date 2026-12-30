package com.jos.ant.auth.infrastructure.adapter.out.keycloak.dto;

public record AuthAuthorizeResponse(
        String codeVerifier,
        String redirectUri
)
{
}
