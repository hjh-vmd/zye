// 主页面逻辑

let currentCategoryType = 'income';
let editingTransactionId = null;
let editingCategoryId = null;
let editingAccountId = null;

// 初始化页面
document.addEventListener('DOMContentLoaded', async () => {
    // 检查API是否已加载
    if (typeof reportAPI === 'undefined' || typeof transactionAPI === 'undefined') {
        console.error('API未加载，请检查脚本加载顺序');
        // 延迟重试
        setTimeout(async () => {
            if (typeof reportAPI !== 'undefined' && typeof transactionAPI !== 'undefined') {
                await initializePage();
            } else {
                console.error('API加载失败');
            }
        }, 100);
        return;
    }
    
    await initializePage();
});

// 页面初始化函数
async function initializePage() {
    try {
        await loadOverview();
        await loadRecentTransactions();
        await loadTransactions();
        await loadCategories();
        await loadAccounts();
        
        initEventListeners();
    } catch (error) {
        console.error('页面初始化错误:', error);
    }
}

// 初始化事件监听器
function initEventListeners() {
    // 添加交易记录按钮
    const addTransactionBtn = document.getElementById('add-transaction-btn');
    if (addTransactionBtn) {
        addTransactionBtn.addEventListener('click', () => {
            editingTransactionId = null;
            document.getElementById('modal-title').textContent = '添加交易记录';
            document.getElementById('transaction-form').reset();
            document.getElementById('transaction-id').value = '';
            loadCategoriesForSelect();
            loadAccountsForSelect();
            openModal('transaction-modal');
        });
    }
    
    // 交易表单提交
    const transactionForm = document.getElementById('transaction-form');
    if (transactionForm) {
        transactionForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            await saveTransaction();
        });
    }
    
    // 取消交易按钮
    const cancelTransactionBtn = document.getElementById('cancel-transaction-btn');
    if (cancelTransactionBtn) {
        cancelTransactionBtn.addEventListener('click', () => {
            closeModal('transaction-modal');
        });
    }
    
    // 筛选按钮
    const filterBtn = document.getElementById('filter-btn');
    if (filterBtn) {
        filterBtn.addEventListener('click', () => {
            loadTransactions();
        });
    }
    
    // 重置筛选按钮
    const resetFilterBtn = document.getElementById('reset-filter-btn');
    if (resetFilterBtn) {
        resetFilterBtn.addEventListener('click', () => {
            document.getElementById('filter-start-date').value = '';
            document.getElementById('filter-end-date').value = '';
            document.getElementById('filter-type').value = '';
            loadTransactions();
        });
    }
    
    // 添加分类按钮
    const addCategoryBtn = document.getElementById('add-category-btn');
    if (addCategoryBtn) {
        addCategoryBtn.addEventListener('click', () => {
            editingCategoryId = null;
            document.getElementById('category-modal-title').textContent = '添加分类';
            document.getElementById('category-form').reset();
            document.getElementById('category-id').value = '';
            document.getElementById('category-type').value = currentCategoryType;
            openModal('category-modal');
        });
    }
    
    // 分类表单提交
    const categoryForm = document.getElementById('category-form');
    if (categoryForm) {
        categoryForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            await saveCategory();
        });
    }
    
    // 取消分类按钮
    const cancelCategoryBtn = document.getElementById('cancel-category-btn');
    if (cancelCategoryBtn) {
        cancelCategoryBtn.addEventListener('click', () => {
            closeModal('category-modal');
        });
    }
    
    // 分类标签页切换
    document.querySelectorAll('.tab-btn').forEach(btn => {
        btn.addEventListener('click', () => {
            document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
            btn.classList.add('active');
            currentCategoryType = btn.getAttribute('data-type');
            loadCategories();
        });
    });
    
    // 添加账户按钮
    const addAccountBtn = document.getElementById('add-account-btn');
    if (addAccountBtn) {
        addAccountBtn.addEventListener('click', () => {
            editingAccountId = null;
            document.getElementById('account-modal-title').textContent = '添加账户';
            document.getElementById('account-form').reset();
            document.getElementById('account-id').value = '';
            openModal('account-modal');
        });
    }
    
    // 账户表单提交
    const accountForm = document.getElementById('account-form');
    if (accountForm) {
        accountForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            await saveAccount();
        });
    }
    
    // 取消账户按钮
    const cancelAccountBtn = document.getElementById('cancel-account-btn');
    if (cancelAccountBtn) {
        cancelAccountBtn.addEventListener('click', () => {
            closeModal('account-modal');
        });
    }
    
    // 报表查询按钮
    const reportQueryBtn = document.getElementById('report-query-btn');
    if (reportQueryBtn) {
        reportQueryBtn.addEventListener('click', () => {
            loadReport();
        });
    }
}

