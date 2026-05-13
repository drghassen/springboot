package com.myapps.hub.user.service;

import com.myapps.hub.shared.exception.BusinessException;
import com.myapps.hub.shared.exception.ResourceNotFoundException;
import com.myapps.hub.user.dto.UserRequest;
import com.myapps.hub.user.dto.UserResponse;
import com.myapps.hub.user.entity.User;
import com.myapps.hub.user.mapper.UserMapper;
import com.myapps.hub.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional(readOnly = true)
    public Page<UserResponse> findAll(Pageable pageable) {
        return userRepository.findAll(pageable).map(userMapper::toDto);
    }

    @Transactional(readOnly = true)
    public UserResponse findById(Long id) {
        return userMapper.toDto(getUserOrThrow(id));
    }

    @Transactional
    public UserResponse create(UserRequest request) {
        return userRepository.findByEmail(request.email())
                .map(userMapper::toDto)
                .orElseGet(() -> userMapper.toDto(userRepository.save(userMapper.toEntity(request))));
    }

    @Transactional
    public UserResponse update(Long id, UserRequest request) {
        User user = getUserOrThrow(id);
        if (userRepository.existsByEmailAndIdNot(request.email(), id)) {
            throw new BusinessException("Email is already used by another user");
        }
        userMapper.updateEntity(request, user);
        return userMapper.toDto(user);
    }

    @Transactional
    public UserResponse deactivate(Long id) {
        User user = getUserOrThrow(id);
        if (!user.isActive()) {
            return userMapper.toDto(user);
        }
        user.setActive(false);
        user.setDeactivatedAt(java.time.Instant.now());
        return userMapper.toDto(user);
    }

    @Transactional
    public UserResponse activate(Long id) {
        User user = getUserOrThrow(id);
        if (user.isActive()) {
            return userMapper.toDto(user);
        }
        user.setActive(true);
        user.setDeactivatedAt(null);
        return userMapper.toDto(user);
    }

    @Transactional(readOnly = true)
    public User getUserOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }
}
