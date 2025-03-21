package com.techelevator.tenmo.services;

import com.techelevator.tenmo.model.Account;
import com.techelevator.tenmo.model.AuthenticatedUser;
import com.techelevator.tenmo.model.Transfer;
import com.techelevator.tenmo.model.User;
import com.techelevator.util.BasicLogger;
import org.springframework.http.MediaType;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class TenmoService {

    private static final String API_BASE_URL = "http://localhost:8080/";
    private final RestClient restClient = RestClient.create(API_BASE_URL);
    private final ConsoleService consoleService = new ConsoleService();

    public BigDecimal viewCurrentBalance(int accountId) {
        BigDecimal currentBalance = null;
        try {
            currentBalance = restClient.get()
                    .uri(accountId + "/balance")
                    .retrieve()
                    .body(BigDecimal.class);
        } catch (RestClientResponseException | ResourceAccessException e) {
            BasicLogger.log(e.getMessage());
        }
        return currentBalance;
    }

    public void viewTransferHistory(int accountId) {
        Transfer[] transferList = null;
        try {
            transferList = restClient.get()
                    .uri(accountId + "/transferlist")
                    .retrieve()
                    .body(Transfer[].class);
            for (Transfer transfer : transferList) {
                if (transfer.getStatus() == 2) {
                    System.out.println(transfer.toString(accountId));
                }
            }
        } catch (RestClientResponseException | ResourceAccessException e) {
            BasicLogger.log(e.getMessage());
        }

    }

    public Transfer viewTransferById(int transferId) {
        Transfer transfer = null;
        try {
            transfer = restClient.get()
                    .uri("transfer/" + transferId)
                    .retrieve()
                    .body(Transfer.class);
        } catch (RestClientResponseException | ResourceAccessException e) {
            BasicLogger.log(e.getMessage());
        }
        return transfer;
    }

    public void viewPendingRequests(User user) {
        System.out.println("Id\t\tOrigin\t\tAmount");
        System.out.println("--------------------------------");
        Transfer[] transferList = null;
        transferList = restClient.get()
                .uri( "/listtransfers")
                .retrieve()
                .body(Transfer[].class);
        int[] fromUser = getAccountNumbersFromUser(user.getId());
        boolean anyPending = false;
        for (Transfer transfer : transferList) {
            boolean fromAccountIsUser = false;
            for (int accountId : fromUser){
                if (accountId == transfer.getFromAccount()) {
                    fromAccountIsUser = true;
                    break;
                }
            }
            if (transfer.getStatus() == 1 && transfer.getType() == 1 && fromAccountIsUser) {
                System.out.println(transfer.toString(transfer.getToAccount()));
                anyPending = true;
            }
        }
        if (anyPending){
            int pendingTransfer = -1;
            pendingTransfer = consoleService.promptForInt("Please enter transfer ID to approve or deny (0 to cancel): ");
                while(pendingTransfer != 0) {
                    Transfer updatedTransfer = viewTransferById(pendingTransfer);
                    String approval = "";
                    while ( !( approval.equalsIgnoreCase("y") || approval.equalsIgnoreCase("n") ) ) {
                        approval = consoleService.promptForString("Approve this transfer? (y/n): ");
                    }
                    try{
                        if (approval.equalsIgnoreCase("y")) {
                            if (updatedTransfer.getAmount().compareTo(viewCurrentBalance(updatedTransfer.getFromAccount())) <= 0) {
                                updatedTransfer.setStatus(2);
                                Boolean x = restClient.put()
                                        .uri("/transfer/" + pendingTransfer + "/approve")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .body(updatedTransfer)
                                        .retrieve()
                                        .body(Boolean.class);
                            } else {
                                System.out.println("Error: Insufficient funds in account");
                            }
                        } else {
                            updatedTransfer.setStatus(3);
                            Boolean x = restClient.put()
                                    .uri("/transfer/" + pendingTransfer + "/deny")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .body(updatedTransfer)
                                    .retrieve()
                                    .body(Boolean.class);
                        }

                    }catch (RestClientResponseException | ResourceAccessException e) {
                        BasicLogger.log(e.getMessage());
                    }
                    pendingTransfer = consoleService.promptForInt("Please enter transfer ID to approve or deny (0 to cancel): ");
                }
        }
    }

    public Transfer sendBucks(Transfer transfer) {
        Transfer result = null;
        try{
            BigDecimal fromBalance = viewCurrentBalance(transfer.getFromAccount());
            if ((fromBalance.doubleValue() >= transfer.getAmount().doubleValue()) && (transfer.getToAccount() != transfer.getFromAccount()) && (transfer.getAmount().doubleValue() > 0)){
                result = restClient.post()
                        .uri("/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(transfer)
                        .retrieve()
                        .body(Transfer.class);
                System.out.println("Sending $" + transfer.getAmount() + " to " + transfer.getToAccount());
            } else {
                System.out.println("Invalid Transfer");
            }
        }catch (RestClientResponseException | ResourceAccessException e) {
            BasicLogger.log(e.getMessage());
        }
        return result;
    }

    public  int[] getAccountNumbersFromUser(int userId) {
        int[] accountId = {};
        try {
            accountId = restClient.get()
                    .uri(userId + "/accounts")
                    .retrieve()
                    .body(int[].class);
        } catch (RestClientResponseException | ResourceAccessException e) {
            BasicLogger.log(e.getMessage());
        } catch (Exception e){
            BasicLogger.log("something went wrong" + e.getMessage());
        }
        return accountId;
    }

    public void displayOtherAccounts(User currentUser){
        User[] users = restClient.get()
                .uri("/listusers")
                .retrieve()
                .body(User[].class);
        System.out.println("Account Id\t\tUser");
        System.out.println("--------------------------------");
        for (User user : users){
            if (!user.equals(currentUser)) {
                for (int accountId : getAccountNumbersFromUser(user.getId())){
                    System.out.println(accountId + "\t\t\t" + user.getUsername());
                }
            }

        }
    }

    public void displayOwnAccounts(User user){
        Account[] accounts = restClient.get()
                .uri("/listaccounts")
                .retrieve()
                .body(Account[].class);
        System.out.println("--------------------------------");
        System.out.println("Account Id\t\tBalance");
        System.out.println("--------------------------------");
        for (Account account : accounts){
            if(account.getUserId() == user.getId()) {
                System.out.println(account.getAccountId() + "\t\t\t$" + account.getBalance());
            }
        }
    }

    public void createAccount(User user){
        int newAccountId = restClient.post()
                .uri("/createaccount")
                .contentType(MediaType.APPLICATION_JSON)
                .body(user.getId())
                .retrieve()
                .body(int.class);
        System.out.println("--------------------------------");
        System.out.println("Creating account");
        System.out.println("Account Id: " + newAccountId);
        System.out.println("--------------------------------");
    }
}
