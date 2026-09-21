package com.jsp.banking.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.jsp.banking.entity.Account;
@Repository
public interface AccountRepo extends JpaRepository<Account, Integer> {

}
