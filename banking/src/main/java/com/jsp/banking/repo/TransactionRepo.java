package com.jsp.banking.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.jsp.banking.entity.Transaction;
@Repository
public interface TransactionRepo extends JpaRepository<Transaction, Integer> {

}
