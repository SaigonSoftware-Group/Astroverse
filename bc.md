
```
┌───────────────┐    ┌───────────────┐    ┌────────────────┐    ┌─────────────┐
│ Transaction   │    │ Blockchain    │    │  Ethereum      │    │ Frontend    │
│ Service       │───►│ Service       │───►│  Node (Geth)   │◄───│ (MetaMask)  │
└───────────────┘    └───────────────┘    └────────────────┘    └─────────────┘
       ▲                     ▲                    ▲
       │                     │                    │
┌──────┴──────┐     ┌───────┴───────┐    ┌───────┴───────┐
│   Payment    │     │  Smart        │    │  Blockchain   │
│   Gateways   │     │  Contracts    │    │  Network      │
└─────────────┘     └───────────────┘    └───────────────┘
```


## Role of Each Component

### 1. Solidity Smart Contracts

**Role**: Smart contracts are self-executing contracts where the terms are written in code (Solidity) and stored on the blockchain.

In your case, you need a smart contract that:
1. Records transaction details (ID, buyer, seller, amount, content purchased)
2. Verifies ownership of digital content
3. Can be queried for transaction history

Here's a simplified version of what you already have:

```solidity
// AstroTransaction.sol
pragma solidity ^0.8.0;

contract AstroTransaction {
    struct Transaction {
        string transactionId;  // Your system's transaction ID
        address buyer;         // MetaMask address or system-generated address
        address seller;        // Content creator's address
        uint256 amount;
        string contentId;      // Novel/chapter ID
        uint256 timestamp;
        bool isCompleted;
    }
    
    // Mapping to store transactions
    mapping(string => Transaction) public transactions;
    
    // Record a transaction
    function recordTransaction(
        string memory _transactionId, 
        address _buyer,
        address _seller,
        string memory _contentId,
        uint256 _amount
    ) public returns (bool) {
        // Store transaction data
        transactions[_transactionId] = Transaction({
            transactionId: _transactionId,
            buyer: _buyer,
            seller: _seller,
            amount: _amount,
            contentId: _contentId,
            timestamp: block.timestamp,
            isCompleted: true
        });
        
        emit TransactionRecorded(_transactionId, _buyer, _seller, _contentId);
        return true;
    }
    
    // Verify ownership
    function verifyOwnership(address _address, string memory _contentId) 
        public view returns (bool) {
        // Implementation logic to check if user owns content
        // Simplified for example purposes
    }
    
    // Event emitted when transaction recorded
    event TransactionRecorded(
        string transactionId, 
        address buyer, 
        address seller, 
        string contentId
    );
}
```

### 2. Go Ethereum Client (Geth)

**Role**: Geth is an Ethereum node implementation that:
1. Connects to the Ethereum network (mainnet, testnet, or private network)
2. Executes smart contract calls
3. Maintains blockchain state
4. Provides JSON-RPC API for your blockchain-service to interact with

You have three options:

1. **Run your own Geth node**:
   ```bash
   geth --datadir /path/to/chaindata --networkid 1337 --http --http.addr 0.0.0.0 --http.port 8545 --http.corsdomain "*"
   ```

2. **Use Docker** (easier for development):
   ```yaml
   # Add to your docker-compose.yaml
   ethereum:
     image: ethereum/client-go:stable
     ports:
       - "8545:8545"
     volumes:
       - ./ethereum_data:/root/.ethereum
     command: --http --http.addr 0.0.0.0 --http.port 8545 --http.corsdomain "*" --http.api eth,net,web3,personal --dev
   ```

3. **Use Infura/Alchemy** (for testnet/mainnet):
   ```yaml
   # In blockchain-service.yaml config
   blockchain:
     ethereum:
       network: https://sepolia.infura.io/v3/YOUR_INFURA_KEY
   ```

### 3. Blockchain Service Implementation

Your [`BlockchainService`](backend/blockchain-service/src/main/java/com/blockchain/blockchain_service/services/BlockchainService.java) class needs:

```java
@Service
public class BlockchainService {
    
    private final Web3j web3j;
    private final Credentials credentials;
    private final AstroTransaction contract;
    private final BlockchainTransactionRepository repository;
    
    @Autowired
    public BlockchainService(
            Web3j web3j,
            Credentials credentials,
            @Value("${blockchain.ethereum.contract.address}") String contractAddress,
            BlockchainTransactionRepository repository) {
        this.web3j = web3j;
        this.credentials = credentials;
        this.repository = repository;
        
        this.contract = AstroTransaction.load(
            contractAddress, web3j, credentials, 
            new StaticGasProvider(
                BigInteger.valueOf(20000000000L), // 20 Gwei
                BigInteger.valueOf(4700000L) // Gas limit
            )
        );
    }
    
    // Record transaction from payment system to blockchain
    public String recordTransaction(BlockchainTransactionRequest request) {
        try {
            // 1. Create record in database
            BlockchainTransaction tx = new BlockchainTransaction();
            tx.setTransactionId(request.getTransactionId());
            tx.setUserId(request.getUserId());
            tx.setSellerId(request.getSellerId());
            tx.setAmount(request.getAmount());
            tx.setContentId(request.getContentId());
            tx.setTimestamp(new Date());
            tx.setStatus("PENDING");
            
            repository.save(tx);
            
            // 2. Send to blockchain
            CompletableFuture.runAsync(() -> {
                try {
                    TransactionReceipt receipt = contract.recordTransaction(
                        request.getTransactionId(),
                        request.getUserAddress(),
                        request.getSellerAddress(),
                        request.getContentId(),
                        BigInteger.valueOf(request.getAmount())
                    ).send();
                    
                    // 3. Update status after blockchain confirmation
                    if (receipt.isStatusOK()) {
                        tx.setStatus("CONFIRMED");
                        tx.setBlockHash(receipt.getBlockHash());
                        tx.setBlockNumber(receipt.getBlockNumber().longValue());
                        tx.setTransactionHash(receipt.getTransactionHash());
                        repository.save(tx);
                    } else {
                        tx.setStatus("FAILED");
                        repository.save(tx);
                    }
                } catch (Exception e) {
                    tx.setStatus("ERROR");
                    tx.setErrorMessage(e.getMessage());
                    repository.save(tx);
                }
            });
            
            return "Transaction submitted";
        } catch (Exception e) {
            throw new RuntimeException("Failed to record transaction: " + e.getMessage(), e);
        }
    }
    
    // Other blockchain-related methods...
}
```

