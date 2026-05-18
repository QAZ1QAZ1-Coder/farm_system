﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿<template>
  <div class="buy-container">
    <!-- 排序栏 -->
    <section class="filter-bar">
      <!-- 排序选项 -->
      <div class="sort-row">
        <div class="sort-group">
          <span 
            :class="['sort-btn', { active: data.sortBy === 'default' }]"
            @click="handleSortChange('default')"
          >综合</span>
          <span 
            :class="['sort-btn', { active: data.sortBy === 'sales' }]"
            @click="handleSortChange('sales')"
          >销量</span>
          <span 
            :class="['sort-btn', 'price-sort', { active: data.sortBy === 'priceAsc' || data.sortBy === 'priceDesc' }]"
            @click="handlePriceSort"
          >
            价格
            <i v-if="data.sortBy === 'priceAsc'" class="sort-icon">↑</i>
            <i v-else-if="data.sortBy === 'priceDesc'" class="sort-icon">↓</i>
          </span>
          <span 
            :class="['sort-btn', { active: data.sortBy === 'newest' }]"
            @click="handleSortChange('newest')"
          >新品</span>
        </div>
        <span class="result-count" v-if="data.total > 0">{{ data.total }} 件商品</span>
      </div>
    </section>

    <!-- 骨架屏 - 首次加载时显示 -->
    <div class="skeleton-grid" v-if="data.loading && data.goodsList.length === 0">
      <div class="skeleton-card" v-for="i in 8" :key="i">
        <div class="skeleton-image"></div>
        <div class="skeleton-info">
          <div class="skeleton-line skeleton-title"></div>
          <div class="skeleton-line skeleton-desc"></div>
          <div class="skeleton-footer">
            <div class="skeleton-price"></div>
            <div class="skeleton-sold"></div>
          </div>
        </div>
      </div>
    </div>

    <!-- 商品网格 - 懒加载 -->
    <div class="product-grid" v-else-if="data.goodsList.length > 0" ref="productGridRef">
      <div class="product-card" v-for="item in data.goodsList" :key="item.id" @click="goToDetail(item)">
        <div class="product-img-wrapper">
          <img class="product-img" :src="getImageUrl(item.img)" :alt="item.name" @error="handleImageError" />
        </div>
        <div class="product-info">
            <h3 class="product-name">{{ item.name }}</h3>
            <p class="product-desc">{{ item.descr }}</p>
            <span v-if="item.specials" class="product-badge" :class="getBadgeClass(item.specials)">{{ item.specials }}</span>
            <div class="product-footer">
              <p class="product-price">¥{{ item.price }} <span class="price-unit">{{ item.unit }}</span></p>
              <div class="sold-info">
                <span class="sold-text">已售 {{ item.sold || 0 }} 件</span>
              </div>
            </div>
          </div>
      </div>
    </div>

    <!-- 加载状态 -->
    <div class="loading-more" v-if="data.loading">
      <span class="loading-spinner"></span>
      <span>正在加载更多商品...</span>
    </div>

    <!-- 没有更多数据 -->
    <div class="no-more" v-else-if="data.goodsList.length > 0 && data.noMoreData">
      <span>—— 已经到底了 ——</span>
    </div>

    <!-- 分页 -->
    <div class="pagination-wrapper" v-if="data.total > data.pageSize">
      <el-pagination
        v-model:current-page="data.pageNum"
        :page-size="data.pageSize"
        :total="data.total"
        layout="prev, pager, next"
        @current-change="handlePageChange"
      />
    </div>

    <div class="no-data" v-else-if="data.goodsList.length === 0 && !data.loading">
      <div style="padding: 50px 0; text-align: center; font-size: 24px; color: #888">暂无农产品...</div>
    </div>

    <!-- 页脚 -->
    <footer class="footer">
      <div class="footer-container">
        <div class="footer-col">
          <span class="footer-logo">禾作计划</span>
          <p class="footer-about">禾作计划 - 让新鲜变得简单。我们致力于连接优质农场与千万家庭，提供高品质、可溯源的新鲜食材。</p>
        </div>
        <div class="footer-col">
          <h4 class="footer-title">快速链接</h4>
          <ul class="footer-links">
            <li><a href="#">关于我们</a></li>
            <li><a href="#">联系方式</a></li>
            <li><a href="#">帮助中心</a></li>
          </ul>
        </div>
        <div class="footer-col">
          <h4 class="footer-title">服务政策</h4>
          <ul class="footer-links">
            <li><a href="#">配送说明</a></li>
            <li><a href="#">隐私政策</a></li>
            <li><a href="#">售后服务</a></li>
          </ul>
        </div>
        <div class="footer-col">
          <h4 class="footer-title">关注我们</h4>
          <div class="social-icons">
            <button class="social-btn"><span class="material-symbols-outlined">rss_feed</span></button>
            <button class="social-btn"><span class="material-symbols-outlined">mail</span></button>
            <button class="social-btn"><span class="material-symbols-outlined">call</span></button>
          </div>
        </div>
      </div>
      <div class="footer-bottom">
        <p>© 2024 禾作计划 (Hezuo Jihua). All rights reserved. Providing fresh farm-to-table produce nationwide.</p>
      </div>
    </footer>
  </div>

  <!-- 商品详情弹窗 - 响应式调整 -->
  <el-dialog
      v-model="data.detailVisible"
      :title="data.currentProduct ? data.currentProduct.name : '商品详情'"
      :width="dialogWidth"
      class="product-detail-dialog"
  >
    <div v-if="data.currentProduct" class="detail-content">
      <!-- 商品图片 -->
      <div class="detail-image">
        <img
            :src="data.currentProduct.img"
            :alt="data.currentProduct.name"
        >
      </div>

      <!-- 商品信息 -->
      <div class="detail-info">
        <h2 class="detail-title">{{ data.currentProduct.name }}</h2>

        <!-- 商品描述 -->
        <div class="detail-section">
          <div class="section-label">商品描述</div>
          <p class="section-content">{{ data.currentProduct.descr }}</p>
        </div>

        <!-- 商品特色 -->
        <div class="detail-section">
          <div class="section-label">商品特色</div>
          <div class="product-feature-text">{{ data.currentProduct.specials }}</div>
        </div>

        <!-- 价格信息 -->
        <div class="detail-section">
          <div class="section-label">价格</div>
          <div class="price-display">
            ¥{{ data.currentProduct.price }}<span class="price-unit">/{{ data.currentProduct.unit }}</span>
          </div>
        </div>

        <!-- 库存信息 -->
        <div class="detail-section">
          <div class="section-label">库存信息</div>
          <div class="stock-display">
            当前库存: <span :class="{'low-stock': data.currentProduct.store <= 10}">{{ data.currentProduct.store }}{{ data.currentProduct.unit }}</span>
          </div>
          <div v-if="data.currentProduct.store <= 10" class="stock-warning">
            ⚠️ 库存紧张，欲购从速
          </div>
        </div>

        <!-- 地址信息 -->
        <div class="detail-section">
          <div class="section-label">收货地址</div>
          <div v-if="data.defaultAddress" class="selected-address">
            <div class="address-info">
              <div class="address-main">
                <span class="consignee">{{ data.defaultAddress.consignee }}</span>
                <span class="phone">{{ data.defaultAddress.phone }}</span>
                <el-tag type="danger" size="small">默认</el-tag>
              </div>
              <div class="address-detail">{{ data.defaultAddress.province }}{{ data.defaultAddress.city }}{{ data.defaultAddress.district }}{{ data.defaultAddress.detail }}</div>
            </div>
            <div class="address-actions">
              <el-button type="text" @click="showAddressSelectDialog">更换地址</el-button>
              <el-button type="text" @click="showAddressManager">管理地址</el-button>
            </div>
          </div>
          <div v-else class="no-address">
            <el-icon size="24" class="no-address-icon"><Location /></el-icon>
            <div>暂无默认收货地址</div>
            <el-button type="primary" @click="showAddressDialog" class="add-address-btn">
              添加收货地址
            </el-button>
          </div>
        </div>

        <!-- 购买操作区域 -->
        <div class="purchase-section">
          <div class="quantity-controls">
            <span class="quantity-label">购买数量:</span>
            <el-input-number
                v-model="data.detailNum"
                :min="0"
                :max="data.currentProduct.store"
                size="large"
                @change="handleDetailNumChange"
                class="detail-quantity-input"
            />
            <div class="detail-action-buttons">
              <el-button
                  type="warning"
                  size="large"
                  @click="addToCartFromDetail"
                  :disabled="data.detailNum <= 0 || !data.defaultAddress"
                  class="cart-button"
              >
                加入购物车
              </el-button>
              <el-button
                  type="primary"
                  size="large"
                  @click="goToSettle"
                  :disabled="data.detailNum <= 0 || !data.defaultAddress"
                  class="purchase-button"
              >
                立即购买
              </el-button>
            </div>
          </div>

          <!-- 总价显示 -->
          <div v-if="data.detailNum > 0" class="total-section">
            <span class="total-label">小计:</span>
            <div class="total-display">
              <div class="total-amount-large">
                ¥{{ (data.currentProduct.price * data.detailNum).toFixed(2) }}
              </div>
              <div class="total-detail">
                {{ data.detailNum }}{{ data.currentProduct.unit }} × ¥{{ data.currentProduct.price }}/{{ data.currentProduct.unit }}
              </div>
            </div>
          </div>

          <div v-if="!data.defaultAddress && data.detailNum > 0" class="address-warning-detail">
            请先设置默认收货地址
          </div>
        </div>
      </div>
    </div>
  </el-dialog>

  <!-- 地址选择弹窗 - 响应式调整 -->
  <el-dialog
      v-model="data.addressSelectVisible"
      title="选择收货地址"
      :width="dialogWidth"
      class="address-select-dialog"
  >
    <div v-if="data.addressList.length > 0" class="address-list">
      <div
          v-for="address in data.addressList"
          :key="address.id"
          :class="['address-select-item', { 'selected': data.selectedTempAddressId === address.id }]"
          @click="selectTempAddress(address.id)"
      >
        <div class="address-info">
          <div class="address-main">
            <span class="consignee">{{ address.consignee }}</span>
            <span class="phone">{{ address.phone }}</span>
            <el-tag v-if="address.isDefault" type="danger" size="small">默认</el-tag>
          </div>
          <div class="address-detail">{{ address.province }}{{ address.city }}{{ address.district }}{{ address.detail }}</div>
        </div>
      </div>
    </div>
    <div v-else class="no-address-message">
      暂无收货地址
    </div>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="data.addressSelectVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmAddressChange" :disabled="!data.selectedTempAddressId">确认选择</el-button>
        <el-button @click="showAddressDialog">添加新地址</el-button>
      </div>
    </template>
  </el-dialog>

  <!-- 地址管理弹窗 - 响应式调整 -->
  <el-dialog
      v-model="data.addressDialogVisible"
      title="添加收货地址"
      :width="dialogWidth"
      class="address-dialog"
  >
    <el-form :model="data.addressForm" label-width="80px" :rules="data.addressRules" ref="addressFormRef">
      <el-form-item label="收货人" prop="consignee">
        <el-input v-model="data.addressForm.consignee" placeholder="请输入收货人姓名"></el-input>
      </el-form-item>
      <el-form-item label="手机号" prop="phone">
        <el-input v-model="data.addressForm.phone" placeholder="请输入手机号"></el-input>
      </el-form-item>

      <!-- 手动输入省市区 - 响应式布局 -->
      <el-row :gutter="10" class="address-row">
        <el-col :xs="24" :sm="8">
          <el-form-item label="省份" prop="province">
            <el-input v-model="data.addressForm.province" placeholder="省"></el-input>
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="8">
          <el-form-item label="城市" prop="city">
            <el-input v-model="data.addressForm.city" placeholder="市"></el-input>
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="8">
          <el-form-item label="区域" prop="district">
            <el-input v-model="data.addressForm.district" placeholder="区/县"></el-input>
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item label="详细地址" prop="detail">
        <el-input
            v-model="data.addressForm.detail"
            type="textarea"
            placeholder="请输入详细地址"
            :rows="3"
        ></el-input>
      </el-form-item>
      <el-form-item label="默认地址">
        <el-switch v-model="data.addressForm.isDefault"></el-switch>
        <div class="default-tip">
          设置为默认收货地址
        </div>
      </el-form-item>
    </el-form>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="data.addressDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveAddress">保存</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import {reactive, ref, nextTick, computed, onMounted, onUnmounted, watch} from "vue";
