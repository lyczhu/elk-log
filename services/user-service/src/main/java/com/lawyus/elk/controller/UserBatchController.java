package com.lawyus.elk.controller;

import com.lawyus.elk.entity.User;
import com.lawyus.elk.service.UserBatchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/users/batch")
public class UserBatchController {

    private static final Logger logger = LoggerFactory.getLogger(UserBatchController.class);

    @Autowired
    private UserBatchService userBatchService;

    @PostMapping
    public ResponseEntity<String> batchCreateUsers(@RequestBody List<User> users) {
        logger.info("Received batch user creation request with {} users", users.size());
        
        try {
            CompletableFuture<List<User>> future = userBatchService.batchCreateUsers(users);
            // 不等待完成，直接返回响应
            logger.info("Batch user creation job submitted successfully");
            return ResponseEntity.accepted().body("Batch creation job submitted");
        } catch (Exception e) {
            logger.error("Failed to submit batch user creation job", e);
            return ResponseEntity.status(500).body("Failed to submit batch creation job");
        }
    }
}