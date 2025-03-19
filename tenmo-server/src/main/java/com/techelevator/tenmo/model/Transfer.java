package com.techelevator.tenmo.model;

import java.math.BigDecimal;

public class Transfer {

    private int id;
    private String type;
    private String status;
    private int toAccount;
    private int fromAccount;
    private BigDecimal amount;

    public int getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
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

    public Transfer(int id, String type, String status, int toAccount, int fromAccount, BigDecimal amount){
        this.type = type;
        this.status = status;
        this.toAccount = toAccount;
        this.fromAccount = fromAccount;
        this.amount = amount;
    }
}
