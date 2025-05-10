package com.account.account_service.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3Client;

@Configuration
public class AwsConfiguration {
    /* Fetch properties here from the application.properties file to use below */

    // @Value("${aws.s3.endpoint}")
    // private String awsServiceEndpoint;

    @Value("${aws.s3.region}")
    private String s3Region;

    // @Value("${cloud.aws.credentials.access-key}")
    // private String awsAccessKey;

    // @Value("${cloud.aws.credentials.secret-key}")
    // private String awsSecretKey;

    /*
     * The following method creates an AmazonS3 client using the AWS SDK for Java.
     * It uses the provided AWS credentials and endpoint configuration to connect to
     * the S3 service.
     * ------------------------------------------------------------------------
     * ! But this should only use in local, in cloud we should have role based
     * access and we should not use access key and secret key.
     */
    // @Bean
    // public AmazonS3 amazonS3() {
    //     return AmazonS3Client.builder()
    //             .withEndpointConfiguration(new AwsClientBuilder.EndpointConfiguration(awsServiceEndpoint, s3Region)) // (1)
    //             .withCredentials(new AWSStaticCredentialsProvider(new BasicAWSCredentials(awsAccessKey, awsSecretKey))) // (2)
    //             .withPathStyleAccessEnabled(true) // (3)
    //             .build();
    // }

    /*
     * Role Based Access
     * I dont know if it correct
     */
    @Bean
    public AmazonS3 amazonS3RoleBased() {
        return AmazonS3Client.builder()
                .withRegion(s3Region)
                .build();
    }
}
