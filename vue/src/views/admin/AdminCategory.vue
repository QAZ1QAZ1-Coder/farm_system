<template>
  <div class="admin-page">
    <div class="page-container">
    <div class="category-management-container">
    <PageHeader title="分类管理" description="管理平台商品分类，统一下发分类供商家选择使用。">
      <template #actions>
        <button class="add-btn" @click="handleAdd">
          <span class="material-symbols-outlined">add</span>
          新增分类
        </button>
      </template>
    </PageHeader>

      <div class="filter-bar">
        <div class="search-input-wrapper">
          <span class="search-icon material-symbols-outlined">search</span>
          <input v-model="searchName" type="text" class="search-input" placeholder="搜索类别..." />
        </div>
        <div class="filter-group">
          <label>状态筛选</label>
          <select v-model="statusFilter" @change="handleSearch">
            <option value="">全部状态</option>
            <option value="active">启用</option>
            <option value="inactive">停用</option>
          </select>
        </div>
      </div>

      <!-- 统计卡片 (标签式) -->
      <section class="stats-tabs">
        <div :class="['stat-tab', { active: currentStatTab === 'all' }]" @click="currentStatTab = 'all'; statusFilter = ''; loadCategories()">
          <span class="tab-count">{{ totalCategories }}</span>
          <span class="tab-label">全部分类</span>
        </div>
        <div :class="['stat-tab products-tab', { active: currentStatTab === 'products' }]" @click="currentStatTab = 'products'; loadCategoriesByType('products')">
          <span class="tab-count">{{ withProductsCount }}</span>
          <span class="tab-label">有商品</span>
        </div>
        <div :class="['stat-tab empty-tab', { active: currentStatTab === 'empty' }]" @click="currentStatTab = 'empty'; loadCategoriesByType('empty')">
          <span class="tab-count">{{ emptyCount }}</span>
          <span class="tab-label">空分类</span>
        </div>
      </section>

      <div class="category-table-container">
        <table class="category-table">
          <thead>
            <tr>
              <th>图标</th>
              <th>分类名称</th>
              <th>描述</th>
              <th>父级分类</th>
              <th>排序</th>
              <th>商品数</th>
              <th>状态</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="cat in categories" :key="cat.id">
              <td class="category-icon">
                <img v-if="cat.icon" :src="getIconUrl(cat.icon)" alt="" />
                <div v-else class="icon-placeholder"><span class="material-symbols-outlined">category</span></div>
              </td>
              <td class="category-name-cell"><strong>{{ cat.name }}</strong></td>
              <td class="desc-cell">{{ cat.description || '-' }}</td>
              <td>
                <span class="parent-tag" v-if="cat.parentId && cat.parentId > 0">{{ cat.parentName || '父级分类' }}</span>
                <span class="parent-tag root" v-else>顶级分类</span>
              </td>
              <td>{{ cat.sortOrder || 0 }}</td>
              <td>
                <span :class="['product-count', { 'count-zero': !cat.productCount }]">
                  {{ cat.productCount || 0 }} 件
                </span>
              </td>
              <td>
                <span :class="['status-badge', cat.status === 'active' ? 'status-active' : 'status-inactive']">
                  {{ cat.status === 'active' ? '启用' : '停用' }}
                </span>
              </td>
              <td class="action-buttons">
                <button class="text-btn view-btn" @click="handleView(cat)">查看</button>
                <button class="text-btn edit-btn" @click="handleEdit(cat)">编辑</button>
                <button class="text-btn delete-btn" @click="handleDelete(cat.id)">删除</button>
              </td>
            </tr>
            <tr v-if="categories.length === 0">
              <td colspan="8" class="empty-row">暂无分类数据</td>
            </tr>
          </tbody>
        </table>

        <div class="pagination-container">
          <span class="pagination-info">共 {{ totalCategories }} 个分类</span>
          <div class="pagination-buttons">
            <button class="pagination-btn" :disabled="currentPage === 1" @click="changePage(currentPage - 1)">
              <span class="material-symbols-outlined">chevron_left</span>
            </button>
            <button v-for="page in displayPages" :key="page"
                    class="pagination-btn" :class="{ active: currentPage === page }"
                    @click="changePage(page)">{{ page }}</button>
            <button class="pagination-btn" :disabled="currentPage === totalPages" @click="changePage(currentPage + 1)">
              <span class="material-symbols-outlined">chevron_right</span>
            </button>
          </div>
        </div>
      </div>
    </div>

    <div class="modal-overlay" v-if="showViewModal" @click="showViewModal = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>分类详情</h3>
          <button class="close-btn" @click="showViewModal = false"><span class="material-symbols-outlined">close</span></button>
        </div>
        <div class="modal-body" v-if="viewCategory">
          <div class="detail-grid">
            <div class="detail-item">
              <label>分类名称</label>
              <p>{{ viewCategory.name }}</p>
            </div>
            <div class="detail-item">
              <label>父级分类</label>
              <p>{{ viewCategory.parentId && viewCategory.parentId > 0 ? (viewCategory.parentName || '父级分类') : '顶级分类' }}</p>
            </div>
            <div class="detail-item">
              <label>商品数量</label>
              <p>{{ viewCategory.productCount || 0 }} 件</p>
            </div>
            <div class="detail-item">
              <label>状态</label>
              <p>{{ viewCategory.status === 'active' ? '启用' : '停用' }}</p>
            </div>
            <div class="detail-item">
              <label>排序权重</label>
              <p>{{ viewCategory.sortOrder || 0 }}</p>
            </div>
            <div class="detail-item">
              <label>描述</label>
              <p>{{ viewCategory.description || '无' }}</p>
            </div>
            <div class="detail-item full-width">
              <label>分类图标</label>
              <img v-if="viewCategory.icon" :src="getIconUrl(viewCategory.icon)" class="detail-img" />
              <span v-else class="no-img">无图标</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="modal-overlay" v-if="showEditModal" @click="showEditModal = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>{{ editForm.id ? '编辑分类' : '新增分类' }}</h3>
          <button class="close-btn" @click="showEditModal = false"><span class="material-symbols-outlined">close</span></button>
        </div>
        <div class="modal-body">
          <div class="form-grid">
            <div class="form-item">
              <label>分类名称 <span class="required">*</span></label>
              <input v-model="editForm.name" type="text" class="form-input" placeholder="请输入分类名称" />
            </div>
            <div class="form-item">
              <label>父级分类</label>
              <select v-model="editForm.parentId" class="form-input">
                <option :value="0">顶级分类</option>
                <option v-for="cat in topLevelCategories" :key="cat.id" :value="cat.id">{{ cat.name }}</option>
              </select>
            </div>
            <div class="form-item">
              <label>排序权重</label>
              <input v-model.number="editForm.sortOrder" type="number" class="form-input" placeholder="值越大越靠前" />
            </div>
            <div class="form-item">
              <label>分类状态</label>
              <select v-model="editForm.status" class="form-input">
                <option value="active">启用</option>
                <option value="inactive">停用</option>
              </select>
            </div>
            <div class="form-item full-width">
              <label>描述</label>
              <textarea v-model="editForm.description" class="form-input form-textarea" placeholder="请输入分类描述" rows="3"></textarea>
            </div>
            <div class="form-item full-width">
              <label>分类图标</label>
              <div class="icon-upload-area">
                <img v-if="editForm.icon" :src="getIconUrl(editForm.icon)" class="preview-img" />
                <div v-else class="upload-placeholder">
                  <span class="material-symbols-outlined">cloud_upload</span>
                  <p>点击或拖拽上传图标</p>
                </div>
                <input type="file" accept="image/*" @change="handleIconUpload" class="file-input" />
                <button v-if="editForm.icon" class="remove-icon-btn" @click="editForm.icon = ''">
                  <span class="material-symbols-outlined">close</span>
                </button>
              </div>
            </div>
          </div>
          <div class="form-actions">
            <button class="btn-cancel" @click="showEditModal = false">取消</button>
            <button class="btn-save" @click="handleSave">保存</button>
          </div>
        </div>
      </div>
    </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'
