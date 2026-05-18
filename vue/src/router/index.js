import {createRouter, createWebHistory} from 'vue-router'
import { ElMessage } from 'element-plus';

/**
 * 路由权限控制说明：
 * 
 * meta 字段说明：
 * - requiresAuth: 仅需登录认证，不限制角色
 * - requiresAdmin: 仅限管理员（ADMIN角色），配合 roles: ['ADMIN'] 使用
 * - requiresMerchant: 仅限商家（MERCHANT角色），配合 roles: ['MERCHANT'] 使用
 * - requiresUser: 需要特定角色访问，通过 roles 数组指定允许的角色白名单
 *   - 默认 roles: ['USER']（仅普通用户）
 *   - roles: ['USER', 'ADMIN'] 表示普通用户和管理员都可访问
 *   - 注意：requiresUser 名称不代表"仅限用户"，而是"需要角色验证"
 * 
 * 权限检查优先级：requiresMerchant > requiresAdmin > requiresUser > requiresAuth
 */

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) {
      return new Promise((resolve) => {
        setTimeout(() => {
          resolve(savedPosition)
        }, 300)
      })
    } else {
      return new Promise((resolve) => {
        setTimeout(() => {
          const pageContent = document.querySelector('.page-content')
          if (pageContent) {
            pageContent.scrollTo({ top: 0, behavior: 'smooth' })
          }
          resolve({ top: 0 })
        }, 0)
      })
    }
  },
  routes: [
    {
      path: '/',
      component: () => import('@/views/Manager.vue'),
      redirect: '/home',
      children: [
        { path: 'person', component: () => import('@/views/manager/Person.vue'), meta: { requiresAuth: true }},
        { path: 'password', component: () => import('@/views/manager/Password.vue'), meta: { requiresAuth: true }},
        { path: 'home', component: () => import('@/views/manager/Home.vue')},
        { path: 'admin', component: () => import('@/views/admin/Admin.vue'), meta: { requiresAdmin: true, roles: ['ADMIN'] }},
        { path: 'notice', component: () => import('@/views/manager/Notice.vue')},
        { path: 'category', component: () => import('@/views/manager/Category.vue')},
        { path: 'goods', component: () => import('@/views/manager/Goods.vue')},
        { path: 'goodsStock', component: () => import('@/views/manager/GoodsStock.vue'), meta: { requiresAdmin: true, roles: ['ADMIN'] }},
        { path: 'buy', component: () => import('@/views/manager/Buy.vue')},
        { path: 'goodsDetail', component: () => import('@/views/manager/GoodsDetail.vue')},
        { path: 'orders', component: () => import('@/views/manager/Orders.vue'), meta: { requiresAuth: true }},
        { path: 'orderDetail', component: () => import('@/views/manager/OrderDetail.vue'), meta: { requiresAuth: true }},
        { path: 'cart', component: () => import('@/views/manager/Cart.vue'), meta: { requiresUser: true, roles: ['USER', 'ADMIN'] }},
        { path: 'settle', component: () => import('@/views/manager/Settle.vue'), meta: { requiresUser: true, roles: ['USER', 'ADMIN'] }},
        { path: 'refund', component: () => import('@/views/manager/Refund.vue'), meta: { requiresAuth: true }},
        { 
          path: 'comment',
          component: () => import('@/views/manager/Comment.vue'),
          meta: { requiresAdmin: true, roles: ['ADMIN'] }
        },
        { 
          path: 'userComment',
          component: () => import('@/views/manager/UserComment.vue'),
          meta: { requiresUser: true, roles: ['USER', 'ADMIN'] }
        },
        { 
          path: 'security',
          component: () => import('@/views/manager/Security.vue'),
          meta: { requiresUser: true, roles: ['USER', 'ADMIN'] }
        },
        { 
          path: 'editProfile',
          component: () => import('@/views/manager/EditProfile.vue'),
          meta: { requiresUser: true, roles: ['USER', 'ADMIN'] }
        },
        { path: 'commentList', component: () => import('@/views/manager/CommentList.vue'), meta: { requiresAuth: true }},
        { path: 'commentPublish', component: () => import('@/views/manager/CommentPublish.vue'), meta: { requiresUser: true, roles: ['USER', 'ADMIN'] }},
        { path: 'goodsComment', component: () => import('@/views/manager/GoodsComment.vue'), meta: { requiresAuth: true }},
        // 普通用户地址管理
        {
          path: 'user', component: () => import('@/views/manager/User.vue'),
          meta: { requiresUser: true, roles: ['USER'] }
        },
        {
          path: 'address', component: () => import('@/views/manager/Address.vue'),
          meta: { requiresUser: true,roles: ['USER'] }
        },
        // 管理员用户地址管理
        { path: 'adminAddress', component: () => import('@/views/admin/AdminAddress.vue'),
          meta: { requiresAdmin: true,roles: ['ADMIN'] }
        },
        // 收藏页面
        {
          path: 'favorite', component: () => import('@/views/manager/Favorite.vue'),
          meta: { requiresUser: true,roles: ['USER'] }
        },
        // 关注店铺页面
        {
          path: 'followed-shops', component: () => import('@/views/manager/FollowedShops.vue'),
          meta: { requiresUser: true, roles: ['USER'] }
        },
        // 用户公告查看页面（公开，无需登录）
        {
          path: 'user-notice', component: () => import('@/views/manager/UserNotice.vue')
        },
        // 用户消息中心
        {
          path: 'user-messages', component: () => import('@/views/User/MessageCenter.vue'),
          meta: { requiresUser: true, roles: ['USER', 'ADMIN'] }
        },
      ]
    },
    // 管理员独立路由
    {
      path: '/admin',
      component: () => import('@/views/Manager.vue'),
      meta: { requiresAdmin: true, roles: ['ADMIN'] },
      children: [
        { path: 'home', component: () => import('@/views/admin/AdminHome.vue'), meta: { requiresAdmin: true, roles: ['ADMIN'] }},
        { path: 'address', component: () => import('@/views/admin/AdminAddress.vue'), meta: { requiresAdmin: true, roles: ['ADMIN'] }},
        { path: 'admin', component: () => import('@/views/admin/Admin.vue'), meta: { requiresAdmin: true, roles: ['ADMIN'] }},
        { path: 'orders', component: () => import('@/views/admin/AdminOrders.vue'), meta: { requiresAdmin: true, roles: ['ADMIN'] }},
        { path: 'orderDetail', component: () => import('@/views/manager/OrderDetail.vue'), meta: { requiresAdmin: true, roles: ['ADMIN'] }},
        { path: 'category', component: () => import('@/views/admin/AdminCategory.vue'), meta: { requiresAdmin: true, roles: ['ADMIN'] }},
        { path: 'goods', component: () => import('@/views/admin/AdminGoods.vue'), meta: { requiresAdmin: true, roles: ['ADMIN'] }},
        { path: 'merchant', component: () => import('@/views/admin/AdminMerchant.vue'), meta: { requiresAdmin: true, roles: ['ADMIN'] }},
        { path: 'merchant/detail/:id', component: () => import('@/views/admin/AdminMerchantDetail.vue'), meta: { requiresAdmin: true, roles: ['ADMIN'] }},
        { path: 'notice', component: () => import('@/views/admin/AdminNotice.vue'), meta: { requiresAdmin: true, roles: ['ADMIN'] }},
        { path: 'comment', component: () => import('@/views/manager/Comment.vue'), meta: { requiresAdmin: true, roles: ['ADMIN'] }},
        { path: 'user', component: () => import('@/views/admin/AdminUser.vue'), meta: { requiresAdmin: true, roles: ['ADMIN'] }},
        { path: 'appeal', component: () => import('@/views/admin/AdminAppeal.vue'), meta: { requiresAdmin: true, roles: ['ADMIN'] }},
        { path: 'profile', component: () => import('@/views/admin/AdminProfile.vue'), meta: { requiresAdmin: true, roles: ['ADMIN'] }},
        { path: 'financial', component: () => import('@/views/admin/AdminFinancial.vue'), meta: { requiresAdmin: true, roles: ['ADMIN'] }},
        // 管理员消息中心
        { path: 'messages', component: () => import('@/views/admin/AdminMessageCenter.vue'), meta: { requiresAdmin: true, roles: ['ADMIN'] }}
      ]
    },
    { path: '/login', component: () => import('@/views/Login.vue')},
    { path: '/register', component: () => import('@/views/Register.vue')},
    { path: '/admin-login', component: () => import('@/views/AdminLogin.vue')},
    // 商家路由
    { path: '/merchant-login', component: () => import('@/views/MerchantLogin.vue')},
    { path: '/merchant-register', component: () => import('@/views/MerchantRegister.vue')},
    {
      path: '/merchant',
      component: () => import('@/views/Manager.vue'),
      meta: { requiresMerchant: true, roles: ['MERCHANT'] },
      children: [
        { path: 'home', component: () => import('@/views/merchant/MerchantHome.vue'), meta: { requiresMerchant: true, roles: ['MERCHANT'] }},
        { path: 'goods', component: () => import('@/views/merchant/MerchantGoods.vue'), meta: { requiresMerchant: true, roles: ['MERCHANT'] }},
        { path: 'category', component: () => import('@/views/merchant/MerchantCategory.vue'), meta: { requiresMerchant: true, roles: ['MERCHANT'] }},
        { path: 'orders', component: () => import('@/views/merchant/MerchantOrders.vue'), meta: { requiresMerchant: true, roles: ['MERCHANT'] }},
        { path: 'orders/detail/:id', component: () => import('@/views/merchant/MerchantOrderDetail.vue'), meta: { requiresMerchant: true, roles: ['MERCHANT'] }},
        { path: 'stock', component: () => import('@/views/merchant/MerchantGoodsStock.vue'), meta: { requiresMerchant: true, roles: ['MERCHANT'] }},
        { path: 'inventory-warning', component: () => import('@/views/merchant/MerchantInventoryWarning.vue'), meta: { requiresMerchant: true, roles: ['MERCHANT'] }},
        { path: 'shop', component: () => import('@/views/merchant/MerchantShop.vue'), meta: { requiresMerchant: true, roles: ['MERCHANT'] }},
        { path: 'flagship', component: () => import('@/views/merchant/MerchantFlagship.vue'), meta: { requiresMerchant: true, roles: ['MERCHANT'] }},
        { path: 'financial', component: () => import('@/views/merchant/MerchantFinancial.vue'), meta: { requiresMerchant: true, roles: ['MERCHANT'] }},
        { path: 'notice', component: () => import('@/views/merchant/MerchantNotice.vue'), meta: { requiresMerchant: true, roles: ['MERCHANT'] }},
        { path: 'comments', component: () => import('@/views/merchant/MerchantCommentManagement.vue'), meta: { requiresMerchant: true, roles: ['MERCHANT'] }},
        { path: 'vip', component: () => import('@/views/merchant/MerchantVip.vue'), meta: { requiresMerchant: true, roles: ['MERCHANT'] }},
        // 商家消息中心
        { path: 'messages', component: () => import('@/views/merchant/MerchantMessageCenter.vue'), meta: { requiresMerchant: true, roles: ['MERCHANT'] }}
      ]
    },
    // 用户版本的旗舰店页面
    { path: '/flagship/:merchantId?', component: () => import('@/views/UserFlagship.vue')},
    // 404 页面 - 必须放在最后
    { path: '/:pathMatch(.*)*', component: () => import('@/views/NotFound.vue') }
  ]
})

