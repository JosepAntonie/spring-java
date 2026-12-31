package com.jos.ant.user.infrastructure.adapter.out.persistence.mapper;

import com.jos.ant.user.infrastructure.adapter.in.rest.payload.request.RoleRequest;
import com.jos.ant.user.infrastructure.adapter.in.rest.payload.response.RoleResponse;
import com.jos.ant.user.infrastructure.adapter.out.persistence.entity.RoleEntity;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper( componentModel = "spring" )
public interface RoleMapper
{
    RoleEntity toRoleEntity( RoleRequest roleRequest );
    RoleResponse toRoleResponse( RoleEntity roleEntity );
    List<RoleResponse> toRoleResponseList( List<RoleEntity> roleEntityList );
}
