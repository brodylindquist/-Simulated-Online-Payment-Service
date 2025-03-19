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

    @RequestMapping (path = "/{fromId}/transfer/{toId}", method = RequestMethod.POST)
    public boolean transfer(@PathVariable int toId, @PathVariable int fromId, @RequestParam BigDecimal amount){
       return jdbcTransferDao.doTransfer(jdbcTransferDao.createTransfer(1, 1, toId, fromId, amount));
    }

    @RequestMapping (path = "/{userId}/transferlist", method = RequestMethod.GET)
    public Transfer[] transferList(@PathVariable int userId){
        return jdbcTransferDao.getTransfers(userId);
    }
}
