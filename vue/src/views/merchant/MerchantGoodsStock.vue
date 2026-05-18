<template>
  <div class="merchant-page">
    <div class="page-container">
    <div class="content-wrapper">
      <div class="page-header">
        <div>
          <h1 class="page-title">进货管理</h1>
          <p class="page-subtitle">监控您的农产品采购流程与供应商表现。</p>
        </div>
        <button class="btn-primary" @click="handleAddPurchase">
          <span class="material-symbols-outlined">add_circle</span>
          新建进货单
        </button>
      </div>

      <div class="stats-grid">
        <div class="stat-card">
          <div class="stat-header">
            <div class="stat-icon green-bg">
              <span class="material-symbols-outlined">payments</span>
            </div>
            <span class="stat-badge positive">+12.5%</span>
          </div>
          <p class="stat-label">月度采购金额</p>
          <p class="stat-value">¥ {{ monthlyPurchaseAmount }}</p>
        </div>
        <div class="stat-card">
          <div class="stat-header">
            <div class="stat-icon pink-bg">
              <span class="material-symbols-outlined">pending_actions</span>
            </div>
            <span class="stat-badge neutral">当前统计</span>
          </div>
          <p class="stat-label">待处理批次</p>
          <p class="stat-value">{{ pendingBatches }} <span class="stat-unit">批</span></p>
        </div>
        <div class="stat-card">
          <div class="stat-header">
            <div class="stat-icon light-bg">
              <span class="material-symbols-outlined">verified_user</span>
            </div>
            <span class="stat-badge neutral">合作中</span>
          </div>
          <p class="stat-label">核心供应商</p>
          <p class="stat-value">{{ coreSuppliers }} <span class="stat-unit">家</span></p>
        </div>
      </div>

      <div class="analysis-grid">
        <div class="trend-chart">
          <div class="chart-header">
            <h3 class="chart-title">采购成本趋势</h3>
            <div class="chart-tabs">
              <button 
                class="tab-btn" 
                :class="{ active: selectedPeriod === '7' }"
                @click="selectedPeriod = '7'; generateChartData(purchaseItems)"
              >近7天</button>
              <button 
                class="tab-btn" 
                :class="{ active: selectedPeriod === '30' }"
                @click="selectedPeriod = '30'; generateChartData(purchaseItems)"
              >近30天</button>
            </div>
          </div>
          <div class="chart-container">
            <div class="chart-line" @mouseleave="hoveredChartIndex = -1">
              <svg width="100%" height="220" viewBox="0 0 800 220" preserveAspectRatio="none">
                <defs>
                  <linearGradient id="chartGradient" x1="0%" y1="0%" x2="0%" y2="100%">
                    <stop offset="0%" style="stop-color:#051e05;stop-opacity:0.3" />
                    <stop offset="100%" style="stop-color:#051e05;stop-opacity:0.02" />
                  </linearGradient>
                </defs>
                <polygon 
                  :points="'0,200 ' + chartPoints + ' 700,200'"
                  fill="url(#chartGradient)"
                />
                <polyline 
                  :points="chartPoints"
                  fill="none"
                  stroke="#051e05"
                  stroke-width="2.5"
                  stroke-linecap="round"
                  stroke-linejoin="round"
                />
                <circle 
                  v-for="(item, index) in chartData" 
                  :key="index"
                  :cx="index * (700 / (chartData.length - 1 || 1)) + 50"
                  :cy="200 - item.height * 1.8"
                  :r="hoveredChartIndex === index ? 7 : 4"
                  :fill="hoveredChartIndex === index ? '#f7931e' : '#051e05'"
                  :stroke="hoveredChartIndex === index ? '#fff' : 'none'"
                  stroke-width="2"
                  @mouseenter="hoveredChartIndex = index"
                  class="chart-point"
                />
                <g v-if="hoveredChartIndex >= 0 && chartData[hoveredChartIndex]">
                  <rect 
                    :x="hoveredChartIndex * (700 / (chartData.length - 1 || 1)) + 25" 
                    :y="200 - chartData[hoveredChartIndex].height * 1.8 - 40"
                    width="80" height="32" rx="4"
                    fill="#051e05"
                  />
                  <text 
                    :x="hoveredChartIndex * (700 / (chartData.length - 1 || 1)) + 65" 
                    :y="200 - chartData[hoveredChartIndex].height * 1.8 - 20"
                    text-anchor="middle"
                    fill="#fff"
                    font-size="12"
                    font-weight="600"
                  >{{ chartData[hoveredChartIndex].tooltip }}</text>
                </g>
              </svg>
            </div>
            <div class="chart-labels">
              <span v-for="(label, index) in chartLabels" :key="index">{{ label }}</span>
            </div>
          </div>
        </div>
      </div>

      <div class="table-container">
        <div class="table-header">
          <h3 class="table-title">进货明细</h3>
          <div class="filter-container">
            <el-input
              v-model="filterForm.goodsName"
              placeholder="商品名称"
              style="width: 180px; margin-right: 12px"
            >
              <template #prefix>
                <span class="material-symbols-outlined">search</span>
              </template>
            </el-input>
            <el-input
              v-model="filterForm.supplierName"
              placeholder="供应商"
              style="width: 180px; margin-right: 12px"
            >
              <template #prefix>
                <span class="material-symbols-outlined">business</span>
              </template>
            </el-input>
            <el-date-picker
              v-model="filterForm.date"
              type="date"
              placeholder="进货日期"
              style="width: 180px; margin-right: 12px"
            />
            <el-select
              v-model="filterForm.status"
              placeholder="状态"
              style="width: 120px; margin-right: 12px"
            >
              <el-option label="全部" value=""></el-option>
              <el-option label="已入库" value="已入库"></el-option>
              <el-option label="质量问题退还" value="质量问题退还"></el-option>
              <el-option label="待处理" value="待处理"></el-option>
              <el-option label="已取消" value="已取消"></el-option>
            </el-select>
            <el-checkbox v-model="filterForm.isRestock" style="margin-right: 12px; color: #434840;">仅补货</el-checkbox>
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="resetFilter">重置</el-button>
          </div>
        </div>
        <div class="table-wrapper">
          <table class="purchase-table">
            <thead>
              <tr>
                <th>产品名称</th>
                <th>供应商</th>
                <th style="width: 120px;">电话</th>
                <th style="width: 140px;">进货渠道</th>
                <th style="width: 100px;">进货数量</th>
                <th style="width: 80px;">单价</th>
                <th style="width: 100px;">总计</th>
                <th style="width: 100px;">进货日期</th>
                <th style="width: 110px;">状态</th>
                <th style="width: 160px;">备注</th>
                <th style="width: 80px;"></th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in purchaseItems" :key="item.id" :class="{ 'row-alt': item.alt }">
                <td>
                  <div class="product-cell">
                    <img class="product-image" :src="getProductImage(item.goodsImage)" :alt="item.goodsName">
                    <span class="product-name">{{ item.goodsName }}</span>
                    <span v-if="item.isRestock" class="restock-tag">补货</span>
                  </div>
                </td>
                <td class="supplier-name">{{ item.supplierName }}</td>
                <td class="supplier-phone">{{ item.supplierPhone || '-' }}</td>
                <td class="supplier-channel" style="white-space: nowrap;">{{ item.channel || '-' }}</td>
                <td class="text-right" style="white-space: nowrap;">{{ item.num }} {{ item.unit || 'kg' }}</td>
                <td class="text-right" style="white-space: nowrap;">¥ {{ item.unitPrice || '0.00' }}</td>
                <td class="text-right price-total" style="white-space: nowrap;">¥ {{ item.totalAmount || '0.00' }}</td>
                <td class="date" style="white-space: nowrap;">{{ formatDate(item.createTime) }}</td>
                <td>
                  <span :class="['status-badge', getStatusClass(item.status)]">{{ item.status }}</span>
                </td>
                <td class="remark-cell">
                  <span class="remark-text" :title="item.comment || ''">{{ item.comment || '-' }}</span>
                </td>
                <td class="text-right">
                  <button class="more-btn" @click="handleEdit(item)">
                    <span class="material-symbols-outlined">edit</span>
                  </button>
                  <button class="more-btn" @click="handleDelete(item.id)">
                    <span class="material-symbols-outlined">delete</span>
                  </button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
        <div class="table-footer">
          <span class="pagination-info">显示 {{ startIndex }} - {{ endIndex }} 条，共 {{ totalItems }} 条记录</span>
          <div class="pagination">
            <button class="page-nav" @click="handlePageChange(currentPage - 1)" :disabled="currentPage === 1">
              <span class="material-symbols-outlined">chevron_left</span>
            </button>
            <button class="page-num" v-for="page in totalPages" :key="page" :class="{ active: currentPage === page }" @click="handlePageChange(page)">{{ page }}</button>
            <button class="page-nav" @click="handlePageChange(currentPage + 1)" :disabled="currentPage === totalPages">
              <span class="material-symbols-outlined">chevron_right</span>
            </button>
          </div>
        </div>
      </div>
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="isEditMode ? '修改进货单' : '新建进货单'"
      width="650px"
    >
      <el-form :model="form" label-width="100px">
        <el-form-item label="商品名称">
          <div class="goods-select-wrapper">
            <el-select 
              v-if="!isInputMode" 
              v-model="form.goodsId" 
              placeholder="请选择商品或输入新商品" 
              filterable 
              allow-create
              default-first-option
              @change="handleGoodsChange"
              style="width: 100%;"
            >
              <el-option
                v-for="goods in products"
                :key="goods.id"
                :label="goods.name"
                :value="goods.id"
              />
            </el-select>
            <el-input 
              v-else 
              v-model="form.goodsName" 
              placeholder="请输入商品名称"
              @blur="isInputMode = false"
            ></el-input>
            <el-button type="primary" link @click="toggleInputMode" style="margin-left: 8px;">
              {{ isInputMode ? '选择商品' : '手动输入' }}
            </el-button>
          </div>
        </el-form-item>
        
        <el-form-item label="进货数量">
          <el-input-number v-model="form.num" :min="1" :max="10000"></el-input-number>
        </el-form-item>
        
        <el-form-item label="单价(元)">
          <el-input-number v-model="form.unitPrice" :min="0" :precision="2" :step="0.1"></el-input-number>
        </el-form-item>
        
        <el-form-item label="状态">
          <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%;">
            <el-option label="已入库" value="已入库"></el-option>
            <el-option label="质量问题退还" value="质量问题退还"></el-option>
            <el-option label="待处理" value="待处理"></el-option>
            <el-option label="已取消" value="已取消"></el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item label="供应商名称">
          <el-input v-model="form.supplierName" placeholder="请输入供应商名称"></el-input>
        </el-form-item>
        
        <el-form-item label="供应商电话">
          <el-input v-model="form.supplierPhone" placeholder="请输入供应商电话"></el-input>
        </el-form-item>
        
        <el-form-item label="进货渠道">
          <el-input v-model="form.channel" placeholder="请输入进货渠道"></el-input>
        </el-form-item>
        
        <el-form-item label="备注">
          <el-input v-model="form.comment" type="textarea" placeholder="请输入备注信息"></el-input>
        </el-form-item>
        
        <el-form-item label="是否补货">
          <el-checkbox v-model="form.isRestock">标记为补货记录</el-checkbox>
        </el-form-item>
        
        <el-form-item label="进货日期">
          <el-date-picker v-model="form.date" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" style="width: 100%;"></el-date-picker>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false" class="btn-cancel">取消</el-button>
          <el-button type="primary" @click="handleSubmit" class="btn-confirm">确定</el-button>
        </span>
      </template>
    </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import request from '@/utils/request';
