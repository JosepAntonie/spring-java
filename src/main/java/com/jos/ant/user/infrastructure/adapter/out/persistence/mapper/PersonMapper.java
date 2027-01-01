package com.jos.ant.user.infrastructure.adapter.out.persistence.mapper;

import com.jos.ant.user.infrastructure.adapter.in.rest.payload.request.PersonRequest;
import com.jos.ant.user.infrastructure.adapter.in.rest.payload.response.PersonResponse;
import com.jos.ant.user.infrastructure.adapter.out.persistence.entity.PersonEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper( componentModel = "spring" )
public interface PersonMapper
{
    @IgnoreAuditFields
    @Mapping( target = "active", ignore = true )
    PersonEntity toPersonEntity( PersonRequest personRequest );
    PersonResponse toPersonResponse( PersonEntity personEntity );
    List<PersonResponse> toPersonResponseList( List<PersonEntity> personEntityList );

    @IgnoreAuditFields
    @Mapping( target = "active", ignore = true )
    PersonEntity updatePersonEntity( PersonRequest personRequest, @MappingTarget PersonEntity personEntity );
}
