package com.jos.ant.auth.domain.model;


import java.util.List;

public record AuthSession(
        String redirectUri,
        List<AuthCookie> cookies
)
{
}
