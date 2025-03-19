package com.techelevator.tenmo.dao;

import java.math.BigDecimal;

public interface TransferDao {

    String getType();
    String getStatus();
    int getToAccount();
    int getFromAccount();
    BigDecimal getAmount();

}
