package com.techelevator.tenmo.dao;

import java.math.BigDecimal;

public interface AccountDao {

    int[] getAccountIdFromUser(int userId);

    BigDecimal getBalance(int accountId);
}
