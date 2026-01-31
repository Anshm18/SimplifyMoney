package com.SimplifyMoneyServeice.SimplifyMoneyServeice.Repo;

import com.SimplifyMoneyServeice.SimplifyMoneyServeice.Dto.UserWrapper;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Optional;

@Repository
public interface TransactionDB extends MongoRepository<TransactionDocument,String> {
    Optional<TransactionDocument> findByTransactionIdAndUserId(String transactionId, Integer userId);
    ArrayList<TransactionDocument> findByUserId(Integer userId);
}