import { PageHeader } from '@/components/common'

const searchName = ref('')
const statusFilter = ref('')
const currentStatTab = ref('all')
const currentPage = ref(1)
const pageSize = ref(10)
const categories = ref([])
const totalCategories = ref(0)
const showViewModal = ref(false)
const showEditModal = ref(false)
const viewCategory = ref(null)
const allCategories = ref([])

const editForm = ref({
  id: null,
  name: '',
  description: '',
  icon: '',
  parentId: 0,
  sortOrder: 0,
  status: 'active'
})

const totalPages = computed(() => Math.ceil(totalCategories.value / pageSize.value) || 1)
const allCategoriesList = ref([])
const withProductsCount = computed(() => allCategoriesList.value.filter(c => c.productCount > 0).length)
const emptyCount = computed(() => allCategoriesList.value.filter(c => !c.productCount || c.productCount === 0).length)

const topLevelCategories = computed(() => {
  return allCategories.value.filter(c => (!c.parentId || c.parentId === 0) && c.id !== editForm.value.id)
})

const displayPages = computed(() => {
  const total = totalPages.value
  const current = currentPage.value
  const pages = []
  let start = Math.max(1, current - 2)
  let end = Math.min(total, start + 4)
  if (end - start < 5) start = Math.max(1, end - 4)
  for (let i = start; i <= end; i++) pages.push(i)
  return pages
})

