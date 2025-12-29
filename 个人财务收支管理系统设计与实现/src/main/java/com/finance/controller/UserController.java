package com.finance.controller;

import com.finance.model.User;
import com.finance.service.UserService;
import com.finance.util.JSONUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * 用户控制器
 */
@WebServlet("/api/user/*")
public class UserController extends HttpServlet {
    private UserService userService = new UserService();
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        String pathInfo = request.getPathInfo();
        
        if ("/login".equals(pathInfo)) {
            String username = request.getParameter("username");
            String password = request.getParameter("password");
            
            User user = userService.login(username, password);
            if (user != null) {
                HttpSession session = request.getSession();
                session.setAttribute("userId", user.getUserId());
                session.setAttribute("username", user.getUsername());
                
                // 不返回密码
                user.setPassword(null);
                out.print(JSONUtil.success(user));
            } else {
                out.print(JSONUtil.error("用户名或密码错误"));
            }
        } else if ("/register".equals(pathInfo)) {
            String username = request.getParameter("username");
            String password = request.getParameter("password");
            String email = request.getParameter("email");
            
            User user = new User(username, password, email);
            if (userService.register(user)) {
                out.print(JSONUtil.success("注册成功"));
            } else {
                out.print(JSONUtil.error("注册失败，用户名可能已存在"));
            }
        } else if ("/logout".equals(pathInfo)) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            out.print(JSONUtil.success("登出成功"));
        } else {
            out.print(JSONUtil.error(404, "接口不存在"));
        }
        
        out.flush();
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        String pathInfo = request.getPathInfo();
        
        if ("/info".equals(pathInfo)) {
            HttpSession session = request.getSession(false);
            if (session != null && session.getAttribute("userId") != null) {
                Integer userId = (Integer) session.getAttribute("userId");
                User user = userService.getUserById(userId);
                if (user != null) {
                    user.setPassword(null);
                    out.print(JSONUtil.success(user));
                } else {
                    out.print(JSONUtil.error("用户不存在"));
                }
            } else {
                out.print(JSONUtil.error(401, "未登录"));
            }
        } else {
            out.print(JSONUtil.error(404, "接口不存在"));
        }
        
        out.flush();
    }
}

