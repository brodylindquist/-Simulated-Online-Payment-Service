package com.techelevator.tenmo.services;

import com.techelevator.tenmo.model.AuthenticatedUser;
import com.techelevator.tenmo.model.Transfer;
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

    public  int getAccountNumberFromUser(int userId) {
        int accountId = -1;
        try {
            accountId = restClient.get()
                    .uri(userId + "/account")
                    .retrieve()
                    .body(int.class);
        } catch (RestClientResponseException | ResourceAccessException e) {
            BasicLogger.log(e.getMessage());
        }
        return accountId;
    }
}
