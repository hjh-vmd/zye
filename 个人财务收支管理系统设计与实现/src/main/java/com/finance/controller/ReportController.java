package com.finance.controller;

import com.finance.service.ReportService;
import com.finance.util.JSONUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Map;

/**
 * 报表控制器
 */
@WebServlet("/api/reports/*")
public class ReportController extends HttpServlet {
    private ReportService reportService = new ReportService();
    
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
        String startDate = request.getParameter("startDate");
        String endDate = request.getParameter("endDate");
        
        if ("/overview".equals(pathInfo)) {
            Map<String, Object> overview = reportService.getOverview(userId, startDate, endDate);
            out.print(JSONUtil.success(overview));
        } else if ("/income".equals(pathInfo)) {
            Map<String, java.math.BigDecimal> stats = reportService.getCategoryStats(userId, "income", startDate, endDate);
            out.print(JSONUtil.success(stats));
        } else if ("/expense".equals(pathInfo)) {
            Map<String, java.math.BigDecimal> stats = reportService.getCategoryStats(userId, "expense", startDate, endDate);
            out.print(JSONUtil.success(stats));
        } else {
            out.print(JSONUtil.error(404, "接口不存在"));
        }
        
        out.flush();
    }
}

