package com.content.content_service.kafka;

import com.content.content_service.dtos.RecommendationDTO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.apache.kafka.clients.CommonClientConfigs;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;

@Slf4j
@Component
public class RecommendationKafkaClient {

    private final Map<String, CompletableFuture<List<RecommendationDTO>>> pendingRequests = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final ExecutorService consumerExecutor = Executors.newSingleThreadExecutor();
    private final String requestTopic;
    private final String responseTopic;
    private final String bootstrapServers;
    private final String consumerGroupId;
    private KafkaProducer<String, String> producer;
    private KafkaConsumer<String, String> consumer;
    private volatile boolean isRunning = true;

    @Value("${kafka.username}")
    private String kafkaUsername;

    @Value("${kafka.password}")
    private String kafkaPassword;

    public RecommendationKafkaClient(
            @Value("${kafka.bootstrap-servers:13.228.80.23:9092}") String bootstrapServers,
            @Value("${kafka.recommendation.request-topic:recommendation-requests}") String requestTopic,
            @Value("${kafka.recommendation.response-topic:recommendation-responses}") String responseTopic,
            @Value("${kafka.consumer.group-id:content-service-consumer}") String consumerGroupId) {

        this.bootstrapServers = bootstrapServers;
        this.requestTopic = requestTopic;
        this.responseTopic = responseTopic;
        this.consumerGroupId = consumerGroupId;
    }

