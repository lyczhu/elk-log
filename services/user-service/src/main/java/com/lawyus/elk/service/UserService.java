package com.lawyus.elk.service;

import com.lawyus.elk.entity.User;
import com.lawyus.elk.common.exception.ResourceNotFoundException;
import com.lawyus.elk.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    @Autowired
    private UserRepository userRepository;

    public User createUser(User user) {
        logger.debug("Saving user to database: {}", user.getUsername());
        return userRepository.save(user);
    }

    public User getUserById(Long id) {
        logger.debug("Retrieving user by ID: {}", id);
        return userRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("User not found with ID: {}", id);
                    return new ResourceNotFoundException("User not found with ID: " + id);
                });
    }

    public List<User> getAllUsers() {
        logger.debug("Retrieving all users from database");
        return userRepository.findAll();
    }

    public User updateUser(Long id, User userDetails) {
        logger.debug("Updating user with ID: {}", id);
        User user = getUserById(id);
        user.setUsername(userDetails.getUsername());
        user.setEmail(userDetails.getEmail());
        user.setFullName(userDetails.getFullName());
        return userRepository.save(user);
    }

    public void deleteUser(Long id) {
        logger.debug("Deleting user with ID: {}", id);
        if (!userRepository.existsById(id)) {
            logger.warn("User not found with ID: {}", id);
            throw new ResourceNotFoundException("User not found with ID: " + id);
        }
        userRepository.deleteById(id);
    }
}