import { ElMessage, ElMessageBox } from 'element-plus';

const dialogVisible = ref(false);
const selectedPeriod = ref('7');
const currentPage = ref(1);
const totalItems = ref(0);
const itemsPerPage = ref(10);
const isEditMode = ref(false);
const currentEditId = ref(null);
const isInputMode = ref(false);

const monthlyPurchaseAmount = ref('0.00');
const pendingBatches = ref(0);
const coreSuppliers = ref(0);
const aaaSuppliers = ref(0);
const deliveryRate = ref(0);

const chartData = ref([]);
const chartLabels = ref([]);
const hoveredChartIndex = ref(-1);

const purchaseItems = ref([]);

const form = ref({
  goodsId: '',
  goodsName: '',
  num: 1,
  unitPrice: 0,
  status: '已入库',
  supplierName: '',
  supplierPhone: '',
  channel: '',
  comment: ''
});

const filterForm = ref({
  goodsName: '',
  supplierName: '',
  date: '',
  status: '',
  isRestock: false
});

const products = ref([]);

const startIndex = computed(() => (currentPage.value - 1) * itemsPerPage.value + 1);
const endIndex = computed(() => Math.min(currentPage.value * itemsPerPage.value, totalItems.value));
const totalPages = computed(() => Math.ceil(totalItems.value / itemsPerPage.value));
const chartPoints = computed(() => {
  const len = chartData.value.length;
  if (len === 0) return '';
  const step = len > 1 ? 700 / (len - 1) : 0;
  return chartData.value.map((item, index) => {
    const x = index * step + 50;
    const y = 200 - item.height * 1.8;
    return `${x},${y}`;
  }).join(' ');
});

