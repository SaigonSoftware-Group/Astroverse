package com.account.account_service.repositories.mongo;

import com.account.account_service.models.AccountEntity;
import com.account.account_service.repositories.AccountRepository;
import com.account.account_service.utils.DateUtil;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import jakarta.annotation.PostConstruct;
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
public class MongoDBAccountRepository implements AccountRepository {

    @Autowired
    private MongoClient client;
    private MongoCollection<AccountEntity> accountCollection;

    @PostConstruct
    void init() {
        accountCollection = client.getDatabase("accountServiceDatabase").getCollection("account", AccountEntity.class);
    }


    @Override
    public AccountEntity save(AccountEntity accountEntity) {
        try {
            Date current = DateUtil.getCurrentGMT7Date();

            accountEntity.setId(new ObjectId());
            accountEntity.setCreated(current);
            accountEntity.setUpdated(current);

            accountCollection.insertOne(accountEntity);
        } catch (Exception e) {
            return null;
        }
        return accountEntity;
    }

    @Override
    public List<AccountEntity> findAll() {
        return accountCollection.find()
                                .into(new ArrayList<>());
    }

    @Override
    public List<AccountEntity> findManyByAliasContain(String keyword) {
        return accountCollection.find(regex("alias", ".*" + keyword + ".*", "i"))
                                .into(new ArrayList<>());
    }

    @Override
    public AccountEntity findOneById(ObjectId id) {
        return accountCollection.find(eq("_id", id))
                                .first();
    }

    @Override
    public AccountEntity findOneByUsername(String username) {
        return accountCollection.find(eq("username", username))
                                .first();
    }

    @Override
    public AccountEntity findOneByEmail(String email) {
       return accountCollection.find(eq("email", email))
                                .first();
    }

    @Override
    public AccountEntity updateOneById(ObjectId id, AccountEntity accountEntity) {
        return accountCollection.findOneAndReplace(eq("_id", id), accountEntity);
    }

    @Override
    public long deleteAll() {
        return accountCollection.deleteMany(new Document()).getDeletedCount();
    }

    @Override
    public long deleteOneById(ObjectId id) {
        return accountCollection.deleteOne(eq("_id", id)).getDeletedCount();
    }

}
