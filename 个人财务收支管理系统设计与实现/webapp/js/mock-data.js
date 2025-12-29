// 模拟数据 - 用于前端测试（无需后端服务器）

// 注意：USE_MOCK_DATA 在 api.js 中声明，这里不重复声明

// 模拟用户数据
const mockUser = {
    userId: 1,
    username: 'admin',
    email: 'admin@example.com'
};

// 模拟账户数据
const mockAccounts = [
    { accountId: 1, accountName: '现金', accountType: '现金', balance: 1000.00 },
    { accountId: 2, accountName: '工商银行', accountType: '银行卡', balance: 5000.00 },
    { accountId: 3, accountName: '支付宝', accountType: '支付宝', balance: 2000.00 },
    { accountId: 4, accountName: '微信钱包', accountType: '微信', balance: 1500.00 }
];

// 模拟分类数据
const mockCategories = {
    income: [
        { categoryId: 1, categoryName: '工资', categoryType: 'income', icon: '💰', color: '#4CAF50', isDefault: true },
        { categoryId: 2, categoryName: '奖金', categoryType: 'income', icon: '🎁', color: '#2196F3', isDefault: true },
        { categoryId: 3, categoryName: '投资收益', categoryType: 'income', icon: '📈', color: '#FF9800', isDefault: true },
        { categoryId: 4, categoryName: '其他收入', categoryType: 'income', icon: '💵', color: '#9C27B0', isDefault: true }
    ],
    expense: [
        { categoryId: 5, categoryName: '餐饮', categoryType: 'expense', icon: '🍔', color: '#F44336', isDefault: true },
        { categoryId: 6, categoryName: '交通', categoryType: 'expense', icon: '🚗', color: '#00BCD4', isDefault: true },
        { categoryId: 7, categoryName: '购物', categoryType: 'expense', icon: '🛒', color: '#E91E63', isDefault: true },
        { categoryId: 8, categoryName: '娱乐', categoryType: 'expense', icon: '🎬', color: '#9C27B0', isDefault: true },
        { categoryId: 9, categoryName: '医疗', categoryType: 'expense', icon: '🏥', color: '#607D8B', isDefault: true },
        { categoryId: 10, categoryName: '教育', categoryType: 'expense', icon: '📚', color: '#3F51B5', isDefault: true }
    ]
};

// 模拟交易记录数据
let mockTransactions = [
    {
        transactionId: 1,
        userId: 1,
        accountId: 1,
        categoryId: 1,
        transactionType: 'income',
        amount: 8000.00,
        transactionDate: new Date().toISOString().split('T')[0],
        description: '本月工资',
        accountName: '现金',
        categoryName: '工资'
    },
    {
        transactionId: 2,
        userId: 1,
        accountId: 3,
        categoryId: 5,
        transactionType: 'expense',
        amount: 150.00,
        transactionDate: new Date(Date.now() - 86400000).toISOString().split('T')[0],
        description: '午餐',
        accountName: '支付宝',
        categoryName: '餐饮'
    },
    {
        transactionId: 3,
        userId: 1,
        accountId: 4,
        categoryId: 6,
        transactionType: 'expense',
        amount: 50.00,
        transactionDate: new Date(Date.now() - 172800000).toISOString().split('T')[0],
        description: '地铁费',
        accountName: '微信钱包',
        categoryName: '交通'
    }
];

// 模拟API响应延迟
function mockDelay(ms = 300) {
    return new Promise(resolve => setTimeout(resolve, ms));
}

