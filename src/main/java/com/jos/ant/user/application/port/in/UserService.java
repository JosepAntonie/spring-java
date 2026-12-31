package com.jos.ant.user.application.port.in;

import com.jos.ant.shared.infrastructure.adapter.in.rest.payload.FilterRequest;
import com.jos.ant.user.infrastructure.adapter.in.rest.payload.request.UserRequest;
import com.jos.ant.user.infrastructure.adapter.in.rest.payload.response.UserResponse;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Optional;

public interface UserService
{
    List<UserResponse> findAll();
    Page<UserResponse> findAllByFilter( FilterRequest<UserRequest> filterRequest );
    Optional<UserResponse> findById( Long userId );
    UserResponse save( UserRequest userRequest );
    UserResponse update( UserRequest userRequest );
    Boolean deleteById( Long userId );
}