    @PostConstruct
    public void init() {
        Properties producerProps = new Properties();
        producerProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        producerProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        producerProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        producerProps.put(ProducerConfig.ACKS_CONFIG, "1");
        producerProps.put(ProducerConfig.RETRIES_CONFIG, 3);
        producerProps.put(CommonClientConfigs.CLIENT_ID_CONFIG, "recommendation-producer");
        
        // Only add SASL authentication if username and password are provided (for external Kafka)
        if (kafkaUsername != null && !kafkaUsername.trim().isEmpty() && 
            kafkaPassword != null && !kafkaPassword.trim().isEmpty()) {
            
            log.info("Using SASL authentication for Kafka producer");
            String jaasConfig = String.format(
                    "org.apache.kafka.common.security.plain.PlainLoginModule required username=\"%s\" password=\"%s\";",
                    kafkaUsername, kafkaPassword);
            
            producerProps.put(CommonClientConfigs.SECURITY_PROTOCOL_CONFIG, "SASL_PLAINTEXT");
            producerProps.put("sasl.mechanism", "PLAIN");
            producerProps.put("sasl.jaas.config", jaasConfig);
        } else {
            log.info("Using PLAINTEXT connection for Kafka producer (local mode)");
        }

        this.producer = new KafkaProducer<>(producerProps);

        // Configure and initialize Kafka consumer
        Properties consumerProps = new Properties();
        consumerProps.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        consumerProps.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        consumerProps.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        consumerProps.put(ConsumerConfig.GROUP_ID_CONFIG, consumerGroupId);
        consumerProps.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "latest");
        consumerProps.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "true");
        consumerProps.put(CommonClientConfigs.CLIENT_ID_CONFIG, "recommendation-consumer");
        
        // Only add SASL authentication if username and password are provided
        if (kafkaUsername != null && !kafkaUsername.trim().isEmpty() && 
            kafkaPassword != null && !kafkaPassword.trim().isEmpty()) {
            
            log.info("Using SASL authentication for Kafka consumer");
            String jaasConfig = String.format(
                    "org.apache.kafka.common.security.plain.PlainLoginModule required username=\"%s\" password=\"%s\";",
                    kafkaUsername, kafkaPassword);
            
            consumerProps.put(CommonClientConfigs.SECURITY_PROTOCOL_CONFIG, "SASL_PLAINTEXT");
            consumerProps.put("sasl.mechanism", "PLAIN");
            consumerProps.put("sasl.jaas.config", jaasConfig);
        } else {
            log.info("Using PLAINTEXT connection for Kafka consumer (local mode)");
        }

        this.consumer = new KafkaConsumer<>(consumerProps);
        consumer.subscribe(Collections.singletonList(responseTopic));

        // Start consumer thread
        consumerExecutor.submit(this::consumeResponses);
        log.info("RecommendationKafkaClient initialized. Listening on topic: {}", responseTopic);
    }

    @PreDestroy
    public void shutdown() {
        isRunning = false;
        if (consumer != null) {
            consumer.wakeup();
        }
        if (producer != null) {
            producer.close();
        }
        consumerExecutor.shutdown();
        try {
            if (!consumerExecutor.awaitTermination(10, TimeUnit.SECONDS)) {
                consumerExecutor.shutdownNow();
            }
        } catch (InterruptedException e) {
            consumerExecutor.shutdownNow();
            Thread.currentThread().interrupt();
        }
        log.info("RecommendationKafkaClient shutdown complete");
    }

    private void consumeResponses() {
        try {
            while (isRunning) {
                ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(100));

                for (ConsumerRecord<String, String> record : records) {
                    try {
                        // Log the raw response for debugging
                        log.debug("Raw response received: {}", record.value());

                        Map<String, Object> responseMap = objectMapper.readValue(
                                record.value(), new TypeReference<Map<String, Object>>() {
                                });

                        // Log the parsed response map
                        log.debug("Parsed response map: {}", responseMap);

                        String requestId = (String) responseMap.get("request_id");
                        log.debug("Request ID from response: {}", requestId);

                        if (requestId != null && pendingRequests.containsKey(requestId)) {
                            CompletableFuture<List<RecommendationDTO>> future = pendingRequests.get(requestId);

                            if (responseMap.containsKey("error")) {
                                String error = (String) responseMap.get("error");
                                log.warn("Error in recommendation response: {}", error);
                                future.completeExceptionally(
                                        new RuntimeException("Recommendation service error: " + error));
                            } else {
                                List<Map<String, Object>> recommendationsRaw = (List<Map<String, Object>>) responseMap
                                        .get("recommendations");

                                // Log the raw recommendations list
                                log.debug("Raw recommendations list: {}", recommendationsRaw);

                                List<RecommendationDTO> recommendations = new ArrayList<>();
                                RestTemplate restTemplate = new RestTemplate(); // use RestTemplate to call API

                                for (Map<String, Object> rec : recommendationsRaw) {
                                    RecommendationDTO dto = new RecommendationDTO();

                                    // Debug each field mapping
                                    log.debug("Processing recommendation: {}", rec);

                                    // Check if field is "id" or "novelId"
                                    String novelId;
                                    if (rec.containsKey("novelId")) {
                                        novelId = (String) rec.get("novelId");
                                        log.debug("Found novelId field: {}", novelId);
                                    } else if (rec.containsKey("id")) {
                                        novelId = (String) rec.get("id");
                                        log.debug("Found id field instead of novelId: {}", novelId);
                                    } else {
                                        novelId = "unknown";
                                        log.warn("No novelId or id field found in recommendation: {}", rec);
                                    }

                                    // Check if novelId is not in database, if so, skip this recommendation
                                    String apiUrl = "http://localhost:8083/api/v1/novel/" + novelId;

                                    try {
                                        ResponseEntity<String> response = restTemplate.getForEntity(apiUrl,
                                                String.class);

                                        log.debug("API response for novelId {}: {}", novelId, response);

                                        String title = (String) rec.get("title");
                                        Object scoreObj = rec.get("score");
                                        double score = 0.0;

                                        if (scoreObj instanceof Number) {
                                            score = ((Number) scoreObj).doubleValue();
                                        } else if (scoreObj instanceof String) {
                                            try {
                                                score = Double.parseDouble((String) scoreObj);
                                            } catch (NumberFormatException e) {
                                                log.warn("Invalid score format: {}", scoreObj);
                                            }
                                        }

                                        log.debug("Mapped fields - novelId: {}, title: {}, score: {}",
                                                novelId, title, score);

                                        dto.setNovelId(novelId);
                                        dto.setTitle(title);
                                        dto.setScore(score);
                                        recommendations.add(dto);

                                    } catch (Exception e) {
                                        log.error("Novel ID {} not found in database, skipping recommendation: {}",
                                                novelId, e.getMessage(), e);
                                    }
                                }

                                // Log the final recommendations list
                                log.debug("Final recommendations list size: {}", recommendations.size());
                                if (!recommendations.isEmpty()) {
                                    log.debug("Sample recommendation - novelId: {}, title: {}, score: {}",
                                            recommendations.get(0).getNovelId(),
                                            recommendations.get(0).getTitle(),
                                            recommendations.get(0).getScore());
                                }
                                if (recommendations.size() < 10) {
                                    future.complete(recommendations);
                                } else {
                                    log.warn("More than 10 recommendations received, returning only the first 10");
                                    future.complete(recommendations.subList(0, 9));
                                }
                            }

                            pendingRequests.remove(requestId);
                        } else {
                            log.warn("Received response with unknown request ID: {}", requestId);
                        }
                    } catch (Exception e) {
                        log.error("Error processing response: {}", e.getMessage(), e);
                    }
                }
            }
        } catch (Exception e) {
            if (isRunning) {
                log.error("Error in consumer thread: {}", e.getMessage(), e);
            }
        } finally {
            if (consumer != null) {
                consumer.close();
            }
        }
    }

    public CompletableFuture<List<RecommendationDTO>> getSimilarNovels(String novelTitle, int limit) {
        String requestId = UUID.randomUUID().toString();
        Map<String, Object> request = new HashMap<>();
        request.put("request_id", requestId);
        request.put("type", "similar-novels");
        request.put("novel_title", novelTitle);
        request.put("limit", limit);

        return sendRequest(requestId, request);
    }

    public CompletableFuture<List<RecommendationDTO>> getUserRecommendations(String userId, int limit) {
        String requestId = UUID.randomUUID().toString();
        Map<String, Object> request = new HashMap<>();
        request.put("request_id", requestId);
        request.put("type", "user-based");
        request.put("user_id", userId);
        request.put("limit", limit);

        return sendRequest(requestId, request);
    }

    public CompletableFuture<List<RecommendationDTO>> getHybridRecommendations(String userId, String novelTitle,
            int limit) {
        String requestId = UUID.randomUUID().toString();
        Map<String, Object> request = new HashMap<>();
        request.put("request_id", requestId);
        request.put("type", "hybrid");
        request.put("user_id", userId);
        request.put("novel_title", novelTitle);
        request.put("limit", limit);
        return sendRequest(requestId, request);
    }

    private CompletableFuture<List<RecommendationDTO>> sendRequest(String requestId, Map<String, Object> request) {
        CompletableFuture<List<RecommendationDTO>> future = new CompletableFuture<>();
        pendingRequests.put(requestId, future);

        try {
            String requestJson = objectMapper.writeValueAsString(request);
            ProducerRecord<String, String> record = new ProducerRecord<>(requestTopic, requestId, requestJson);

            producer.send(record, (RecordMetadata metadata, Exception exception) -> {
                if (exception != null) {
                    pendingRequests.remove(requestId);
                    future.completeExceptionally(exception);
                    log.error("Failed to send recommendation request: {}", exception.getMessage(), exception);
                } else {
                    log.info("Sent request {} to topic {} at offset {}",
                            requestId, metadata.topic(), metadata.offset());
                }
            });

            // Set a timeout for the request
            CompletableFuture.delayedExecutor(30, TimeUnit.SECONDS).execute(() -> {
                if (!future.isDone()) {
                    pendingRequests.remove(requestId);
                    future.completeExceptionally(
                            new TimeoutException("Recommendation request timed out after 30 seconds"));
                }
            });

        } catch (JsonProcessingException e) {
            pendingRequests.remove(requestId);
            future.completeExceptionally(e);
            log.error("Failed to serialize recommendation request: {}", e.getMessage(), e);
        }

        return future;
    }
}