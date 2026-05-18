<template>
  <div class="messages-container">
    <!-- 顶部导航 -->
    <div class="messages-header">
      <h1 class="messages-title">消息中心</h1>
    </div>
    
    <!-- 主内容区域 -->
    <div class="main-content">
      <!-- 消息类型导航 -->
      <div class="message-tabs">
        <button 
          v-for="tab in tabs" 
          :key="tab.value"
          :class="['tab-btn', { active: activeTab === tab.value }]"
          @click="activeTab = tab.value"
        >
          <span class="material-symbols-outlined">{{ tab.icon }}</span>
          {{ tab.label }}
          <span v-if="tab.badge" class="badge">{{ tab.badge }}</span>
        </button>
      </div>
      
      <!-- 消息列表 -->
      <div class="message-list">
        <div v-if="activeTab === 'all'" class="message-group">
          <h3 class="group-title">今日</h3>
          <div v-for="message in todayMessages" :key="message.id" class="message-item">
            <div class="message-icon">
              <span class="material-symbols-outlined">{{ message.icon }}</span>
            </div>
            <div class="message-content">
              <h4 class="message-title">{{ message.title }}</h4>
              <p class="message-text">{{ message.content }}</p>
              <span class="message-time">{{ message.time }}</span>
            </div>
            <div class="message-status" v-if="!message.read">
              <span class="unread-dot"></span>
            </div>
          </div>
        </div>
        
        <div v-if="activeTab === 'system'" class="message-group">
          <h3 class="group-title">系统消息</h3>
          <div v-for="message in systemMessages" :key="message.id" class="message-item">
            <div class="message-icon system-icon">
              <span class="material-symbols-outlined">info</span>
            </div>
            <div class="message-content">
              <h4 class="message-title">{{ message.title }}</h4>
              <p class="message-text">{{ message.content }}</p>
              <span class="message-time">{{ message.time }}</span>
            </div>
            <div class="message-status" v-if="!message.read">
              <span class="unread-dot"></span>
            </div>
          </div>
        </div>
        
        <div v-if="activeTab === 'order'" class="message-group">
          <h3 class="group-title">订单消息</h3>
          <div v-for="message in orderMessages" :key="message.id" class="message-item">
            <div class="message-icon order-icon">
              <span class="material-symbols-outlined">receipt_long</span>
            </div>
            <div class="message-content">
              <h4 class="message-title">{{ message.title }}</h4>
              <p class="message-text">{{ message.content }}</p>
              <span class="message-time">{{ message.time }}</span>
            </div>
            <div class="message-status" v-if="!message.read">
              <span class="unread-dot"></span>
            </div>
          </div>
        </div>
        
        <div v-if="activeTab === 'promotion'" class="message-group">
          <h3 class="group-title">促销消息</h3>
          <div v-for="message in promotionMessages" :key="message.id" class="message-item">
            <div class="message-icon promotion-icon">
              <span class="material-symbols-outlined">local_offer</span>
            </div>
            <div class="message-content">
              <h4 class="message-title">{{ message.title }}</h4>
              <p class="message-text">{{ message.content }}</p>
              <span class="message-time">{{ message.time }}</span>
            </div>
            <div class="message-status" v-if="!message.read">
              <span class="unread-dot"></span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const activeTab = ref('all')

const tabs = [
  { value: 'all', label: '全部', icon: 'inbox', badge: 3 },
  { value: 'system', label: '系统', icon: 'info', badge: 1 },
  { value: 'order', label: '订单', icon: 'receipt_long' },
  { value: 'promotion', label: '促销', icon: 'local_offer' }
]

const todayMessages = [
  {
    id: 1,
    icon: 'info',
    title: '系统通知',
    content: '您的账户已成功绑定手机号，现在可以使用手机号登录',
    time: '10:30',
    read: false
  },
  {
    id: 2,
    icon: 'receipt_long',
    title: '订单状态更新',
    content: '您的订单 #123456 已发货，预计2-3天送达',
    time: '09:15',
    read: false
  },
  {
    id: 3,
    icon: 'local_offer',
    title: '促销活动',
    content: '限时折扣！全场农产品8折起，快来选购',
    time: '08:00',
    read: true
  }
]

