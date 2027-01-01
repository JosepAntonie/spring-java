package com.jos.ant.user.infrastructure.adapter.in.rest.payload.request;

import jakarta.validation.constraints.NotBlank;

public record RoleRequest(
        Long catalogId,
        @NotBlank String description,
        @NotBlank String code
)
{
}
