package com.techelevator.tenmo.services;

import com.techelevator.util.BasicLogger;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.math.BigDecimal;

public class TenmoService {

    private static final String API_BASE_URL = "http://localhost:8080/";
    private final RestClient restClient = RestClient.create(API_BASE_URL);

    public void viewCurrentBalance(int userId) {
        BigDecimal currentBalance = null;
        try {
            currentBalance = restClient.get()
                    .uri(userId + "/balance")
                    .retrieve()
                    .body(BigDecimal.class);
            System.out.println("Your current account balance is: $" + currentBalance);
        } catch (RestClientResponseException | ResourceAccessException e) {
            BasicLogger.log(e.getMessage());
        }

    }

    public void viewTransferHistory() {
        // TODO Auto-generated method stub

    }

    public void viewPendingRequests() {
        // TODO Auto-generated method stub

    }

    public void sendBucks() {
        // TODO Auto-generated method stub

    }

    public void requestBucks() {
        // TODO Auto-generated method stub

    }
}
