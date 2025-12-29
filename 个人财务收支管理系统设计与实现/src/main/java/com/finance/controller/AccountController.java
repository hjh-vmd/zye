package com.finance.controller;

import com.finance.model.Account;
import com.finance.service.AccountService;
import com.finance.util.JSONUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.util.List;

/**
 * 账户控制器
 */
@WebServlet("/api/accounts/*")
public class AccountController extends HttpServlet {
    private AccountService accountService = new AccountService();
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            out.print(JSONUtil.error(401, "未登录"));
            out.flush();
            return;
        }
        
        Integer userId = (Integer) session.getAttribute("userId");
        List<Account> accounts = accountService.getAccounts(userId);
        out.print(JSONUtil.success(accounts));
        out.flush();
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            out.print(JSONUtil.error(401, "未登录"));
            out.flush();
            return;
        }
        
        Integer userId = (Integer) session.getAttribute("userId");
        
        Account account = new Account();
        account.setUserId(userId);
        account.setAccountName(request.getParameter("accountName"));
        account.setAccountType(request.getParameter("accountType"));
        String balanceStr = request.getParameter("balance");
        account.setBalance(balanceStr != null && !balanceStr.isEmpty() ? new BigDecimal(balanceStr) : new BigDecimal("0.00"));
        
        if (accountService.addAccount(account)) {
            out.print(JSONUtil.success("添加成功"));
        } else {
            out.print(JSONUtil.error("添加失败"));
        }
        
        out.flush();
    }
    
    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            out.print(JSONUtil.error(401, "未登录"));
            out.flush();
            return;
        }
        
        Integer userId = (Integer) session.getAttribute("userId");
        String pathInfo = request.getPathInfo();
        
        if (pathInfo != null && pathInfo.startsWith("/")) {
            String idStr = pathInfo.substring(1);
            try {
                Integer accountId = Integer.parseInt(idStr);
                
                Account account = new Account();
                account.setAccountId(accountId);
                account.setUserId(userId);
                account.setAccountName(request.getParameter("accountName"));
                account.setAccountType(request.getParameter("accountType"));
                
                if (accountService.updateAccount(account)) {
                    out.print(JSONUtil.success("更新成功"));
                } else {
                    out.print(JSONUtil.error("更新失败"));
                }
            } catch (NumberFormatException e) {
                out.print(JSONUtil.error("无效的账户ID"));
            }
        } else {
            out.print(JSONUtil.error(404, "接口不存在"));
        }
        
        out.flush();
    }
    
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            out.print(JSONUtil.error(401, "未登录"));
            out.flush();
            return;
        }
        
        Integer userId = (Integer) session.getAttribute("userId");
        String pathInfo = request.getPathInfo();
        
        if (pathInfo != null && pathInfo.startsWith("/")) {
            String idStr = pathInfo.substring(1);
            try {
                Integer accountId = Integer.parseInt(idStr);
                if (accountService.deleteAccount(accountId, userId)) {
                    out.print(JSONUtil.success("删除成功"));
                } else {
                    out.print(JSONUtil.error("删除失败"));
                }
            } catch (NumberFormatException e) {
                out.print(JSONUtil.error("无效的账户ID"));
            }
        } else {
            out.print(JSONUtil.error(404, "接口不存在"));
        }
        
        out.flush();
    }
}

