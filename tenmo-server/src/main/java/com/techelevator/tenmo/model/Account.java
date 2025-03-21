package com.techelevator.tenmo.model;

import java.math.BigDecimal;

public class Account {

    private BigDecimal balance;
    private int accountId;
    private int userId;

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public int getAccountId() {
        return accountId;
    }

    public int getUserId() {
        return userId;
    }


    public Account(BigDecimal balance, int accountId, int userId){
        this.balance = balance;
        this.accountId = accountId;
        this.userId = userId;
    }

    public Account(BigDecimal balance, int userId) {
        this.balance = balance;
        this.userId = userId;
    }
}