// 加载概览数据
async function loadOverview() {
    if (typeof reportAPI === 'undefined') {
        console.error('reportAPI 未定义');
        return;
    }
    const monthRange = getCurrentMonthRange();
    const result = await reportAPI.getOverview(monthRange.start, monthRange.end);
    
    if (result.code === 200 && result.data) {
        document.getElementById('total-balance').textContent = formatMoney(result.data.totalBalance);
        document.getElementById('month-income').textContent = formatMoney(result.data.totalIncome);
        document.getElementById('month-expense').textContent = formatMoney(result.data.totalExpense);
        document.getElementById('month-balance').textContent = formatMoney(result.data.balance);
    } else if (result.code === 404 || result.code === 500) {
        // 显示错误提示
        console.warn('无法加载概览数据:', result.message);
        // 可以显示一个提示框告知用户
        if (result.message && result.message.includes('后端服务器')) {
            showMessage('提示：后端服务器未运行。请启动Tomcat服务器并部署项目。', 'error');
        }
    }
}

// 加载最近交易记录
async function loadRecentTransactions() {
    const result = await transactionAPI.getList({});
    
    if (result.code === 200 && result.data) {
        const transactions = result.data.slice(0, 10); // 只显示最近10条
        const tbody = document.getElementById('recent-transactions');
        
        if (transactions.length === 0) {
            tbody.innerHTML = '<tr><td colspan="6">暂无数据</td></tr>';
            return;
        }
        
        tbody.innerHTML = transactions.map(t => `
            <tr>
                <td>${formatDate(t.transactionDate)}</td>
                <td><span class="type-badge ${t.transactionType}">${t.transactionType === 'income' ? '收入' : '支出'}</span></td>
                <td>${t.categoryName || ''}</td>
                <td class="${t.transactionType === 'income' ? 'income' : 'expense'}">${formatMoney(t.amount)}</td>
                <td>${t.accountName || ''}</td>
                <td>${t.description || ''}</td>
            </tr>
        `).join('');
    }
}

// 加载交易记录列表
async function loadTransactions() {
    const startDate = document.getElementById('filter-start-date')?.value || '';
    const endDate = document.getElementById('filter-end-date')?.value || '';
    const type = document.getElementById('filter-type')?.value || '';
    
    const result = await transactionAPI.getList({ startDate, endDate, type });
    
    if (result.code === 200 && result.data) {
        const transactions = result.data;
        const tbody = document.getElementById('transaction-list');
        
        if (transactions.length === 0) {
            tbody.innerHTML = '<tr><td colspan="7">暂无数据</td></tr>';
            return;
        }
        
        tbody.innerHTML = transactions.map(t => `
            <tr>
                <td>${formatDate(t.transactionDate)}</td>
                <td><span class="type-badge ${t.transactionType}">${t.transactionType === 'income' ? '收入' : '支出'}</span></td>
                <td>${t.categoryName || ''}</td>
                <td class="${t.transactionType === 'income' ? 'income' : 'expense'}">${formatMoney(t.amount)}</td>
                <td>${t.accountName || ''}</td>
                <td>${t.description || ''}</td>
                <td>
                    <button class="btn" onclick="editTransaction(${t.transactionId})">编辑</button>
                    <button class="btn btn-danger" onclick="deleteTransaction(${t.transactionId})">删除</button>
                </td>
            </tr>
        `).join('');
    } else if (result.code === 404 || result.code === 500) {
        const tbody = document.getElementById('transaction-list');
        tbody.innerHTML = '<tr><td colspan="7" style="color: #f44336;">无法加载数据：' + (result.message || '服务器错误') + '</td></tr>';
    }
}

