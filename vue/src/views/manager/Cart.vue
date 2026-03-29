<template>
  <div>
    <div class="card" style="margin-bottom: 5px">
      <div class="cart-header">
        <div style="font-size: 18px; font-weight: bold;">
          <el-icon style="margin-right: 5px;"><ShoppingCart /></el-icon>
          我的购物车
        </div>
        <div class="header-actions">
          <el-input
            v-model="data.searchKeyword"
            placeholder="搜索商品名称"
            style="width: 200px; margin-right: 10px;"
            clearable
            @input="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-button type="danger" @click="deleteSelected" :disabled="selectedItems.length === 0">
            删除选中 ({{ selectedItems.length }})
          </el-button>
        </div>
      </div>
      
      <el-table 
        :data="data.filteredCartList" 
        stripe 
        v-loading="data.loading"
        empty-text="购物车是空的，快去选购商品吧~"
      >
        <el-table-column label="选择" width="60" align="center">
          <template #default="scope">
            <el-checkbox 
              v-model="scope.row.selected"
              @change="handleItemSelect"
            />
          </template>
        </el-table-column>
        <el-table-column label="商品信息" min-width="300">
          <template #default="scope">
            <div style="display: flex; align-items: center; cursor: pointer;" @click="goToGoodsDetail(scope.row.goodsId)">
              <el-image 
                :src="getGoodsImg(scope.row.goodsImg)" 
                style="width: 80px; height: 80px; border-radius: 5px; margin-right: 15px;"
                :preview-src-list="[getGoodsImg(scope.row.goodsImg)]"
                preview-teleported
                hide-on-click-modal
                @click.stop
              >
                <template #error>
                  <div style="width: 80px; height: 80px; background: #f5f5f5; display: flex; align-items: center; justify-content: center;">
                    <el-icon><Picture /></el-icon>
                  </div>
                </template>
              </el-image>
              <div>
                <div style="font-weight: bold; margin-bottom: 5px;">{{ scope.row.goodsName }}</div>
                <div style="color: #999; font-size: 12px;">单价: ¥{{ scope.row.price }}</div>
              </div>
              <el-icon style="margin-left: auto; color: #ccc;"><ArrowRight /></el-icon>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="单价" width="100" align="center">
          <template #default="scope">
            <span style="color: #e74c3c; font-weight: bold;">¥{{ scope.row.price }}</span>
          </template>
        </el-table-column>
        <el-table-column label="数量" width="150" align="center">
          <template #default="scope">
            <el-input-number 
              v-model="scope.row.num" 
              :min="1" 
              :max="99"
              size="small"
              @change="(val) => handleNumChange(scope.row, val)"
            />
          </template>
        </el-table-column>
        <el-table-column label="小计" width="120" align="center">
          <template #default="scope">
            <span style="color: #e74c3c; font-weight: bold; font-size: 16px;">
              ¥{{ (scope.row.price * scope.row.num).toFixed(2) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" align="center">
          <template #default="scope">
            <el-button type="danger" size="small" text @click="handleDelete(scope.row)">
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="card" style="position: sticky; bottom: 0; margin-bottom: 0;">
      <div style="display: flex; justify-content: space-between; align-items: center;">
        <div>
          <el-checkbox 
            v-model="data.selectAll" 
            @change="handleSelectAll"
            style="margin-right: 20px;"
          >
            全选
          </el-checkbox>
          <span style="color: #666;">已选择 {{ selectedItems.length }} 件商品</span>
        </div>
        <div style="display: flex; align-items: center;">
          <div style="margin-right: 20px;">
            <span style="color: #666;">合计:</span>
            <span style="color: #e74c3c; font-size: 24px; font-weight: bold; margin-left: 10px;">
              ¥{{ totalPrice.toFixed(2) }}
            </span>
          </div>
          <el-button 
            type="primary" 
            size="large" 
            :disabled="selectedItems.length === 0"
            @click="handleSettle"
            style="width: 150px; height: 45px; font-size: 16px;"
          >
            去结算 ({{ selectedItems.length }})
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, computed, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import { ShoppingCart, Picture, Delete, Search, ArrowRight } from '@element-plus/icons-vue'

const router = useRouter()

const data = reactive({
  cartList: [],
  filteredCartList: [],
  searchKeyword: '',
  loading: false,
  selectAll: false
})

const user = computed(() => {
  return JSON.parse(localStorage.getItem('system-user') || '{}')
})

const selectedItems = computed(() => {
  return data.filteredCartList.filter(item => item.selected)
})

const totalPrice = computed(() => {
  return selectedItems.value.reduce((sum, item) => {
    return sum + item.price * item.num
  }, 0)
})

const getGoodsImg = (img) => {
  if (!img) return 'https://via.placeholder.com/80'
  if (img.startsWith('http')) return img
  return `http://192.168.88.1:9090/files/preview/${img}`
}

const loadCart = () => {
  if (!user.value.id) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  
  data.loading = true
  request.get(`/cart/selectByUserId/${user.value.id}`).then(res => {
    if (res.code === '200') {
      data.cartList = (res.data || []).map(item => ({
        ...item,
        selected: item.selected === true || item.selected === 1 || item.selected === 'true' || item.selected === '1' || item.selected === undefined
      }))
      data.filteredCartList = data.cartList
      updateSelectAllStatus()
    } else {
      ElMessage.error(res.msg || '加载购物车失败')
    }
  }).catch(err => {
    console.error('加载购物车失败:', err)
    ElMessage.error('加载购物车失败')
  }).finally(() => {
    data.loading = false
  })
}

const handleSearch = () => {
  const keyword = data.searchKeyword.trim().toLowerCase()
  if (!keyword) {
    data.filteredCartList = data.cartList
  } else {
    data.filteredCartList = data.cartList.filter(item => 
      item.goodsName && item.goodsName.toLowerCase().includes(keyword)
    )
  }
}

const handleItemSelect = () => {
  updateSelectAllStatus()
}

const updateSelectAllStatus = () => {
  data.selectAll = data.filteredCartList.length > 0 && data.filteredCartList.every(item => item.selected)
}

const handleSelectAll = (val) => {
  data.filteredCartList.forEach(item => {
    item.selected = val
  })
}

const handleNumChange = (row, val) => {
  if (val < 1) return
  
  request.put('/cart/updateNum', {
    id: row.id,
    num: val
  }).then(res => {
    if (res.code === '200') {
      row.num = val
      row.total = row.price * val
      ElMessage.success('数量已更新')
    } else {
      ElMessage.error(res.msg || '更新失败')
      loadCart()
    }
  }).catch(err => {
    console.error('更新数量失败:', err)
    ElMessage.error('更新失败')
    loadCart()
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定从购物车中删除该商品吗？删除后库存将恢复', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    request.delete(`/cart/delete/${row.id}`).then(res => {
      if (res.code === '200') {
        ElMessage.success('删除成功')
        loadCart()
      } else {
        ElMessage.error(res.msg || '删除失败')
      }
    })
  }).catch(() => {})
}

