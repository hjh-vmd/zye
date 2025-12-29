// 通用工具函数

// 格式化金额
function formatMoney(amount) {
    if (amount == null) return '¥0.00';
    return '¥' + parseFloat(amount).toFixed(2);
}

// 格式化日期
function formatDate(dateStr) {
    if (!dateStr) return '';
    const date = new Date(dateStr);
    return date.getFullYear() + '-' + 
           String(date.getMonth() + 1).padStart(2, '0') + '-' + 
           String(date.getDate()).padStart(2, '0');
}

// 获取当前月份的第一天和最后一天
function getCurrentMonthRange() {
    const now = new Date();
    const year = now.getFullYear();
    const month = now.getMonth();
    
    const startDate = new Date(year, month, 1);
    const endDate = new Date(year, month + 1, 0);
    
    return {
        start: formatDate(startDate.toISOString()),
        end: formatDate(endDate.toISOString())
    };
}

// 显示消息
function showMessage(message, type = 'info') {
    // 简单的alert实现，可以替换为更美观的提示组件
    alert(message);
    
    // 如果是错误消息，也在控制台输出
    if (type === 'error') {
        console.error('错误:', message);
    }
}

// 确认对话框
function confirmAction(message) {
    return confirm(message);
}

// 页面导航
function navigateToPage(pageName) {
    // 隐藏所有页面
    document.querySelectorAll('.page').forEach(page => {
        page.classList.remove('active');
    });
    
    // 显示目标页面
    const targetPage = document.getElementById('page-' + pageName);
    if (targetPage) {
        targetPage.classList.add('active');
    }
    
    // 更新导航栏活动状态
    document.querySelectorAll('.nav-item').forEach(item => {
        item.classList.remove('active');
    });
    
    const navItem = document.querySelector(`[data-page="${pageName}"]`);
    if (navItem) {
        navItem.classList.add('active');
    }
}

// 关闭模态框
function closeModal(modalId) {
    const modal = document.getElementById(modalId);
    if (modal) {
        modal.style.display = 'none';
    }
}

// 打开模态框
function openModal(modalId) {
    const modal = document.getElementById(modalId);
    if (modal) {
        modal.style.display = 'block';
    }
}

// 检查登录状态（跳过登录验证，直接使用默认用户）
async function checkLogin() {
    // 跳过登录验证，直接返回默认用户信息
    return {
        userId: 1,
        username: 'admin',
        email: 'admin@example.com'
    };
    
    // 如果需要真正的登录检查，取消下面的注释
    /*
    const result = await userAPI.getInfo();
    if (result.code === 200 && result.data) {
        return result.data;
    }
    return null;
    */
}

// 初始化导航
function initNavigation() {
    // 导航菜单点击事件
    document.querySelectorAll('.nav-item[data-page]').forEach(item => {
        item.addEventListener('click', (e) => {
            e.preventDefault();
            const pageName = item.getAttribute('data-page');
            navigateToPage(pageName);
        });
    });
    
    // 退出登录
    const logoutBtn = document.getElementById('logout-btn');
    if (logoutBtn) {
        logoutBtn.addEventListener('click', async (e) => {
            e.preventDefault();
            if (confirmAction('确定要退出登录吗？')) {
                await userAPI.logout();
                window.location.href = 'login.html';
            }
        });
    }
}

// 初始化模态框
function initModals() {
    // 关闭按钮
    document.querySelectorAll('.close').forEach(closeBtn => {
        closeBtn.addEventListener('click', () => {
            const modal = closeBtn.closest('.modal');
            if (modal) {
                modal.style.display = 'none';
            }
        });
    });
    
    // 点击模态框外部关闭
    document.querySelectorAll('.modal').forEach(modal => {
        modal.addEventListener('click', (e) => {
            if (e.target === modal) {
                modal.style.display = 'none';
            }
        });
    });
}

// 页面加载完成后初始化
document.addEventListener('DOMContentLoaded', () => {
    initNavigation();
    initModals();
    
    // 检查登录状态（跳过登录验证）
    checkLogin().then(user => {
        if (user) {
            const usernameDisplay = document.getElementById('username-display');
            if (usernameDisplay) {
                usernameDisplay.textContent = '欢迎，' + user.username;
            }
        }
        // 不再跳转到登录页，直接显示系统内容
    });
});

