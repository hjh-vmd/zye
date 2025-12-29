# API配置说明

## 问题解决

如果遇到404错误，说明后端服务器未运行或API路径配置不正确。

## 解决方案

### 方案一：启动后端服务器（推荐）

1. **确保已安装并启动Tomcat**
   - 下载并安装Apache Tomcat
   - 启动Tomcat服务器（默认端口8080）

2. **部署项目到Tomcat**
   - 将整个项目编译打包
   - 将 `webapp` 目录部署到Tomcat的 `webapps/finance-management` 目录
   - 或者将项目打包成WAR文件部署

3. **访问系统**
   - 通过Tomcat访问：`http://localhost:8080/finance-management/index.html`

### 方案二：修改API路径配置

如果后端部署在不同的路径，需要修改 `webapp/js/api.js` 文件：

```javascript
// 修改这一行
const API_BASE_URL = window.location.origin + '/你的部署路径/api';
```

例如：
- 如果直接部署在根目录：`const API_BASE_URL = window.location.origin + '/api';`
- 如果部署在 `/finance` 路径：`const API_BASE_URL = window.location.origin + '/finance/api';`

### 方案三：使用代理（开发环境）

如果使用Live Server等开发服务器，可以配置代理：

1. **使用Vite代理**（如果使用Vite）
   在 `vite.config.js` 中配置：
   ```javascript
   export default {
     server: {
       proxy: {
         '/api': {
           target: 'http://localhost:8080/finance-management',
           changeOrigin: true
         }
       }
     }
   }
   ```

2. **使用Webpack代理**（如果使用Webpack）
   在 `webpack.config.js` 中配置代理

3. **使用浏览器扩展**
   - 安装CORS扩展（仅用于开发）
   - 或使用代理工具如Charles、Fiddler

## 当前API路径配置

默认配置：`/finance-management/api`

这意味着：
- 如果项目部署在 `http://localhost:8080/finance-management/`
- 那么API路径就是 `http://localhost:8080/finance-management/api/`

## 测试API连接

打开浏览器控制台（F12），查看：
1. Network标签页 - 查看API请求的完整URL
2. Console标签页 - 查看错误信息

如果看到404错误，说明：
- 后端服务器未运行
- 或者API路径配置不正确

## 快速检查清单

- [ ] Tomcat服务器已启动
- [ ] 项目已正确部署到Tomcat
- [ ] 数据库已创建并配置
- [ ] MySQL驱动jar包已添加
- [ ] API路径配置正确
- [ ] 浏览器控制台没有CORS错误

## 常见错误

### 错误1：404 Not Found
**原因**：后端服务器未运行或路径不正确  
**解决**：启动Tomcat并确保项目正确部署

### 错误2：CORS错误
**原因**：跨域请求被阻止  
**解决**：确保前后端在同一域名下，或配置CORS

### 错误3：返回HTML而不是JSON
**原因**：请求到了404错误页面  
**解决**：检查API路径配置，确保后端Servlet正确映射

## 联系支持

如果问题仍未解决，请检查：
1. 后端日志文件
2. Tomcat日志
3. 浏览器控制台错误信息

