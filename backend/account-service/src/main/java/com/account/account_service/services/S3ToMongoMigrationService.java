package com.account.account_service.services;

import java.io.InputStream;
import java.net.URL;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.account.account_service.models.AccountEntity;
import com.account.account_service.repositories.AccountRepository;

/**
 * Service for migrating avatar images from AWS S3 to MongoDB GridFS
 * This is an optional migration tool that can be run manually
 */
@Service
public class S3ToMongoMigrationService {
    
    private static final Logger LOGGER = LoggerFactory.getLogger(S3ToMongoMigrationService.class);

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private MongoImageService mongoImageService;

    // Uncomment and use if you still need to access S3 during migration
    // @Autowired
    // private S3Service s3Service;

    /**
     * Migrate all account avatar images from S3 to MongoDB GridFS
     * This method should be called manually or via an admin endpoint
     * 
     * @return Number of images successfully migrated
     */
    public int migrateAllAccountAvatars() {
        LOGGER.info("Starting migration of all account avatars from S3 to MongoDB GridFS");
        
        List<AccountEntity> accounts = accountRepository.findAll();
        int successCount = 0;
        int failCount = 0;

        for (AccountEntity account : accounts) {
            try {
                if (account.getBasicInfo() != null && 
                    account.getBasicInfo().getAvatarPath() != null && 
                    !account.getBasicInfo().getAvatarPath().isEmpty()) {
                    
                    String avatarUrl = account.getBasicInfo().getAvatarPath();
                    
                    // Check if already migrated (URL contains MongoDB pattern)
                    if (mongoImageService.isValidMongoUrl(avatarUrl)) {
                        LOGGER.info("Account {} already migrated, skipping", account.getAccountId());
                        continue;
                    }

                    // Migrate the image
                    String newUrl = migrateImage(avatarUrl, account.getAccountId());
                    
                    if (newUrl != null) {
                        // Update the account with new MongoDB URL
                        account.getBasicInfo().setAvatarPath(newUrl);
                        accountRepository.save(account);
                        successCount++;
                        LOGGER.info("Successfully migrated avatar for account: {}", account.getAccountId());
                    } else {
                        failCount++;
                        LOGGER.warn("Failed to migrate avatar for account: {}", account.getAccountId());
                    }
                }
            } catch (Exception e) {
                failCount++;
                LOGGER.error("Error migrating avatar for account {}: {}", account.getAccountId(), e.getMessage(), e);
            }
        }

        LOGGER.info("Migration completed. Success: {}, Failed: {}", successCount, failCount);
        return successCount;
    }

    /**
     * Migrate a single image from S3 URL to MongoDB GridFS
     * 
     * @param s3Url URL of the image in S3
     * @param accountId ID of the account (for logging purposes)
     * @return New MongoDB GridFS URL, or null if migration failed
     */
    private String migrateImage(String s3Url, String accountId) {
        try {
            LOGGER.info("Migrating image from S3 URL: {} for account: {}", s3Url, accountId);

            // Download image from S3 URL
            URL url = new URL(s3Url);
            InputStream inputStream = url.openStream();
            
            // Read image bytes
            byte[] imageBytes = inputStream.readAllBytes();
            inputStream.close();

            // Determine content type from URL extension
            String contentType = determineContentType(s3Url);
            String filename = extractFilenameFromUrl(s3Url);

            // Create a simple MultipartFile wrapper
            MultipartFile multipartFile = new InMemoryMultipartFile(
                filename,
                filename,
                contentType,
                imageBytes
            );

            // Upload to MongoDB GridFS
            String newUrl = mongoImageService.uploadFile(multipartFile);
            
            LOGGER.info("Successfully uploaded to MongoDB. New URL: {}", newUrl);
            return newUrl;

        } catch (Exception e) {
            LOGGER.error("Failed to migrate image from URL: {}", s3Url, e);
            return null;
        }
    }

    /**
     * Determine content type from file URL
     */
    private String determineContentType(String url) {
        if (url.toLowerCase().endsWith(".png")) {
            return "image/png";
        } else if (url.toLowerCase().endsWith(".jpg") || url.toLowerCase().endsWith(".jpeg")) {
            return "image/jpeg";
        } else if (url.toLowerCase().endsWith(".gif")) {
            return "image/gif";
        } else if (url.toLowerCase().endsWith(".webp")) {
            return "image/webp";
        }
        return "image/jpeg"; // Default
    }

    /**
     * Extract filename from URL
     */
    private String extractFilenameFromUrl(String url) {
        String[] parts = url.split("/");
        if (parts.length > 0) {
            return parts[parts.length - 1];
        }
        return "migrated_avatar_" + System.currentTimeMillis() + ".jpg";
    }

    /**
     * Inner class to create a simple in-memory MultipartFile
     */
    private static class InMemoryMultipartFile implements MultipartFile {
        private final String name;
        private final String originalFilename;
        private final String contentType;
        private final byte[] content;

        public InMemoryMultipartFile(String name, String originalFilename, String contentType, byte[] content) {
            this.name = name;
            this.originalFilename = originalFilename;
            this.contentType = contentType;
            this.content = content;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public String getOriginalFilename() {
            return originalFilename;
        }

        @Override
        public String getContentType() {
            return contentType;
        }

        @Override
        public boolean isEmpty() {
            return content.length == 0;
        }

        @Override
        public long getSize() {
            return content.length;
        }

        @Override
        public byte[] getBytes() {
            return content;
        }

        @Override
        public InputStream getInputStream() {
            return new java.io.ByteArrayInputStream(content);
        }

        @Override
        public void transferTo(java.io.File dest) throws java.io.IOException, IllegalStateException {
            java.nio.file.Files.write(dest.toPath(), content);
        }
    }
}


