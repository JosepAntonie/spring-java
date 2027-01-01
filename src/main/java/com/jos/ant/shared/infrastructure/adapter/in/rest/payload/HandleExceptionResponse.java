package com.jos.ant.shared.infrastructure.adapter.in.rest.payload;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties( ignoreUnknown = true )
public record HandleExceptionResponse (
        Integer status,
        String error,
        String code,
        String reason,
        String details
)
{
}