const handleAddPurchase = () => {
  isEditMode.value = false;
  currentEditId.value = null;
  isInputMode.value = false;
  form.value = {
    merchantId: localStorage.getItem('merchantId'),
    goodsId: '',
    goodsName: '',
    num: 1,
    unitPrice: 0,
    status: '已入库',
    supplierName: '',
    supplierPhone: '',
    channel: '',
    comment: '',
    isRestock: false,
    date: new Date().toISOString().split('T')[0]
  };
  dialogVisible.value = true;
};

const handleEdit = (item) => {
  isEditMode.value = true;
  currentEditId.value = item.id;
  isInputMode.value = false;
  form.value = {
    merchantId: item.merchantId || localStorage.getItem('merchantId'),
    goodsId: item.goodsId || '',
    goodsName: item.goodsName || '',
    num: item.num,
    unitPrice: item.unitPrice,
    status: item.status || '已入库',
    supplierName: item.supplierName || '',
    supplierPhone: item.supplierPhone || '',
    channel: item.channel || '',
    comment: item.comment || '',
    isRestock: item.isRestock === 1 || item.isRestock === true,
    date: item.date || ''
  };
  dialogVisible.value = true;
};

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这条进货记录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    });
    
    const response = await request.delete(`/api/goodsStock/merchant/delete/${id}`);
    if (response.code === '200' || response.code === 200) {
      ElMessage.success('删除成功');
      loadPurchaseItems();
      loadStatistics();
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error);
      ElMessage.error('删除失败');
    }
  }
};

