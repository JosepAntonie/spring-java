package com.jos.ant.auth.infrastructure.adapter.out.keycloak.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AuthUserInfoResponse(
        String sub,
        @JsonProperty( "email_verified" ) Boolean emailVerified,
        String name,
        @JsonProperty( "preferred_username" ) String preferredUsername,
        @JsonProperty( "given_name" ) String givenName,
        @JsonProperty( "family_name" ) String familyName,
        String email
)
{
}
