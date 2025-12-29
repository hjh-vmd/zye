package com.finance.dao;

import com.finance.model.Transaction;
import com.finance.util.DBUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 交易记录数据访问层
 */
public class TransactionDAO {
    
    /**
     * 添加交易记录
     */
    public boolean addTransaction(Transaction transaction) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);
            
            // 插入交易记录
            String sql = "INSERT INTO transactions (user_id, account_id, category_id, transaction_type, amount, transaction_date, description) VALUES (?, ?, ?, ?, ?, ?, ?)";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, transaction.getUserId());
            pstmt.setInt(2, transaction.getAccountId());
            pstmt.setInt(3, transaction.getCategoryId());
            pstmt.setString(4, transaction.getTransactionType());
            pstmt.setBigDecimal(5, transaction.getAmount());
            pstmt.setDate(6, transaction.getTransactionDate());
            pstmt.setString(7, transaction.getDescription());
            
            int result = pstmt.executeUpdate();
            
            // 更新账户余额
            if (result > 0) {
                updateAccountBalance(conn, transaction.getAccountId(), transaction.getTransactionType(), transaction.getAmount());
            }
            
            conn.commit();
            return result > 0;
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, pstmt, null);
        }
    }
    
    /**
     * 更新交易记录
     */
    public boolean updateTransaction(Transaction transaction) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);
            
            // 先获取原交易记录
            Transaction oldTransaction = getTransactionById(transaction.getTransactionId());
            if (oldTransaction == null) {
                return false;
            }
            
            // 回退原交易的账户余额
            updateAccountBalance(conn, oldTransaction.getAccountId(), 
                oldTransaction.getTransactionType().equals("income") ? "expense" : "income", 
                oldTransaction.getAmount());
            
            // 更新交易记录
            String sql = "UPDATE transactions SET account_id = ?, category_id = ?, transaction_type = ?, amount = ?, transaction_date = ?, description = ? WHERE transaction_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, transaction.getAccountId());
            pstmt.setInt(2, transaction.getCategoryId());
            pstmt.setString(3, transaction.getTransactionType());
            pstmt.setBigDecimal(4, transaction.getAmount());
            pstmt.setDate(5, transaction.getTransactionDate());
            pstmt.setString(6, transaction.getDescription());
            pstmt.setInt(7, transaction.getTransactionId());
            
            int result = pstmt.executeUpdate();
            
            // 更新新账户余额
            if (result > 0) {
                updateAccountBalance(conn, transaction.getAccountId(), transaction.getTransactionType(), transaction.getAmount());
            }
            
            conn.commit();
            return result > 0;
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, pstmt, null);
        }
    }
    
    /**
     * 删除交易记录
     */
    public boolean deleteTransaction(Integer transactionId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);
            
            // 先获取交易记录
            Transaction transaction = getTransactionById(transactionId);
            if (transaction == null) {
                return false;
            }
            
            // 删除交易记录
            String sql = "DELETE FROM transactions WHERE transaction_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, transactionId);
            int result = pstmt.executeUpdate();
            
            // 回退账户余额
            if (result > 0) {
                updateAccountBalance(conn, transaction.getAccountId(), 
                    transaction.getTransactionType().equals("income") ? "expense" : "income", 
                    transaction.getAmount());
            }
            
            conn.commit();
            return result > 0;
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, pstmt, null);
        }
    }
    
    /**
     * 根据ID获取交易记录
     */
    public Transaction getTransactionById(Integer transactionId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Transaction transaction = null;
        
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT t.*, a.account_name, c.category_name FROM transactions t " +
                        "LEFT JOIN accounts a ON t.account_id = a.account_id " +
                        "LEFT JOIN categories c ON t.category_id = c.category_id " +
                        "WHERE t.transaction_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, transactionId);
            
            rs = pstmt.executeQuery();
            if (rs.next()) {
                transaction = mapResultSetToTransaction(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(conn, pstmt, rs);
        }
        
        return transaction;
    }
    
    /**
     * 获取交易记录列表（支持筛选）
     */
    public List<Transaction> getTransactions(Integer userId, String startDate, String endDate, String type, Integer categoryId, Integer accountId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Transaction> transactions = new ArrayList<>();
        
        try {
            conn = DBUtil.getConnection();
            StringBuilder sql = new StringBuilder("SELECT t.*, a.account_name, c.category_name FROM transactions t " +
                    "LEFT JOIN accounts a ON t.account_id = a.account_id " +
                    "LEFT JOIN categories c ON t.category_id = c.category_id " +
                    "WHERE t.user_id = ?");
            
            List<Object> params = new ArrayList<>();
            params.add(userId);
            
            if (startDate != null && !startDate.isEmpty()) {
                sql.append(" AND t.transaction_date >= ?");
                params.add(startDate);
            }
            if (endDate != null && !endDate.isEmpty()) {
                sql.append(" AND t.transaction_date <= ?");
                params.add(endDate);
            }
            if (type != null && !type.isEmpty()) {
                sql.append(" AND t.transaction_type = ?");
                params.add(type);
            }
            if (categoryId != null) {
                sql.append(" AND t.category_id = ?");
                params.add(categoryId);
            }
            if (accountId != null) {
                sql.append(" AND t.account_id = ?");
                params.add(accountId);
            }
            
            sql.append(" ORDER BY t.transaction_date DESC, t.created_at DESC");
            
            pstmt = conn.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }
            
            rs = pstmt.executeQuery();
            while (rs.next()) {
                transactions.add(mapResultSetToTransaction(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(conn, pstmt, rs);
        }
        
        return transactions;
    }
    
    /**
     * 更新账户余额
     */
    private void updateAccountBalance(Connection conn, Integer accountId, String transactionType, java.math.BigDecimal amount) throws SQLException {
        String sql;
        if ("income".equals(transactionType)) {
            sql = "UPDATE accounts SET balance = balance + ? WHERE account_id = ?";
        } else {
            sql = "UPDATE accounts SET balance = balance - ? WHERE account_id = ?";
        }
        
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setBigDecimal(1, amount);
        pstmt.setInt(2, accountId);
        pstmt.executeUpdate();
        pstmt.close();
    }
    
    /**
     * 将ResultSet映射为Transaction对象
     */
    private Transaction mapResultSetToTransaction(ResultSet rs) throws SQLException {
        Transaction transaction = new Transaction();
        transaction.setTransactionId(rs.getInt("transaction_id"));
        transaction.setUserId(rs.getInt("user_id"));
        transaction.setAccountId(rs.getInt("account_id"));
        transaction.setCategoryId(rs.getInt("category_id"));
        transaction.setTransactionType(rs.getString("transaction_type"));
        transaction.setAmount(rs.getBigDecimal("amount"));
        transaction.setTransactionDate(rs.getDate("transaction_date"));
        transaction.setDescription(rs.getString("description"));
        transaction.setCreatedAt(rs.getTimestamp("created_at"));
        transaction.setUpdatedAt(rs.getTimestamp("updated_at"));
        
        if (rs.getString("account_name") != null) {
            transaction.setAccountName(rs.getString("account_name"));
        }
        if (rs.getString("category_name") != null) {
            transaction.setCategoryName(rs.getString("category_name"));
        }
        
        return transaction;
    }
    
    /**
     * 关闭资源
     */
    private void closeResources(Connection conn, PreparedStatement pstmt, ResultSet rs) {
        try {
            if (rs != null) rs.close();
            if (pstmt != null) pstmt.close();
            if (conn != null) conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