import request from "@/utils/request"
import { ElMessage } from 'element-plus'
import { Plus, Location } from '@element-plus/icons-vue'
import { useRouter, useRoute } from 'vue-router'
import { getImageUrl } from '@/utils/image'

const addressFormRef = ref()
const productGridRef = ref()
const router = useRouter()
const route = useRoute()

const data = reactive({
  categoryList: [],
  pageNum: 1,
  pageSize: 60,
  total: 0,
  goodsList: [],
  searchKeyword: '',
  activeCategoryId: null,
  
  // 排序相关
  sortBy: 'default', // default, sales, priceAsc, priceDesc, newest

  // 懒加载相关
  loading: false,
  noMoreData: false,

  // 地址相关数据
  addressList: [],
  defaultAddress: null,
  addressSelectVisible: false,
  selectedTempAddressId: null,
  addressDialogVisible: false,
  addressForm: {
    consignee: '',
    phone: '',
    province: '',
    city: '',
    district: '',
    detail: '',
    isDefault: true
  },
  addressRules: {
    consignee: [
      { required: true, message: '请输入收货人姓名', trigger: 'blur' }
    ],
    phone: [
      { required: true, message: '请输入手机号码', trigger: 'blur' },
      { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
    ],
    province: [
      { required: true, message: '请输入省份', trigger: 'blur' }
    ],
    city: [
      { required: true, message: '请输入城市', trigger: 'blur' }
    ],
    district: [
      { required: true, message: '请输入区域', trigger: 'blur' }
    ],
    detail: [
      { required: true, message: '请输入详细地址', trigger: 'blur' }
    ]
  },
  // 详情弹窗相关数据
  detailVisible: false,
  currentProduct: null,
  detailNum: 0,

  // 响应式相关
  windowWidth: window.innerWidth
})

// 获取当前用户信息
const getUserInfo = () => {
  const userStr = localStorage.getItem('system-user');
  console.log('=== 获取用户信息 ===');
  console.log('LocalStorage system-user:', userStr);
  try {
    const user = userStr ? JSON.parse(userStr) : {};
    console.log('解析后的用户信息:', user);
    return user;
  } catch (e) {
    console.error('解析用户信息失败:', e);
    return {};
  }
};

// 计算属性：是否为移动设备
const isMobile = computed(() => {
  return data.windowWidth < 768
})

// 计算属性：弹窗宽度
const dialogWidth = computed(() => {
  if (data.windowWidth < 768) {
    return '90%'
  } else if (data.windowWidth < 992) {
    return '80%'
  } else {
    return '800px'
  }
})

// 监听窗口大小变化
const handleResize = () => {
  data.windowWidth = window.innerWidth
}

// 在 setup 阶段就设置路由参数（在 watch 的 immediate 触发之前）
const initRouteParams = () => {
  const categoryId = route.query.categoryId
  const categoryName = route.query.categoryName
  const searchKeyword = route.query.search
  
  if (categoryId) {
    console.log('从首页跳转，分类ID:', categoryId, '分类名称:', categoryName)
    data.activeCategoryId = parseInt(categoryId)
  }
  
  if (searchKeyword) {
    console.log('从首页搜索跳转，关键词:', searchKeyword)
    data.searchKeyword = searchKeyword
  }
  
  console.log('【搜索】路由参数初始化完成:', {
    categoryId: data.activeCategoryId,
    searchKeyword: data.searchKeyword
  })
}

// 立即执行参数初始化（在 watch 之前）
initRouteParams()

onMounted(() => {
  window.addEventListener('resize', handleResize)
  window.addEventListener('scroll', handleScroll)

  // 加载地址列表
  loadAddresses();
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  window.removeEventListener('scroll', handleScroll)
})

// 加载地址列表并设置默认地址
const loadAddresses = () => {
  const user = getUserInfo();
  console.log('加载地址列表，用户ID:', user.id)

  if (!user.id) {
    console.log('用户未登录，跳过加载地址')
    data.addressList = []
    data.defaultAddress = null
    return
  }

  const apiUrl = `/api/address/selectByUserId/${user.id}`

  request.get(apiUrl).then(res => {
    console.log('地址列表响应:', res)
    if (res.code === '200') {
      data.addressList = res.data || []
      console.log('加载到的地址数量:', data.addressList.length)

      // 查找默认地址
      data.defaultAddress = data.addressList.find(item => item.isDefault) || null

      if (data.defaultAddress) {
        console.log('找到默认地址:', data.defaultAddress.id)
      } else if (data.addressList.length > 0) {
        // 如果没有默认地址，使用第一个地址
        data.defaultAddress = data.addressList[0]
        console.log('使用第一个地址作为默认:', data.defaultAddress.id)
      } else {
        data.defaultAddress = null
        console.log('没有可用地址')
      }
    } else {
      console.error('加载地址失败:', res.msg)
      data.addressList = []
      data.defaultAddress = null
    }
  }).catch(error => {
    console.error('加载地址异常:', error)
    data.addressList = []
    data.defaultAddress = null
  })
}

// 显示地址选择弹窗
const showAddressSelectDialog = () => {
  data.selectedTempAddressId = data.defaultAddress ? data.defaultAddress.id : null
  data.addressSelectVisible = true
}

// 选择临时地址
const selectTempAddress = (addressId) => {
  data.selectedTempAddressId = addressId
}

// 确认地址变更
const confirmAddressChange = () => {
  if (!data.selectedTempAddressId) {
    ElMessage.warning('请选择一个地址')
    return
  }

  const selectedAddress = data.addressList.find(item => item.id === data.selectedTempAddressId)
  if (selectedAddress) {
    data.defaultAddress = selectedAddress
    ElMessage.success('地址已更换')
    data.addressSelectVisible = false
  }
}

// 显示地址管理页面
const showAddressManager = () => {
  router.push('/address')
}

// 显示地址弹窗
const showAddressDialog = () => {
  data.addressForm = {
    consignee: '',
    phone: '',
    province: '',
    city: '',
    district: '',
    detail: '',
    isDefault: true // 新地址默认设为默认地址
  }
  data.addressDialogVisible = true

  // 重置表单验证
  nextTick(() => {
    if (addressFormRef.value) {
      addressFormRef.value.clearValidate()
    }
  })
}

// 保存地址
const saveAddress = () => {
  if (!addressFormRef.value) return

  addressFormRef.value.validate((valid) => {
    if (!valid) {
      ElMessage.warning('请填写完整的地址信息')
      return
    }

    const user = getUserInfo();
    const addressData = {
      ...data.addressForm,
      userId: user.id
    }

    console.log('保存地址数据:', addressData)

    request.post('/api/address/add', addressData).then(res => {
      console.log('保存地址响应:', res)
      if (res.code === '200') {
        ElMessage.success('地址保存成功')
        data.addressDialogVisible = false
        // 重新加载地址列表
        loadAddresses()
      } else {
        ElMessage.error(res.msg || '保存失败')
      }
    }).catch(error => {
      console.error('保存地址异常:', error)
      ElMessage.error('保存失败，请重试')
    })
  })
}

// 显示商品详情
const showProductDetail = (product) => {
  data.currentProduct = product
  data.detailNum = product.num || 0
  data.detailVisible = true

  // 确保地址列表已加载
  if (!data.defaultAddress) {
    loadAddresses()
  }
}

// 详情页数量变化
const handleDetailNumChange = (value) => {
  if (value > data.currentProduct.store) {
    data.detailNum = data.currentProduct.store
    ElMessage.warning(`数量不能超过库存量 ${data.currentProduct.store}`)
  }
}

// 从详情页购买
const buyFromDetail = () => {
  const user = getUserInfo();
  
  if (!user.id) {
    ElMessage.warning('请先登录');
    router.push('/login');
    return;
  }
  
  if (data.detailNum <= 0) {
    ElMessage.warning('请选择购买数量')
    return
  }

  if (data.detailNum > data.currentProduct.store) {
    ElMessage.warning('购买数量不能超过库存')
    return
  }

  if (!data.defaultAddress) {
    ElMessage.warning('请先设置默认收货地址')
    return
  }

  const orderData = {
    goodsId: data.currentProduct.id,
    goodsName: data.currentProduct.name,
    goodsImg: data.currentProduct.img,
    price: data.currentProduct.price,
    num: data.detailNum,
    total: (data.currentProduct.price * data.detailNum).toFixed(2),
    userName: user.name,
    userId: user.id,
    status: '待支付',
    time: formatDateTime(new Date()),
    specials: data.currentProduct.specials,
    unit: data.currentProduct.unit,
    addressId: data.defaultAddress.id,
    addressInfo: `${data.defaultAddress.consignee} ${data.defaultAddress.phone} ${data.defaultAddress.province}${data.defaultAddress.city}${data.defaultAddress.district}${data.defaultAddress.detail}`
  }

  request.post('/api/orders/add', orderData).then(res => {
    if (res.code === '200') {
      ElMessage.success('购买成功，请在订单管理中查看')

      // 更新主列表中的数量
      const goods = data.goodsList.find(item => item.id === data.currentProduct.id)
      if (goods) {
        goods.num = 0
        goods.total = 0
      }

      // 更新库存显示
      data.currentProduct.store -= data.detailNum

      // 重置并关闭弹窗
      data.detailNum = 0
      data.detailVisible = false

      // 重新加载数据确保库存同步
      load()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 从列表页加入购物车
const addToCart = (goods) => {
  const user = getUserInfo();
  
  if (!user.id) {
    ElMessage.warning('请先登录');
    router.push('/login');
    return;
  }
  
  if (!data.defaultAddress) {
    ElMessage.warning('请先设置默认收货地址')
    return
  }
  
  if (goods.num <= 0) {
    ElMessage.warning('请选择商品数量')
    return
  }

  const cartData = {
    userId: user.id,
    goodsId: goods.id,
    num: goods.num,
    price: goods.price,
    addressId: data.defaultAddress.id
  }

  request.post('/api/cart/add', cartData).then(res => {
    if (res.code === '200') {
      ElMessage.success('已加入购物车')
      goods.num = 0
      goods.total = 0
    } else {
      ElMessage.error(res.msg || '加入购物车失败')
    }
  }).catch(err => {
    console.error('加入购物车失败:', err)
    ElMessage.error('加入购物车失败')
  })
}

// 从详情页加入购物车
const addToCartFromDetail = () => {
  const user = getUserInfo();
  
  if (!user.id) {
    ElMessage.warning('请先登录');
    router.push('/login');
    return;
  }
  
  if (data.detailNum <= 0) {
    ElMessage.warning('请选择购买数量')
    return
  }

  if (data.detailNum > data.currentProduct.store) {
    ElMessage.warning('购买数量不能超过库存')
    return
  }

  if (!data.defaultAddress) {
    ElMessage.warning('请先设置默认收货地址')
    return
  }

  const cartData = {
    userId: user.id,
    goodsId: data.currentProduct.id,
    num: data.detailNum,
    price: data.currentProduct.price,
    addressId: data.defaultAddress.id
  }

  request.post('/api/cart/add', cartData).then(res => {
    if (res.code === '200') {
      ElMessage.success('已加入购物车')
      
      const goods = data.goodsList.find(item => item.id === data.currentProduct.id)
      if (goods) {
        goods.num = 0
        goods.total = 0
      }
      
      data.detailNum = 0
      data.detailVisible = false
      load()
    } else {
      ElMessage.error(res.msg || '加入购物车失败')
    }
  }).catch(err => {
    console.error('加入购物车失败:', err)
    ElMessage.error('加入购物车失败')
  })
}

// 页码变化
const handleCurrentChange = (pageNum) => {
  data.pageNum = pageNum
  load()
}

// 分页切换（点击页码时使用）
const handlePageChange = (page) => {
  data.pageNum = page
  window.scrollTo({ top: 0, behavior: 'smooth' })
  load(true)
}

// 每页条数变化
const handleSizeChange = (pageSize) => {
  data.pageSize = pageSize
  data.pageNum = 1
  load(true)
}

// 滚动监听 - 实现懒加载
const handleScroll = () => {
  if (data.loading || data.noMoreData) return

  const scrollTop = window.pageYOffset || document.documentElement.scrollTop
  const clientHeight = document.documentElement.clientHeight
  const scrollHeight = document.documentElement.scrollHeight

  // 距离底部200px时触发加载
  if (scrollTop + clientHeight >= scrollHeight - 200) {
    loadMore()
  }
}

// 加载更多数据
const loadMore = () => {
  if (data.loading || data.noMoreData) return
  data.pageNum++
  load(false)
}

// 重置并重新加载
const resetAndReload = () => {
  data.pageNum = 1
  data.goodsList = []
  data.noMoreData = false
  data.loading = false
  load(true)
}

// 购买商品
// 方法1：直接购买（商品列表页）
const buy = (goods) => {
  const user = getUserInfo();
  
  if (!user.id) {
    ElMessage.warning('请先登录');
    router.push('/login');
    return;
  }
  
  if (!data.defaultAddress) {
    ElMessage.warning('请先设置默认收货地址')
    return
  }
  let orderData = {
    goodsId: goods.id,// 商品ID
    goodsName: goods.name,// 商品名称
    goodsImg: goods.img,// 商品图片
    price: goods.price,// 单价
    num: goods.num,//购买数量
    total: goods.total,//总价
    userName: user.name,// 用户名
    userId: user.id,// 用户ID
    status: '待支付',// 订单状态
    time: formatDateTime(new Date()),// 下单时间
    specials: goods.specials,// 商品特色
    unit: goods.unit,// 商品单位
    addressId: data.defaultAddress.id,// 收货地址ID
    addressInfo: `${data.defaultAddress.consignee} ${data.defaultAddress.phone}
     ${data.defaultAddress.province}${data.defaultAddress.city}
     ${data.defaultAddress.district}${data.defaultAddress.detail}`// 收货地址信息
  }
  //第一步：发送POST请求到后端
  request.post('/api/orders/add', orderData).then(res => {
    if (res.code === '200') {
      ElMessage.success('购买成功，请在订单管理中查看')
      // 重置商品数量
      goods.num = 0
      goods.total = 0
      // 重新加载更新库存
      load()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

const handleBuy = (goods) => {
  goods.total = (goods.price * goods.num).toFixed(2)
}

const goToDetail = (goods) => {
  router.push({
    path: '/goodsDetail',
    query: { id: goods.id }
  })
}

const goToSettle = () => {
  if (data.detailNum <= 0) {
    ElMessage.warning('请选择购买数量')
    return
  }

  if (data.detailNum > data.currentProduct.store) {
    ElMessage.warning('购买数量不能超过库存')
    return
  }

  if (!data.defaultAddress) {
    ElMessage.warning('请先设置默认收货地址')
    return
  }

  const goodsData = [{
    goodsId: data.currentProduct.id,
    goodsName: data.currentProduct.name,
    goodsImg: data.currentProduct.img,
    price: data.currentProduct.price,
    num: data.detailNum,
    merchantId: data.currentProduct.merchantId,
    goodsSpecials: data.currentProduct.specials,
    goodsUnit: data.currentProduct.unit
  }]

  const total = (data.currentProduct.price * data.detailNum).toFixed(2)

  router.push({
    path: '/settle',
    query: {
      goods: encodeURIComponent(JSON.stringify(goodsData)),
      address: encodeURIComponent(JSON.stringify(data.defaultAddress)),
      total: total
    }
  })
}



// 搜索功能
const handleSearch = () => {
  resetAndReload()
}

// 获取当前选中分类名称
const getCurrentCategoryName = () => {
  if (data.activeCategoryId === null) return '全部分类'
  const category = data.categoryList.find(item => item.id === data.activeCategoryId)
  return category ? category.name : '分类'
}

// 实时搜索
const handleInput = () => {
  resetAndReload()
}

// 重置搜索条件
const handleReset = () => {
  data.searchKeyword = ''
  data.activeCategoryId = null
  data.sortBy = 'default'
  resetAndReload()
}

// 分类切换
const handleCategoryChange = (categoryId) => {
  data.activeCategoryId = categoryId
  resetAndReload()
}

// 排序切换
const handleSortChange = (sortType) => {
  data.sortBy = sortType
  resetAndReload()
}

// 价格排序切换（升序/降序）
const handlePriceSort = () => {
  if (data.sortBy === 'priceAsc') {
    data.sortBy = 'priceDesc'
  } else {
    data.sortBy = 'priceAsc'
  }
  resetAndReload()
}

// 获取分类数据（公开接口，无需登录）
request.get('/api/category/selectAll').then(res => {
  data.categoryList = res.data
})

// 分页查询（支持懒加载）
const load = (isFirstLoad = false) => {
  console.log('【搜索】load() 函数开始执行, 参数:', { isFirstLoad, loading: data.loading })
  console.log('【搜索】当前状态:', {
    activeCategoryId: data.activeCategoryId,
    searchKeyword: data.searchKeyword,
    routeCategoryId: route.query.categoryId,
    routeSearch: route.query.search
  })
  
  // 防止重复加载
  if (data.loading) {
    console.log('【搜索】⚠️ 正在加载中，跳过本次请求')
    return
  }
  
  data.loading = true
  console.log('【搜索】✅ 设置 loading=true，准备发送请求')

  // 构建请求参数 - 使用 name 参数（与微信小程序保持一致）
  const params = {
    pageNum: data.pageNum,
    pageSize: data.pageSize,
    name: data.searchKeyword || undefined,  // 使用 name 而不是 searchKeyword
    sortBy: data.sortBy !== 'default' ? data.sortBy : undefined
  }
  
  if (data.activeCategoryId !== null && data.activeCategoryId !== undefined) {
    params.categoryId = data.activeCategoryId
    console.log('【搜索】✅ 添加分类筛选参数:', params.categoryId)
  } else {
    console.log('【搜索】⚠️ 没有分类筛选，activeCategoryId:', data.activeCategoryId)
  }

  console.log('【搜索】发送请求参数:', params)

  request.get('/api/goods/selectPage', { params }).then(res => {
    console.log('【搜索】API响应:', res)
    const newList = res.data?.list || []
    data.total = res.data?.total || 0

    // 处理商品数据
    newList.forEach(item => {
      item.num = item.num || 0
      item.total = item.total || 0
      item.sold = item.sold || 0
    })

    if (isFirstLoad) {
      // 首次加载：替换数据
      data.goodsList = newList
    } else {
      // 追加数据（懒加载）
      data.goodsList = [...data.goodsList, ...newList]
    }

    // 判断是否还有更多数据
    if (data.goodsList.length >= data.total) {
      data.noMoreData = true
    }

    data.loading = false
  }).catch(err => {
    console.error('加载商品失败:', err)
    data.loading = false
    ElMessage.error('加载商品失败')
  })
}

// 监听路由参数变化（用于接收顶部导航的搜索关键词）
watch(() => route.query.search, (newKeyword, oldKeyword) => {
  console.log('【搜索】检测到顶部导航搜索:', { newKeyword, oldKeyword })
  
  // 只在有搜索关键词时更新，避免覆盖已有的搜索词
  if (newKeyword !== undefined) {
    data.searchKeyword = newKeyword || ''
  }
  
  // 重置分页并重新加载
  data.pageNum = 1
  data.goodsList = []
  data.loading = false
  
  // 执行搜索查询（包括空字符串情况）
  load(true)
})

// 监听路由参数变化（用于接收首页分类跳转）
watch(() => route.query.categoryId, (newCategoryId, oldCategoryId) => {
  console.log('【分类】检测到分类参数变化:', { newCategoryId, oldCategoryId })
  
  // 更新分类ID
  if (newCategoryId !== undefined && newCategoryId !== null) {
    data.activeCategoryId = parseInt(newCategoryId)
    console.log('【分类】设置 activeCategoryId:', data.activeCategoryId)
  } else {
    data.activeCategoryId = null
  }
  
  // 重置分页并重新加载
  data.pageNum = 1
  data.goodsList = []
  data.loading = false
  
  // 执行查询
  load(true)
}, { immediate: true })

// 快速加入购物车
const addToCartQuick = (goods) => {
  console.log('=== 快速加入购物车开始 ===');
  const user = getUserInfo();
  console.log('当前用户信息:', user);
  console.log('用户ID:', user.id);
  console.log('用户Token:', user.token);
  
  if (!user.id) {
    ElMessage.warning('请先登录');
    router.push('/login');
    return;
  }
  
  if (!data.defaultAddress) {
    ElMessage.warning('请先设置默认收货地址');
    showAddressDialog();
    return;
  }
  
  // 默认购买数量为1
  const cartData = {
    userId: user.id,
    goodsId: goods.id,
    num: 1,
    price: goods.price,
    addressId: data.defaultAddress.id
  };

  console.log('加入购物车数据:', cartData);

  request.post('/api/cart/add', cartData).then(res => {
    console.log('加入购物车响应:', res);
    if (res.code === '200') {
      ElMessage.success('已加入购物车');
    } else {
      ElMessage.error(res.msg || '加入购物车失败');
    }
  }).catch(err => {
    console.error('加入购物车失败:', err);
    ElMessage.error('加入购物车失败');
  }).finally(() => {
    console.log('=== 快速加入购物车结束 ===');
  });
}

const handleImageError = (event) => {
  event.target.src = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
}

const getBadgeClass = (specials) => {
  if (specials.includes('热销')) {
    return 'badge-hot'
  } else if (specials.includes('新品')) {
    return 'badge-new'
  }
  return ''
}

const formatDateTime = (date) => {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

// 初始化
load()
loadAddresses()
</script>

<style scoped>
/* 购买页面容器 */
.buy-container {
  width: 100%;
  margin: 0 auto;
  padding: 5px 1rem 0.75rem;
  box-sizing: border-box;
}

/* 排序栏 */
.filter-bar {
  background: #fff;
  border-radius: 8px;
  padding: 12px 16px;
  margin-bottom: 16px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

/* 当前分类标签 */
.category-tag-row {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
  padding-bottom: 10px;
  border-bottom: 1px solid #f0f0f0;
}

.category-tag {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  background: linear-gradient(135deg, #e8f5e9 0%, #c8e6c9 100%);
  color: #2e7d32;
  font-size: 13px;
  font-weight: 500;
  border-radius: 20px;
  border: 1px solid #a5d6a7;
}

.tag-icon {
  font-style: normal;
}

.tag-close {
  cursor: pointer;
  margin-left: 4px;
  opacity: 0.7;
  transition: opacity 0.2s;
  font-size: 14px;
  padding: 2px;
}

.tag-close:hover {
  opacity: 1;
}

/* 排序选项行 */
.sort-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.sort-group {
  display: flex;
  align-items: center;
  gap: 4px;
}

.sort-btn {
  padding: 5px 14px;
  font-size: 13px;
  color: #666;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s ease;
  position: relative;
}

.sort-btn:hover {
  color: #2d7a4c;
  background: #f5f7fa;
}

.sort-btn.active {
  color: #1a7a4c;
  font-weight: 600;
  background: transparent;
}

.sort-btn.active::after {
  content: '';
  position: absolute;
  bottom: 2px;
  left: 50%;
  transform: translateX(-50%);
  width: 16px;
  height: 2px;
  background: #1a7a4c;
  border-radius: 1px;
}

.price-sort {
  display: inline-flex;
  align-items: center;
  gap: 2px;
}

.sort-icon {
  font-size: 11px;
  font-style: normal;
  color: #1a7a4c;
  font-weight: bold;
}

.result-count {
  font-size: 12px;
  color: #999;
}

/* 骨架屏样式 */
.skeleton-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 4px;
  margin-bottom: 3rem;
}

.skeleton-card {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.skeleton-image {
  width: 100%;
  height: 200px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
}

.skeleton-info {
  padding: 12px;
}

.skeleton-line {
  height: 14px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
  border-radius: 4px;
  margin-bottom: 8px;
}

.skeleton-title {
  width: 80%;
}

.skeleton-desc {
  width: 60%;
}

.skeleton-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 8px;
}

.skeleton-price {
  width: 60px;
  height: 18px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
  border-radius: 4px;
}

.skeleton-sold {
  width: 50px;
  height: 12px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
  border-radius: 4px;
}

@keyframes shimmer {
  0% {
    background-position: 200% 0;
  }
  100% {
    background-position: -200% 0;
  }
}


/* 搜索框 */
.search-container {
  margin-bottom: 2rem;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 1rem;
}

.search-bar {
  display: flex;
  align-items: center;
  background-color: #e0e0e0;
  border-radius: 9999px;
  padding: 0.5rem 1rem;
  gap: 0.75rem;
  box-shadow: inset 0 2px 4px 0 rgba(0, 0, 0, 0.1);
  min-width: 300px;
  max-width: 500px;
  width: 100%;
}

.merchant-search-bar {
  display: flex;
  align-items: center;
  background-color: #e0e0e0;
  border-radius: 9999px;
  padding: 0.5rem 1rem;
  gap: 0.75rem;
  box-shadow: inset 0 2px 4px 0 rgba(0, 0, 0, 0.1);
  min-width: 300px;
  max-width: 500px;
  width: 100%;
}

.search-bar .material-symbols-outlined,
.merchant-search-bar .material-symbols-outlined {
  color: var(--outline);
}

.search-input {
  background: transparent;
  border: none;
  font-size: 0.875rem;
  font-weight: 500;
  width: 100%;
  outline: none;
}

.reset-btn {
  background: transparent;
  border: none;
  color: var(--outline);
  cursor: pointer;
  padding: 0.25rem;
  border-radius: 50%;
  transition: background-color 0.3s;
}

.reset-btn:hover {
  background-color: rgba(0, 0, 0, 0.05);
}

/* 商品网格 */
.product-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 4px;
  margin-bottom: 3rem;
}

.product-card {
  background-color: white;
  border-radius: 0.5rem;
  padding: 0.75rem;
  transition: all 0.3s;
  cursor: pointer;
  display: flex;
  flex-direction: column;
  height: auto;
  min-height: 380px;
  overflow: visible;
  border: 1px solid #f0f0f0;
}

.product-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 20px -4px rgba(27, 28, 26, 0.15);
  border-color: #2d6a4f;
}

.product-img-wrapper {
  position: relative;
  width: 100%;
  height: 160px;
  border-radius: 0.375rem;
  overflow: hidden;
  margin-bottom: 0.875rem;
  flex-shrink: 0;
  background-color: #f8f9fa;
}

.product-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: center;
  display: block;
  transition: transform 0.6s cubic-bezier(0.25, 0.46, 0.45, 0.94);
}

.product-card:hover .product-img {
  transform: scale(1.08);
}

.product-badge {
  display: block;
  margin: 0.125rem 0;
  padding: 0;
  font-size: 0.75rem;
  font-weight: bold;
  color: #715c00;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}



.product-info {
  padding: 0 0.125rem;
  text-align: left;
  display: flex;
  flex-direction: column;
  flex: 1;
  overflow: visible;
}

.product-name {
  font-family: 'Epilogue', sans-serif;
  font-weight: 700;
  font-size: 1rem;
  color: #1b1c1a;
  margin-bottom: 0.5rem;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.product-desc {
  color: #666;
  font-size: 0.82rem;
  margin-bottom: 0.5rem;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.product-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: auto;
  padding-top: 0.75rem;
  flex-shrink: 0;
  border-top: 1px solid #f5f5f5;
}

.product-price {
  font-family: 'Epilogue', sans-serif;
  font-weight: 900;
  color: #ff4400;
  font-size: 1.25rem;
}

.price-unit {
  font-size: 0.8rem;
  color: #999;
  font-weight: 500;
}

.cart-btn {
  width: 3rem;
  height: 3rem;
  border-radius: 9999px;
  background: linear-gradient(to bottom right, #154212, #2d5a27);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  border: none;
  cursor: pointer;
  transition: transform 0.2s;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
}

.cart-btn:active {
  transform: scale(0.9);
}

/* 旗舰店信息 */
.sold-info {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0.5rem 1rem;
  background-color: #f0f5f0;
  border-radius: 9999px;
  font-size: 0.75rem;
  color: #4a6544;
  font-weight: 500;
}

.sold-text {
  display: flex;
  align-items: center;
  gap: 0.25rem;
}

/* 无数据状态 */
.no-data {
  padding: 50px 0;
  text-align: center;
  font-size: 24px;
  color: #888;
}

/* 懒加载状态 */
.loading-more {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  padding: 30px 0;
  color: #666;
  font-size: 14px;
}

.loading-spinner {
  display: inline-block;
  width: 20px;
  height: 20px;
  border: 3px solid rgba(21, 66, 18, 0.1);
  border-top-color: #154212;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.no-more {
  text-align: center;
  padding: 30px 0;
  color: #999;
  font-size: 14px;
}

/* 分页 */
.pagination-wrapper {
  display: flex;
  justify-content: center;
  padding: 30px 0;
}

.pagination-wrapper :deep(.el-pagination) {
  --el-pagination-button-bg-color: #f5f5f0;
  --el-pagination-hover-color: #154212;
}

.pagination-wrapper :deep(.el-pager li.is-active) {
  background-color: #154212;
}

/* 详情弹窗样式 */
.detail-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.product-feature-text {
  color: #715c00;
  font-size: 0.875rem;
  font-weight: bold;
  margin: 0;
}

.detail-image {
  flex-shrink: 0;
  text-align: center;
}

.detail-image img {
  width: 100%;
  max-width: 300px;
  height: auto;
  object-fit: cover;
  border-radius: 8px;
}

.detail-info {
  flex: 1;
}

.detail-title {
  margin: 0 0 15px 0;
  color: #333;
  font-size: 20px;
  line-height: 1.3;
}

.detail-section {
  margin-bottom: 15px;
}

.section-label {
  color: #909399;
  font-size: 14px;
  margin-bottom: 5px;
}

.section-content {
  color: #666;
  line-height: 1.6;
  margin: 0;
  font-size: 15px;
}

.price-display {
  font-size: 24px;
  color: red;
  font-weight: bold;
}

.price-unit {
  font-size: 16px;
  color: #666;
  margin-left: 5px;
}

.stock-display {
  color: #666;
  font-size: 15px;
}

.low-stock {
  color: #E6A23C;
}

.stock-warning {
  color: #E6A23C;
  font-size: 13px;
  margin-top: 2px;
}

.no-address {
  text-align: center;
  padding: 20px;
  color: #909399;
}

.no-address-icon {
  margin-bottom: 10px;
}

.add-address-btn {
  margin-top: 10px;
}

.purchase-section {
  margin-top: 25px;
  padding-top: 20px;
  border-top: 1px solid #eee;
}

.quantity-controls {
  display: flex;
  flex-direction: column;
  gap: 15px;
  margin-bottom: 15px;
}

.quantity-label {
  color: #606266;
  font-size: 15px;
}

.detail-quantity-input {
  width: 100%;
  max-width: 200px;
}

.detail-action-buttons {
  display: flex;
  gap: 10px;
  width: 100%;
}

.cart-button {
  flex: 1;
  min-width: 120px;
}

.purchase-button {
  flex: 1;
  min-width: 120px;
}

.total-section {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #f8f9fa;
  padding: 12px 15px;
  border-radius: 6px;
  margin-bottom: 15px;
}

.total-label {
  color: #606266;
  font-size: 15px;
}

.total-amount-large {
  font-size: 20px;
  color: red;
  font-weight: bold;
}

.total-detail {
  color: #909399;
  font-size: 13px;
  margin-top: 2px;
}

.address-warning-detail {
  color: #e6a23c;
  font-size: 13px;
  text-align: center;
  margin-top: 10px;
}

@media (min-width: 768px) {
  .detail-content {
    flex-direction: row;
  }

  .detail-image img {
    width: 300px;
    height: 300px;
  }

  .quantity-controls {
    flex-direction: row;
    align-items: center;
    flex-wrap: wrap;
  }

  .detail-quantity-input {
    width: 150px;
    max-width: 150px;
  }

  .detail-action-buttons {
    width: auto;
    flex: 0 0 auto;
  }

  .cart-button,
  .purchase-button {
    width: auto;
    min-width: 120px;
  }
}

/* 地址选择弹窗样式 */
.address-list {
  max-height: 400px;
  overflow-y: auto;
}

.address-select-item {
  padding: 15px;
  border: 1px solid #e9ecef;
  border-radius: 8px;
  margin-bottom: 10px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.address-select-item:hover {
  border-color: #409eff;
  background-color: #f0f7ff;
}

.address-select-item.selected {
  border-color: #409eff;
  background-color: #f0f7ff;
}

.no-address-message {
  text-align: center;
  padding: 40px 20px;
  color: #909399;
}

.dialog-footer {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  justify-content: center;
}

@media (min-width: 576px) {
  .dialog-footer {
    justify-content: flex-end;
    flex-wrap: nowrap;
  }
}

/* 地址表单样式 */
.address-row {
  margin-bottom: 0;
}

.default-tip {
  font-size: 12px;
  color: #666;
  margin-top: 5px;
}

/* 弹窗头部优化 */
:deep(.product-detail-dialog .el-dialog__header) {
  border-bottom: 1px solid #eee;
  margin-right: 0;
  padding: 15px 20px;
}

:deep(.product-detail-dialog .el-dialog__body) {
  padding: 20px;
}

/* 响应式 */
@media (max-width: 1200px) {
  .product-grid {
    grid-template-columns: repeat(5, 1fr);
    gap: 4px;
  }
  
  .product-img-wrapper {
    height: 115px;
  }
  
  .product-card {
    padding: 0.4rem;
    height: 260px;
    max-height: 260px;
  }
}

@media (max-width: 1024px) {
  .product-grid {
    grid-template-columns: repeat(4, 1fr);
    gap: 3px;
  }
  
  .product-img-wrapper {
    height: 110px;
  }
  
  .product-card {
    padding: 0.35rem;
    height: 250px;
    max-height: 250px;
  }
}

@media (max-width: 768px) {
  .buy-container {
    padding: 1rem;
  }
  
  .product-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 6px;
  }
  
  .product-card {
    height: auto;
    max-height: none;
  }
  
  .product-img-wrapper {
    height: 140px;
  }
  
  :deep(.el-dialog) {
    margin: 20px 10px !important;
    width: auto !important;
  }
  
  :deep(.el-dialog__header) {
    padding: 12px 15px;
  }
  
  :deep(.el-dialog__body) {
    padding: 15px;
  }
  
  :deep(.el-form-item__label) {
    font-size: 14px;
  }
}

@media (max-width: 480px) {
  .product-grid {
    gap: 0.75rem;
  }
  
  .product-card {
    padding: 0.5rem;
  }
}

/* 页脚样式 */
.footer {
  background-color: #1b1c1a;
  color: #d1d5db;
  margin-top: 4rem;
}

.footer-container {
  width: 100%;
  margin: 0 auto;
  padding: 3rem 2rem 2rem;
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 2rem;
}

.footer-col {
  display: flex;
  flex-direction: column;
}

.footer-logo {
  font-size: 1.25rem;
  font-weight: 700;
  color: white;
  margin-bottom: 1rem;
}

.footer-about {
  font-size: 0.875rem;
  line-height: 1.6;
  color: #9ca3af;
}

.footer-title {
  color: white;
  font-size: 1rem;
  font-weight: 600;
  margin-bottom: 1rem;
}

.footer-links {
  list-style: none;
  padding: 0;
  margin: 0;
}

.footer-links li {
  margin-bottom: 0.5rem;
}

.footer-links a {
  color: #9ca3af;
  text-decoration: none;
  font-size: 0.875rem;
  transition: color 0.3s;
}

.footer-links a:hover {
  color: white;
}

.social-icons {
  display: flex;
  gap: 0.75rem;
}

.social-btn {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  border: 1px solid #374151;
  background-color: transparent;
  color: #9ca3af;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
}

.social-btn:hover {
  background-color: #0f5c2e;
  border-color: #0f5c2e;
  color: white;
}

.footer-bottom {
  border-top: 1px solid #374151;
  padding: 1.5rem 0;
  text-align: center;
  margin-top: 2rem;
}

.footer-bottom p {
  font-size: 0.875rem;
  color: #6b7280;
}
</style>