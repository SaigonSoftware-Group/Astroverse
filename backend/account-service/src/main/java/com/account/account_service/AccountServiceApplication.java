package com.account.account_service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import javax.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
@SpringBootApplication
public class AccountServiceApplication {
		private static final Logger LOGGER = LoggerFactory.getLogger(AccountServiceApplication.class);
    @Autowired
    private Environment env;

    @PostConstruct
    public void logConfig() {
        LOGGER.info("gRPC server starting on port: {}", 
            env.getProperty("grpc.server.port"));
    }

    public static void main(String[] args) {
        SpringApplication.run(AccountServiceApplication.class, args);
    }

}
