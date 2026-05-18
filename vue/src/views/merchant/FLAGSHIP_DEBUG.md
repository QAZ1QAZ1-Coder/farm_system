## 旗舰店铺编辑页面 - API调试指南

### 当前状态
- ✅ 页面布局已完善（品牌展示、分类、商品列表）
- ✅ 分类数据已加载（蔬菜、水果、农副产品等）
- ❌ 商品数据显示为0（需要调试）

### 调试步骤

#### 1. 打开浏览器控制台
按 `F12` 或右键 → 检查 → Console

#### 2. 查看初始化日志
应该看到以下输出：
```
=== 页面开始初始化 ===
1. 开始加载商家信息...
2. 商家信息加载完成
3. 开始加载分类数据...
4. 分类数据加载完成
5. 开始加载商品数据...
=== 开始加载商品数据 ===
请求参数: {pageNum: 1, pageSize: 12}
完整响应对象: {...}
响应状态码: 200
响应数据: {...}
最终商品列表长度: XX
最终总商品数: XX
6. 商品数据加载完成
=== 页面初始化完成 ===
```

#### 3. 常见问题排查

**问题1：商品列表为空**
- 检查控制台是否有错误信息
- 查看"响应数据"字段是否为null或空数组
- 确认JWT token是否有效

**问题2：API返回404**
- 检查后端服务是否启动（端口9090）
- 确认API路径：`/api/merchant/goods/selectByMerchant`
- 检查MerchantGoodsController是否存在

**问题3：分类显示但数量为0**
- 说明分类API正常工作
- 问题出在商品API或数据处理逻辑

### API端点清单

| 功能 | 方法 | 路径 | 参数 |
|------|------|------|------|
| 获取商家信息 | GET | `/api/merchant/info` | JWT token中的userId |
| 获取分类列表 | GET | `/api/merchant/category/selectAll` | 无参数 |
| 获取商品列表 | GET | `/api/merchant/goods/selectByMerchant` | pageNum, pageSize, categoryId, sortBy |
| 更新商家信息 | PUT | `/api/merchant/info` | 完整的商家对象 |
| 更新商品信息 | PUT | `/api/merchant/goods/update` | 完整的商品对象 |

### 数据格式要求

**商品对象示例**：
```json
{
  "id": 5,
  "merchantId": 2,
  "name": "番茄",
  "img": "蔬菜/番茄.jpg",
  "descr": "自然成熟",
  "price": 4.50,
  "unit": "斤",
  "store": 100,
  "categoryId": 1,
  "status": "ON_SALE",
  "sold": 2,
  "categoryName": "蔬菜"
}
```

**分页响应示例**：
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "records": [...],
    "total": 50,
    "pages": 5,
    "pageNum": 1,
    "pageSize": 12
  }
}
```

### 下一步操作

如果仍然无法获取商品数据：
1. **查看浏览器Network标签**
   - 刷新页面
   - 点击"Network"标签
   - 找到`selectByMerchant`请求
   - 查看Response内容
   
2. **手动测试API**
   在浏览器地址栏输入：
   ```
   http://localhost:9090/api/merchant/goods/selectByMerchant?pageNum=1&pageSize=12
   ```
   
3. **检查后端日志**
   查看Spring Boot控制台输出，确认是否有异常信息

### 预期结果

修复后应该看到：
- 分类下方显示正确的商品数量（如"蔬菜 15件"）
- 商品网格显示12个商品卡片
- 每个商品包含图片、名称、价格、库存、销量等信息
- 支持点击编辑、上下架等操作