const loadCategories = () => {
  const params = { pageNum: currentPage.value, pageSize: pageSize.value }
  if (searchName.value) params.name = searchName.value
  if (statusFilter.value) params.status = statusFilter.value
  request.get('/api/admin/category/selectPage', { params }).then(res => {
    if (res.code === '200') {
      categories.value = res.data?.list || []
      totalCategories.value = res.data?.total || 0
    }
  })
  // 加载全量数据用于统计
  request.get('/api/admin/category/selectPage', { params: { pageNum: 1, pageSize: 99999 } }).then(res => {
    if (res.code === '200') {
      allCategoriesList.value = res.data?.list || []
    }
  })
}

const loadCategoriesByType = (type) => {
  currentPage.value = 1
  const params = { pageNum: 1, pageSize: 99999 }
  if (searchName.value) params.name = searchName.value
  request.get('/api/admin/category/selectPage', { params }).then(res => {
    if (res.code === '200') {
      let allCats = res.data?.list || []
      if (type === 'products') {
        allCats = allCats.filter(c => c.productCount > 0)
      } else if (type === 'empty') {
        allCats = allCats.filter(c => !c.productCount || c.productCount === 0)
      }
      totalCategories.value = allCats.length
      // 手动分页
      const start = (currentPage.value - 1) * pageSize.value
      categories.value = allCats.slice(start, start + pageSize.value)
    }
  })
}

const loadAllCategories = () => {
  request.get('/api/admin/category/selectAll').then(res => {
    if (res.code === '200') {
      allCategories.value = res.data || []
    }
  })
}

const handleSearch = () => { currentPage.value = 1; loadCategories() }

const handleView = (cat) => { viewCategory.value = cat; showViewModal.value = true }

const handleAdd = () => {
  editForm.value = { id: null, name: '', description: '', icon: '', parentId: 0, sortOrder: 0, status: 'active' }
  loadAllCategories()
  showEditModal.value = true
}

const handleEdit = (cat) => {
  editForm.value = {
    id: cat.id,
    name: cat.name || '',
    description: cat.description || '',
    icon: cat.icon || '',
    parentId: cat.parentId || 0,
    sortOrder: cat.sortOrder || 0,
    status: cat.status || 'active'
  }
  loadAllCategories()
  showEditModal.value = true
}

