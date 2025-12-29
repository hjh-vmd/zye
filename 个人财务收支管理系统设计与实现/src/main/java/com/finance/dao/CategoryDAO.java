package com.finance.dao;

import com.finance.model.Category;
import com.finance.util.DBUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 分类数据访问层
 */
public class CategoryDAO {
    
    /**
     * 获取用户的所有分类
     */
    public List<Category> getCategoriesByUserId(Integer userId, String type) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Category> categories = new ArrayList<>();
        
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM categories WHERE user_id = ?";
            if (type != null && !type.isEmpty()) {
                sql += " AND category_type = ?";
            }
            sql += " ORDER BY is_default DESC, created_at ASC";
            
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            if (type != null && !type.isEmpty()) {
                pstmt.setString(2, type);
            }
            
            rs = pstmt.executeQuery();
            while (rs.next()) {
                categories.add(mapResultSetToCategory(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(conn, pstmt, rs);
        }
        
        return categories;
    }
    
    /**
     * 添加分类
     */
    public boolean addCategory(Category category) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBUtil.getConnection();
            String sql = "INSERT INTO categories (user_id, category_name, category_type, icon, color, is_default) VALUES (?, ?, ?, ?, ?, ?)";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, category.getUserId());
            pstmt.setString(2, category.getCategoryName());
            pstmt.setString(3, category.getCategoryType());
            pstmt.setString(4, category.getIcon());
            pstmt.setString(5, category.getColor());
            pstmt.setBoolean(6, category.getIsDefault() != null ? category.getIsDefault() : false);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, pstmt, null);
        }
    }
    
    /**
     * 更新分类
     */
    public boolean updateCategory(Category category) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE categories SET category_name = ?, icon = ?, color = ? WHERE category_id = ? AND user_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, category.getCategoryName());
            pstmt.setString(2, category.getIcon());
            pstmt.setString(3, category.getColor());
            pstmt.setInt(4, category.getCategoryId());
            pstmt.setInt(5, category.getUserId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, pstmt, null);
        }
    }
    
    /**
     * 删除分类
     */
    public boolean deleteCategory(Integer categoryId, Integer userId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBUtil.getConnection();
            String sql = "DELETE FROM categories WHERE category_id = ? AND user_id = ? AND is_default = 0";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, categoryId);
            pstmt.setInt(2, userId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, pstmt, null);
        }
    }
    
    /**
     * 根据ID获取分类
     */
    public Category getCategoryById(Integer categoryId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Category category = null;
        
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM categories WHERE category_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, categoryId);
            
            rs = pstmt.executeQuery();
            if (rs.next()) {
                category = mapResultSetToCategory(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(conn, pstmt, rs);
        }
        
        return category;
    }
    
    /**
     * 将ResultSet映射为Category对象
     */
    private Category mapResultSetToCategory(ResultSet rs) throws SQLException {
        Category category = new Category();
        category.setCategoryId(rs.getInt("category_id"));
        category.setUserId(rs.getInt("user_id"));
        category.setCategoryName(rs.getString("category_name"));
        category.setCategoryType(rs.getString("category_type"));
        category.setIcon(rs.getString("icon"));
        category.setColor(rs.getString("color"));
        category.setIsDefault(rs.getBoolean("is_default"));
        category.setCreatedAt(rs.getTimestamp("created_at"));
        return category;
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

