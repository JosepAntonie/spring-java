package com.jos.ant.user.infrastructure.adapter.out.persistence.jpa;

import com.jos.ant.user.infrastructure.adapter.out.persistence.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

public interface UserJpa extends JpaRepository<UserEntity, Long>, QuerydslPredicateExecutor<UserEntity>
{
}