const handleSave = () => {
  if (!editForm.value.name.trim()) {
    ElMessage.warning('请输入分类名称')
    return
  }
  const data = { ...editForm.value }
  if (!data.id) {
    request.post('/api/admin/category/add', data).then(res => {
      if (res.code === '200') {
        ElMessage.success('新增成功')
        showEditModal.value = false
        loadCategories()
      } else {
        ElMessage.error(res.msg || '新增失败')
      }
    })
  } else {
    request.put('/api/admin/category/update', data).then(res => {
      if (res.code === '200') {
        ElMessage.success('修改成功')
        showEditModal.value = false
        loadCategories()
      } else {
        ElMessage.error(res.msg || '修改失败')
      }
    })
  }
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除该分类？删除后不可恢复。', '删除确认', { type: 'warning' }).then(() => {
    request.delete(`/api/admin/category/delete/${id}`).then(res => {
      if (res.code === '200') { ElMessage.success('删除成功'); loadCategories() } else { ElMessage.error(res.msg) }
    })
  }).catch(() => {})
}

const handleIconUpload = (e) => {
  const file = e.target.files[0]
  if (!file) return
  const formData = new FormData()
  formData.append('file', file)
  request.post('/api/files/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  }).then(res => {
    if (res.code === '200') {
      editForm.value.icon = res.data
      ElMessage.success('图标上传成功')
    } else {
      ElMessage.error('图标上传失败')
    }
  }).catch(() => {
    ElMessage.error('图标上传失败')
  })
}

const changePage = (page) => {
  currentPage.value = page
  if (currentStatTab.value === 'products') {
    loadCategoriesByType('products')
  } else if (currentStatTab.value === 'empty') {
    loadCategoriesByType('empty')
  } else {
    loadCategories()
  }
}

const getIconUrl = (icon) => {
  if (!icon) return ''
  if (icon.startsWith('http')) return icon
  if (icon.startsWith('/api/files/preview/')) return icon
  if (icon.startsWith('/files/')) return `/api${icon}`
  return `/api/files/preview/${icon}`
}

let searchTimer = null

watch(searchName, (newVal) => {
  if (searchTimer) clearTimeout(searchTimer)
  searchTimer = setTimeout(() => {
    currentPage.value = 1
    loadCategories()
  }, 300)
})

onMounted(() => {
  loadCategories()
})
</script>

<style scoped>
.admin-page {
  min-height: 100vh;
  background: var(--bg-page);
  padding: var(--spacing-xl);
}

.page-container {
  max-width: var(--content-max-width);
  margin: 0 auto;
}

.category-management-container { background: var(--bg-page); }
.content-section { background: var(--bg-card); border-radius: var(--radius-lg); padding: var(--spacing-xl); box-shadow: 0 4px 20px rgba(0,0,0,.08); border: 1px solid var(--border-color); }

