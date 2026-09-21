package com.jsp.banking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

import com.jsp.banking.entity.Transaction;
import com.jsp.banking.repo.AccountRepo;
import com.jsp.banking.repo.TransactionRepo;
import com.jsp.banking.repo.UserRepo;

@SpringBootApplication
public class BankingApplication {

	public static void main(String[] args) {
		ConfigurableApplicationContext run = SpringApplication.run(BankingApplication.class, args);
		AccountRepo repo = run.getBean(AccountRepo.class);
		
	
	}

}
