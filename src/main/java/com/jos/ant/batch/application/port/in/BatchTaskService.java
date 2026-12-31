package com.jos.ant.batch.application.port.in;

import com.jos.ant.batch.infrastructure.adapter.in.rest.paylaod.BatchTaskRequest;
import com.jos.ant.shared.infrastructure.adapter.in.rest.payload.FilterRequest;
import com.jos.ant.batch.infrastructure.adapter.in.rest.paylaod.BatchTaskResponse;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Optional;

public interface BatchTaskService
{
    List<BatchTaskResponse> findAll();
    Page<BatchTaskResponse> findAllByFilter( FilterRequest<BatchTaskRequest> filterRequest );
    Optional<BatchTaskResponse> findById( Long taskId );
    Optional<BatchTaskResponse> findByTaskName( String taskName );
    BatchTaskResponse save( BatchTaskRequest batchTaskRequest );
    BatchTaskResponse update( BatchTaskRequest batchTaskRequest );
    Boolean deleteById( Long taskId );
}
