package com.jos.ant.user.infrastructure.adapter.out.persistence.impl;

import com.jos.ant.shared.infrastructure.adapter.in.rest.payload.FilterRequest;
import com.jos.ant.user.infrastructure.adapter.in.rest.payload.request.UserRequest;
import com.jos.ant.user.infrastructure.adapter.in.rest.payload.response.UserResponse;
import com.jos.ant.user.infrastructure.adapter.out.persistence.entity.UserEntity;
import com.jos.ant.user.infrastructure.adapter.out.persistence.jpa.UserJpa;
import com.jos.ant.user.infrastructure.adapter.out.persistence.mapper.UserMapper;
import com.jos.ant.user.infrastructure.adapter.out.persistence.predicate.UserPredicate;
import com.jos.ant.user.infrastructure.adapter.out.persistence.UserRepository;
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
public class UserRepositoryImpl implements UserRepository
{
    private final UserJpa userJpa;
    private final UserMapper userMapper;

    public List<UserResponse> findAll()
    {
        log.info( "{} -> findAll", getClass().getSimpleName() );
        return userMapper.toUserResponseList( userJpa.findAll() );
    }

    public Page<UserResponse> findAllByFilter( FilterRequest<UserRequest> filterRequest )
    {
        log.info( "{} -> findAllByFilter", getClass().getSimpleName() );
        PageRequest pageRequest = PageRequest.of( filterRequest.pageNumber(), filterRequest.pageSize(), Sort.by( Sort.Order.asc( "userId" ) ) );
        Page<UserEntity> usuarioPage = userJpa.findAll( UserPredicate.findAllByFilter( filterRequest.request(), filterRequest.search() ), pageRequest );
        return new PageImpl<>( userMapper.toUserResponseList( usuarioPage.getContent() ), pageRequest, usuarioPage.getTotalElements() );
    }

    public Optional<UserResponse> findById( Long userId )
    {
        log.info( "{} -> findById", getClass().getSimpleName() );
        return Optional.ofNullable( userMapper.toUserResponse( userJpa.findById( userId ).orElse( null ) ) );
    }

    public UserResponse save( UserRequest userRequest )
    {
        log.info( "{} -> save", getClass().getSimpleName() );
        return userMapper.toUserResponse( userJpa.save( userMapper.toUserEntity( userRequest ) ) );
    }

    public Optional<UserResponse> update( UserRequest userRequest )
    {
        log.info( "{} -> update", getClass().getSimpleName() );
        return userJpa.findById( userRequest.userId() ).map( entity -> userJpa.save( userMapper.updateUserEntity( userRequest, entity ) ) ).map( userMapper::toUserResponse );
    }

    public void deleteById( Long userId )
    {
        log.info( "{} -> deleteById", getClass().getSimpleName() );
        userJpa.deleteById( userId );
    }
}
