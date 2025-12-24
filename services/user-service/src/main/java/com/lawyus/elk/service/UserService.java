package com.lawyus.elk.service;

import com.lawyus.elk.entity.User;
import com.lawyus.elk.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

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
        Optional<User> user = userRepository.findById(id);
        return user.orElse(null);
    }

    public List<User> getAllUsers() {
        logger.debug("Retrieving all users from database");
        return userRepository.findAll();
    }

    public User updateUser(Long id, User userDetails) {
        logger.debug("Updating user with ID: {}", id);
        User user = getUserById(id);
        if (user != null) {
            user.setUsername(userDetails.getUsername());
            user.setEmail(userDetails.getEmail());
            user.setFullName(userDetails.getFullName());
            return userRepository.save(user);
        }
        return null;
    }

    public void deleteUser(Long id) {
        logger.debug("Deleting user with ID: {}", id);
        userRepository.deleteById(id);
    }
}