package com.krachel.fahd.transactionservice.agents;

import com.krachel.fahd.transactionservice.entities.Transaction;
import com.krachel.fahd.transactionservice.entities.TransactionStatus;
import com.krachel.fahd.transactionservice.repository.TransactionRepository;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TransacionAITools {
    private TransactionRepository transactionRepository;

    public TransacionAITools(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }
    @Tool("Get All Transactions")
    public List<Transaction> getAllTransactions(){
        return transactionRepository.findAll();
    }
    @Tool("Get All Transactions By Account ID")
    public List<Transaction> getAllTransactionsByAccountId(long accountId){
        return transactionRepository.findByAccountId(accountId);
    }
    @Tool("Updates the status of an existing transaction")
    public Transaction updateTransactionStatus(Long transactionId, TransactionStatus transactionStatus){
        Transaction transaction = transactionRepository.findById(transactionId).get();
        transaction.setStatus(transactionStatus);
        transactionRepository.save(transaction);
        return transaction;
    }
}