### 4. gRPC Integration

Add a gRPC service to connect your Transaction Service with Blockchain Service:

```proto
// BlockchainProto.proto
syntax = "proto3";
package com.astro.shared.grpc;
option java_multiple_files = true;
option java_package = "com.astro.shared.grpc";

service BlockchainService {
    rpc RecordTransaction(BlockchainTransactionRequest) returns (BlockchainTransactionResponse);
    rpc VerifyOwnership(VerifyOwnershipRequest) returns (VerifyOwnershipResponse);
}

message BlockchainTransactionRequest {
    string transaction_id = 1;
    string user_id = 2;
    string seller_id = 3;
    string content_id = 4;
    int64 amount = 5;
    string user_address = 6;
    string seller_address = 7;
}

message BlockchainTransactionResponse {
    bool success = 1;
    string transaction_hash = 2;
    string message = 3;
}

message VerifyOwnershipRequest {
    string address = 1;
    string content_id = 2;
}

message VerifyOwnershipResponse {
    bool is_owner = 1;
}
```

### 5. Blockchain gRPC Service Implementation

```java
@GrpcService
public class BlockchainGrpcServiceImpl extends BlockchainServiceGrpc.BlockchainServiceImplBase {

    @Autowired
    private BlockchainService blockchainService;
    
    @Override
    public void recordTransaction(BlockchainTransactionRequest request,
                                 StreamObserver<BlockchainTransactionResponse> responseObserver) {
        try {
            String result = blockchainService.recordTransaction(request);
            
            BlockchainTransactionResponse response = BlockchainTransactionResponse.newBuilder()
                .setSuccess(true)
                .setMessage(result)
                .build();
                
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL
                .withDescription("Blockchain error: " + e.getMessage())
                .asRuntimeException());
        }
    }
    
    @Override
    public void verifyOwnership(VerifyOwnershipRequest request,
                              StreamObserver<VerifyOwnershipResponse> responseObserver) {
        try {
            boolean isOwner = blockchainService.verifyOwnership(
                request.getAddress(), 
                request.getContentId()
            );
            
            VerifyOwnershipResponse response = VerifyOwnershipResponse.newBuilder()
                .setIsOwner(isOwner)
                .build();
                
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL
                .withDescription("Blockchain error: " + e.getMessage())
                .asRuntimeException());
        }
    }
}
```

## Complete Integration

1. Update your [`TransactionService`](backend/transaction-service/src/main/java/com/transaction/transaction_service/service/TransactionService.java) to call the blockchain service:

```java
@Autowired
private BlockchainServiceGrpc.BlockchainServiceBlockingStub blockchainStub;

@EventListener
public void handleTransactionEvent(TransactionStatusEvent event) {
    if ("SUCCESS".equals(event.getStatus())) {
        try {
            // Get the transaction details
            Transaction tx = this.getTransactionByTransId(event.getTransactionId());
            
            // Record in blockchain
            BlockchainTransactionRequest request = BlockchainTransactionRequest.newBuilder()
                .setTransactionId(tx.getTransactionId())
                .setUserId(tx.getUserId())
                .setSellerId(tx.getToAccoountId())
                .setContentId(tx.getProductId())
                .setAmount(tx.getAmount())
                // You would need to obtain wallet addresses if using real Ethereum addresses
                .setUserAddress("0x0000000000000000000000000000000000000000")  // Placeholder
                .setSellerAddress("0x0000000000000000000000000000000000000000") // Placeholder
                .build();
                
            BlockchainTransactionResponse response = blockchainStub.recordTransaction(request);
            LOGGER.info("Transaction recorded on blockchain: {}", response.getSuccess());
        } catch (Exception e) {
            LOGGER.error("Failed to record transaction on blockchain", e);
        }
    }
}
```

## Deployment and Management

1. **Smart Contract Deployment**: You'll need to:
   - Compile your Solidity contract (using Truffle/Hardhat)
   - Deploy to your chosen network
   - Store the contract address in configuration

2. **Ethereum Network Choice**:
   - Development: Local Geth or Ganache
   - Testing: Sepolia testnet
   - Production: Ethereum mainnet or a layer 2 solution like Polygon

3. **Key Management**:
   - Never hardcode private keys
   - Use a secure key management system like HashiCorp Vault
   - Consider using a dedicated wallet service

Would you like me to expand on any specific part of this integration?
