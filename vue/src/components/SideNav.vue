<template>
  <aside class="side-nav">
    <nav class="side-nav-menu">
      <router-link
        v-for="item in menuItems"
        :key="item.path"
        :to="item.path"
        :class="['side-nav-item', { active: isActive(item.path) }]"
      >
        <span class="material-symbols-outlined">{{ item.icon }}</span>
        <span>{{ item.name }}</span>
      </router-link>
    </nav>
    <div class="side-nav-footer" v-if="isUser || isAdmin">
      <button class="logout-button" @click="logout">
        <span class="material-symbols-outlined">logout</span>
        <span>退出登录</span>
      </button>
    </div>
  </aside>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()

const user = computed(() => {
  return JSON.parse(localStorage.getItem('system-user') || '{}')
})

const isUser = computed(() => {
  console.log('用户角色:', user.value.role)
  console.log('是否为USER:', user.value.role?.toUpperCase() === 'USER')
  return user.value.role?.toUpperCase() === 'USER'
})
const isAdmin = computed(() => user.value.role?.toUpperCase() === 'ADMIN')

const menuItems = computed(() => {
  const items = [
    { path: '/home', name: '首页', icon: 'home' },
    { path: '/buy', name: '农产品购买', icon: 'shopping_bag' },
  ]

  console.log('=== SideNav 菜单项计算 ===')
  console.log('用户信息:', user.value)
  console.log('isUser.value:', isUser.value)
  console.log('isAdmin.value:', isAdmin.value)

  if (isUser.value) {
    console.log('添加用户菜单项')
    items.push(
      { path: '/orders', name: '订单管理', icon: 'receipt_long' }
    )
    console.log('用户菜单项:', items)
  }

  console.log('最终菜单项:', items)
  return items
})

const isActive = (path) => {
  return route.path === path
}

const logout = () => {
  ElMessage.success('退出成功')
  localStorage.removeItem('system-user')
  router.push('/login')
}
</script>

<style scoped>
/* 侧边导航栏 */
.side-nav {
  display: flex;
  flex-direction: column;
  width: 200px;
  position: fixed;
  left: 0;
  top: 70px;
  height: calc(100vh - 70px);
  background: linear-gradient(180deg, #f8faf8 0%, #f0f5f0 100%);
  z-index: 30;
  box-shadow: 4px 0 20px rgba(0, 0, 0, 0.08);
  border-right: 1px solid rgba(21, 66, 18, 0.1);
}

.side-nav-menu {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 24px 16px;
  flex: 1;
  overflow-y: auto;
}

.side-nav-menu::-webkit-scrollbar {
  width: 4px;
}

.side-nav-menu::-webkit-scrollbar-track {
  background: transparent;
}

.side-nav-menu::-webkit-scrollbar-thumb {
  background: rgba(21, 66, 18, 0.2);
  border-radius: 2px;
}

.side-nav-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 18px;
  color: #4a5d4a;
  text-decoration: none;
  border-radius: 12px;
  font-weight: 500;
  transition: all 0.3s ease;
  cursor: pointer;
  font-size: 15px;
}

.side-nav-item:hover {
  background-color: rgba(21, 66, 18, 0.08);
  color: #154212;
  transform: translateX(4px);
}

.side-nav-item.active {
  background-color: #154212;
  color: white;
  font-weight: 600;
  box-shadow: 0 4px 12px rgba(21, 66, 18, 0.3);
}

.side-nav-item .material-symbols-outlined {
  font-size: 22px !important;
  font-variation-settings: 'FILL' 0, 'wght' 400;
}

.side-nav-item.active .material-symbols-outlined {
  font-variation-settings: 'FILL' 1, 'wght' 400;
}

.side-nav-footer {
  padding: 20px 16px;
  border-top: 1px solid rgba(21, 66, 18, 0.1);
}

.logout-button {
  width: 100%;
  background-color: #154212;
  color: white;
  font-weight: 600;
  padding: 14px 20px;
  border: none;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  font-size: 15px;
}

.logout-button:hover {
  background-color: #2d5a27;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(21, 66, 18, 0.3);
}

.logout-button .material-symbols-outlined {
  font-size: 20px !important;
}
</style>
