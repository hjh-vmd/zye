package com.finance.service;

import com.finance.dao.TransactionDAO;
import com.finance.model.Transaction;
import java.util.List;

/**
 * 交易记录业务逻辑层
 */
public class TransactionService {
    private TransactionDAO transactionDAO = new TransactionDAO();
    
    /**
     * 添加交易记录
     */
    public boolean addTransaction(Transaction transaction) {
        // 数据验证
        if (transaction.getUserId() == null || transaction.getAccountId() == null || 
            transaction.getCategoryId() == null || transaction.getAmount() == null ||
            transaction.getTransactionDate() == null || transaction.getTransactionType() == null) {
            return false;
        }
        
        if (transaction.getAmount().doubleValue() <= 0) {
            return false;
        }
        
        return transactionDAO.addTransaction(transaction);
    }
    
    /**
     * 更新交易记录
     */
    public boolean updateTransaction(Transaction transaction) {
        if (transaction.getTransactionId() == null) {
            return false;
        }
        
        return transactionDAO.updateTransaction(transaction);
    }
    
    /**
     * 删除交易记录
     */
    public boolean deleteTransaction(Integer transactionId) {
        if (transactionId == null) {
            return false;
        }
        
        return transactionDAO.deleteTransaction(transactionId);
    }
    
    /**
     * 获取交易记录列表
     */
    public List<Transaction> getTransactions(Integer userId, String startDate, String endDate, 
                                           String type, Integer categoryId, Integer accountId) {
        if (userId == null) {
            return null;
        }
        
        return transactionDAO.getTransactions(userId, startDate, endDate, type, categoryId, accountId);
    }
    
    /**
     * 根据ID获取交易记录
     */
    public Transaction getTransactionById(Integer transactionId) {
        return transactionDAO.getTransactionById(transactionId);
    }
}

