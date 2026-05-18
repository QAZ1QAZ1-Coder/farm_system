<template>
  <aside class="side-nav" :class="{ 'is-open': !collapsed }">
    <nav class="side-nav-menu">
      <router-link
        v-for="item in menuItems"
        :key="item.path"
        :to="item.path"
        :class="['side-nav-item', { active: isActive(item.path) }]"
        @click="handleNavClick"
      >
        <span class="material-symbols-outlined">{{ item.icon }}</span>
        <span>{{ item.name }}</span>
      </router-link>
    </nav>
    <div class="side-nav-footer">
      <div class="merchant-info">
        <img :src="merchantAvatar" alt="商家头像" class="merchant-avatar">
        <div class="merchant-details">
          <div class="merchant-name">{{ merchant.shopName || '商家' }}</div>
          <div class="merchant-level">Lv.{{ merchant.level || 1 }}</div>
        </div>
      </div>
      <button class="logout-button" @click="logout">
        <span class="material-symbols-outlined">logout</span>
        <span>退出登录</span>
      </button>
    </div>
  </aside>
</template>

<script setup>
import { computed, inject } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getAvatarUrl } from '@/utils/image'

const props = defineProps({
  collapsed: {
    type: Boolean,
    default: true
  }
})

const emit = defineEmits(['toggle'])

const route = useRoute()
const router = useRouter()

const isMobile = inject('isMobile', { value: false })

const merchant = computed(() => {
  return JSON.parse(localStorage.getItem('system-merchant') || '{}')
})

const menuItems = computed(() => {
  return [
    { path: '/merchant/home', name: '首页', icon: 'dashboard' },
    { path: '/merchant/flagship', name: '旗舰店编辑', icon: 'storefront' },
    { path: '/merchant/goods', name: '商品管理', icon: 'inventory_2' },
    { path: '/merchant/category', name: '分类管理', icon: 'category' },
    { path: '/merchant/stock', name: '进货管理', icon: 'inventory' },
    { path: '/merchant/inventory-warning', name: '库存预警', icon: 'warning' },
    { path: '/merchant/orders', name: '订单管理', icon: 'receipt_long' },
    { path: '/merchant/financial', name: '资金管理', icon: 'account_balance' },
    { path: '/merchant/shop', name: '店铺信息', icon: 'store' },
    { path: '/merchant/notice', name: '公告管理', icon: 'campaign' },
    { path: '/merchant/comments', name: '评论管理', icon: 'forum' },
    { path: '/merchant/vip', name: '会员中心', icon: 'workspace_premium' },
    { path: '/merchant/messages', name: '消息中心', icon: 'notifications' }
  ]
})

const isActive = (path) => {
  return route.path === path || route.path.startsWith(path + '/')
}

const handleNavClick = () => {
  if (isMobile.value) {
    emit('toggle')
  }
}

const merchantAvatar = computed(() => {
  if (!merchant.value.logo) {
    return 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
  }
  return getAvatarUrl(merchant.value.logo)
})

const logout = () => {
  ElMessage.success('退出成功')
  localStorage.removeItem('system-merchant')
  router.push('/merchant-login')
}
</script>

<style scoped>
.side-nav {
  display: flex;
  flex-direction: column;
  width: 220px;
  min-width: 220px;
  height: 100vh;
  background: #ffffff;
  border-right: 1px solid #eef2ee;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.04);
  position: fixed;
  left: 0;
  top: 0;
  bottom: 0;
  flex-shrink: 0;
  z-index: 999;
}

.side-nav-menu {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 24px 12px;
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
}

.side-nav-menu::-webkit-scrollbar {
  width: 4px;
}

.side-nav-menu::-webkit-scrollbar-track {
  background: transparent;
}

.side-nav-menu::-webkit-scrollbar-thumb {
  background: #e5e7eb;
  border-radius: 2px;
}

.side-nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  color: #374151;
  text-decoration: none;
  border-radius: 12px;
  font-weight: 500;
  font-size: 14px;
  transition: all 0.2s ease;
  cursor: pointer;
  white-space: nowrap;
}

.side-nav-item:hover {
  background: rgba(15, 92, 46, 0.06);
  color: #0f5c2e;
}

.side-nav-item.active {
  background: #0f5c2e;
  color: #ffffff;
  font-weight: 600;
}

.side-nav-item .material-symbols-outlined {
  font-size: 20px;
  font-variation-settings: 'FILL' 0, 'wght' 500, 'GRAD' 0, 'opsz' 24;
  flex-shrink: 0;
}

.side-nav-item.active .material-symbols-outlined {
  font-variation-settings: 'FILL' 1, 'wght' 600;
}

.side-nav-footer {
  padding: 12px 12px 24px;
  border-top: 1px solid #eef2ee;
}

.merchant-info {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  background: #f5f7f6;
  border-radius: 12px;
  margin-bottom: 12px;
}

.merchant-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #eef2ee;
  flex-shrink: 0;
}

.merchant-details {
  flex: 1;
  min-width: 0;
}

.merchant-name {
  font-size: 13px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 2px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.merchant-level {
  font-size: 12px;
  color: #6b7280;
}

.logout-button {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 10px 16px;
  background: transparent;
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  color: #6b7280;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
}

.logout-button:hover {
  background: #FEF2F2;
  border-color: #FECACA;
  color: #ef4444;
}

.logout-button .material-symbols-outlined {
  font-size: 18px;
  font-variation-settings: 'FILL' 0, 'wght' 500, 'GRAD' 0, 'opsz' 24;
}

@media (max-width: 768px) {
  .side-nav {
    position: fixed;
    left: 0;
    top: 0;
    height: 100vh;
    transform: translateX(-100%);
    transition: transform 0.3s ease;
    box-shadow: 4px 0 16px rgba(0, 0, 0, 0.1);
    z-index: 9999;
  }

  .side-nav.is-open {
    transform: translateX(0);
  }
}
</style>
