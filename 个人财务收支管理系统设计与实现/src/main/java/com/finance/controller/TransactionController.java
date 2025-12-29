package com.finance.controller;

import com.finance.model.Transaction;
import com.finance.service.TransactionService;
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
import java.sql.Date;
import java.util.List;

/**
 * 交易记录控制器
 */
@WebServlet("/api/transactions/*")
public class TransactionController extends HttpServlet {
    private TransactionService transactionService = new TransactionService();
    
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
        String pathInfo = request.getPathInfo();
        
        if (pathInfo == null || "/".equals(pathInfo)) {
            // 获取交易记录列表
            String startDate = request.getParameter("startDate");
            String endDate = request.getParameter("endDate");
            String type = request.getParameter("type");
            String categoryIdStr = request.getParameter("categoryId");
            String accountIdStr = request.getParameter("accountId");
            
            Integer categoryId = categoryIdStr != null && !categoryIdStr.isEmpty() ? Integer.parseInt(categoryIdStr) : null;
            Integer accountId = accountIdStr != null && !accountIdStr.isEmpty() ? Integer.parseInt(accountIdStr) : null;
            
            List<Transaction> transactions = transactionService.getTransactions(userId, startDate, endDate, type, categoryId, accountId);
            out.print(JSONUtil.success(transactions));
        } else if (pathInfo.startsWith("/")) {
            // 获取单条交易记录
            String idStr = pathInfo.substring(1);
            try {
                Integer id = Integer.parseInt(idStr);
                Transaction transaction = transactionService.getTransactionById(id);
                if (transaction != null && transaction.getUserId().equals(userId)) {
                    out.print(JSONUtil.success(transaction));
                } else {
                    out.print(JSONUtil.error("交易记录不存在"));
                }
            } catch (NumberFormatException e) {
                out.print(JSONUtil.error("无效的交易ID"));
            }
        } else {
            out.print(JSONUtil.error(404, "接口不存在"));
        }
        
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
        
        try {
            Transaction transaction = new Transaction();
            transaction.setUserId(userId);
            transaction.setAccountId(Integer.parseInt(request.getParameter("accountId")));
            transaction.setCategoryId(Integer.parseInt(request.getParameter("categoryId")));
            transaction.setTransactionType(request.getParameter("transactionType"));
            transaction.setAmount(new BigDecimal(request.getParameter("amount")));
            transaction.setTransactionDate(Date.valueOf(request.getParameter("transactionDate")));
            transaction.setDescription(request.getParameter("description"));
            
            if (transactionService.addTransaction(transaction)) {
                out.print(JSONUtil.success("添加成功"));
            } else {
                out.print(JSONUtil.error("添加失败"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            out.print(JSONUtil.error("参数错误：" + e.getMessage()));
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
                Integer transactionId = Integer.parseInt(idStr);
                
                Transaction transaction = new Transaction();
                transaction.setTransactionId(transactionId);
                transaction.setUserId(userId);
                transaction.setAccountId(Integer.parseInt(request.getParameter("accountId")));
                transaction.setCategoryId(Integer.parseInt(request.getParameter("categoryId")));
                transaction.setTransactionType(request.getParameter("transactionType"));
                transaction.setAmount(new BigDecimal(request.getParameter("amount")));
                transaction.setTransactionDate(Date.valueOf(request.getParameter("transactionDate")));
                transaction.setDescription(request.getParameter("description"));
                
                if (transactionService.updateTransaction(transaction)) {
                    out.print(JSONUtil.success("更新成功"));
                } else {
                    out.print(JSONUtil.error("更新失败"));
                }
            } catch (Exception e) {
                e.printStackTrace();
                out.print(JSONUtil.error("参数错误：" + e.getMessage()));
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
        
        String pathInfo = request.getPathInfo();
        if (pathInfo != null && pathInfo.startsWith("/")) {
            String idStr = pathInfo.substring(1);
            try {
                Integer transactionId = Integer.parseInt(idStr);
                if (transactionService.deleteTransaction(transactionId)) {
                    out.print(JSONUtil.success("删除成功"));
                } else {
                    out.print(JSONUtil.error("删除失败"));
                }
            } catch (NumberFormatException e) {
                out.print(JSONUtil.error("无效的交易ID"));
            }
        } else {
            out.print(JSONUtil.error(404, "接口不存在"));
        }
        
        out.flush();
    }
}

