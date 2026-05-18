// utils/README.md
# 微信小程序工具库使用指南

## 📦 工具列表

### 1. 图片处理工具 (image.js)

**功能：** 统一处理图片URL，自动拼接BASE_URL

**使用方法：**

```javascript
// 在页面中导入
import { getImageUrl, getAvatarUrl, getShopLogoUrl } from '../../utils/image.js'

export default {
  methods: {
    // 商品图片
    getProductImage(img) {
      return getImageUrl(img, '/static/images/product-default.png')
    },
    
    // 用户头像
    getUserAvatar(avatar) {
      return getAvatarUrl(avatar, '/static/images/default-avatar.png')
    },
    
    // 商家Logo
    getMerchantLogo(logo) {
      return getShopLogoUrl(logo)
    }
  }
}
```

**在模板中使用：**

```vue
<template>
  <!-- 商品图片 -->
  <image :src="getImageUrl(product.goodsImg)" mode="aspectFill" />
  
  <!-- 用户头像 -->
  <image :src="getAvatarUrl(user.avatar)" mode="aspectFill" />
  
  <!-- 商家Logo -->
  <image :src="getShopLogoUrl(shop.logo)" mode="aspectFill" />
</template>
```

---

### 2. 加载状态管理 (loading.js)

**功能：** 统一管理加载状态，防止多次显示/隐藏冲突

**使用方法：**

```javascript
// 在页面中导入
import { showLoading, hideLoading, showSuccess, showError, showConfirm } from '../../utils/loading.js'

export default {
  methods: {
    // 加载数据
    async loadData() {
      showLoading('加载中...')
      
      try {
        const res = await this.fetchData()
        hideLoading()
        showSuccess('加载成功')
      } catch (err) {
        hideLoading()
        showError('加载失败')
      }
    },
    
    // 删除确认
    async deleteItem(id) {
      const confirmed = await showConfirm('确认删除', '删除后无法恢复，确定要删除吗？')
      
      if (confirmed) {
        showLoading('删除中...')
        // 执行删除操作
        hideLoading()
        showSuccess('删除成功')
      }
    }
  }
}
```

---

### 3. 请求工具增强 (request.js)

**新增功能：** 自动重试机制

**使用方法：**

```javascript
// 普通请求（不重试）
const res = await uni.$request.get('/api/user/info')

// 带重试的请求（服务器错误时自动重试2次）
const res = await uni.$request.retry('/api/user/info', {
  method: 'GET',
  maxRetry: 2,        // 最多重试2次
  retryDelay: 1000    // 重试间隔1秒
})

// POST请求
const res = await uni.$request.post('/api/user/update', {
  name: '张三',
  phone: '13800138000'
})

// PUT请求
const res = await uni.$request.put('/api/user/update', data)

// DELETE请求
const res = await uni.$request.delete('/api/user/delete', { id: 1 })
```

---

## 🔄 迁移指南

### 方式1：渐进式迁移（推荐）

**步骤：**

1. 保留现有代码不变
2. 在新页面中使用新工具
3. 旧页面逐步替换

**示例：**

```javascript
// ❌ 旧代码（仍然可用）
getImageUrl(img) {
  if (!img) return '/static/images/default.png'
  if (img.startsWith('http')) return img
  return BASE_URL + '/api/files/preview/' + img
}

// ✅ 新代码（推荐）
import { getImageUrl } from '../../utils/image.js'

// 直接使用
<image :src="getImageUrl(product.img)" />
```

---

### 方式2：全局注册（可选）

**在 main.js 中注册：**

```javascript
import imageUtils from './utils/image.js'
import loadingUtils from './utils/loading.js'

// 挂载到全局
uni.$image = imageUtils
uni.$loading = loadingUtils

// 在任意页面使用
uni.$image.getImageUrl(img)
uni.$loading.showLoading('加载中...')
```

---

## ⚠️ 注意事项

### 1. 向后兼容

- ✅ 所有现有代码继续正常工作
- ✅ 新工具不影响现有功能
- ✅ 可以逐步迁移，无需一次性修改

### 2. 最佳实践

- 📌 新页面推荐使用新工具
- 📌 旧页面可以保持不变
- 📌 关键功能优先使用新工具
- 📌 测试后再上线

### 3. 性能优化

- 🚀 图片工具减少重复代码
- 🚀 加载工具防止状态冲突
- 🚀 请求工具自动重试提升成功率

---

## 📊 工具对比

| 功能 | 旧方式 | 新工具 | 优势 |
|------|--------|--------|------|
| 图片URL处理 | 每个页面重复代码 | 统一工具函数 | 代码简洁、易维护 |
| 加载状态 | 手动showLoading/hideLoading | 自动计数管理 | 防止状态冲突 |
| 请求重试 | 不支持 | 自动重试 | 提升成功率 |
| 错误提示 | 分散处理 | 统一提示 | 体验一致 |

---

## 🎯 推荐使用场景

### 必须使用新工具的场景：

1. ✅ **新开发的页面** - 直接使用新工具
2. ✅ **图片密集型页面** - 商品列表、订单列表等
3. ✅ **频繁请求的接口** - 需要重试机制的接口
4. ✅ **复杂交互页面** - 需要统一加载状态管理

### 可选使用新工具的场景：

1. 🟡 **已稳定的旧页面** - 可以保持不变
2. 🟡 **简单页面** - 功能单一，代码简单
3. 🟡 **即将废弃的页面** - 无需修改

---

## 📞 技术支持

如有问题，请检查：

1. 是否正确导入工具函数
2. 参数是否正确传递
3. 控制台是否有错误日志
4. Network面板查看请求详情

---

**最后更新：** 2026-05-15  
**版本：** v1.0.0