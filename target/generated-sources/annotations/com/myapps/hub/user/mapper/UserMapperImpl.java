package com.myapps.hub.user.mapper;

import com.myapps.hub.user.dto.UserRequest;
import com.myapps.hub.user.dto.UserResponse;
import com.myapps.hub.user.entity.User;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-13T01:46:53+0100",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.10 (Ubuntu)"
)
@Component
public class UserMapperImpl implements UserMapper {

    @Override
    public User toEntity(UserResponse dto) {
        if ( dto == null ) {
            return null;
        }

        User user = new User();

        user.setId( dto.id() );
        user.setEmail( dto.email() );
        user.setFirstName( dto.firstName() );
        user.setLastName( dto.lastName() );
        user.setActive( dto.active() );
        user.setDeactivatedAt( dto.deactivatedAt() );
        user.setCreatedAt( dto.createdAt() );
        user.setUpdatedAt( dto.updatedAt() );

        return user;
    }

    @Override
    public List<UserResponse> toDtoList(List<User> entities) {
        if ( entities == null ) {
            return null;
        }

        List<UserResponse> list = new ArrayList<UserResponse>( entities.size() );
        for ( User user : entities ) {
            list.add( toDto( user ) );
        }

        return list;
    }

    @Override
    public User toEntity(UserRequest request) {
        if ( request == null ) {
            return null;
        }

        User user = new User();

        user.setEmail( request.email() );
        user.setFirstName( request.firstName() );
        user.setLastName( request.lastName() );

        return user;
    }

    @Override
    public UserResponse toDto(User user) {
        if ( user == null ) {
            return null;
        }

        Long id = null;
        String email = null;
        String firstName = null;
        String lastName = null;
        boolean active = false;
        Instant deactivatedAt = null;
        Instant createdAt = null;
        Instant updatedAt = null;

        id = user.getId();
        email = user.getEmail();
        firstName = user.getFirstName();
        lastName = user.getLastName();
        active = user.isActive();
        deactivatedAt = user.getDeactivatedAt();
        createdAt = user.getCreatedAt();
        updatedAt = user.getUpdatedAt();

        UserResponse userResponse = new UserResponse( id, email, firstName, lastName, active, deactivatedAt, createdAt, updatedAt );

        return userResponse;
    }

    @Override
    public void updateEntity(UserRequest request, User user) {
        if ( request == null ) {
            return;
        }

        user.setEmail( request.email() );
        user.setFirstName( request.firstName() );
        user.setLastName( request.lastName() );
    }
}
