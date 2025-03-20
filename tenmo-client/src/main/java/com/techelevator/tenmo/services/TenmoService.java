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

public class TenmoService {

    private static final String API_BASE_URL = "http://localhost:8080/";
    private final RestClient restClient = RestClient.create(API_BASE_URL);
    private final ConsoleService consoleService = new ConsoleService();

    public BigDecimal viewCurrentBalance(int userId) {
        BigDecimal currentBalance = null;
        try {
            currentBalance = restClient.get()
                    .uri(userId + "/balance")
                    .retrieve()
                    .body(BigDecimal.class);
        } catch (RestClientResponseException | ResourceAccessException e) {
            BasicLogger.log(e.getMessage());
        }
        return currentBalance;
    }

    public void viewTransferHistory() {
        // TODO Auto-generated method stub

    }

    public void viewPendingRequests() {
        // TODO Auto-generated method stub

    }

    public Transfer sendBucks(Transfer transfer, AuthenticatedUser currentUser) {
        Transfer result = null;
        if (transfer.getFromAccount() == transfer.getToAccount()){
            return null;
        }
        try{
            BigDecimal fromBalance = viewCurrentBalance(currentUser.getUser().getId());
            if ((fromBalance.doubleValue() >= transfer.getAmount().doubleValue()) && (transfer.getToAccount() != transfer.getFromAccount()) && (transfer.getAmount().doubleValue() > 0)){
                result = restClient.post()
                        .uri("/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(transfer)
                        .retrieve()
                        .body(Transfer.class);
            } else {
                System.out.println("Invalid Transfer");
            }
        }catch (RestClientResponseException | ResourceAccessException e) {
            BasicLogger.log(e.getMessage());
        }
        return result;
    }

    public void requestBucks() {
        // TODO Auto-generated method stub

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

    public void displayAccounts(){
        User[] users = restClient.get()
                .uri("/listusers")
                .retrieve()
                .body(User[].class);
        System.out.println("Account Id\t\tUser");
        System.out.println("--------------------------------");
        for (User user : users){
            for (int accountId : getAccountNumbersFromUser(user.getId())){
                System.out.println(accountId + "\t\t\t" + user.getUsername());
            }

        }
    }

    public void displayOwnAccounts(User user){
        Account[] accounts = restClient.get()
                .uri("/listaccounts")
                .retrieve()
                .body(Account[].class);
        System.out.println("Account Id\t\tBalance");
        System.out.println("--------------------------------");
        for (Account account : accounts){
            if(account.getUserId() == user.getId()) {
                System.out.println(account.getAccountId() + "\t\t" + account.getBalance());
            }
        }
    }
}