// 模拟API函数
const mockAPI = {
    // 用户API
    user: {
        getInfo: async () => {
            await mockDelay();
            return { code: 200, message: 'success', data: mockUser };
        },
        login: async (username, password) => {
            await mockDelay();
            if (username === 'admin' && password === '123456') {
                return { code: 200, message: 'success', data: mockUser };
            }
            return { code: 500, message: '用户名或密码错误', data: null };
        },
        register: async (username, password, email) => {
            await mockDelay();
            return { code: 200, message: '注册成功', data: null };
        },
        logout: async () => {
            await mockDelay();
            return { code: 200, message: '登出成功', data: null };
        }
    },
    
    // 交易记录API
    transactions: {
        getList: async (filters = {}) => {
            await mockDelay();
            let result = [...mockTransactions];
            
            // 应用筛选
            if (filters.type) {
                result = result.filter(t => t.transactionType === filters.type);
            }
            if (filters.startDate) {
                result = result.filter(t => t.transactionDate >= filters.startDate);
            }
            if (filters.endDate) {
                result = result.filter(t => t.transactionDate <= filters.endDate);
            }
            if (filters.categoryId) {
                result = result.filter(t => t.categoryId === parseInt(filters.categoryId));
            }
            if (filters.accountId) {
                result = result.filter(t => t.accountId === parseInt(filters.accountId));
            }
            
            return { code: 200, message: 'success', data: result };
        },
        getById: async (id) => {
            await mockDelay();
            const transaction = mockTransactions.find(t => t.transactionId === parseInt(id));
            return transaction 
                ? { code: 200, message: 'success', data: transaction }
                : { code: 404, message: '交易记录不存在', data: null };
        },
        add: async (data) => {
            await mockDelay();
            const newTransaction = {
                transactionId: mockTransactions.length + 1,
                userId: 1,
                ...data,
                accountName: mockAccounts.find(a => a.accountId === data.accountId)?.accountName || '',
                categoryName: [...mockCategories.income, ...mockCategories.expense]
                    .find(c => c.categoryId === data.categoryId)?.categoryName || ''
            };
            mockTransactions.unshift(newTransaction);
            return { code: 200, message: '添加成功', data: null };
        },
        update: async (id, data) => {
            await mockDelay();
            const index = mockTransactions.findIndex(t => t.transactionId === parseInt(id));
            if (index !== -1) {
                mockTransactions[index] = { ...mockTransactions[index], ...data };
                return { code: 200, message: '更新成功', data: null };
            }
            return { code: 404, message: '交易记录不存在', data: null };
        },
        delete: async (id) => {
            await mockDelay();
            const index = mockTransactions.findIndex(t => t.transactionId === parseInt(id));
            if (index !== -1) {
                mockTransactions.splice(index, 1);
                return { code: 200, message: '删除成功', data: null };
            }
            return { code: 404, message: '交易记录不存在', data: null };
        }
    },
    
    // 分类API
    categories: {
        getList: async (type) => {
            await mockDelay();
            if (type) {
                return { code: 200, message: 'success', data: mockCategories[type] || [] };
            }
            return { code: 200, message: 'success', data: [...mockCategories.income, ...mockCategories.expense] };
        },
        add: async (data) => {
            await mockDelay();
            const newCategory = {
                categoryId: (mockCategories[data.categoryType]?.length || 0) + 1,
                ...data,
                isDefault: false
            };
            if (!mockCategories[data.categoryType]) {
                mockCategories[data.categoryType] = [];
            }
            mockCategories[data.categoryType].push(newCategory);
            return { code: 200, message: '添加成功', data: null };
        },
        update: async (id, data) => {
            await mockDelay();
            const allCategories = [...mockCategories.income, ...mockCategories.expense];
            const category = allCategories.find(c => c.categoryId === parseInt(id));
            if (category) {
                Object.assign(category, data);
                return { code: 200, message: '更新成功', data: null };
            }
            return { code: 404, message: '分类不存在', data: null };
        },
        delete: async (id) => {
            await mockDelay();
            for (const type of ['income', 'expense']) {
                const index = mockCategories[type].findIndex(c => c.categoryId === parseInt(id));
                if (index !== -1 && !mockCategories[type][index].isDefault) {
                    mockCategories[type].splice(index, 1);
                    return { code: 200, message: '删除成功', data: null };
                }
            }
            return { code: 500, message: '默认分类不能删除', data: null };
        }
    },
    
    // 账户API
    accounts: {
        getList: async () => {
            await mockDelay();
            return { code: 200, message: 'success', data: mockAccounts };
        },
        add: async (data) => {
            await mockDelay();
            const newAccount = {
                accountId: mockAccounts.length + 1,
                userId: 1,
                ...data,
                balance: parseFloat(data.balance) || 0.00
            };
            mockAccounts.push(newAccount);
            return { code: 200, message: '添加成功', data: null };
        },
        update: async (id, data) => {
            await mockDelay();
            const account = mockAccounts.find(a => a.accountId === parseInt(id));
            if (account) {
                Object.assign(account, data);
                return { code: 200, message: '更新成功', data: null };
            }
            return { code: 404, message: '账户不存在', data: null };
        },
        delete: async (id) => {
            await mockDelay();
            const index = mockAccounts.findIndex(a => a.accountId === parseInt(id));
            if (index !== -1) {
                mockAccounts.splice(index, 1);
                return { code: 200, message: '删除成功', data: null };
            }
            return { code: 404, message: '账户不存在', data: null };
        }
    },
    
    // 报表API
    reports: {
        getOverview: async (startDate, endDate) => {
            await mockDelay();
            const filtered = mockTransactions.filter(t => {
                if (startDate && t.transactionDate < startDate) return false;
                if (endDate && t.transactionDate > endDate) return false;
                return true;
            });
            
            const totalIncome = filtered
                .filter(t => t.transactionType === 'income')
                .reduce((sum, t) => sum + parseFloat(t.amount), 0);
            const totalExpense = filtered
                .filter(t => t.transactionType === 'expense')
                .reduce((sum, t) => sum + parseFloat(t.amount), 0);
            const totalBalance = mockAccounts.reduce((sum, a) => sum + parseFloat(a.balance), 0);
            
            return {
                code: 200,
                message: 'success',
                data: {
                    totalBalance: totalBalance,
                    totalIncome: totalIncome,
                    totalExpense: totalExpense,
                    balance: totalIncome - totalExpense
                }
            };
        },
        getIncome: async (startDate, endDate) => {
            await mockDelay();
            const filtered = mockTransactions.filter(t => {
                if (t.transactionType !== 'income') return false;
                if (startDate && t.transactionDate < startDate) return false;
                if (endDate && t.transactionDate > endDate) return false;
                return true;
            });
            
            const stats = {};
            filtered.forEach(t => {
                const categoryName = t.categoryName || '未分类';
                stats[categoryName] = (stats[categoryName] || 0) + parseFloat(t.amount);
            });
            
            return { code: 200, message: 'success', data: stats };
        },
        getExpense: async (startDate, endDate) => {
            await mockDelay();
            const filtered = mockTransactions.filter(t => {
                if (t.transactionType !== 'expense') return false;
                if (startDate && t.transactionDate < startDate) return false;
                if (endDate && t.transactionDate > endDate) return false;
                return true;
            });
            
            const stats = {};
            filtered.forEach(t => {
                const categoryName = t.categoryName || '未分类';
                stats[categoryName] = (stats[categoryName] || 0) + parseFloat(t.amount);
            });
            
            return { code: 200, message: 'success', data: stats };
        }
    }
};

// 导出模拟API（如果使用模块系统）
if (typeof module !== 'undefined' && module.exports) {
    module.exports = { mockAPI, USE_MOCK_DATA };
}

