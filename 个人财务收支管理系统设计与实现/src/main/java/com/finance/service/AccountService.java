package com.finance.service;

import com.finance.dao.AccountDAO;
import com.finance.model.Account;
import java.util.List;

/**
 * 账户业务逻辑层
 */
public class AccountService {
    private AccountDAO accountDAO = new AccountDAO();
    
    /**
     * 获取账户列表
     */
    public List<Account> getAccounts(Integer userId) {
        if (userId == null) {
            return null;
        }
        
        return accountDAO.getAccountsByUserId(userId);
    }
    
    /**
     * 添加账户
     */
    public boolean addAccount(Account account) {
        if (account.getUserId() == null || account.getAccountName() == null || 
            account.getAccountType() == null) {
            return false;
        }
        
        if (account.getBalance() == null) {
            account.setBalance(new java.math.BigDecimal("0.00"));
        }
        
        return accountDAO.addAccount(account);
    }
    
    /**
     * 更新账户
     */
    public boolean updateAccount(Account account) {
        if (account.getAccountId() == null || account.getUserId() == null) {
            return false;
        }
        
        return accountDAO.updateAccount(account);
    }
    
    /**
     * 删除账户
     */
    public boolean deleteAccount(Integer accountId, Integer userId) {
        if (accountId == null || userId == null) {
            return false;
        }
        
        return accountDAO.deleteAccount(accountId, userId);
    }
}