.add-btn {
  display: flex; align-items: center; gap: 6px;
  padding: 10px 20px; background: #154212; color: white;
  border: none; border-radius: 10px; font-size: 14px; font-weight: 600;
  cursor: pointer; transition: all .2s; white-space: nowrap;
}
.add-btn:hover { background: #1a5a1a; transform: translateY(-1px); box-shadow: 0 4px 12px rgba(21,66,18,.25); }
.add-btn .material-symbols-outlined { font-size: 18px; }

.filter-bar { display: flex; gap: 16px; align-items: center; margin-bottom: 24px; }
.search-input-wrapper { position: relative; width: 300px; }
.search-icon { position: absolute; left: 14px; top: 50%; transform: translateY(-50%); color: #9ca3af; font-size: 18px; }
.search-input { width: 100%; padding: 11px 16px 11px 42px; border: 1px solid #e5e7eb; border-radius: 12px; font-size: 14px; transition: all .3s; }
.search-input:focus { outline: none; border-color: #154212; box-shadow: 0 0 0 3px rgba(21,66,18,.1); }
.filter-group { display: flex; align-items: center; gap: 8px; }
.filter-group label { font-size: 13px; color: #6b7280; font-weight: 500; white-space: nowrap; }
.filter-group select { padding: 9px 14px; border: 1px solid #e5e7eb; border-radius: 10px; font-size: 14px; background: white; cursor: pointer; }
.filter-group select:focus { outline: none; border-color: #154212; }

/* 统计卡片 (标签式) */
.stats-tabs { display: flex; gap: 16px; margin-bottom: 18px; }
.stat-tab {
  flex: 1; background: white; border-radius: 12px; padding: 20px 22px;
  box-shadow: 0 2px 12px rgba(21, 66, 18, 0.06); cursor: pointer;
  transition: all 0.25s ease; border: 2px solid transparent; text-align: center;
}
.stat-tab:hover { transform: translateY(-2px); box-shadow: 0 4px 20px rgba(21, 66, 18, 0.12); }
.stat-tab.active { border-color: #154212; }
.stat-tab.products-tab.active { border-color: #059669; }
.stat-tab.empty-tab.active { border-color: #d97706; }
.tab-count { display: block; font-size: 32px; font-weight: 800; color: #154212; line-height: 1.2; }
.tab-label { display: block; font-size: 13px; color: #6b7280; margin-top: 4px; font-weight: 500; }
.stat-tab.products-tab .tab-count { color: #059669; }
.stat-tab.empty-tab .tab-count { color: #d97706; }

.category-table-container { border-radius: 12px; overflow: hidden; border: 1px solid rgba(21,66,18,.08); }
.category-table { width: 100%; border-collapse: collapse; }
.category-table th { background: #f8faf8; padding: 13px 16px; text-align: left; font-size: 13px; font-weight: 600; color: #4b5563; border-bottom: 1px solid rgba(21,66,18,.08); }
.category-table td { padding: 14px 16px; border-bottom: 1px solid rgba(239,240,235,.6); vertical-align: middle; font-size: 14px; }
.category-table tr:hover td { background-color: #fafbfa; }

.category-icon img { width: 40px; height: 40px; object-fit: cover; border-radius: 8px; }
.icon-placeholder { width: 40px; height: 40px; background: #f0f4f0; border-radius: 8px; display: flex; align-items: center; justify-content: center; color: #9ca3af; font-size: 20px; }
.category-name-cell strong { color: #154212; font-weight: 600; }
.desc-cell { max-width: 160px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; color: #6b7280; font-size: 13px; }

.parent-tag {
  display: inline-flex; align-items: center; padding: 3px 10px;
  border-radius: 6px; font-size: 12px; font-weight: 600;
  background: rgba(99,102,241,.1); color: #4f46e5;
}
.parent-tag.root { background: rgba(21,66,18,.08); color: #154212; }

.product-count { font-weight: 600; color: #154212; }
.product-count.count-zero { color: #9ca3af; font-weight: 400; }

.status-badge {
  display: inline-flex; align-items: center; padding: 3px 10px;
  border-radius: 6px; font-size: 12px; font-weight: 600;
}
.status-active { background: rgba(16,185,129,.1); color: #059669; }
.status-inactive { background: rgba(156,163,175,.1); color: #6b7280; }

.empty-row { text-align: center; color: #9ca3af; padding: 40px 16px !important; font-size: 14px; }

.action-buttons { display: flex; gap: 6px; }
.text-btn { padding: 5px 14px; border: none; border-radius: 6px; cursor: pointer; font-size: 12px; font-weight: 600; transition: all .2s; white-space: nowrap; }
.view-btn { background: rgba(99,102,241,.08); color: #6366f1; } .view-btn:hover { background: rgba(99,102,241,.18); }
.edit-btn { background: rgba(245,158,11,.08); color: #f59e0b; } .edit-btn:hover { background: rgba(245,158,11,.18); }
.delete-btn { background: rgba(239,68,68,.08); color: #ef4444; } .delete-btn:hover { background: rgba(239,68,68,.18); }

.pagination-container { display: flex; justify-content: space-between; align-items: center; padding: 16px 20px; background: #f8faf8; border-top: 1px solid rgba(21,66,18,.06); }
.pagination-info { font-size: 13px; color: #6b7280; }
.pagination-buttons { display: flex; gap: 6px; }
.pagination-btn { width: 32px; height: 32px; border: 1px solid #e5e7eb; border-radius: 7px; background: white; cursor: pointer; display: flex; align-items: center; justify-content: center; font-size: 15px; transition: all .2s; }
.pagination-btn:hover:not(:disabled) { border-color: #154212; color: #154212; }
.pagination-btn.active { background: #154212; color: white; border-color: #154212; }
.pagination-btn:disabled { opacity: .45; cursor: not-allowed; }

.modal-overlay { position: fixed; inset: 0; background: rgba(0,0,0,.45); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.modal-content { background: white; border-radius: 16px; width: 90%; max-width: 560px; max-height: 85vh; overflow-y: auto; box-shadow: 0 20px 60px rgba(0,0,0,.18); }
.modal-header { display: flex; justify-content: space-between; align-items: center; padding: 22px 24px; border-bottom: 1px solid #f0f0f0; }
.modal-header h3 { font-size: 17px; font-weight: 600; color: #154212; margin: 0; }
.close-btn { background: none; border: none; cursor: pointer; color: #9ca3af; padding: 4px; border-radius: 6px; transition: .2s; }
.close-btn:hover { background: #f3f4f6; color: #374151; }
.modal-body { padding: 24px; }

.detail-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 18px; }
.detail-item label { display: block; font-size: 12px; color: #9ca3af; font-weight: 500; margin-bottom: 5px; text-transform: uppercase; letter-spacing: .5px; }
.detail-item p { font-size: 15px; color: #374151; margin: 0; font-weight: 500; }
.detail-item.full-width { grid-column: span 2; }
.detail-img { width: 80px; height: 80px; object-fit: cover; border-radius: 10px; border: 1px solid #eee; }
.no-img { color: #c0c0c0; font-size: 13px; }

.form-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 18px; }
.form-item label { display: block; font-size: 13px; color: #374151; font-weight: 500; margin-bottom: 6px; }
.form-item label .required { color: #ef4444; }
.form-item.full-width { grid-column: span 2; }
.form-input {
  width: 100%; padding: 10px 14px; border: 1px solid #e5e7eb; border-radius: 10px;
  font-size: 14px; transition: all .2s; background: white;
}
.form-input:focus { outline: none; border-color: #154212; box-shadow: 0 0 0 3px rgba(21,66,18,.1); }
.form-textarea { resize: vertical; min-height: 70px; }

.icon-upload-area {
  position: relative; display: inline-flex; flex-direction: column; align-items: center;
  border: 2px dashed #e5e7eb; border-radius: 12px; padding: 16px; cursor: pointer;
  transition: all .2s; min-width: 120px;
}
.icon-upload-area:hover { border-color: #154212; background: rgba(21,66,18,.02); }
.preview-img { width: 60px; height: 60px; object-fit: cover; border-radius: 8px; }
.upload-placeholder { text-align: center; color: #9ca3af; }
.upload-placeholder .material-symbols-outlined { font-size: 28px; }
.upload-placeholder p { font-size: 12px; margin-top: 4px; }
.file-input { position: absolute; inset: 0; opacity: 0; cursor: pointer; }
.remove-icon-btn {
  position: absolute; top: 4px; right: 4px; width: 22px; height: 22px;
  border-radius: 50%; border: none; background: rgba(239,68,68,.9); color: white;
  cursor: pointer; display: flex; align-items: center; justify-content: center; transition: .2s;
}
.remove-icon-btn:hover { background: #ef4444; }
.remove-icon-btn .material-symbols-outlined { font-size: 14px; }

.form-actions { display: flex; justify-content: flex-end; gap: 12px; margin-top: 24px; padding-top: 18px; border-top: 1px solid #f0f0f0; }
.btn-cancel { padding: 10px 24px; border: 1px solid #e5e7eb; border-radius: 10px; background: white; color: #6b7280; font-size: 14px; font-weight: 500; cursor: pointer; transition: .2s; }
.btn-cancel:hover { background: #f9fafb; border-color: #d1d5db; }
.btn-save { padding: 10px 24px; border: none; border-radius: 10px; background: #154212; color: white; font-size: 14px; font-weight: 600; cursor: pointer; transition: .2s; }
.btn-save:hover { background: #1a5a1a; }
</style>
