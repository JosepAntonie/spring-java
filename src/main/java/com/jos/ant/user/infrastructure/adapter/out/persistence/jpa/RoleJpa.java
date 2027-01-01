package com.jos.ant.user.infrastructure.adapter.out.persistence.jpa;

import com.jos.ant.user.infrastructure.adapter.out.persistence.entity.RoleEntity;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

public interface RoleJpa extends CatalogNoJpa<RoleEntity, Long>, QuerydslPredicateExecutor<RoleEntity>
{
}
