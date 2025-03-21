package com.techelevator.tenmo.model;

import java.math.BigDecimal;

public class Transfer {

    private int id;
    private int type;
    private int status;
    private int toAccount;
    private int fromAccount;
    private BigDecimal amount;

    public int getId() {
        return id;
    }

    public int getType() {
        return type;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public int getToAccount() {
        return toAccount;
    }

    public int getFromAccount() {
        return fromAccount;
    }
    public BigDecimal getAmount() {
        return amount;
    }

    public Transfer(int id, int type, int status, int toAccount, int fromAccount, BigDecimal amount){
        this.id = id;
        this.type = type;
        this.status = status;
        this.toAccount = toAccount;
        this.fromAccount = fromAccount;
        this.amount = amount;
    }
}
