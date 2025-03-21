package com.techelevator.tenmo.dao;

import com.techelevator.tenmo.exception.DaoException;
import com.techelevator.tenmo.model.Account;
import org.springframework.jdbc.CannotGetJdbcConnectionException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.rowset.SqlRowSet;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.util.ArrayList;

public class JdbcAccountDao implements AccountDao{

    private final JdbcTemplate jdbcTemplate;

    public JdbcAccountDao(DataSource dataSource) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    @Override
    public int[] getAccountIdFromUser(int userId) {
        ArrayList<Integer> accountId = new ArrayList<>();
        int[] result;
        String sql = "SELECT account_id\n" +
                "FROM account\n" +
                "WHERE user_id = ?;";
        try {
            SqlRowSet results = jdbcTemplate.queryForRowSet(sql, userId);
            while (results.next()) {
                accountId.add(results.getInt("account_id"));
            }
            result = new int[accountId.size()];
            for (int i=0; i<accountId.size(); i++){
                result[i] = accountId.get(i);
            }
        } catch (CannotGetJdbcConnectionException e) {
            throw new DaoException("Unable to connect to server or database", e);
        }
        return result;
    }

    @Override
    public BigDecimal getBalance(int accountId) {
        BigDecimal balance = null;
        String sql = "SELECT balance\n" +
                "FROM account\n" +
                "WHERE account_id = ?;";
        try {
            SqlRowSet results = jdbcTemplate.queryForRowSet(sql, accountId);
            if (results.next()) {
                balance = results.getBigDecimal("balance");
            }
        } catch (CannotGetJdbcConnectionException e) {
            throw new DaoException("Unable to connect to server or database", e);
        }
        return balance;
    }

    public Account[] listAccounts(){
        ArrayList<Account> result = new ArrayList<>(){};
        String sql = "SELECT * FROM account";
        try {
            SqlRowSet results = jdbcTemplate.queryForRowSet(sql);
            while (results.next()){
                result.add(new Account(results.getBigDecimal("balance"), results.getInt("account_id"),
                        results.getInt("user_id")));
            }
        } catch (CannotGetJdbcConnectionException e) {
            throw new DaoException("Unable to connect to server or database", e);
        }
        return result.toArray(new Account[]{});
    }

    public Account getAccountById(int id){
        Account result = null;
        String sql = "SELECT * FROM account WHERE account_id = ?";
        try {
            SqlRowSet sqlResult = jdbcTemplate.queryForRowSet(sql, id);
            if(sqlResult.next()) {
                result = new Account(sqlResult.getBigDecimal("balance"),
                        sqlResult.getInt("account_id"), sqlResult.getInt("user_id"));
            }
        } catch (CannotGetJdbcConnectionException e) {
            throw new DaoException("Unable to connect to server or database", e);
        }
        return result;
    }

    public int createAccount(int userId) {
        int accountId;
        String sql = "INSERT INTO account (user_id, balance) " +
                "VALUES (?, ?) RETURNING account_id;";
        try {
            accountId = jdbcTemplate.queryForObject(sql, int.class, userId, 1000);
        } catch (CannotGetJdbcConnectionException e) {
            throw new DaoException("Unable to connect to server or database", e);
        }
        return accountId;
    }
}
