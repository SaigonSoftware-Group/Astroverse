package com.content.content_service.services;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.amazonaws.AmazonServiceException;
import com.amazonaws.HttpMethod;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.Headers;
import com.amazonaws.services.s3.model.GeneratePresignedUrlRequest;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.PutObjectRequest;
import com.amazonaws.services.s3.model.UploadPartRequest;

@Service
public class S3Service {
    private static final Logger LOGGER = LoggerFactory.getLogger(S3Service.class);

    @Value("${aws.s3.bucket-name}")
    private String bucketName;

    @Value("${aws.s3.region}")
    private String region;

    // @Value("${aws.s3.endpoint}")
    // private String endpoint; // For LocalStack use "http://localstack:4566"

    private final String IMAGE_PREFIX = "image/";

    // @Autowired
    // private AmazonS3 s3Client;

    @Autowired
    private AmazonS3 amazonS3RoleBased;

    // @Value("${app:frontend-url}")
    // private String frontendUrl;

    // @PostConstruct
    // public void init() {
    // AmazonS3ClientBuilder builder = AmazonS3ClientBuilder.standard()
    // .withCredentials(new DefaultAWSCredentialsProviderChain());

    // // Choose configuration based on whether endpoint is specified
    // if (endpoint != null && !endpoint.isEmpty()) {
    // // For LocalStack testing
    // builder.withEndpointConfiguration(
    // new AwsClientBuilder.EndpointConfiguration(endpoint, region));
    // } else {
    // // For production AWS
    // builder.withRegion(region);
    // }

    // this.s3Client = builder.build();
    // LOGGER.info("S3 client initialized for bucket: {}", bucketName);
    // }

    /**
     * Upload file directly to S3 (for Swagger testing)
     * 
     * @throws IOException
     */
    public String uploadFile(MultipartFile file) throws IOException {
        try {
            // ! can improve in the future
            // Validate file type and size
            if (file.isEmpty()) {
                throw new IllegalArgumentException("File is empty");
            }
            if (file.getSize() > 5 * 1024 * 1024) { // 5 MB limit
                throw new IllegalArgumentException("File size exceeds limit");
            }
            if (!file.getContentType().startsWith("image/")) {
                throw new IllegalArgumentException("File is not an image");
            }

            String fileKey = IMAGE_PREFIX + file.getOriginalFilename();
            InputStream inputStream = file.getInputStream();
            String contentType = file.getContentType();

            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentType(contentType);
            metadata.setContentLength(file.getSize());

            PutObjectRequest putObjectRequest = new PutObjectRequest(
                    bucketName,
                    fileKey,
                    inputStream,
                    metadata);

            putObjectRequest.getRequestClientOptions().setReadLimit(10485760); // 10 MB
            // s3Client.putObject(putObjectRequest);
            amazonS3RoleBased.putObject(putObjectRequest);

            return this.getPublicUrl(fileKey);
        } catch (AmazonServiceException e) {
            throw new RuntimeException("Failed to upload file to S3", e);
        }
    }

    /**
     * Generate a presigned URL for S3 upload
     */
    public String generatePresignedUrl(String fileKey, int expirationMinutes) {
        Date expiration = new Date();
        expiration.setTime(expiration.getTime() + (expirationMinutes * 60 * 1000));

        GeneratePresignedUrlRequest generatePresignedUrlRequest = new GeneratePresignedUrlRequest(bucketName, fileKey)
                .withMethod(HttpMethod.PUT)
                .withExpiration(expiration);

        // Set content type based on file extension
        String contentType = getContentTypeFromFileKey(fileKey);
        if (contentType != null) {
            generatePresignedUrlRequest.addRequestParameter(
                    Headers.CONTENT_TYPE, contentType);
        }

        // URL url = s3Client.generatePresignedUrl(generatePresignedUrlRequest);
        URL url = amazonS3RoleBased.generatePresignedUrl(generatePresignedUrlRequest);
        return url.toString();
    }

    /**
     * Get the public URL for an uploaded file
     */
    public String getPublicUrl(String fileKey) {
        // For LocalStack, use the endpoint
        // if (endpoint != null && !endpoint.isEmpty()) {
        //     LOGGER.info("Using LocalStack endpoint: {}", endpoint);
        //     return String.format("%s/%s/%s", endpoint.replace("s3", "localhost"), bucketName, fileKey);
        // }

        // For real AWS
        return String.format("https://astroverse.online/%s", fileKey);
    }

    /**
     * Validate that a URL is from our S3 bucket
     */
    // public boolean isValidS3Url(String url) {
    //     return url != null &&
    //             (url.contains(String.format("%s.s3.%s.amazonaws.com", bucketName, region)) ||
    //                     (endpoint != null && url.contains(endpoint)));
    // }

    private String getContentTypeFromFileKey(String fileKey) {
        String extension = fileKey.substring(fileKey.lastIndexOf(".") + 1).toLowerCase();

        switch (extension) {
            case "jpg":
            case "jpeg":
                return "image/jpeg";
            case "png":
                return "image/png";
            case "gif":
                return "image/gif";
            default:
                return "application/octet-stream";
        }
    }
}