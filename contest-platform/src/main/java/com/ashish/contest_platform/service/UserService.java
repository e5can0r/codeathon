package com.ashish.contest_platform.service;

import com.ashish.contest_platform.model.User;
import com.ashish.contest_platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public User createOrGetUser(String username) {
        return userRepository.findByUsername(username)
                .orElseGet(() -> userRepository.save(User.builder().username(username).build()));
    }

    public User getUserById(Long id) {
        return userRepository.findById(id).orElseThrow();
    }
}
