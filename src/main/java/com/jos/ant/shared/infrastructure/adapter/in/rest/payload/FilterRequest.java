package com.jos.ant.shared.infrastructure.adapter.in.rest.payload;

public record FilterRequest<U>(
        Integer pageNumber,
        Integer pageSize,
        String search,
        U request
)
{
}