const systemMessages = [
  {
    id: 4,
    title: '账户安全提醒',
    content: '为了您的账户安全，建议定期修改密码',
    time: '昨天 15:30',
    read: true
  },
  {
    id: 5,
    title: '系统更新',
    content: '系统已更新至最新版本，新增了多项功能',
    time: '3天前',
    read: true
  }
]

const orderMessages = [
  {
    id: 6,
    title: '订单已完成',
    content: '您的订单 #123455 已完成，感谢您的购买',
    time: '2天前',
    read: true
  },
  {
    id: 7,
    title: '订单已取消',
    content: '您的订单 #123454 已取消，款项将在1-3个工作日内退回',
    time: '5天前',
    read: true
  }
]

const promotionMessages = [
  {
    id: 8,
    title: '新用户专享',
    content: '新用户首单立减20元，快来体验',
    time: '1周前',
    read: true
  },
  {
    id: 9,
    title: '会员福利',
    content: '会员专享：每月1号全场9折，限时一天',
    time: '2周前',
    read: true
  }
]
</script>

<style scoped>
.messages-container {
  min-height: 100vh;
  background-color: #faf9f5;
}

.messages-header {
  padding: 24px 32px;
  background-color: #ffffff;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  border-bottom: 1px solid rgba(21, 66, 18, 0.1);
}

.messages-title {
  font-size: 24px;
  font-weight: 700;
  color: #154212;
  margin: 0;
}

.main-content {
  padding: 24px 32px;
  max-width: 1200px;
  margin: 0 auto;
}

.message-tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 24px;
  background-color: #ffffff;
  border-radius: 12px;
  padding: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.tab-btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 12px 16px;
  border: none;
  background-color: transparent;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 14px;
  font-weight: 500;
  color: #42493e;
  position: relative;
}

.tab-btn:hover {
  background-color: rgba(21, 66, 18, 0.08);
}

.tab-btn.active {
  background-color: #154212;
  color: #ffffff;
}

.tab-btn .material-symbols-outlined {
  font-size: 18px;
}

.badge {
  background-color: #ba1a1a;
  color: #ffffff;
  font-size: 12px;
  font-weight: 700;
  padding: 2px 8px;
  border-radius: 10px;
  min-width: 18px;
  text-align: center;
}

.message-list {
  background-color: #ffffff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  overflow: hidden;
}

.message-group {
  border-bottom: 1px solid rgba(21, 66, 18, 0.05);
}

.message-group:last-child {
  border-bottom: none;
}

.group-title {
  padding: 16px 24px;
  margin: 0;
  font-size: 14px;
  font-weight: 600;
  color: #72796e;
  background-color: rgba(21, 66, 18, 0.02);
}

.message-item {
  display: flex;
  align-items: center;
  padding: 16px 24px;
  border-bottom: 1px solid rgba(21, 66, 18, 0.05);
  transition: background-color 0.3s ease;
  cursor: pointer;
}

.message-item:hover {
  background-color: rgba(21, 66, 18, 0.02);
}

.message-item:last-child {
  border-bottom: none;
}

.message-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background-color: rgba(21, 66, 18, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  flex-shrink: 0;
}

.message-icon.system-icon {
  background-color: rgba(25, 118, 210, 0.1);
}

.message-icon.order-icon {
  background-color: rgba(76, 175, 80, 0.1);
}

.message-icon.promotion-icon {
  background-color: rgba(255, 152, 0, 0.1);
}

.message-icon .material-symbols-outlined {
  font-size: 20px;
  color: #154212;
}

.message-content {
  flex: 1;
  min-width: 0;
}

.message-title {
  font-size: 16px;
  font-weight: 600;
  color: #1b1c1a;
  margin: 0 0 4px 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.message-text {
  font-size: 14px;
  color: #42493e;
  margin: 0 0 8px 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.message-time {
  font-size: 12px;
  color: #72796e;
}

.message-status {
  margin-left: 16px;
  flex-shrink: 0;
}

.unread-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background-color: #ba1a1a;
  display: block;
}

@media (max-width: 768px) {
  .main-content {
    padding: 16px;
  }
  
  .message-item {
    padding: 12px 16px;
  }
  
  .message-title {
    font-size: 14px;
  }
  
  .message-text {
    font-size: 12px;
  }
}
</style>