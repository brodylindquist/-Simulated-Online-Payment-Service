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

    public Transfer(int type, int status, int toAccount, int fromAccount, BigDecimal amount){
        this.type = type;
        this.status = status;
        this.toAccount = toAccount;
        this.fromAccount = fromAccount;
        this.amount = amount;
    }

    public Transfer(int id, int type, int status, int toAccount, int fromAccount, BigDecimal amount) {
        this.id = id;
        this.type = type;
        this.status = status;
        this.toAccount = toAccount;
        this.fromAccount = fromAccount;
        this.amount = amount;
    }

    public Transfer () {
    }

    public String toString(int currentAccount) {
        String toFrom = "to";
        int otherAccount = toAccount;
        if (currentAccount == toAccount) {
            toFrom = "from";
            otherAccount = fromAccount;
        }
        return id + "\t" + toFrom + ": " + otherAccount + "\t$" + amount;
    }

    public void viewTransferDetails() {
        String statusString = status == 1 ? "Pending" : "Approved";
        String typeString = type == 1 ? "Request" : "Send";
        System.out.println("--------------------------------------------");
        System.out.println("Transfer Details");
        System.out.println("--------------------------------------------");
        System.out.println("Id: " + id);
        System.out.println("From: " + fromAccount);
        System.out.println("To: " + toAccount);
        System.out.println("Type: " + typeString);
        System.out.println("Status: " + statusString);
        System.out.println("Amount: $" + amount);
    }
}
