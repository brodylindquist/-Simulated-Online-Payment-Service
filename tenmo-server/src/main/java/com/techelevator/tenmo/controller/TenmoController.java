package com.techelevator.tenmo.controller;

import com.techelevator.tenmo.dao.AccountDao;
import com.techelevator.tenmo.dao.JdbcAccountDao;
import com.techelevator.tenmo.dao.JdbcTransferDao;
import com.techelevator.tenmo.dao.UserDao;
import com.techelevator.tenmo.model.Transfer;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import javax.sql.DataSource;
import java.math.BigDecimal;

@RestController
public class TenmoController {


    private AccountDao accountDao;
    private JdbcAccountDao jdbcAccountDao;
    private JdbcTransferDao jdbcTransferDao;
    private UserDao userDao;

    public TenmoController(DataSource dataSource) {
        this.jdbcAccountDao = new JdbcAccountDao(dataSource);
        this.jdbcTransferDao = new JdbcTransferDao(dataSource, this.jdbcAccountDao);
    }

    @RequestMapping (path = "/{userId}/balance", method = RequestMethod.GET)
    public BigDecimal getCurrentBalance(@PathVariable int userId) {
        return jdbcAccountDao.getBalance(userId);
    }

    @RequestMapping (path = "/{userId}/account", method = RequestMethod.GET)
    public int getAccountNumber(@PathVariable int userId) {
        return jdbcAccountDao.getAccountIdFromUser(userId);
    }

    @RequestMapping (path = "/transfer", method = RequestMethod.POST)
    public Transfer createNewTransfer(@RequestBody Transfer transfer){
       return jdbcTransferDao.createTransfer(transfer);
    }

    @RequestMapping (path = "/{userId}/transferlist", method = RequestMethod.GET)
    public Transfer[] transferList(@PathVariable int userId){
        return jdbcTransferDao.getTransfers(userId);
    }
}
