package com.jos.ant.batch.infrastructure.adapter.in.rest.paylaod;

public record BatchTaskResponse(
        Long taskId,
        String taskName,
        String cron,
        Boolean active
)
{
}
