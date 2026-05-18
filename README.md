<div align="center">

# 🌾 禾作计划

### 农产品生鲜电商平台

**连接优质农场与千万家庭，让新鲜变得简单**

[![Vue](https://img.shields.io/badge/Vue-3.5-4FC08D?style=flat-square&logo=vue.js&logoColor=white)](https://vuejs.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.0-6DB33F?style=flat-square&logo=spring&logoColor=white)](https://spring.io/projects/spring-boot)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=flat-square&logo=mysql&logoColor=white)](https://www.mysql.com/)
[![License](https://img.shields.io/badge/License-MIT-green?style=flat-square)](LICENSE)

[在线演示](#) · [快速开始](#-快速开始) · [功能特性](#-功能模块) · [技术架构](#-技术栈)

</div>

---

## 📖 项目简介

**禾作计划**是一个全栈农产品生鲜电商平台，致力于连接优质农场与千万家庭，提供高品质、可溯源的新鲜食材。平台采用前后端分离架构，支持多端应用，实现用户在线购物、商家入驻销售、管理员运营管理的完整商业闭环。

### 🎯 解决的问题

- **农产品流通效率低**：传统农产品销售渠道冗长，农民利润低，消费者价格高
- **食品安全溯源难**：消费者难以了解农产品的来源、生产过程和质量保障
- **商家入驻门槛高**：传统电商平台入驻费用高，中小农户难以承受
- **用户体验分散**：缺乏专业的农产品电商平台，用户体验参差不齐

### 🌐 多端应用

| 端 | 技术栈 | 说明 |
|---|--------|------|
| Web 用户端 | Vue 3 + Element Plus | 用户浏览、购买商品 |
| Web 商家后台 | Vue 3 + Element Plus | 商家商品、订单管理 |
| Web 管理员后台 | Vue 3 + Element Plus | 平台审核、运营管理 |
| 微信小程序 | 原生开发 | 移动端购物体验 |
| 后端服务 | Spring Boot + MySQL | API 服务、业务逻辑 |

---

## 📸 项目预览

### 用户端

<table>
  <tr>
    <td align="center"><b>首页</b></td>
    <td align="center"><b>商品详情</b></td>
  </tr>
  <tr>
    <td><img src="https://via.placeholder.com/400x250/4a6544/FFFFFF?text=用户首页" alt="首页"/></td>
    <td><img src="https://via.placeholder.com/400x250/4a6544/FFFFFF?text=商品详情" alt="商品详情"/></td>
  </tr>
  <tr>
    <td align="center"><b>购物车</b></td>
    <td align="center"><b>订单管理</b></td>
  </tr>
  <tr>
    <td><img src="https://via.placeholder.com/400x250/4a6544/FFFFFF?text=购物车" alt="购物车"/></td>
    <td><img src="https://via.placeholder.com/400x250/4a6544/FFFFFF?text=订单管理" alt="订单管理"/></td>
  </tr>
</table>

### 商家端

<table>
  <tr>
    <td align="center"><b>商家后台首页</b></td>
    <td align="center"><b>商品管理</b></td>
  </tr>
  <tr>
    <td><img src="https://via.placeholder.com/400x250/2d4a28/FFFFFF?text=商家后台首页" alt="商家后台首页"/></td>
    <td><img src="https://via.placeholder.com/400x250/2d4a28/FFFFFF?text=商品管理" alt="商品管理"/></td>
  </tr>
</table>

### 管理员端

<table>
  <tr>
    <td align="center"><b>管理员后台</b></td>
    <td align="center"><b>商家审核</b></td>
  </tr>
  <tr>
    <td><img src="https://via.placeholder.com/400x250/154212/FFFFFF?text=管理员后台" alt="管理员后台"/></td>
    <td><img src="https://via.placeholder.com/400x250/154212/FFFFFF?text=商家审核" alt="商家审核"/></td>
  </tr>
</table>

### 微信小程序

<table>
  <tr>
    <td align="center"><b>小程序首页</b></td>
    <td align="center"><b>商品列表</b></td>
  </tr>
  <tr>
    <td><img src="https://via.placeholder.com/200x350/4a6544/FFFFFF?text=小程序首页" alt="小程序首页"/></td>
    <td><img src="https://via.placeholder.com/200x350/4a6544/FFFFFF?text=商品列表" alt="商品列表"/></td>
  </tr>
</table>

---

## 🛠 技术栈

### 前端技术

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue 3 | 3.5+ | 渐进式 JavaScript 框架 |
| Vite | 7.x | 下一代前端构建工具 |
| Element Plus | 2.x | Vue 3 组件库 |
| Pinia | 3.x | Vue 状态管理 |
| Vue Router | 4.x | Vue 路由管理 |
| Axios | 1.x | HTTP 请求库 |
| Tailwind CSS | 3.x | 原子化 CSS 框架 |

### 后端技术

| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 3.0+ | Java Web 框架 |
| Spring Security | 6.x | 安全框架 |
| JWT | 0.11+ | JSON Web Token |
| MyBatis Plus | 3.5+ | ORM 框架 |
| MySQL | 8.0+ | 关系型数据库 |
| Redis | 7.x | 缓存数据库 |

### 小程序

| 技术 | 说明 |
|------|------|
| 微信小程序原生 | 移动端应用 |

### 其他服务

| 服务 | 用途 |
|------|------|
| 腾讯地图 API | 地理位置服务 |
| QQ 邮箱 SMTP | 邮件通知服务 |
| 内网穿透 | 本地开发外网访问 |

---

## 📁 项目结构

```
farm_system/
├── vue/                        # 前端项目
│   ├── src/
│   │   ├── views/
│   │   │   ├── manager/        # 用户端页面
│   │   │   ├── merchant/       # 商家端页面
│   │   │   └── User/           # 用户相关页面
│   │   ├── components/         # 公共组件
│   │   ├── router/             # 路由配置
│   │   ├── store/              # 状态管理
│   │   ├── utils/              # 工具函数
│   │   └── api/                # API 接口
│   ├── public/                 # 静态资源
│   └── package.json
│
├── springboot/                 # 后端项目
│   ├── src/main/java/com/example/
│   │   ├── controller/         # 控制器层
│   │   ├── service/            # 业务逻辑层
│   │   ├── mapper/             # 数据访问层
│   │   ├── entity/             # 实体类
│   │   ├── config/             # 配置类
│   │   ├── common/             # 公共模块
│   │   ├── exception/          # 异常处理
│   │   └── interceptor/        # 拦截器
│   ├── src/main/resources/
│   │   ├── application.yml     # 配置文件
│   │   └── mapper/             # MyBatis XML
│   └── pom.xml
│
├── farm_system_weixin/         # 微信小程序
│   ├── pages/                  # 页面
│   ├── components/             # 组件
│   ├── utils/                  # 工具函数
│   ├── static/                 # 静态资源
│   ├── pages.json              # 页面配置
│   └── manifest.json           # 应用配置
│
├── files/                      # 文件存储
│   ├── avatars/                # 用户头像
│   └── img/                    # 商品图片
│
└── sql/                        # 数据库脚本
    └── farm_system.sql
```

---

## 🎯 功能模块

### 👤 用户端功能

| 模块 | 功能 |
|------|------|
| **用户认证** | 注册登录、密码找回、微信授权登录 |
| **商品浏览** | 首页推荐、分类浏览、商品搜索、旗舰店 |
| **商品详情** | 商品信息、规格选择、用户评价、加入购物车 |
| **购物车** | 商品管理、数量调整、批量结算 |
| **订单管理** | 创建订单、订单列表、订单详情、订单状态 |
| **支付功能** | 在线支付、支付状态查询 |
| **收货地址** | 地址管理、默认地址、地图定位 |
| **消息中心** | 系统通知、订单消息、商家消息 |
| **商品评价** | 评价商品、追评、评价列表 |
| **个人中心** | 个人信息、头像上传、密码修改 |
| **收藏关注** | 商品收藏、店铺关注、浏览记录 |

### 🏪 商家端功能

| 模块 | 功能 |
|------|------|
| **商家入驻** | 资质提交、店铺信息、审核状态 |
| **商品管理** | 商品发布、商品编辑、上下架、库存管理 |
| **订单管理** | 订单处理、发货管理、退款处理 |
| **店铺管理** | 店铺信息、店铺装修、分类管理 |
| **数据统计** | 销售数据、订单统计、商品分析 |
| **消息通知** | 订单消息、系统通知、用户咨询 |
| **会员功能** | 会员等级、会员权益 |
| **财务管理** | 收益统计、提现管理 |

### 👨‍💼 管理员功能

| 模块 | 功能 |
|------|------|
| **用户管理** | 用户列表、用户详情、用户封禁 |
| **商家审核** | 商家入驻审核、资质审核、店铺审核 |
| **商品审核** | 商品上架审核、违规商品处理 |
| **订单管理** | 订单查询、异常订单处理 |
| **平台公告** | 公告发布、公告管理 |
| **财务统计** | 平台收益、交易统计、财务报表 |
| **封禁管理** | 用户封禁、商家封禁、申诉处理 |
| **消息中心** | 系统消息、用户反馈 |
| **分类管理** | 商品分类、分类维护 |
| **数据看板** | 平台数据、用户增长、交易趋势 |

---

## 💾 核心数据表

| 表名 | 说明 |
|------|------|
| `user` | 用户信息表 |
| `merchant` | 商家信息表 |
| `goods` | 商品信息表 |
| `orders` | 订单信息表 |
| `cart` | 购物车表 |
| `message` | 消息通知表 |
| `appeal` | 申诉记录表 |
| `comment` | 商品评价表 |
| `address` | 收货地址表 |
| `category` | 商品分类表 |
| `notice` | 平台公告表 |

---

## 🔌 核心接口示例

### 用户认证

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/user/login` | POST | 用户登录 |
| `/api/user/register` | POST | 用户注册 |
| `/api/user/currentUser` | GET | 获取当前用户 |

### 商品相关

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/goods/selectPage` | GET | 商品列表（分页） |
| `/api/goods/selectById/{id}` | GET | 商品详情 |
| `/api/goods/byMerchant/{merchantId}` | GET | 商家商品列表 |

### 购物车

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/cart/add` | POST | 加入购物车 |
| `/api/cart/selectByUserId` | GET | 购物车列表 |
| `/api/cart/delete/{id}` | DELETE | 删除购物车商品 |

### 订单管理

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/orders/add` | POST | 创建订单 |
| `/api/orders/selectPage` | GET | 订单列表 |
| `/api/orders/update` | PUT | 更新订单状态 |

---

## 🚀 快速开始

### 环境要求

| 环境 | 版本要求 |
|------|----------|
| Node.js | 18.x+ |
| JDK | 17+ |
| MySQL | 8.0+ |
| Redis | 7.x+ |
| Maven | 3.8+ |

### 后端启动

```bash
# 1. 克隆项目
git clone https://github.com/your-username/farm_system.git
cd farm_system

# 2. 导入数据库
mysql -u root -p < sql/farm_system.sql

# 3. 修改配置
cd springboot
# 编辑 src/main/resources/application.yml
# 配置数据库连接、Redis、JWT密钥等

# 4. 启动后端
mvn clean install
mvn spring-boot:run
```

### 前端启动

```bash
# 1. 进入前端目录
cd vue

# 2. 安装依赖
npm install

# 3. 配置环境变量
# 编辑 .env.development 配置后端地址

# 4. 启动开发服务器
npm run dev
```

### 小程序启动

```bash
# 1. 打开微信开发者工具

# 2. 导入项目 farm_system_weixin

# 3. 配置 AppID

# 4. 编译运行
```

---

## 🔑 测试账号

| 角色 | 账号 | 密码 | 说明 |
|------|------|------|------|
| 管理员 | admin | admin123 | 平台管理员 |
| 商家 | merchant | merchant123 | 测试商家 |
| 用户 | user | user123 | 测试用户 |

> ⚠️ 生产环境请修改默认密码

---

## ✨ 项目亮点

### 🏗️ 架构设计

- **前后端分离**：采用 RESTful API 设计，前后端独立部署
- **多端统一**：Web、小程序共用后端 API，降低维护成本
- **模块化设计**：功能模块清晰划分，便于扩展和维护

### 🔐 安全机制

- **JWT 认证**：无状态身份验证，支持多端登录
- **RBAC 权限**：基于角色的访问控制，精细化权限管理
- **数据加密**：敏感信息加密存储，保障数据安全

### 📊 业务特性

- **商家审核机制**：严格的商家入驻审核流程，保障平台质量
- **消息中心系统**：实时消息推送，提升用户粘性
- **订单状态机**：完善的订单状态流转，支持退款、售后
- **响应式设计**：PC、平板、手机多端适配

### 🎨 用户体验

- **现代化 UI**：采用 Element Plus 组件库，界面美观
- **流畅交互**：优化的加载策略，提升用户体验
- **地图定位**：集成腾讯地图，精准收货地址

---

## 📈 后续规划

- [ ] **优惠券系统**：满减、折扣、新人优惠券
- [ ] **Docker 部署**：容器化部署，一键启动
- [ ] **AI 推荐**：基于用户行为的智能推荐
- [ ] **数据可视化**：ECharts 数据大屏
- [ ] **物流跟踪**：对接第三方物流 API
- [ ] **支付集成**：微信支付、支付宝支付
- [ ] **秒杀活动**：限时秒杀、拼团功能
- [ ] **直播带货**：集成直播功能

---

## 🤝 贡献指南

欢迎提交 Issue 和 Pull Request！

1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 提交 Pull Request

---

## 📄 许可证

本项目基于 [MIT License](LICENSE) 开源协议。

---

## 📞 联系方式

- 项目主页：[GitHub](https://github.com/your-username/farm_system)
- 问题反馈：[Issues](https://github.com/your-username/farm_system/issues)
- 邮箱：contact@example.com

---

<div align="center">

**⭐ 如果这个项目对你有帮助，请给一个 Star 支持一下！**

Made with ❤️ by 禾作计划团队

</div>
