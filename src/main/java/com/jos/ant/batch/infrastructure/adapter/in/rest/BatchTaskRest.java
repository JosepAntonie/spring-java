package com.jos.ant.batch.infrastructure.adapter.in.rest;

import com.jos.ant.batch.infrastructure.adapter.in.rest.paylaod.BatchTaskRequest;
import com.jos.ant.shared.infrastructure.adapter.in.rest.payload.FilterRequest;
import com.jos.ant.batch.infrastructure.adapter.in.rest.paylaod.BatchTaskResponse;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

public interface BatchTaskRest
{
    ResponseEntity<List<BatchTaskResponse>> findAll();
    ResponseEntity<Page<BatchTaskResponse>> findAllByFilter( FilterRequest<BatchTaskRequest> filterRequest );
    ResponseEntity<Optional<BatchTaskResponse>> findById( Long taskId );
    ResponseEntity<Optional<BatchTaskResponse>> findByTaskName( String taskName );
    ResponseEntity<BatchTaskResponse> save( BatchTaskRequest batchTaskRequest );
    ResponseEntity<BatchTaskResponse> update( BatchTaskRequest batchTaskRequest );
    ResponseEntity<Boolean> deleteById( Long taskId );
}
