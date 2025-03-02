package com.account.account_service.repositories.mongo;

import com.account.account_service.exceptions.DuplicateException;
import com.account.account_service.exceptions.RoleException;
import com.account.account_service.models.RoleEntity;
import com.account.account_service.repositories.RoleRepository;
import com.account.account_service.utils.DateUtil;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;

import jakarta.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Filters.regex;

@Repository
public class MongoDBRoleRepository implements RoleRepository {

    @Autowired
    private MongoClient client;
    private MongoCollection<RoleEntity> roleCollection;
    private static final Logger LOGGER = LoggerFactory.getLogger(MongoDBRoleRepository.class);

    @PostConstruct
    void init() {
        roleCollection = client.getDatabase("accountServiceDatabase").getCollection("role", RoleEntity.class);
    }

    @Override
    public RoleEntity save(RoleEntity roleEntity) {
        try {
            if (findOneByRoleName(roleEntity.getName()) != null) {
                LOGGER.warn("Attempt to create duplicate role: {}", roleEntity.getName());
                throw new DuplicateException(roleEntity.getName());
            }

            Date current = DateUtil.getCurrentGMT7Date();

            roleEntity.setId(new ObjectId());
            roleEntity.setCreated(current);
            roleEntity.setUpdated(current);

            roleCollection.insertOne(roleEntity);
            LOGGER.info("Role created successfully: {}", roleEntity.getName());
            return roleEntity;

        } catch (Exception e) {
            LOGGER.error("Failed to save role: {}", roleEntity.getName(), e);
            throw new RoleException("Failed to save role in repository layer", e);
        }
    }

    @Override
    public List<RoleEntity> findAll() {
        return roleCollection.find()
                .into(new ArrayList<>());
    }

    @Override
    public List<RoleEntity> findManyByRoleNameContain(String keyword) {
        return roleCollection.find(regex("name", ".*" + keyword + ".*", "i"))
                .into(new ArrayList<>());
    }

    @Override
    public RoleEntity findOneById(ObjectId id) {
        return roleCollection.find(eq("_id", id))
                .first();
    }

    @Override
    public RoleEntity updateOneById(ObjectId id, RoleEntity roleEntity) {
        return roleCollection.findOneAndReplace(eq("_id", id), roleEntity);
    }

    @Override
    public long deleteOneById(ObjectId id) {
        return roleCollection.deleteOne(eq("_id", id))
                .getDeletedCount();
    }

    @Override
    public long deleteAll() {
        return roleCollection.deleteMany(new Document())
                .getDeletedCount();
    }

    @Override
    public RoleEntity findOneByRoleName(String name) {
        return roleCollection.find(eq("name", name))
                .first();
    }

}
