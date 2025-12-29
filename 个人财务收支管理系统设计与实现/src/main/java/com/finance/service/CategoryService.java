package com.finance.service;

import com.finance.dao.CategoryDAO;
import com.finance.model.Category;
import java.util.List;

/**
 * 分类业务逻辑层
 */
public class CategoryService {
    private CategoryDAO categoryDAO = new CategoryDAO();
    
    /**
     * 获取分类列表
     */
    public List<Category> getCategories(Integer userId, String type) {
        if (userId == null) {
            return null;
        }
        
        return categoryDAO.getCategoriesByUserId(userId, type);
    }
    
    /**
     * 添加分类
     */
    public boolean addCategory(Category category) {
        if (category.getUserId() == null || category.getCategoryName() == null || 
            category.getCategoryType() == null) {
            return false;
        }
        
        return categoryDAO.addCategory(category);
    }
    
    /**
     * 更新分类
     */
    public boolean updateCategory(Category category) {
        if (category.getCategoryId() == null || category.getUserId() == null) {
            return false;
        }
        
        return categoryDAO.updateCategory(category);
    }
    
    /**
     * 删除分类
     */
    public boolean deleteCategory(Integer categoryId, Integer userId) {
        if (categoryId == null || userId == null) {
            return false;
        }
        
        return categoryDAO.deleteCategory(categoryId, userId);
    }
}

