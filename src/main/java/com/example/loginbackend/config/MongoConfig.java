package com.example.loginbackend.config;

import com.example.loginbackend.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.index.IndexOperations;

import jakarta.annotation.PostConstruct;

@Configuration
public class MongoConfig {
    
    @Autowired
    private MongoTemplate mongoTemplate;
    
    @PostConstruct
    public void createIndexes() {
        IndexOperations indexOps = mongoTemplate.indexOps(User.class);
        
        // Create unique index on email field
        Index emailIndex = new Index().on("email", org.springframework.data.domain.Sort.Direction.ASC).unique();
        indexOps.ensureIndex(emailIndex);
        
        // Create index on resetToken field for password reset functionality
        Index resetTokenIndex = new Index().on("resetToken", org.springframework.data.domain.Sort.Direction.ASC);
        indexOps.ensureIndex(resetTokenIndex);
    }
} 