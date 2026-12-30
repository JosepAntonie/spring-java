package com.jos.ant.auth.domain.model;

public record AuthCookie(
        String cookieName,
        String cookieValue,
        Integer expiresIn
)
{
}
