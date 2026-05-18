<template>
  <div class="merchant-page">
    <div class="page-container">
      <PageHeader title="分类管理" description="查看平台统一下发的商品分类，发布商品时请从这些分类中选择。">
        <template #actions>
          <div class="search-input-wrapper">
            <span class="search-icon material-symbols-outlined">search</span>
            <input v-model="searchName" type="text" class="search-input" placeholder="搜索类别..." @input="handleSearch" />
          </div>
        </template>
      </PageHeader>

      <div class="stats-cards">
        <div class="stat-card">
          <h3>可用分类数</h3>
          <p class="stat-value">{{ activeCount }}</p>
        </div>
        <div class="stat-card">
          <h3>活跃产品</h3>
          <p class="stat-value">{{ totalProducts }}</p>
        </div>
        <div class="stat-card">
          <h3>分类健康度</h3>
          <p class="stat-value">100%</p>
        </div>
      </div>

      <div class="category-table-container">
        <table class="category-table">
          <thead>
            <tr>
              <th>图标</th>
              <th>分类名称</th>
              <th>描述</th>
              <th>父级分类</th>
              <th>产品数量</th>
              <th>状态</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="category in filteredCategories" :key="category.id">
              <td class="category-icon">
                <img v-if="category.icon" :src="getIconUrl(category.icon)" alt="分类图标" />
                <div v-else class="icon-placeholder">
                  <span class="material-symbols-outlined">category</span>
                </div>
              </td>
              <td class="category-info">
                <div class="category-name">{{ category.name }}</div>
              </td>
              <td class="desc-cell">{{ category.description || '-' }}</td>
              <td>
                <span class="parent-tag" v-if="category.parentId && category.parentId > 0">{{ category.parentName || '子分类' }}</span>
                <span class="parent-tag root" v-else>顶级分类</span>
              </td>
              <td>{{ category.productCount || 0 }} 件</td>
              <td>
                <span :class="['status-badge', category.status === 'active' ? 'active' : 'inactive']">
                  {{ category.status === 'active' ? '启用' : '停用' }}
                </span>
              </td>
            </tr>
            <tr v-if="filteredCategories.length === 0">
              <td colspan="6" class="empty-row">暂无分类数据</td>
            </tr>
          </tbody>
        </table>
      </div>

      <div class="info-card">
        <div class="info-content">
          <span class="material-symbols-outlined info-icon">info</span>
          <div>
            <h3>分类说明</h3>
            <p>平台分类由管理员统一管理，商家发布商品时需从已有分类中选择。如需新增分类，请联系平台管理员。</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'
import { PageHeader } from '@/components/common'

const searchName = ref('')
const categories = ref([])

const activeCount = computed(() => categories.value.filter(c => c.status === 'active').length)
const totalProducts = computed(() => categories.value.reduce((sum, c) => sum + (c.productCount || 0), 0))

const filteredCategories = computed(() => {
  if (!searchName.value) return categories.value
  const keyword = searchName.value.toLowerCase()
  return categories.value.filter(c => c.name && c.name.toLowerCase().includes(keyword))
})

const handleSearch = () => {}

const loadCategories = () => {
  request.get('/api/merchant/category/selectAll').then(res => {
    if (res.code === '200') {
      categories.value = res.data || []
    } else {
      ElMessage.error(res.msg || '加载分类失败')
    }
  }).catch(err => {
    ElMessage.error('加载分类失败')
    console.error(err)
  })
}

const getIconUrl = (icon) => {
  if (!icon) return ''
  if (icon.startsWith('http')) return icon
  if (icon.startsWith('/files/')) return `/api${icon}`
  return `/api/files/preview/${icon}`
}

onMounted(() => {
  loadCategories()
})
</script>

<style scoped>
.merchant-page {
  min-height: 100vh;
  background: var(--bg-page);
  padding: var(--spacing-xl);
}

.page-container {
  max-width: var(--content-max-width);
  margin: 0 auto;
}

.search-input-wrapper {
  position: relative;
  width: 260px;
}

