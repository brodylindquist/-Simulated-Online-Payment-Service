package com.techelevator.tenmo.dao;

import com.techelevator.tenmo.model.Account;

import java.math.BigDecimal;

public interface AccountDao {

    int[] getAccountIdFromUser(int userId);

    BigDecimal getBalance(int accountId);

    int createAccount(int userId);
}
