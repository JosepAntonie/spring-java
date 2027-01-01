package com.jos.ant.user.infrastructure.adapter.in.rest.payload.response;

public record RoleResponse(
        Long catalogId,
        String description,
        String code
)
{
}
