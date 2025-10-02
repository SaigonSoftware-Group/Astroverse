package com.account.account_service.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.gridfs.GridFsOperations;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;

/**
 * Configuration class for MongoDB GridFS
 * GridFS is used to store and retrieve files larger than 16MB in MongoDB
 */
@Configuration
public class GridFsConfig {

    @Autowired
    private MongoTemplate mongoTemplate;

    /**
     * Creates GridFsTemplate bean for storing files in GridFS
     * 
     * @return GridFsTemplate instance
     */
    @Bean
    public GridFsTemplate gridFsTemplate() {
        return new GridFsTemplate(
            mongoTemplate.getMongoDatabaseFactory(),
            mongoTemplate.getConverter()
        );
    }

    /**
     * Creates GridFsOperations bean for retrieving files from GridFS
     * This bean is used in conjunction with GridFsTemplate
     * 
     * @return GridFsOperations instance
     */
    @Bean
    public GridFsOperations gridFsOperations() {
        return gridFsTemplate();
    }
}


