package com.jsp.banking.service;

import org.springframework.stereotype.Service;

import com.jsp.banking.entity.Account;
import com.jsp.banking.repo.AccountRepo;
import com.jsp.banking.repo.TransactionRepo;
import com.jsp.banking.repo.AccountRepo;

import com.jsp.banking.entity.Transaction;
import com.jsp.banking.repo.TransactionRepo;

import org.springframework.transaction.annotation.Transactional;

import  com.jsp.banking.Exception.ResourceNotFoundException;

@Service
public class AccountService {

    private final AccountRepo accountRepository;

    public AccountService(AccountRepo accountRepository,
            TransactionRepo transactionRepository) {
this.accountRepository = accountRepository;
this.transactionRepository = transactionRepository;
}

    public Account createAccount(Account account) {
        return accountRepository.save(account);
    }
    public Account deposit(int accountId, double amount) {
    	if (amount <= 0) {
    	    throw new RuntimeException("Amount must be greater than 0");
    	}

        Account account = accountRepository.findById(accountId)
        		.orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        account.setBalance(account.getBalance() + amount);

        Account savedAccount = accountRepository.save(account);

        Transaction transaction = new Transaction();
        transaction.setTransactionType("DEPOSIT");
        transaction.setAmount(amount);
        transaction.setTimestamp(System.currentTimeMillis());
        transaction.setSenderAccount(0);
        transaction.setReceiverAccount(accountId);

        transactionRepository.save(transaction);

        return savedAccount;
    }
    public Account withdraw(int accountId, double amount) {
    	if (amount <= 0) {
    	    throw new RuntimeException("Amount must be greater than 0");
    	}

        Account account = accountRepository.findById(accountId)
        		.orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        if (account.getBalance() < amount) {
            throw new RuntimeException("Insufficient balance");
        }

        account.setBalance(account.getBalance() - amount);

        Account savedAccount = accountRepository.save(account);

        Transaction transaction = new Transaction();
        transaction.setTransactionType("WITHDRAW");
        transaction.setAmount(amount);
        transaction.setTimestamp(System.currentTimeMillis());
        transaction.setSenderAccount(accountId);
        transaction.setReceiverAccount(0);

        transactionRepository.save(transaction);

        return savedAccount;
    }
    @Transactional
    public void transfer(int fromAccountId, int toAccountId, double amount) {
    	if (amount <= 0) {
    	    throw new RuntimeException("Amount must be greater than 0");
    	}

        Account fromAccount = accountRepository.findById(fromAccountId)
        		.orElseThrow(() -> new ResourceNotFoundException("Sender account not found"));
        Account toAccount = accountRepository.findById(toAccountId)
        		.orElseThrow(() -> new ResourceNotFoundException("Receiver account not found"));

        if (fromAccount.getBalance() < amount) {
            throw new RuntimeException("Insufficient balance");
        }

        fromAccount.setBalance(fromAccount.getBalance() - amount);
        toAccount.setBalance(toAccount.getBalance() + amount);

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);
        
        Transaction transaction = new Transaction();

        transaction.setTransactionType("TRANSFER");
        transaction.setAmount(amount);
        transaction.setTimestamp(System.currentTimeMillis());
        transaction.setSenderAccount(fromAccountId);
        transaction.setReceiverAccount(toAccountId);

        transactionRepository.save(transaction);
    }
    
    private final TransactionRepo transactionRepository;
}