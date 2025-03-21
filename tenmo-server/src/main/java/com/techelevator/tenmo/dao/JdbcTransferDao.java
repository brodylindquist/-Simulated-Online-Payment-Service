package com.techelevator.tenmo.dao;

import com.techelevator.tenmo.exception.DaoException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.CannotGetJdbcConnectionException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.rowset.SqlRowSet;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.util.ArrayList;

import com.techelevator.tenmo.model.Transfer;
import com.techelevator.tenmo.dao.JdbcAccountDao;
public class JdbcTransferDao {

    private JdbcTemplate jdbcTemplate;
    private JdbcAccountDao jdbcAccountDao;

    public JdbcTransferDao(DataSource dataSource, JdbcAccountDao jdbcAccountDao){
        this.jdbcTemplate = new JdbcTemplate(dataSource);
        this.jdbcAccountDao = jdbcAccountDao;

    }

    public Transfer getTransferById(int id){
        Transfer transfer = null;
        String sql = "SELECT * FROM transfer WHERE transfer_id = ?;";
        try {
            SqlRowSet results = jdbcTemplate.queryForRowSet(sql, id);
            if (results.next()) {
                transfer = mapSqlRowToTransfer(results);
            }
        } catch (CannotGetJdbcConnectionException e) {
            throw new DaoException("Unable to connect to server or database", e);
        }
        return transfer;
    }
    public Transfer[] getTransfers(int accountId){
        ArrayList<Transfer> result = new ArrayList<>();
        String sql = "SELECT * FROM transfer WHERE account_to = ? OR account_from = ?;";
        try {
            SqlRowSet sql_results = jdbcTemplate.queryForRowSet(sql, accountId, accountId);
            while (sql_results.next()){
                result.add(mapSqlRowToTransfer(sql_results));
            }
        } catch (CannotGetJdbcConnectionException e) {
            throw new DaoException("Unable to connect to server or database", e);
        }
        return result.toArray(new Transfer[]{});
    }

    public Transfer[] getAllTransfers(){
        ArrayList<Transfer> result = new ArrayList<>();
        String sql = "SELECT * FROM transfer";
        try {
            SqlRowSet sql_results = jdbcTemplate.queryForRowSet(sql);
            while (sql_results.next()){
                result.add(mapSqlRowToTransfer(sql_results));
            }
        } catch (CannotGetJdbcConnectionException e) {
            throw new DaoException("Unable to connect to server or database", e);
        }
        return result.toArray(new Transfer[]{});
    }
    public BigDecimal getAmount(int accountId) {
        BigDecimal amount = null;
        String sql = "SELECT amount\n" +
                "FROM transfer\n" +
                "WHERE transfer_id = ?;";
        try {
            SqlRowSet results = jdbcTemplate.queryForRowSet(sql, accountId);
            if (results.next()) {
                amount = results.getBigDecimal("balance");
            }
        } catch (CannotGetJdbcConnectionException e) {
            throw new DaoException("Unable to connect to server or database", e);
        }
        return amount;
    }

    public Transfer createTransfer(Transfer transfer){
        Transfer newTransfer = null;
        String sql = "INSERT INTO transfer (transfer_type_id, transfer_status_id, account_to, account_from, amount) " +
                "VALUES (?, ?, ?, ?, ?) RETURNING transfer_id;";
        int result_id;
        try{
            result_id = jdbcTemplate.queryForObject(sql, int.class, transfer.getType(), transfer.getStatus(), transfer.getToAccount(), transfer.getFromAccount(), transfer.getAmount());
            newTransfer = getTransferById(result_id);
            boolean isApproved = doTransfer(newTransfer);
        } catch (CannotGetJdbcConnectionException e){
            throw new DaoException("Unable to connect to server or database", e);
        } catch (DataIntegrityViolationException e){
            throw new DaoException("Invalid Data Entry creating transfer", e);
        }

        return newTransfer;
    }

    public boolean doTransfer(Transfer transfer){
        boolean result =  false;
        String sql = "UPDATE account SET balance = ? WHERE account_id = ?;";
        if (transfer.getStatus() == 2) {
            BigDecimal updatedFromAccountBalance = jdbcAccountDao.getBalance(transfer.getFromAccount()).subtract(transfer.getAmount());
            BigDecimal updatedToAccountBalance = jdbcAccountDao.getBalance(transfer.getToAccount()).add(transfer.getAmount());
            try{
                jdbcTemplate.update(sql, updatedFromAccountBalance, transfer.getFromAccount());
                jdbcTemplate.update(sql, updatedToAccountBalance, transfer.getToAccount());
                result = true;
            } catch (CannotGetJdbcConnectionException e){
                throw new DaoException("Unable to connect to server or database", e);
            } catch (DataIntegrityViolationException e){
                throw new DaoException("Invalid Data Entry doing transfer", e);
            }
        }
        return result;
    }

    public void updateTransfer(Transfer transfer){
        String sql = "UPDATE transfer SET transfer_status_id = ? WHERE transfer_id = ?";
        try{
            jdbcTemplate.update(sql, transfer.getStatus(), transfer.getId());
            System.out.println("status "+transfer.getStatus());
            if (transfer.getStatus() == 2);
            doTransfer(transfer);
        } catch (CannotGetJdbcConnectionException e){
            throw new DaoException("Unable to connect to server or database", e);
        } catch (DataIntegrityViolationException e){
            throw new DaoException("Invalid Data Entry doing transfer", e);
        }
    }


    public Transfer mapSqlRowToTransfer(SqlRowSet sqlResult){
        return new Transfer(sqlResult.getInt("transfer_id"),
                sqlResult.getInt("transfer_type_id"),
                sqlResult.getInt("transfer_status_id"),
                sqlResult.getInt("account_to"),
                sqlResult.getInt("account_from"),
                sqlResult.getBigDecimal("amount"));

    }
}