// 编辑交易记录
async function editTransaction(id) {
    const result = await transactionAPI.getById(id);
    if (result.code === 200 && result.data) {
        const t = result.data;
        editingTransactionId = id;
        document.getElementById('modal-title').textContent = '编辑交易记录';
        document.getElementById('transaction-id').value = id;
        document.getElementById('transaction-type').value = t.transactionType;
        document.getElementById('transaction-amount').value = t.amount;
        document.getElementById('transaction-date').value = formatDate(t.transactionDate);
        document.getElementById('transaction-description').value = t.description || '';
        
        await loadCategoriesForSelect();
        await loadAccountsForSelect();
        
        document.getElementById('transaction-category').value = t.categoryId;
        document.getElementById('transaction-account').value = t.accountId;
        
        openModal('transaction-modal');
    }
}

// 删除交易记录
async function deleteTransaction(id) {
    if (confirmAction('确定要删除这条交易记录吗？')) {
        const result = await transactionAPI.delete(id);
        if (result.code === 200) {
            showMessage('删除成功');
            loadTransactions();
            loadOverview();
            loadRecentTransactions();
        } else {
            showMessage('删除失败：' + result.message);
        }
    }
}

// 保存交易记录
async function saveTransaction() {
    const data = {
        accountId: parseInt(document.getElementById('transaction-account').value),
        categoryId: parseInt(document.getElementById('transaction-category').value),
        transactionType: document.getElementById('transaction-type').value,
        amount: parseFloat(document.getElementById('transaction-amount').value),
        transactionDate: document.getElementById('transaction-date').value,
        description: document.getElementById('transaction-description').value
    };
    
    let result;
    if (editingTransactionId) {
        result = await transactionAPI.update(editingTransactionId, data);
    } else {
        result = await transactionAPI.add(data);
    }
    
    if (result.code === 200) {
        showMessage('保存成功');
        closeModal('transaction-modal');
        loadTransactions();
        loadOverview();
        loadRecentTransactions();
    } else {
        showMessage('保存失败：' + result.message);
    }
}

// 加载分类列表
async function loadCategories() {
    const result = await categoryAPI.getList(currentCategoryType);
    
    if (result.code === 200 && result.data) {
        const categories = result.data;
        const container = document.getElementById('category-list');
        
        if (categories.length === 0) {
            container.innerHTML = '<p>暂无分类</p>';
            return;
        }
        
        container.innerHTML = categories.map(c => `
            <div class="category-item" style="border-left: 4px solid ${c.color || '#4CAF50'}">
                <div class="icon">${c.icon || '📁'}</div>
                <div class="name">${c.categoryName}</div>
                ${!c.isDefault ? `
                    <div class="actions">
                        <button class="btn" onclick="editCategory(${c.categoryId})">编辑</button>
                        <button class="btn btn-danger" onclick="deleteCategory(${c.categoryId})">删除</button>
                    </div>
                ` : ''}
            </div>
        `).join('');
    }
}

// 加载分类到下拉框
async function loadCategoriesForSelect() {
    const type = document.getElementById('transaction-type')?.value || 'income';
    const result = await categoryAPI.getList(type);
    
    const select = document.getElementById('transaction-category');
    if (select && result.code === 200 && result.data) {
        select.innerHTML = result.data.map(c => 
            `<option value="${c.categoryId}">${c.icon || ''} ${c.categoryName}</option>`
        ).join('');
    }
}

// 监听交易类型变化，更新分类下拉框
document.addEventListener('DOMContentLoaded', () => {
    const transactionTypeSelect = document.getElementById('transaction-type');
    if (transactionTypeSelect) {
        transactionTypeSelect.addEventListener('change', () => {
            loadCategoriesForSelect();
        });
    }
});

// 编辑分类
async function editCategory(id) {
    const result = await categoryAPI.getList();
    if (result.code === 200 && result.data) {
        const category = result.data.find(c => c.categoryId === id);
        if (category) {
            editingCategoryId = id;
            document.getElementById('category-modal-title').textContent = '编辑分类';
            document.getElementById('category-id').value = id;
            document.getElementById('category-name').value = category.categoryName;
            document.getElementById('category-type').value = category.categoryType;
            document.getElementById('category-icon').value = category.icon || '';
            document.getElementById('category-color').value = category.color || '#4CAF50';
            openModal('category-modal');
        }
    }
}

// 删除分类
async function deleteCategory(id) {
    if (confirmAction('确定要删除这个分类吗？')) {
        const result = await categoryAPI.delete(id);
        if (result.code === 200) {
            showMessage('删除成功');
            loadCategories();
        } else {
            showMessage('删除失败：' + result.message);
        }
    }
}

