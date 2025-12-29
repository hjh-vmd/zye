package com.finance.controller;

import com.finance.model.Category;
import com.finance.service.CategoryService;
import com.finance.util.JSONUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/**
 * 分类控制器
 */
@WebServlet("/api/categories/*")
public class CategoryController extends HttpServlet {
    private CategoryService categoryService = new CategoryService();
    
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
        String type = request.getParameter("type");
        
        List<Category> categories = categoryService.getCategories(userId, type);
        out.print(JSONUtil.success(categories));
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
        
        Category category = new Category();
        category.setUserId(userId);
        category.setCategoryName(request.getParameter("categoryName"));
        category.setCategoryType(request.getParameter("categoryType"));
        category.setIcon(request.getParameter("icon"));
        category.setColor(request.getParameter("color"));
        
        if (categoryService.addCategory(category)) {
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
                Integer categoryId = Integer.parseInt(idStr);
                
                Category category = new Category();
                category.setCategoryId(categoryId);
                category.setUserId(userId);
                category.setCategoryName(request.getParameter("categoryName"));
                category.setIcon(request.getParameter("icon"));
                category.setColor(request.getParameter("color"));
                
                if (categoryService.updateCategory(category)) {
                    out.print(JSONUtil.success("更新成功"));
                } else {
                    out.print(JSONUtil.error("更新失败"));
                }
            } catch (NumberFormatException e) {
                out.print(JSONUtil.error("无效的分类ID"));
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
                Integer categoryId = Integer.parseInt(idStr);
                if (categoryService.deleteCategory(categoryId, userId)) {
                    out.print(JSONUtil.success("删除成功"));
                } else {
                    out.print(JSONUtil.error("删除失败"));
                }
            } catch (NumberFormatException e) {
                out.print(JSONUtil.error("无效的分类ID"));
            }
        } else {
            out.print(JSONUtil.error(404, "接口不存在"));
        }
        
        out.flush();
    }
}