.search-icon {
  position: absolute;
  left: 14px;
  top: 50%;
  transform: translateY(-50%);
  color: var(--color-text-muted);
  font-size: 18px;
}

.search-input {
  width: 100%;
  padding: 9px 14px 9px 42px;
  border: 1px solid var(--border-color-input);
  border-radius: var(--radius-md);
  font-size: var(--font-size-sm);
  transition: all 0.3s ease;
  background: var(--bg-card);
  color: var(--color-text-body);
}

.search-input:focus {
  outline: none;
  border-color: var(--color-primary);
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1);
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--spacing-lg);
  margin-bottom: var(--spacing-lg);
}

.stat-card {
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  padding: var(--spacing-lg);
  text-align: center;
  border: 1px solid var(--border-color);
}

.stat-card h3 {
  font-size: var(--font-size-sm);
  font-weight: 500;
  color: var(--color-text-secondary);
  margin-bottom: 10px;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--color-text-title);
  margin: 0;
}

.category-table-container {
  margin-bottom: var(--spacing-lg);
  border-radius: var(--radius-lg);
  overflow: hidden;
  border: 1px solid var(--border-color);
  background: var(--bg-card);
}

.category-table {
  width: 100%;
  border-collapse: collapse;
}

.category-table th {
  background: var(--bg-sub);
  padding: 14px 16px;
  text-align: left;
  font-size: var(--font-size-xs);
  font-weight: 700;
  color: var(--color-text-secondary);
  border-bottom: 1px solid var(--border-color);
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.category-table td {
  padding: 14px 16px;
  border-bottom: 1px solid var(--border-color);
  vertical-align: middle;
  font-size: var(--font-size-sm);
  color: var(--color-text-body);
}

.category-icon img {
  width: 44px;
  height: 44px;
  object-fit: cover;
  border-radius: var(--radius-md);
}

.icon-placeholder {
  width: 44px;
  height: 44px;
  background: var(--bg-sub);
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-text-muted);
}

.category-info { min-width: 150px; }

.category-name {
  font-size: var(--font-size-sm);
  font-weight: 600;
  color: var(--color-text-title);
}

.desc-cell {
  max-width: 200px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  color: var(--color-text-secondary);
}

.parent-tag {
  display: inline-flex;
  align-items: center;
  padding: 3px 10px;
  border-radius: var(--radius-sm);
  font-size: var(--font-size-xs);
  font-weight: 600;
  background: rgba(99, 102, 241, 0.1);
  color: #4F46E5;
}

.parent-tag.root {
  background: var(--color-primary-light);
  color: var(--color-primary);
}

.status-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 4px 12px;
  border-radius: 9999px;
  font-size: var(--font-size-xs);
  font-weight: 500;
}

.status-badge.active {
  background: rgba(16, 185, 129, 0.1);
  color: #059669;
}

.status-badge.inactive {
  background: rgba(156, 163, 175, 0.1);
  color: #6B7280;
}

.empty-row {
  text-align: center;
  color: var(--color-text-muted);
  padding: 40px 16px !important;
}

.info-card {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #EFF6FF;
  border-radius: var(--radius-lg);
  padding: var(--spacing-md) var(--spacing-lg);
  border: 1px solid rgba(59, 130, 246, 0.15);
}

.info-content {
  display: flex;
  align-items: flex-start;
  gap: 12px;
}

.info-icon {
  color: #3B82F6;
  font-size: 24px;
  flex-shrink: 0;
  margin-top: 2px;
}

.info-content h3 {
  font-size: var(--font-size-sm);
  font-weight: 600;
  color: #1E40AF;
  margin: 0 0 4px;
}

.info-content p {
  font-size: var(--font-size-xs);
  color: #3B82F6;
  line-height: 1.5;
  margin: 0;
}

@media (max-width: 1200px) {
  .merchant-page {
    padding: var(--spacing-lg);
  }
}

@media (max-width: 768px) {
  .merchant-page { padding: var(--spacing-md); }
  .stats-cards { grid-template-columns: 1fr; }
  .search-input-wrapper { width: 100%; }
}
</style>
