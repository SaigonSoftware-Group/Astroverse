package com.blockchain.blockchain_service.configs;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.admin.Admin;
import org.web3j.protocol.http.HttpService;
import org.web3j.protocol.ipc.UnixIpcService;
import org.web3j.protocol.ipc.WindowsIpcService;

import java.util.concurrent.TimeUnit;

/**
 * Configuration class for Ethereum Geth client.
 * Sets up connections to the Geth node and provides Web3j beans.
 */
@Configuration
public class GethConfiguration {

    private static final Logger LOGGER = LoggerFactory.getLogger(GethConfiguration.class);

    @Value("${ethereum.client.url:http://localhost:8545}")
    private String ethereumClientUrl;

    @Value("${ethereum.client.connection-type:http}")
    private String connectionType;

    // ! WHAT THE FUCK IS THIS??????
    @Value("${ethereum.client.ipc-path:}")
    private String ipcPath;

    @Value("${ethereum.client.http-timeout-seconds:30}")
    private long httpTimeoutSeconds;

    /**
     * Creates Web3j instance based on connection properties.
     *
     * @return Web3j instance connected to the Ethereum node
     */
    @Bean
    public Web3j web3j() {
        LOGGER.info("Initializing Web3j with connection type: {} and endpoint: {}",
                connectionType, "http".equals(connectionType) ? ethereumClientUrl : ipcPath);

        Web3j web3j;

        switch (connectionType.toLowerCase()) {
            case "http":
                // HTTP connection (most common for development)
                OkHttpClient httpClient = new OkHttpClient.Builder()
                        .connectTimeout(httpTimeoutSeconds, TimeUnit.SECONDS)
                        .readTimeout(httpTimeoutSeconds, TimeUnit.SECONDS)
                        .writeTimeout(httpTimeoutSeconds, TimeUnit.SECONDS)
                        .build();
                HttpService httpService = new HttpService(ethereumClientUrl, httpClient);
                web3j = Web3j.build(httpService);
                break;

            case "ipc-unix":
                // Unix IPC connection (better for production on Linux)
                web3j = Web3j.build(new UnixIpcService(ipcPath));
                break;

            case "ipc-windows":
                // Windows IPC connection
                web3j = Web3j.build(new WindowsIpcService(ipcPath));
                break;

            default:
                throw new IllegalArgumentException("Unsupported connection type: " + connectionType);
        }

        try {
            // Test connection
            String clientVersion = web3j.web3ClientVersion().send().getWeb3ClientVersion();
            LOGGER.info("Successfully connected to Ethereum client. Client version: {}", clientVersion);
            return web3j;
        } catch (Exception e) {
            LOGGER.error("Failed to connect to Ethereum client at {}: {}",
                    "http".equals(connectionType) ? ethereumClientUrl : ipcPath, e.getMessage());
            throw new RuntimeException("Could not connect to Ethereum client", e);
        }
    }

    /**
     * Creates Admin API instance for Geth admin operations
     * This provides access to additional Geth management methods
     *
     * @return Admin instance for the connected Ethereum node
     */
    @Bean
    public Admin admin() {
        LOGGER.info("Initializing Admin API with connection type: {} and endpoint: {}",
                connectionType, "http".equals(connectionType) ? ethereumClientUrl : ipcPath);

        switch (connectionType.toLowerCase()) {
            case "http":
                OkHttpClient httpClient = new OkHttpClient.Builder()
                        .connectTimeout(httpTimeoutSeconds, TimeUnit.SECONDS)
                        .readTimeout(httpTimeoutSeconds, TimeUnit.SECONDS)
                        .writeTimeout(httpTimeoutSeconds, TimeUnit.SECONDS)
                        .build();
                HttpService httpService = new HttpService(ethereumClientUrl, httpClient);

                return Admin.build(httpService);

            case "ipc-unix":
                return Admin.build(new UnixIpcService(ipcPath));

            case "ipc-windows":
                return Admin.build(new WindowsIpcService(ipcPath));

            default:
                throw new IllegalArgumentException("Unsupported connection type: " + connectionType);
        }
    }

    /**
     * Shutdown hook to close Web3j connections gracefully
     *
     * @param web3j The Web3j instance to shutdown
     * @return A disposable bean that handles shutdown
     */
    @Bean
    public Web3jShutdownHook web3jShutdownHook(Web3j web3j) {
        return new Web3jShutdownHook(web3j);
    }

    /**
     * Helper class to ensure Web3j is shut down properly
     */
    private static class Web3jShutdownHook {
        private final Web3j web3j;

        public Web3jShutdownHook(Web3j web3j) {
            this.web3j = web3j;
            Runtime.getRuntime().addShutdownHook(new Thread(this::shutdown));
        }

        private void shutdown() {
            if (web3j != null) {
                web3j.shutdown();
                LOGGER.info("Web3j has been shut down");
            }
        }
    }
}