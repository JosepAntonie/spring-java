package com.jos.ant.user.infrastructure.adapter.out.persistence.mapper;

import com.jos.ant.user.infrastructure.adapter.in.rest.payload.request.UserRequest;
import com.jos.ant.user.infrastructure.adapter.in.rest.payload.response.UserResponse;
import com.jos.ant.user.infrastructure.adapter.out.persistence.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper( componentModel = "spring", uses = { PersonMapper.class, RoleMapper.class } )
public interface UserMapper
{
    @IgnoreAuditFields
    UserEntity toUserEntity( UserRequest userRequest );
    UserResponse toUserResponse( UserEntity userEntity );
    List<UserResponse> toUserResponseList( List<UserEntity> userEntityList );

    @IgnoreAuditFields
    UserEntity updateUserEntity( UserRequest userRequest, @MappingTarget UserEntity userEntity );
}
