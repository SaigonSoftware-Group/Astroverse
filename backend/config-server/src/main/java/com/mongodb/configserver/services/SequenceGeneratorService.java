package com.mongodb.configserver.services;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.util.Pair;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.stereotype.Service;

// import com.mongodb.configserver.models.AccountEntity;
import com.mongodb.configserver.models.DatabaseSequence;
// import com.mongodb.configserver.models.RoleEntity;

@Service
public class SequenceGeneratorService {
    private static final Logger LOGGER = LoggerFactory.getLogger(SequenceGeneratorService.class);

    @Autowired
    private MongoOperations mongoOperations;

    // Map classes to their prefixes
    // private final Map<Class<?>, Pair<String, Integer>> classPrefixMap = new HashMap<>();
    private final Map<String, Pair<String, Integer>> classPrefixMap = new HashMap<>();

    // Initialize the map in constructor
    // public SequenceGeneratorService() {
        // classPrefixMap.put(AccountEntity.class, Pair.of("ACC", 7));
        // classPrefixMap.put(TransactionEntity.class, "TRX");
        // classPrefixMap.put(RoleEntity.class, Pair.of("ROL", 4));
        // Add other mappings as needed
    // }

    // public String registerSequence(Class<?> entityClass, String prefix, Integer seqLength) {
    //     classPrefixMap.put(entityClass, Pair.of(prefix, seqLength));
    //     return "Registered sequence for " + entityClass.getSimpleName();
    // }

    public String registerSequence(String entityClass, String prefix, Integer seqLength) {
        classPrefixMap.put(entityClass, Pair.of(prefix, seqLength));
        return "Registered sequence for " + entityClass;
    }

    /**
     * Generates a sequence ID for the given entity class
     * 
     * @param entityClass The entity class to generate a sequence for
     * @return A formatted ID with prefix and sequential number
     */
    public String generateSequence(String entityClass) {
        // LOGGER.info("Generating sequence for entity: {}", entityClass.getSimpleName());
        LOGGER.info("Generating sequence for entity: {}", entityClass);

        // Get sequence name from class simple name
        // String seqName = entityClass.getSimpleName().toLowerCase();
        String seqName = entityClass.toLowerCase();
        long sequenceNumber = getNextSequence(seqName);

        // Get prefix from class mapping or use first letter of class name
        // Pair<String, Integer> formatPair = classPrefixMap.getOrDefault(
        //         entityClass, Pair.of(entityClass.getSimpleName().substring(0, 1).toUpperCase(), 4));
        Pair<String, Integer> formatPair = classPrefixMap.getOrDefault(
                entityClass, Pair.of(entityClass.substring(0, 1).toUpperCase(), 4));

        String prefix = formatPair.getFirst();
        Integer seqLength = formatPair.getSecond();

        // LOGGER.debug("Generated sequence {} with prefix {} for entity {}",
        //         sequenceNumber, prefix, entityClass.getSimpleName());
        LOGGER.debug("Generated sequence {} with prefix {} for entity {}",
                sequenceNumber, prefix, entityClass);

        return prefix + String.format("%0" + seqLength + "d", sequenceNumber);

    }

    private long getNextSequence(String seqName) {
        FindAndModifyOptions options = FindAndModifyOptions.options().returnNew(true).upsert(true);

        DatabaseSequence counter = mongoOperations.findAndModify(
                Query.query(Criteria.where("_id").is(seqName)),
                new Update().inc("seq", 1),
                options,
                DatabaseSequence.class);

        return counter != null ? counter.getSeq() : 1;
    }
}