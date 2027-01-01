package com.jos.ant.batch.infrastructure.adapter.out.persistence.impl;

import com.jos.ant.batch.infrastructure.adapter.in.rest.paylaod.BatchTaskRequest;
import com.jos.ant.shared.infrastructure.adapter.in.rest.payload.FilterRequest;
import com.jos.ant.batch.infrastructure.adapter.in.rest.paylaod.BatchTaskResponse;
import com.jos.ant.batch.infrastructure.adapter.out.persistence.BatchTaskRepository;
import com.jos.ant.batch.infrastructure.adapter.out.persistence.entity.BatchTaskEntity;
import com.jos.ant.batch.infrastructure.adapter.out.persistence.jpa.BatchTaskJpa;
import com.jos.ant.batch.infrastructure.adapter.out.persistence.mapper.BatchTaskMapper;
import com.jos.ant.batch.infrastructure.adapter.out.persistence.predicate.BatchTaskPredicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Log4j2
@Repository
@RequiredArgsConstructor
public class BatchTaskRepositoryImpl implements BatchTaskRepository
{
    private final BatchTaskJpa batchTaskJpa;
    private final BatchTaskMapper batchTaskMapper;

    public List<BatchTaskResponse> findAll()
    {
        log.info( "{} -> findAll", getClass().getSimpleName() );
        return batchTaskMapper.toBatchTaskResponseList( batchTaskJpa.findAll() );
    }

    public Page<BatchTaskResponse> findAllByFilter( FilterRequest<BatchTaskRequest> filterRequest )
    {
        log.info( "{} -> findAllByFilter", getClass().getSimpleName() );
        PageRequest pageRequest = PageRequest.of( filterRequest.pageNumber(), filterRequest.pageSize(), Sort.by( Sort.Order.asc( "taskId" ) ) );
        Page<BatchTaskEntity> batchTaskPage = batchTaskJpa.findAll( BatchTaskPredicate.findAllByFilter( filterRequest.request(), filterRequest.search() ), pageRequest );
        return new PageImpl<>( batchTaskMapper.toBatchTaskResponseList( batchTaskPage.getContent() ), pageRequest, batchTaskPage.getTotalElements() );
    }

    public Optional<BatchTaskResponse> findById( Long taskId )
    {
        log.info( "{} -> findById", getClass().getSimpleName() );
        return Optional.ofNullable( batchTaskMapper.toBatchTaskResponse( batchTaskJpa.findById( taskId ).orElse( null ) ) );
    }

    public Optional<BatchTaskResponse> findByTaskName( String taskName )
    {
        log.info( "{} -> findByBatchTaskName", getClass().getSimpleName() );
        return Optional.ofNullable( batchTaskMapper.toBatchTaskResponse( batchTaskJpa.findByTaskName( taskName ).orElse( null ) ) );
    }

    public BatchTaskResponse save( BatchTaskRequest batchTaskRequest )
    {
        log.info( "{} -> save", getClass().getSimpleName() );
        return batchTaskMapper.toBatchTaskResponse( batchTaskJpa.save( batchTaskMapper.toBatchTaskEntity(  batchTaskRequest ) ) );
    }

    public Optional<BatchTaskResponse> update( BatchTaskRequest batchTaskRequest )
    {
        log.info( "{} -> update", getClass().getSimpleName() );
        return batchTaskJpa.findById( batchTaskRequest.taskId() ).map( entity -> batchTaskJpa.save( batchTaskMapper.updateBatchTaskEntity( batchTaskRequest, entity ) ) ).map( batchTaskMapper::toBatchTaskResponse );
    }

    public void deleteById( Long taskId )
    {
        log.info( "{} -> deleteById", getClass().getSimpleName() );
        batchTaskJpa.deleteById( taskId );
    }
}
