package com.techelevator.tenmo.controller;

import com.techelevator.tenmo.dao.AccountDao;
import com.techelevator.tenmo.dao.JdbcAccountDao;
import com.techelevator.tenmo.dao.UserDao;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.math.BigDecimal;

@RestController
public class TenmoController {


    private AccountDao accountDao;
    private JdbcAccountDao jdbcAccountDao;
    private UserDao userDao;

    public TenmoController(DataSource dataSource) {
        this.jdbcAccountDao = new JdbcAccountDao(dataSource);
    }

    @RequestMapping (path = "/{userId}/balance", method = RequestMethod.GET)
    public BigDecimal getCurrentBalance(@PathVariable int userId) {
        return jdbcAccountDao.getBalance(userId);
    }
}
