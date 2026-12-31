package com.jos.ant.batch.infrastructure.adapter.out.persistence.mapper;

import com.jos.ant.batch.infrastructure.adapter.in.rest.paylaod.BatchTaskRequest;
import com.jos.ant.batch.infrastructure.adapter.in.rest.paylaod.BatchTaskResponse;
import com.jos.ant.batch.infrastructure.adapter.out.persistence.entity.BatchTaskEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper( componentModel = "spring" )
public interface BatchTaskMapper
{
    BatchTaskEntity toBatchTaskEntity( BatchTaskRequest batchTaskRequest );
    BatchTaskResponse toBatchTaskResponse( BatchTaskEntity batchTaskEntity );
    List<BatchTaskResponse> toBatchTaskResponseList( List<BatchTaskEntity> batchTaskEntityList );
    BatchTaskEntity updateBatchTaskEntity( BatchTaskRequest batchTaskRequest, @MappingTarget BatchTaskEntity batchTaskEntity );
}