const toggleInputMode = () => {
  isInputMode.value = !isInputMode.value;
  if (!isInputMode.value && !form.value.goodsId) {
    form.value.goodsName = '';
  }
};

const handleGoodsChange = (value) => {
  if (typeof value === 'string') {
    form.value.goodsName = value;
    form.value.goodsId = '';
  } else {
    const goods = products.value.find(p => p.id === value);
    if (goods) {
      form.value.goodsName = goods.name;
      form.value.goodsId = goods.id;
    }
  }
};

const handleStatusChange = async (item) => {
  try {
    const response = await request.put('/api/goodsStock/merchant/update', {
      id: item.id,
      status: item.status,
      goodsId: item.goodsId,
      num: item.num,
      unitPrice: item.unitPrice,
      supplierName: item.supplierName,
      supplierPhone: item.supplierPhone,
      channel: item.channel,
      comment: item.comment
    });
    
    if (response.code === 200) {
      ElMessage.success('状态更新成功');
    }
  } catch (error) {
    console.error('更新状态失败:', error);
    ElMessage.error('更新状态失败');
    loadPurchaseItems();
  }
};

const formatDate = (dateStr) => {
  if (!dateStr) return '';
  const date = new Date(dateStr);
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`;
};

const getStatusClass = (status) => {
  switch (status) {
    case '已入库':
      return 'status-success';
    case '已取消':
      return 'status-cancelled';
    case '质量问题退还':
      return 'status-warning';
    case '待处理':
      return 'status-pending';
    default:
      return 'status-default';
  }
};

const handleSubmit = async () => {
  if ((!form.value.goodsId && !form.value.goodsName) || !form.value.num || !form.value.unitPrice || !form.value.supplierName) {
    ElMessage.warning('请填写完整信息');
    return;
  }

  try {
    let response;
    if (isEditMode.value) {
      const updateData = { ...form.value, id: currentEditId.value };
      console.log('编辑提交数据:', JSON.stringify(updateData));
      response = await request.put('/api/goodsStock/merchant/update', updateData);
      console.log('编辑响应:', response);
    } else {
      response = await request.post('/api/goodsStock/merchant/add', form.value);
      console.log('新建响应:', response);
    }

    const resCode = String(response?.code || '');
    if (resCode === '200') {
      ElMessage.success(isEditMode.value ? '修改进货单成功' : '新建进货单成功');
      dialogVisible.value = false;
      form.value = {
        merchantId: localStorage.getItem('merchantId'),
        goodsId: '',
        goodsName: '',
        num: 1,
        unitPrice: 0,
        status: '已入库',
        supplierName: '',
        supplierPhone: '',
        channel: '',
        comment: '',
        isRestock: false,
        date: new Date().toISOString().split('T')[0]
      };
      loadPurchaseItems();
      loadStatistics();
    } else {
      ElMessage.error(response?.msg || '操作失败，请重试');
    }
  } catch (error) {
    console.error('提交失败:', error);
    ElMessage.error('操作失败: ' + (error?.message || '未知错误'));
  }
};

const handleSearch = () => {
  currentPage.value = 1;
  loadPurchaseItems();
};

const resetFilter = () => {
  filterForm.value = {
    goodsName: '',
    supplierName: '',
    date: '',
    status: '',
    isRestock: false
  };
  currentPage.value = 1;
  loadPurchaseItems();
};

const loadPurchaseItems = async () => {
  try {
    const params = {
      pageNum: currentPage.value,
      pageSize: itemsPerPage.value
    };
    
    if (filterForm.value.goodsName) {
      params.goodsName = filterForm.value.goodsName;
    }
    if (filterForm.value.supplierName) {
      params.supplierName = filterForm.value.supplierName;
    }
    if (filterForm.value.date) {
      params.date = filterForm.value.date;
    }
    if (filterForm.value.status) {
      params.status = filterForm.value.status;
    }
    if (filterForm.value.isRestock) {
      params.isRestock = 1;
    }

    const response = await request.get('/api/goodsStock/merchant/selectPage', { params });
    if (response.code == '200' || response.code == 200) {
      const data = response.data;
      let list = data.list || [];
      
      console.log('进货原始数据条数:', list.length, '仅补货筛选:', filterForm.value.isRestock);
      
      purchaseItems.value = list.map((item, index) => ({
        id: item.id,
        merchantId: item.merchantId,
        goodsId: item.goodsId,
        goodsName: item.goodsName || '商品',
        supplierName: item.supplierName,
        supplierPhone: item.supplierPhone || '',
        channel: item.channel || '',
        num: item.num,
        unit: item.unit || 'kg',
        unitPrice: item.unitPrice,
        totalAmount: item.totalAmount,
        createTime: item.createTime,
        date: item.date || '',
        status: item.status || '已入库',
        comment: item.comment || '',
        isRestock: item.isRestock === 1 || item.isRestock === true,
        alt: index % 2 === 1,
        goodsImage: item.goodsImage || ''
      }));
      totalItems.value = filterForm.value.isRestock ? list.length : data.total;
      generateChartData(list);
    }
  } catch (error) {
    console.error('加载进货明细失败:', error);
    ElMessage.error('加载失败');
  }
};

const loadStatistics = async () => {
  try {
    const response = await request.get('/api/goodsStock/merchant/statistics');
    if (response.code == '200' || response.code == 200) {
      const data = response.data;
      
      const totalAmount = data.totalAmount || 0;
      monthlyPurchaseAmount.value = Number(totalAmount).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
      
      pendingBatches.value = data.pendingCount || 0;
      
      coreSuppliers.value = data.supplierCount || 0;
      
      aaaSuppliers.value = Math.floor((data.supplierCount || 0) * 0.5);
      deliveryRate.value = 95;
    } else {
      monthlyPurchaseAmount.value = '0.00';
      pendingBatches.value = 0;
      coreSuppliers.value = 0;
      aaaSuppliers.value = 0;
      deliveryRate.value = 0;
    }
  } catch (error) {
    console.error('加载统计数据失败:', error);
    monthlyPurchaseAmount.value = '0.00';
    pendingBatches.value = 0;
    coreSuppliers.value = 0;
    aaaSuppliers.value = 0;
    deliveryRate.value = 0;
  }
};

const generateChartData = (purchaseList) => {
  const dateMap = {};
  
  if (selectedPeriod.value === '7') {
    purchaseList.forEach(item => {
      if (item.createTime) {
        const date = new Date(item.createTime);
        const dayOfWeek = date.getDay();
        const dayNames = ['周日', '周一', '周二', '周三', '周四', '周五', '周六'];
        const dayName = dayNames[dayOfWeek];
        
        if (!dateMap[dayName]) {
          dateMap[dayName] = 0;
        }
        dateMap[dayName] += Number(item.totalAmount) || 0;
      }
    });
    
    const dayNames = ['周一', '周二', '周三', '周四', '周五', '周六', '周日'];
    chartLabels.value = dayNames;
    
    const values = dayNames.map(day => dateMap[day] || 0);
    const maxValue = Math.max(...values, 1);
    
    chartData.value = dayNames.map((day) => {
      const value = dateMap[day] || 0;
      const height = (value / maxValue) * 100;
      return {
        height: height,
        active: height > 80,
        tooltip: `¥${value.toLocaleString('zh-CN', { minimumFractionDigits: 0 })}`
      };
    });
  } else if (selectedPeriod.value === '30') {
    const thirtyDaysAgo = new Date();
    thirtyDaysAgo.setDate(thirtyDaysAgo.getDate() - 30);
    
    const dates = [];
    for (let i = 0; i < 30; i++) {
      const date = new Date(thirtyDaysAgo);
      date.setDate(thirtyDaysAgo.getDate() + i);
      const dateStr = `${date.getMonth() + 1}/${date.getDate()}`;
      dates.push(dateStr);
      dateMap[dateStr] = 0;
    }
    
    purchaseList.forEach(item => {
      if (item.createTime) {
        const date = new Date(item.createTime);
        const dateStr = `${date.getMonth() + 1}/${date.getDate()}`;
        if (dateMap[dateStr] !== undefined) {
          dateMap[dateStr] += Number(item.totalAmount) || 0;
        }
      }
    });
    
    chartLabels.value = dates;
    
    const values = dates.map(date => dateMap[date] || 0);
    const maxValue = Math.max(...values, 1);
    
    chartData.value = dates.map((date) => {
      const value = dateMap[date] || 0;
      const height = (value / maxValue) * 100;
      return {
        height: height,
        active: height > 80,
        tooltip: `¥${value.toLocaleString('zh-CN', { minimumFractionDigits: 0 })}`
      };
    });
  }
};

const loadProducts = async () => {
  try {
    const merchant = JSON.parse(localStorage.getItem('system-merchant') || '{}')
    if (!merchant.id || !merchant.token) {
      console.warn('商家未登录，无法加载商品数据')
      return
    }
    
    const response = await request.get('/api/merchant/goods/selectByMerchant', {
      params: {
        pageNum: 1,
        pageSize: 100
      }
    });
    
    if (response.code == '200' || response.code == 200) {
      const productList = response.data.list || response.data || [];
      products.value = productList.map(goods => ({
        id: goods.id,
        name: goods.name || goods.goodsName,
        image: goods.image || goods.goodsImage || ''
      }));
    }
  } catch (error) {
    console.error('加载产品数据失败:', error);
    if (error.response?.status === 401 || error.message === 'TOKEN_EXPIRED') {
      console.warn('认证失败，请重新登录')
    }
  }
};

const getProductImage = (img) => {
  if (!img) return 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNDAiIGhlaWdodD0iNDAiIHZpZXdCb3g9IjAgMCA0MCA0MCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHJlY3Qgd2lkdGg9IjQwIiBoZWlnaHQ9IjQwIiByeD0iOCIgZmlsbD0iI0Y4RkFGOCIvPgo8cGF0aCBkPSJNMjAgMTVDMjEuNjU2OSAxNSAyMyAxNi4zNDMxIDIzIDE1QzIzIDEzLjY1NjkgMjEuNjU2OSAxMiAyMCAxMkMxOC4zNDMxIDEyIDE3IDEzLjY1NjkgMTcgMTVDMTcgMTYuMzQzMSAxOC4zNDMxIDE3IDIwIDE3WiIgZmlsbD0iI0NDQ0Q0QiLz4KPC9zdmc+'
  if (img.startsWith('http')) return img
  if (img.startsWith('/files/')) return `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}/api${img}`
  return `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}/api/files/preview/${img}`
};

onMounted(() => {
  loadPurchaseItems();
  loadProducts();
  loadStatistics();
});

const handlePageChange = (page) => {
  currentPage.value = page;
  loadPurchaseItems();
};

const handlePeriodChange = (period) => {
  selectedPeriod.value = period;
  loadStatistics();
};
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

.content-wrapper {
  max-width: 100%;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  margin-bottom: 32px;
  flex-wrap: wrap;
  gap: 16px;
}

.page-title {
  font-size: 40px;
  font-weight: 700;
  letter-spacing: -0.025em;
  color: #1a1c19;
  line-height: 1.2;
}

.page-subtitle {
  color: #434840;
  margin-top: 8px;
}

.btn-primary {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 24px;
  background-color: #051e05;
  color: white;
  border: none;
  border-radius: 8px;
  font-family: 'Manrope', sans-serif;
  font-weight: 700;
  cursor: pointer;
  transition: opacity 0.2s, transform 0.1s;
}

.btn-primary:hover {
  opacity: 0.9;
}

.btn-primary:active {
  transform: scale(0.98);
}

.btn-primary .material-symbols-outlined {
  font-size: 18px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
  margin-bottom: 32px;
}

.stat-card {
  background-color: #ffffff;
  padding: 24px;
  border-radius: 12px;
}

.stat-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 16px;
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-icon.green-bg {
  background-color: #d7e3d0;
  color: #051e05;
}

.stat-icon.pink-bg {
  background-color: #ffd8e6;
  color: #311021;
}

.stat-icon.light-bg {
  background-color: #ccebc2;
  color: #082107;
}

.stat-badge {
  font-size: 12px;
  font-weight: 700;
  padding: 4px 8px;
  border-radius: 999px;
}

.stat-badge.positive {
  background-color: #1a3317;
  color: #7f9d78;
}

.stat-badge.neutral {
  background-color: #efeee9;
  color: #434840;
}

.stat-label {
  font-size: 14px;
  font-weight: 500;
  color: #434840;
  margin-bottom: 4px;
}

.stat-value {
  font-family: 'Manrope', sans-serif;
  font-size: 30px;
  font-weight: 800;
  color: #1a1c19;
}

.stat-unit {
  font-size: 14px;
  font-weight: normal;
  color: #434840;
}

.analysis-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 24px;
  margin-bottom: 32px;
}

.trend-chart {
  background-color: #ffffff;
  padding: 32px;
  border-radius: 12px;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
}

.chart-title {
  font-family: 'Manrope', sans-serif;
  font-size: 18px;
  font-weight: 700;
  color: #1a1c19;
}

.chart-tabs {
  display: flex;
  gap: 8px;
}

.tab-btn {
  padding: 4px 12px;
  background: none;
  border: none;
  border-radius: 8px;
  font-size: 12px;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.2s;
}

.tab-btn.active {
  background-color: #efeee9;
  color: #1a1c19;
}

.tab-btn:not(.active) {
  color: #434840;
}

.chart-container {
  position: relative;
  height: 240px;
}

.chart-line {
  height: 220px;
  margin-bottom: 8px;
}

.chart-line svg {
  width: 100%;
  height: 100%;
  overflow: visible;
}

.chart-point {
  cursor: pointer;
  transition: all 0.2s ease;
}

.chart-labels {
  display: flex;
  justify-content: space-between;
  margin-top: 16px;
  flex-wrap: nowrap;
  overflow-x: auto;
  padding-bottom: 8px;
}

.chart-labels span {
  white-space: nowrap;
  margin: 0 8px;
  font-size: 12px;
  color: #434840;
}

.supplier-card {
  background-color: #1a3317;
  padding: 32px;
  border-radius: 12px;
  position: relative;
  overflow: hidden;
}

.supplier-title {
  font-family: 'Manrope', sans-serif;
  font-size: 18px;
  font-weight: 700;
  color: white;
  margin-bottom: 24px;
}

.rating-item {
  margin-bottom: 16px;
}

.rating-label {
  display: flex;
  justify-content: space-between;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.7);
  margin-bottom: 8px;
}

.rating-label span:last-child {
  font-weight: 700;
  color: white;
}

.progress-bar {
  width: 100%;
  height: 4px;
  background-color: rgba(255, 255, 255, 0.1);
  border-radius: 2px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background-color: #4a6544;
  border-radius: 2px;
}

.report-btn {
  width: 100%;
  padding: 12px;
  background-color: #faf9f4;
  color: #051e05;
  border: none;
  border-radius: 8px;
  font-weight: 700;
  font-size: 14px;
  cursor: pointer;
  margin-top: 24px;
  transition: background-color 0.2s;
}

.report-btn:hover {
  background-color: #e9e8e3;
}

.table-container {
  background-color: #ffffff;
  border-radius: 12px;
  overflow: hidden;
}

.table-header {
  padding: 24px;
  border-bottom: 1px solid rgba(195, 200, 189, 0.1);
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
}

.table-title {
  font-family: 'Manrope', sans-serif;
  font-size: 18px;
  font-weight: 700;
  color: #1a1c19;
}

.filter-container {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.filter-container .el-input {
  font-size: 14px;
}

.filter-container .el-input .material-symbols-outlined {
  font-size: 16px;
  color: #434840;
}

.filter-container .el-button {
  min-width: 80px;
}

.table-wrapper {
  overflow-x: auto;
}

.purchase-table {
  width: 100%;
  border-collapse: collapse;
  min-width: 1200px;
}

.purchase-table th {
  padding: 16px 12px;
  text-align: left;
  font-size: 10px;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  color: #434840;
  background-color: rgba(218, 218, 213, 0.3);
  white-space: nowrap;
}

.purchase-table th.text-right {
  text-align: right;
}

.purchase-table td {
  padding: 16px 12px;
  border-bottom: 1px solid rgba(195, 200, 189, 0.05);
  white-space: nowrap;
}

.row-alt {
  background-color: rgba(239, 238, 233, 0.5);
}

.product-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.product-image {
  width: 32px;
  height: 32px;
  border-radius: 4px;
  object-fit: cover;
  background-color: #efeee9;
}

.product-name {
  font-weight: 700;
  font-size: 14px;
  color: #1a1c19;
}

.restock-tag {
  display: inline-block;
  padding: 2px 8px;
  margin-left: 8px;
  background: linear-gradient(135deg, #ff6b35, #f7931e);
  color: #fff;
  font-size: 11px;
  font-weight: 600;
  border-radius: 10px;
  line-height: 1.4;
  vertical-align: middle;
}

.status-badge {
  display: inline-block;
  padding: 4px 12px;
  font-size: 12px;
  font-weight: 600;
  border-radius: 20px;
}

.status-success {
  background: #ECFDF5;
  color: #059669;
}

.status-pending {
  background: #FEF3C7;
  color: #D97706;
}

.status-warning {
  background: #FEF2F2;
  color: #DC2626;
}

.status-cancelled {
  background: #F3F4F6;
  color: #6B7280;
}

.status-default {
  background: #F3F4F6;
  color: #6B7280;
}

.text-right {
  text-align: right;
}

.price-total {
  font-weight: 700;
  color: #1a1c19;
}

.date {
  font-size: 12px;
  color: #434840;
}

.remark-cell {
  max-width: 160px;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.remark-text {
  display: inline-block;
  max-width: 150px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  cursor: default;
  font-size: 13px;
  color: #434840;
}

.remark-text:hover {
  color: #051e05;
}

.more-btn {
  background: none;
  border: none;
  cursor: pointer;
  color: #434840;
  transition: color 0.2s;
  margin-left: 4px;
}

.more-btn:hover {
  color: #051e05;
}

.table-footer {
  padding: 24px;
  background-color: rgba(239, 238, 233, 0.3);
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
}

.pagination-info {
  font-size: 12px;
  color: #434840;
}

.pagination {
  display: flex;
  gap: 4px;
  align-items: center;
}

.page-num {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: none;
  border: none;
  border-radius: 4px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}

.page-num:hover {
  background-color: #e9e8e3;
}

.page-num.active {
  background-color: #051e05;
  color: white;
}

.page-nav {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: none;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.2s;
}

.page-nav:hover:not(:disabled) {
  background-color: #e9e8e3;
}

.page-nav:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  background-color: #f5f5f5;
}

:deep(.el-form-item) {
  margin-bottom: 15px;
  margin-top: 10px;
}

:deep(.el-dialog__footer .el-button) {
  min-width: 60px;
  padding: 8px 20px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 16px;
}

.btn-cancel, .btn-confirm {
  min-width: 60px;
  padding: 8px 20px;
}

.goods-select-wrapper {
  display: flex;
  align-items: center;
  width: 100%;
}

.goods-select-wrapper .el-select {
  flex: 1;
}

.supplier-name {
  font-size: 16px;
  color: #1a1c19;
  font-weight: 700;
}

.supplier-phone, .supplier-channel {
  font-size: 14px;
  color: #666;
}

.product-name {
  font-weight: 700;
  font-size: 16px;
  color: #1a1c19;
}

.purchase-table td {
  font-size: 14px;
}

.purchase-table th {
  font-size: 11px;
  font-weight: 700;
}

@media (max-width: 1024px) {
  .analysis-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
  .page-title {
    font-size: 28px;
  }
  .app-container {
    padding: 1rem;
  }
  .content-wrapper {
    padding: 16px;
  }
}
</style>