// 保存分类
async function saveCategory() {
    const data = {
        categoryName: document.getElementById('category-name').value,
        categoryType: document.getElementById('category-type').value,
        icon: document.getElementById('category-icon').value,
        color: document.getElementById('category-color').value
    };
    
    let result;
    if (editingCategoryId) {
        result = await categoryAPI.update(editingCategoryId, data);
    } else {
        result = await categoryAPI.add(data);
    }
    
    if (result.code === 200) {
        showMessage('保存成功');
        closeModal('category-modal');
        loadCategories();
    } else {
        showMessage('保存失败：' + result.message);
    }
}

// 加载账户列表
async function loadAccounts() {
    const result = await accountAPI.getList();
    
    if (result.code === 200 && result.data) {
        const accounts = result.data;
        const container = document.getElementById('account-list');
        
        if (accounts.length === 0) {
            container.innerHTML = '<p>暂无账户</p>';
            return;
        }
        
        container.innerHTML = accounts.map(a => `
            <div class="account-item">
                <div class="name">${a.accountName}</div>
                <div class="type">${a.accountType}</div>
                <div class="balance">${formatMoney(a.balance)}</div>
                <div class="actions">
                    <button class="btn" onclick="editAccount(${a.accountId})">编辑</button>
                    <button class="btn btn-danger" onclick="deleteAccount(${a.accountId})">删除</button>
                </div>
            </div>
        `).join('');
    }
}

// 加载账户到下拉框
async function loadAccountsForSelect() {
    const result = await accountAPI.getList();
    
    const select = document.getElementById('transaction-account');
    if (select && result.code === 200 && result.data) {
        select.innerHTML = result.data.map(a => 
            `<option value="${a.accountId}">${a.accountName} (${a.accountType})</option>`
        ).join('');
    }
}

// 编辑账户
async function editAccount(id) {
    const result = await accountAPI.getList();
    if (result.code === 200 && result.data) {
        const account = result.data.find(a => a.accountId === id);
        if (account) {
            editingAccountId = id;
            document.getElementById('account-modal-title').textContent = '编辑账户';
            document.getElementById('account-id').value = id;
            document.getElementById('account-name').value = account.accountName;
            document.getElementById('account-type').value = account.accountType;
            openModal('account-modal');
        }
    }
}

// 删除账户
async function deleteAccount(id) {
    if (confirmAction('确定要删除这个账户吗？')) {
        const result = await accountAPI.delete(id);
        if (result.code === 200) {
            showMessage('删除成功');
            loadAccounts();
        } else {
            showMessage('删除失败：' + result.message);
        }
    }
}

// 保存账户
async function saveAccount() {
    const data = {
        accountName: document.getElementById('account-name').value,
        accountType: document.getElementById('account-type').value,
        balance: document.getElementById('account-balance')?.value || '0.00'
    };
    
    let result;
    if (editingAccountId) {
        result = await accountAPI.update(editingAccountId, data);
    } else {
        result = await accountAPI.add(data);
    }
    
    if (result.code === 200) {
        showMessage('保存成功');
        closeModal('account-modal');
        loadAccounts();
        loadOverview();
    } else {
        showMessage('保存失败：' + result.message);
    }
}

// 加载报表
async function loadReport() {
    if (typeof reportAPI === 'undefined') {
        console.error('reportAPI 未定义');
        return;
    }
    const startDate = document.getElementById('report-start-date')?.value || '';
    const endDate = document.getElementById('report-end-date')?.value || '';
    
    // 加载收入统计
    const incomeResult = await reportAPI.getIncome(startDate, endDate);
    if (incomeResult.code === 200 && incomeResult.data) {
        const incomeStats = document.getElementById('income-stats');
        incomeStats.innerHTML = '<ul>' + Object.entries(incomeResult.data).map(([name, amount]) => 
            `<li>${name}: ${formatMoney(amount)}</li>`
        ).join('') + '</ul>';
    }
    
    // 加载支出统计
    const expenseResult = await reportAPI.getExpense(startDate, endDate);
    if (expenseResult.code === 200 && expenseResult.data) {
        const expenseStats = document.getElementById('expense-stats');
        expenseStats.innerHTML = '<ul>' + Object.entries(expenseResult.data).map(([name, amount]) => 
            `<li>${name}: ${formatMoney(amount)}</li>`
        ).join('') + '</ul>';
    }
}

