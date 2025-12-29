package com.finance.service;

import com.finance.dao.TransactionDAO;
import com.finance.dao.AccountDAO;
import com.finance.model.Transaction;
import com.finance.model.Account;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 报表业务逻辑层
 */
public class ReportService {
    private TransactionDAO transactionDAO = new TransactionDAO();
    private AccountDAO accountDAO = new AccountDAO();
    
    /**
     * 获取财务概览
     */
    public Map<String, Object> getOverview(Integer userId, String startDate, String endDate) {
        Map<String, Object> overview = new HashMap<>();
        
        // 获取所有账户总余额
        List<Account> accounts = accountDAO.getAccountsByUserId(userId);
        BigDecimal totalBalance = BigDecimal.ZERO;
        for (Account account : accounts) {
            totalBalance = totalBalance.add(account.getBalance());
        }
        
        // 获取收入支出统计
        List<Transaction> incomeTransactions = transactionDAO.getTransactions(userId, startDate, endDate, "income", null, null);
        List<Transaction> expenseTransactions = transactionDAO.getTransactions(userId, startDate, endDate, "expense", null, null);
        
        BigDecimal totalIncome = BigDecimal.ZERO;
        for (Transaction t : incomeTransactions) {
            totalIncome = totalIncome.add(t.getAmount());
        }
        
        BigDecimal totalExpense = BigDecimal.ZERO;
        for (Transaction t : expenseTransactions) {
            totalExpense = totalExpense.add(t.getAmount());
        }
        
        overview.put("totalBalance", totalBalance);
        overview.put("totalIncome", totalIncome);
        overview.put("totalExpense", totalExpense);
        overview.put("balance", totalIncome.subtract(totalExpense));
        
        return overview;
    }
    
    /**
     * 获取分类统计
     */
    public Map<String, BigDecimal> getCategoryStats(Integer userId, String type, String startDate, String endDate) {
        Map<String, BigDecimal> stats = new HashMap<>();
        
        List<Transaction> transactions = transactionDAO.getTransactions(userId, startDate, endDate, type, null, null);
        
        for (Transaction t : transactions) {
            String categoryName = t.getCategoryName();
            if (categoryName == null) {
                categoryName = "未分类";
            }
            
            BigDecimal amount = stats.getOrDefault(categoryName, BigDecimal.ZERO);
            stats.put(categoryName, amount.add(t.getAmount()));
        }
        
        return stats;
    }
}

