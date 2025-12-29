// ============================================
// 模拟数据开关
// ============================================
// 设置为 true 使用模拟数据（无需后端服务器）
// 设置为 false 使用真实API（需要后端服务器运行）
const USE_MOCK_DATA = true; // ⚠️ 改为 false 使用真实后端API

// ============================================
// API基础配置 - 自动检测环境
// ============================================
function getApiBaseUrl() {
    const hostname = window.location.hostname;
    const port = window.location.port;
    const protocol = window.location.protocol;
    
    // 如果是本地开发（Live Server通常是5500端口）
    if (hostname === 'localhost' || hostname === '127.0.0.1') {
        // 尝试多个可能的路径
        const possiblePaths = [
            '/finance-management/api',  // Tomcat部署路径
            '/api',                     // 直接部署路径
            'http://localhost:8080/finance-management/api',  // 完整路径
        ];
        
        // 返回第一个路径，实际使用时可以根据情况调整
        return window.location.origin + '/finance-management/api';
    }
    
    // 生产环境
    return window.location.origin + '/finance-management/api';
}

const API_BASE_URL = getApiBaseUrl();

// 通用请求函数
async function apiRequest(url, options = {}) {
    const defaultOptions = {
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
        },
        credentials: 'include' // 包含cookie
    };
    
    const mergedOptions = {
        ...defaultOptions,
        ...options,
        headers: {
            ...defaultOptions.headers,
            ...options.headers
        }
    };
    
    try {
        const fullUrl = API_BASE_URL + url;
        console.log('API请求:', fullUrl); // 调试用
        
        const response = await fetch(fullUrl, mergedOptions);
        
        // 检查响应状态
        if (!response.ok) {
            // 如果是404，检查返回的是否是HTML（说明后端未运行）
            const contentType = response.headers.get('content-type');
            if (response.status === 404 && contentType && contentType.includes('text/html')) {
                console.error('后端服务器未运行或API路径不正确');
                console.error('请确保：');
                console.error('1. 后端服务器已启动（Tomcat运行在8080端口）');
                console.error('2. 项目已部署到 /finance-management 路径');
                console.error('3. 或者修改 API_BASE_URL 配置为正确的路径');
                return { 
                    code: 404, 
                    message: '后端服务器未运行，请启动Tomcat服务器', 
                    data: null 
                };
            }
            
            return { 
                code: response.status, 
                message: `HTTP错误: ${response.status}`, 
                data: null 
            };
        }
        
        // 检查响应内容类型
        const contentType = response.headers.get('content-type');
        if (!contentType || !contentType.includes('application/json')) {
            const text = await response.text();
            console.error('响应不是JSON格式:', text.substring(0, 200));
            return { 
                code: 500, 
                message: '服务器返回了非JSON格式的响应，请检查后端配置', 
                data: null 
            };
        }
        
        const data = await response.json();
        return data;
    } catch (error) {
        console.error('API请求错误:', error);
        console.error('请求URL:', API_BASE_URL + url);
        
        // 网络错误通常是CORS或服务器未运行
        if (error.name === 'TypeError' && error.message.includes('fetch')) {
            return { 
                code: 500, 
                message: '无法连接到服务器，请确保后端服务器已启动', 
                data: null 
            };
        }
        
        return { code: 500, message: '网络错误: ' + error.message, data: null };
    }
}

// 用户相关API
const userAPI = {
    login: async (username, password) => {
        if (USE_MOCK_DATA && typeof mockAPI !== 'undefined') {
            return await mockAPI.user.login(username, password);
        }
        const params = new URLSearchParams();
        params.append('username', username);
        params.append('password', password);
        return await apiRequest('/user/login', {
            method: 'POST',
            body: params
        });
    },
    
    register: async (username, password, email) => {
        if (USE_MOCK_DATA && typeof mockAPI !== 'undefined') {
            return await mockAPI.user.register(username, password, email);
        }
        const params = new URLSearchParams();
        params.append('username', username);
        params.append('password', password);
        params.append('email', email || '');
        return await apiRequest('/user/register', {
            method: 'POST',
            body: params
        });
    },
    
    logout: async () => {
        if (USE_MOCK_DATA && typeof mockAPI !== 'undefined') {
            return await mockAPI.user.logout();
        }
        return await apiRequest('/user/logout', {
            method: 'POST'
        });
    },
    
    getInfo: async () => {
        if (USE_MOCK_DATA && typeof mockAPI !== 'undefined') {
            return await mockAPI.user.getInfo();
        }
        return await apiRequest('/user/info');
    }
};