// 添加路由守卫
router.beforeEach((to, from, next) => {
  try {
    const userStr = localStorage.getItem('system-user');
    const merchantStr = localStorage.getItem('system-merchant');
    
    let user = {};
    let merchant = {};
    
    try { user = userStr ? JSON.parse(userStr) : {}; } catch (e) { user = {}; }
    try { merchant = merchantStr ? JSON.parse(merchantStr) : {}; } catch (e) { merchant = {}; }

    // 商家路由检查
    if (to.meta.requiresMerchant) {
      if (!merchant.id) {
        ElMessage.warning('登录已过期，请重新登录');
        next('/merchant-login');
        return;
      }
      
      if (!merchant.role || merchant.role.toUpperCase() !== 'MERCHANT') {
        ElMessage.error('无权限访问');
        next('/merchant-login');
        return;
      }
      
      next();
      return;
    }

    // 管理员路由检查
    if (to.meta.requiresAdmin) {
      if (!user.id) {
        ElMessage.warning('登录已过期，请重新登录');
        next('/login');
        return;
      }
      
      if (!user.role || user.role.toUpperCase() !== 'ADMIN') {
        ElMessage.error('无权限访问');
        next('/home');
        return;
      }
      
      next();
      return;
    }

    // 普通用户路由检查
    if (to.meta.requiresUser) {
      if (!user.id) {
        ElMessage.warning('登录已过期，请重新登录');
        next('/login');
        return;
      }
      
      const allowedRoles = to.meta.roles || ['USER'];
      const userRole = user.role ? user.role.toUpperCase() : '';
      
      if (!allowedRoles.map(r => r.toUpperCase()).includes(userRole)) {
        ElMessage.error('无权限访问');
        next('/home');
        return;
      }
      
      next();
      return;
    }

    // 通用认证检查
    if (to.meta.requiresAuth && !user.id && !merchant.id) {
      ElMessage.warning('登录已过期，请重新登录');
      next('/login');
      return;
    }

    // 管理员/商家访问用户首页时重定向到对应后台
    if (to.path === '/home' || to.path === '/') {
      if (user.role && user.role.toUpperCase() === 'ADMIN') {
        next('/admin/home');
        return;
      }
      if (merchant.role && merchant.role.toUpperCase() === 'MERCHANT') {
        next('/merchant/home');
        return;
      }
    }

    next();
  } catch (e) {
    console.error('路由守卫错误:', e);
    ElMessage.error('系统错误，请重试');
    next('/home');
  }
});

router.afterEach((to, from) => {
  if (!from || to.path !== from.path) {
    setTimeout(() => {
      const pageContent = document.querySelector('.page-content')
      if (pageContent) {
        pageContent.scrollTo({
          top: 0,
          behavior: 'smooth'
        })
      } else {
        window.scrollTo({
          top: 0,
          behavior: 'smooth'
        })
      }
    }, 0)
  }
})

export default router