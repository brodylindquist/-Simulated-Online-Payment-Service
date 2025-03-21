package com.techelevator.tenmo.controller;

import com.techelevator.tenmo.dao.*;
import com.techelevator.tenmo.model.Account;
import com.techelevator.tenmo.model.Transfer;
import com.techelevator.tenmo.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@RestController
public class TenmoController {


    private AccountDao accountDao;
    private JdbcAccountDao jdbcAccountDao;
    private JdbcTransferDao jdbcTransferDao;
    private JdbcUserDao jdbcUserDao;
    private UserDao userDao;

    public TenmoController(DataSource dataSource) {
        this.jdbcAccountDao = new JdbcAccountDao(dataSource);
        this.jdbcTransferDao = new JdbcTransferDao(dataSource, this.jdbcAccountDao);
        this.jdbcUserDao = new JdbcUserDao(new JdbcTemplate(dataSource));
    }

    @RequestMapping (path = "/{accountId}/balance", method = RequestMethod.GET)
    public BigDecimal getCurrentBalance(@PathVariable int accountId) {
        return jdbcAccountDao.getBalance(accountId);
    }

    @RequestMapping (path = "/{userId}/accounts", method = RequestMethod.GET)
    public int[] getAccountNumber(@PathVariable int userId) {
        return jdbcAccountDao.getAccountIdFromUser(userId);
    }

    @RequestMapping (path = "/transfer", method = RequestMethod.POST)
    public Transfer createNewTransfer(@RequestBody Transfer transfer){
       return jdbcTransferDao.createTransfer(transfer);
    }

    @RequestMapping (path = "/{accountId}/transferlist", method = RequestMethod.GET)
    public Transfer[] transferList(@PathVariable int accountId){
        return jdbcTransferDao.getTransfers(accountId);
    }

    @RequestMapping (path = "/listaccounts", method = RequestMethod.GET)
    public Account[] listAccounts(){
        return jdbcAccountDao.listAccounts();
    }

    @RequestMapping (path = "/listusers", method = RequestMethod.GET)
    public User[] listUsers(){
        return jdbcUserDao.getUsers().toArray(new User[0]);
    }

    @RequestMapping (path = "/listtransfers", method = RequestMethod.GET)
    public Transfer[] listTransfers(){
        return jdbcTransferDao.getAllTransfers();
    }

    @RequestMapping (path = "/accounts/{accountid}", method = RequestMethod.GET)
    public Account getAccountById(@PathVariable int accountid){
        Account result =  jdbcAccountDao.getAccountById(accountid);
        return result;
    }

    @RequestMapping (path = "/transfer/{transferid}", method = RequestMethod.GET)
    public Transfer getTransferById(@PathVariable int transferid) {
        Transfer result = jdbcTransferDao.getTransferById(transferid);
        return result;
    }

    @RequestMapping (path = "/transfer/{transferid}/approve", method = RequestMethod.PUT)
    public boolean doPendingTransfer(@PathVariable int transferid, @RequestBody Transfer updatedTransfer){
        Boolean result = false;
        if (jdbcTransferDao.getTransferById(transferid).getStatus() == 1){
            jdbcTransferDao.updateTransfer(updatedTransfer);
            result = true;
        }
        return result;
    }

    @RequestMapping (path = "/transfer/{transferid}/deny", method = RequestMethod.PUT)
    public boolean denyPendingTransfer(@PathVariable int transferid, @RequestBody Transfer updatedTransfer){
        Boolean result = false;
        if (jdbcTransferDao.getTransferById(transferid).getStatus() == 1){
            jdbcTransferDao.updateTransfer(updatedTransfer);
            result = true;
        }
        return result;
    }

    @RequestMapping (path = "/createaccount", method = RequestMethod.POST)
    public int createAccount(@RequestBody int userid) {
        int newAccountId = jdbcAccountDao.createAccount(userid);
        return newAccountId;
    }
}
