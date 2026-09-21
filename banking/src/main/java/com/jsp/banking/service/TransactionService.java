package com.jsp.banking.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.jsp.banking.entity.Transaction;
import com.jsp.banking.repo.TransactionRepo;

@Service
public class TransactionService {

    private final TransactionRepo transactionRepository;

    public TransactionService(TransactionRepo transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }
}