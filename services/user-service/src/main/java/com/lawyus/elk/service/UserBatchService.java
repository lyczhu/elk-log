package com.lawyus.elk.service;

import com.lawyus.elk.entity.User;
import com.lawyus.elk.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
public class UserBatchService {

    private static final Logger logger = LoggerFactory.getLogger(UserBatchService.class);

    @Autowired
    private UserRepository userRepository;

    /**
     * 批量创建用户 - 模拟批量处理任务
     */
    @Async
    public CompletableFuture<List<User>> batchCreateUsers(List<User> users) {
        String batchId = MDC.get("request_id");
        if (batchId == null) {
            batchId = "batch-" + System.currentTimeMillis();
        }
        
        logger.info("Starting batch user creation with batch ID: {}, user count: {}", batchId, users.size());
        
        try {
            long startTime = System.currentTimeMillis();
            
            // 模拟处理时间
            Thread.sleep(1000);
            
            List<User> savedUsers = userRepository.saveAll(users);
            
            long duration = System.currentTimeMillis() - startTime;
            logger.info("Completed batch user creation with batch ID: {}, saved {} users in {} ms", 
                    batchId, savedUsers.size(), duration);
            
            return CompletableFuture.completedFuture(savedUsers);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Batch user creation interrupted for batch ID: {}", batchId, e);
            throw new RuntimeException("Batch creation interrupted", e);
        } catch (Exception e) {
            logger.error("Error during batch user creation for batch ID: {}", batchId, e);
            throw new RuntimeException("Batch creation failed", e);
        }
    }

    /**
     * 清理无效用户 - 模拟定时任务
     */
    public void cleanupInactiveUsers() {
        String jobId = "cleanup-job-" + System.currentTimeMillis();
        MDC.put("job_id", jobId);
        
        logger.info("Starting inactive user cleanup job: {}", jobId);
        
        try {
            long startTime = System.currentTimeMillis();
            
            // 模拟查找和删除无效用户
            logger.debug("Searching for inactive users older than 1 year");
            
            // 模拟处理时间
            Thread.sleep(2000);
            
            int deletedCount = 0; // 模拟删除了0个用户
            
            long duration = System.currentTimeMillis() - startTime;
            logger.warn("Completed cleanup job: {} - Deleted {} inactive users in {} ms", jobId, deletedCount, duration);
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Cleanup job interrupted: {}", jobId, e);
        } catch (Exception e) {
            logger.error("Error during cleanup job: {}", jobId, e);
        } finally {
            MDC.remove("job_id");
        }
    }
}