// 交易记录相关API
const transactionAPI = {
    getList: async (filters = {}) => {
        if (USE_MOCK_DATA && typeof mockAPI !== 'undefined') {
            return await mockAPI.transactions.getList(filters);
        }
        const params = new URLSearchParams();
        if (filters.startDate) params.append('startDate', filters.startDate);
        if (filters.endDate) params.append('endDate', filters.endDate);
        if (filters.type) params.append('type', filters.type);
        if (filters.categoryId) params.append('categoryId', filters.categoryId);
        if (filters.accountId) params.append('accountId', filters.accountId);
        
        return await apiRequest('/transactions?' + params.toString());
    },
    
    getById: async (id) => {
        if (USE_MOCK_DATA && typeof mockAPI !== 'undefined') {
            return await mockAPI.transactions.getById(id);
        }
        return await apiRequest('/transactions/' + id);
    },
    
    add: async (data) => {
        if (USE_MOCK_DATA && typeof mockAPI !== 'undefined') {
            return await mockAPI.transactions.add(data);
        }
        const params = new URLSearchParams();
        params.append('accountId', data.accountId);
        params.append('categoryId', data.categoryId);
        params.append('transactionType', data.transactionType);
        params.append('amount', data.amount);
        params.append('transactionDate', data.transactionDate);
        params.append('description', data.description || '');
        
        return await apiRequest('/transactions', {
            method: 'POST',
            body: params
        });
    },
    
    update: async (id, data) => {
        if (USE_MOCK_DATA && typeof mockAPI !== 'undefined') {
            return await mockAPI.transactions.update(id, data);
        }
        const params = new URLSearchParams();
        params.append('accountId', data.accountId);
        params.append('categoryId', data.categoryId);
        params.append('transactionType', data.transactionType);
        params.append('amount', data.amount);
        params.append('transactionDate', data.transactionDate);
        params.append('description', data.description || '');
        
        return await apiRequest('/transactions/' + id, {
            method: 'PUT',
            body: params
        });
    },
    
    delete: async (id) => {
        if (USE_MOCK_DATA && typeof mockAPI !== 'undefined') {
            return await mockAPI.transactions.delete(id);
        }
        return await apiRequest('/transactions/' + id, {
            method: 'DELETE'
        });
    }
};

// 分类相关API
const categoryAPI = {
    getList: async (type) => {
        if (USE_MOCK_DATA && typeof mockAPI !== 'undefined') {
            return await mockAPI.categories.getList(type);
        }
        const url = type ? '/categories?type=' + type : '/categories';
        return await apiRequest(url);
    },
    
    add: async (data) => {
        if (USE_MOCK_DATA && typeof mockAPI !== 'undefined') {
            return await mockAPI.categories.add(data);
        }
        const params = new URLSearchParams();
        params.append('categoryName', data.categoryName);
        params.append('categoryType', data.categoryType);
        params.append('icon', data.icon || '');
        params.append('color', data.color || '#4CAF50');
        
        return await apiRequest('/categories', {
            method: 'POST',
            body: params
        });
    },
    
    update: async (id, data) => {
        if (USE_MOCK_DATA && typeof mockAPI !== 'undefined') {
            return await mockAPI.categories.update(id, data);
        }
        const params = new URLSearchParams();
        params.append('categoryName', data.categoryName);
        params.append('icon', data.icon || '');
        params.append('color', data.color || '#4CAF50');
        
        return await apiRequest('/categories/' + id, {
            method: 'PUT',
            body: params
        });
    },
    
    delete: async (id) => {
        if (USE_MOCK_DATA && typeof mockAPI !== 'undefined') {
            return await mockAPI.categories.delete(id);
        }
        return await apiRequest('/categories/' + id, {
            method: 'DELETE'
        });
    }
};

// 账户相关API
const accountAPI = {
    getList: async () => {
        if (USE_MOCK_DATA && typeof mockAPI !== 'undefined') {
            return await mockAPI.accounts.getList();
        }
        return await apiRequest('/accounts');
    },
    
    add: async (data) => {
        if (USE_MOCK_DATA && typeof mockAPI !== 'undefined') {
            return await mockAPI.accounts.add(data);
        }
        const params = new URLSearchParams();
        params.append('accountName', data.accountName);
        params.append('accountType', data.accountType);
        params.append('balance', data.balance || '0.00');
        
        return await apiRequest('/accounts', {
            method: 'POST',
            body: params
        });
    },
    
    update: async (id, data) => {
        if (USE_MOCK_DATA && typeof mockAPI !== 'undefined') {
            return await mockAPI.accounts.update(id, data);
        }
        const params = new URLSearchParams();
        params.append('accountName', data.accountName);
        params.append('accountType', data.accountType);
        
        return await apiRequest('/accounts/' + id, {
            method: 'PUT',
            body: params
        });
    },
    
    delete: async (id) => {
        if (USE_MOCK_DATA && typeof mockAPI !== 'undefined') {
            return await mockAPI.accounts.delete(id);
        }
        return await apiRequest('/accounts/' + id, {
            method: 'DELETE'
        });
    }
};

// 报表相关API
const reportAPI = {
    getOverview: async (startDate, endDate) => {
        if (USE_MOCK_DATA && typeof mockAPI !== 'undefined') {
            return await mockAPI.reports.getOverview(startDate, endDate);
        }
        const params = new URLSearchParams();
        if (startDate) params.append('startDate', startDate);
        if (endDate) params.append('endDate', endDate);
        
        return await apiRequest('/reports/overview?' + params.toString());
    },
    
    getIncome: async (startDate, endDate) => {
        if (USE_MOCK_DATA && typeof mockAPI !== 'undefined') {
            return await mockAPI.reports.getIncome(startDate, endDate);
        }
        const params = new URLSearchParams();
        if (startDate) params.append('startDate', startDate);
        if (endDate) params.append('endDate', endDate);
        
        return await apiRequest('/reports/income?' + params.toString());
    },
    
    getExpense: async (startDate, endDate) => {
        if (USE_MOCK_DATA && typeof mockAPI !== 'undefined') {
            return await mockAPI.reports.getExpense(startDate, endDate);
        }
        const params = new URLSearchParams();
        if (startDate) params.append('startDate', startDate);
        if (endDate) params.append('endDate', endDate);
        
        return await apiRequest('/reports/expense?' + params.toString());
    }
};