const deleteSelected = () => {
  if (selectedItems.value.length === 0) {
    ElMessage.warning('请选择要删除的商品')
    return
  }
  
  ElMessageBox.confirm(`确定删除选中的 ${selectedItems.value.length} 件商品吗？删除后库存将恢复`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const deletePromises = selectedItems.value.map(item => 
      request.delete(`/cart/delete/${item.id}`)
    )
    
    Promise.all(deletePromises).then(results => {
      const successCount = results.filter(r => r.code === '200').length
      ElMessage.success(`成功删除 ${successCount} 件商品`)
      loadCart()
    }).catch(err => {
      console.error('批量删除失败:', err)
      ElMessage.error('部分删除失败')
      loadCart()
    })
  }).catch(() => {})
}

const handleSettle = () => {
  if (selectedItems.value.length === 0) {
    ElMessage.warning('请选择要结算的商品')
    return
  }
  
  const goodsList = selectedItems.value.map(item => ({
    goodsId: item.goodsId,
    goodsName: item.goodsName,
    goodsImg: item.goodsImg,
    price: item.price,
    num: item.num,
    goodsSpecials: item.goodsSpecials,
    goodsUnit: item.goodsUnit,
    cartId: item.id
  }))
  
  const total = totalPrice.value.toFixed(2)
  const cartIds = selectedItems.value.map(item => item.id)
  
  router.push({
    path: '/settle',
    query: {
      goods: encodeURIComponent(JSON.stringify(goodsList)),
      total: total,
      cartIds: cartIds.join(',')
    }
  })
}

const goToGoodsDetail = (goodsId) => {
  if (!goodsId) {
    ElMessage.warning('商品信息错误')
    return
  }
  router.push({
    path: '/goodsDetail',
    query: { id: goodsId }
  })
}

onMounted(() => {
  loadCart()
})
</script>

<style scoped>
.card {
  padding: 20px;
  background: #fff;
  border-radius: 5px;
  margin-bottom: 10px;
}

.cart-header {
  margin-bottom: 10px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.header-actions {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}
</style>
