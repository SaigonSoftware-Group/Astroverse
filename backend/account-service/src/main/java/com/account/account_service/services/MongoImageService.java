package com.account.account_service.services;

import java.io.IOException;
import java.io.InputStream;

import org.bson.types.ObjectId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsOperations;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.mongodb.client.gridfs.model.GridFSFile;

@Service
public class MongoImageService {
    private static final Logger LOGGER = LoggerFactory.getLogger(MongoImageService.class);

    @Autowired
    private GridFsTemplate gridFsTemplate;

    @Autowired
    private GridFsOperations gridFsOperations;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    private final String IMAGE_PREFIX = "avatar/";

    /**
     * Upload file to MongoDB GridFS
     * 
     * @param file MultipartFile to upload
     * @return Public URL to access the uploaded file
     * @throws IOException if upload fails
     */
    public String uploadFile(MultipartFile file) throws IOException {
        try {
            // Validation
            if (file.isEmpty()) {
                throw new IllegalArgumentException("File is empty");
            }
            if (file.getSize() > 5 * 1024 * 1024) { // 5 MB limit
                throw new IllegalArgumentException("File size exceeds limit");
            }
            if (!file.getContentType().startsWith("image/")) {
                throw new IllegalArgumentException("File is not an image");
            }

            // Generate unique filename
            String originalFilename = file.getOriginalFilename();
            String filename = IMAGE_PREFIX + System.currentTimeMillis() + "_" + originalFilename;

            // Upload to GridFS
            InputStream inputStream = file.getInputStream();
            ObjectId fileId = gridFsTemplate.store(
                inputStream,
                filename,
                file.getContentType()
            );

            LOGGER.info("File uploaded to GridFS with ID: {}", fileId.toString());

            // Return public URL
            return getPublicUrl(fileId.toString());

        } catch (IllegalArgumentException e) {
            LOGGER.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            LOGGER.error("Failed to upload file to MongoDB GridFS", e);
            throw new RuntimeException("Failed to upload file to MongoDB GridFS", e);
        }
    }

    /**
     * Get file from GridFS by ID
     * 
     * @param fileId ObjectId as String
     * @return GridFSFile object
     */
    public GridFSFile getFile(String fileId) {
        try {
            Query query = new Query(Criteria.where("_id").is(new ObjectId(fileId)));
            GridFSFile gridFSFile = gridFsTemplate.findOne(query);
            
            if (gridFSFile == null) {
                throw new RuntimeException("File not found with ID: " + fileId);
            }
            
            return gridFSFile;
        } catch (IllegalArgumentException e) {
            LOGGER.error("Invalid ObjectId format: {}", fileId);
            throw new RuntimeException("Invalid file ID format", e);
        } catch (Exception e) {
            LOGGER.error("Failed to retrieve file from GridFS", e);
            throw new RuntimeException("Failed to retrieve file", e);
        }
    }

    /**
     * Get file content as InputStream
     * 
     * @param fileId ObjectId as String
     * @return InputStream of file content
     */
    public InputStream getFileContent(String fileId) {
        try {
            GridFSFile gridFSFile = getFile(fileId);
            return gridFsOperations.getResource(gridFSFile).getInputStream();
        } catch (Exception e) {
            LOGGER.error("Failed to get file content", e);
            throw new RuntimeException("Failed to get file content", e);
        }
    }

    /**
     * Get file metadata
     * 
     * @param fileId ObjectId as String
     * @return Content type of the file
     */
    public String getFileContentType(String fileId) {
        try {
            GridFSFile gridFSFile = getFile(fileId);
            if (gridFSFile.getMetadata() != null && gridFSFile.getMetadata().containsKey("_contentType")) {
                return gridFSFile.getMetadata().get("_contentType").toString();
            }
            return "application/octet-stream"; // Default content type
        } catch (Exception e) {
            LOGGER.error("Failed to get file content type", e);
            return "application/octet-stream";
        }
    }

    /**
     * Delete file from GridFS
     * 
     * @param fileId ObjectId as String
     */
    public void deleteFile(String fileId) {
        try {
            Query query = new Query(Criteria.where("_id").is(new ObjectId(fileId)));
            gridFsTemplate.delete(query);
            LOGGER.info("File deleted from GridFS with ID: {}", fileId);
        } catch (Exception e) {
            LOGGER.error("Failed to delete file from GridFS", e);
            throw new RuntimeException("Failed to delete file", e);
        }
    }

    /**
     * Get the public URL for an uploaded file
     * 
     * @param fileId ObjectId as String
     * @return Public URL to access the file
     */
    public String getPublicUrl(String fileId) {
        // Return URL that points to our image endpoint
        return String.format("%s/api/v1/account/image/%s", baseUrl, fileId);
    }

    /**
     * Validate that a URL is from our MongoDB GridFS
     * 
     * @param url URL to validate
     * @return true if URL is valid MongoDB image URL
     */
    public boolean isValidMongoUrl(String url) {
        return url != null && url.contains("/api/v1/account/image/");
    }

    /**
     * Extract file ID from URL
     * 
     * @param url URL containing file ID
     * @return Extracted file ID or null
     */
    public String extractFileIdFromUrl(String url) {
        if (url == null || !isValidMongoUrl(url)) {
            return null;
        }
        
        String[] parts = url.split("/image/");
        if (parts.length == 2) {
            return parts[1];
        }
        
        return null;
    }

    /**
     * Check if file exists in GridFS
     * 
     * @param fileId ObjectId as String
     * @return true if file exists
     */
    public boolean fileExists(String fileId) {
        try {
            Query query = new Query(Criteria.where("_id").is(new ObjectId(fileId)));
            GridFSFile gridFSFile = gridFsTemplate.findOne(query);
            return gridFSFile != null;
        } catch (Exception e) {
            LOGGER.error("Error checking file existence: {}", fileId, e);
            return false;
        }
    }
}


