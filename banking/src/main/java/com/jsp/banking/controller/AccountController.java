package com.jsp.banking.controller;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jsp.banking.dto.MoneyRequest;
import com.jsp.banking.dto.TransferRequest;
import com.jsp.banking.entity.Account;
import com.jsp.banking.service.AccountService;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public Account createAccount(@RequestBody Account account) {
        return accountService.createAccount(account);
    }
    @PostMapping("/{accountId}/deposit")
    public Account deposit(
            @PathVariable int accountId,
            @RequestBody MoneyRequest request) {

        return accountService.deposit(accountId, request.getAmount());
    }
    @PostMapping("/{accountId}/withdraw")
    public Account withdraw(
            @PathVariable int accountId,
            @RequestBody MoneyRequest request) {

        return accountService.withdraw(accountId, request.getAmount());
    }
    @PostMapping("/transfer")
    public void transfer(@RequestBody TransferRequest request) {

        accountService.transfer(
                request.getFromAccountId(),
                request.getToAccountId(),
                request.getAmount()
        );
    }
}