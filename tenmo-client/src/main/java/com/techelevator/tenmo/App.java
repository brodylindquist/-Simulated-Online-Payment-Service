package com.techelevator.tenmo;

import com.techelevator.tenmo.model.AuthenticatedUser;
import com.techelevator.tenmo.model.Transfer;
import com.techelevator.tenmo.model.UserCredentials;
import com.techelevator.tenmo.services.AuthenticationService;
import com.techelevator.tenmo.services.ConsoleService;
import com.techelevator.tenmo.services.TenmoService;

import java.math.BigDecimal;

public class App {

    private static final String API_BASE_URL = "http://localhost:8080/";

    private final ConsoleService consoleService = new ConsoleService();
    private final TenmoService tenmoService = new TenmoService();
    private final AuthenticationService authenticationService = new AuthenticationService(API_BASE_URL);

    private AuthenticatedUser currentUser;

    public static void main(String[] args) {
        App app = new App();
        app.run();
    }

    private void run() {
        consoleService.printGreeting();
        loginMenu();
        if (currentUser != null) {
            mainMenu();
        }
    }
    private void loginMenu() {
        int menuSelection = -1;
        while (menuSelection != 0 && currentUser == null) {
            consoleService.printLoginMenu();
            menuSelection = consoleService.promptForMenuSelection("Please choose an option: ");
            if (menuSelection == 1) {
                handleRegister();
            } else if (menuSelection == 2) {
                handleLogin();
            } else if (menuSelection != 0) {
                System.out.println("Invalid Selection");
                consoleService.pause();
            }
        }
    }

    private void handleRegister() {
        System.out.println("Please register a new user account");
        UserCredentials credentials = consoleService.promptForCredentials();
        if (authenticationService.register(credentials)) {
            System.out.println("Registration successful. You can now login.");
        } else {
            consoleService.printErrorMessage();
        }
    }

    private void handleLogin() {
        UserCredentials credentials = consoleService.promptForCredentials();
        currentUser = authenticationService.login(credentials);
        if (currentUser == null) {
            consoleService.printErrorMessage();
        }
    }

    private void mainMenu() {
        int menuSelection = -1;
        while (menuSelection != 0) {
            consoleService.printMainMenu();
            menuSelection = consoleService.promptForMenuSelection("Please choose an option: ");
            if (menuSelection == 1) {
                tenmoService.displayOwnAccounts(currentUser.getUser());
            } else if (menuSelection == 2) {
                tenmoService.displayOwnAccounts(currentUser.getUser());
                int[] validAccounts = tenmoService.getAccountNumbersFromUser(currentUser.getUser().getId());
                int currentAccount = -1;
                while (!(tenmoService.checkIn(validAccounts, currentAccount)) && currentAccount != 0) {
                    currentAccount = consoleService.promptForInt("Which account would you like to see the transfers from? ");
                }
                System.out.println("-------------------------------------------");
                System.out.println("Transfers");
                System.out.println("ID\t\tFrom/To\t\tAmount");
                System.out.println("-------------------------------------------");
                tenmoService.viewTransferHistory(currentAccount);
                int [] validTransfers = tenmoService.getTransferNumbersByAccount(currentAccount);
                int transferId = -1;
                while ((!tenmoService.checkIn(validTransfers, transferId)) && transferId != 0) {
                    transferId = consoleService.promptForInt("Please enter transfer ID to view details (0 to cancel): ");
                }
                if (transferId != 0) {
                    tenmoService.viewTransferById(transferId).viewTransferDetails();
                }
            } else if (menuSelection == 3) {
                tenmoService.viewPendingRequests(currentUser.getUser());
            } else if (menuSelection == 4) {
                tenmoService.displayOwnAccounts(currentUser.getUser());
                int[] validFromAccounts = tenmoService.getAccountNumbersFromUser(currentUser.getUser().getId());
                int fromAccount = -1;
                while (!(tenmoService.checkIn(validFromAccounts, fromAccount)) && fromAccount != 0) {
                    fromAccount = consoleService.promptForInt("Which account would you like send from? ");
                }
                tenmoService.displayOtherAccounts(currentUser.getUser());
                int[] validToAccounts = tenmoService.getOtherAccounts(currentUser.getUser());
                int toAccount = -1;
                while (!(tenmoService.checkIn(validToAccounts, toAccount)) && toAccount != 0) {
                    toAccount = consoleService.promptForInt("Which account would you like to send to? ");
                }
                BigDecimal amount = consoleService.promptForBigDecimal("What is the amount? ");
                Transfer transfer = new Transfer(2, 2, toAccount, fromAccount, amount);
                tenmoService.sendBucks(transfer);
            } else if (menuSelection == 5) {
                tenmoService.displayOwnAccounts(currentUser.getUser());
                int[] validToAccounts = tenmoService.getAccountNumbersFromUser(currentUser.getUser().getId());
                int toAccount = -1;
                while (!(tenmoService.checkIn(validToAccounts, toAccount)) && toAccount != 0) {
                    toAccount = consoleService.promptForInt("Which account would you like to request to? ");
                }
                tenmoService.displayOtherAccounts(currentUser.getUser());
                int[] validFromAccounts = tenmoService.getOtherAccounts(currentUser.getUser());
                int fromAccount = -1;
                while (!(tenmoService.checkIn(validFromAccounts, fromAccount)) && fromAccount != 0) {
                    fromAccount = consoleService.promptForInt("Which account would you like to request from? ");
                }
                BigDecimal amount = consoleService.promptForBigDecimal("What is the amount? ");
                tenmoService.sendBucks(new Transfer(1, 1, toAccount, fromAccount, amount));
            }else if (menuSelection == 6) {
                tenmoService.createAccount(currentUser.getUser());
            } else if (menuSelection == 0) {
                continue;
            } else {
                System.out.println("Invalid Selection");
            }
            consoleService.pause();
        }

    }



}
