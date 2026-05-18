<template>
  <div class="admin-page">
    <div class="page-container">
    <div class="app-container">
    <PageHeader title="进货管理" description="监控您的农产品采购流程与供应商表现。">
      <template #actions>
        <button class="btn-primary" @click="handleAddPurchase">
          <span class="material-symbols-outlined">add_circle</span>
          新建进货单
        </button>
      </template>
    </PageHeader>

      <!-- 统计卡片 -->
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

      <!-- 图表和供应商评级 -->
      <div class="analysis-grid">
        <!-- 采购成本趋势图 -->
        <div class="trend-chart">
          <div class="chart-header">
            <h3 class="chart-title">采购成本趋势</h3>
            <div class="chart-tabs">
              <button class="tab-btn active" @click="selectedPeriod = '7'">近7天</button>
              <button class="tab-btn" @click="selectedPeriod = '30'">近30天</button>
            </div>
          </div>
          <div class="chart-container">
            <div class="chart-bars">
              <div class="bar" v-for="(bar, index) in chartData" :key="index" :style="{ height: bar.height + '%' }" :class="{ active: bar.active }">
                <div class="tooltip" v-if="bar.tooltip">{{ bar.tooltip }}</div>
              </div>
            </div>
            <div class="chart-labels">
              <span v-for="(label, index) in chartLabels" :key="index">{{ label }}</span>
            </div>
          </div>
        </div>

        <!-- 供应商评级摘要 -->
        <div class="supplier-card">
          <h3 class="supplier-title">供应商评级摘要</h3>
          <div class="rating-item">
            <div class="rating-label">
              <span>信誉度 AAA</span>
              <span>{{ aaaSuppliers }} 家</span>
            </div>
            <div class="progress-bar">
              <div class="progress-fill" style="width: 75%"></div>
            </div>
          </div>
          <div class="rating-item">
            <div class="rating-label">
              <span>准时交付率</span>
              <span>{{ deliveryRate }}%</span>
            </div>
            <div class="progress-bar">
              <div class="progress-fill" :style="{ width: deliveryRate + '%' }"></div>
            </div>
          </div>
          <button class="report-btn">查看详细报告</button>
        </div>
      </div>

      <!-- 进货明细表格 -->
      <div class="table-container">
        <div class="table-header">
          <h3 class="table-title">进货明细</h3>
          <button class="filter-btn">
            <span class="material-symbols-outlined">filter_list</span>
            筛选器
          </button>
        </div>
        <div class="table-wrapper">
          <table class="purchase-table">
            <thead>
              <tr>
                <th>产品名称</th>
                <th>供应商</th>
                <th class="text-right">进货数量</th>
                <th class="text-right">单价</th>
                <th class="text-right">总计</th>
                <th>进货日期</th>
                <th>状态</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in purchaseItems" :key="item.id" :class="{ 'row-alt': item.alt }">
                <td>
                  <div class="product-cell">
                    <img class="product-image" :src="item.image" :alt="item.name">
                    <span class="product-name">{{ item.name }}</span>
                  </div>
                </td>
                <td class="supplier">{{ item.supplier }}</td>
                <td class="text-right">{{ item.quantity }} {{ item.unit }}</td>
                <td class="text-right">¥ {{ item.price }}</td>
                <td class="text-right price-total">¥ {{ item.total }}</td>
                <td class="date">{{ item.date }}</td>
                <td>
                  <span class="status-badge" :class="item.statusClass">
                    <span class="status-dot" :class="item.dotClass"></span>
                    {{ item.status }}
                  </span>
                </td>
                <td class="text-right">
                  <button class="more-btn">
                    <span class="material-symbols-outlined">more_horiz</span>
                  </button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
        <div class="table-footer">
          <span class="pagination-info">显示 {{ startIndex }} - {{ endIndex }} 条，共 {{ totalItems }} 条记录</span>
          <div class="pagination">
            <button class="page-num" v-for="page in totalPages" :key="page" :class="{ active: currentPage === page }" @click="currentPage = page">{{ page }}</button>
            <button class="page-nav">
              <span class="material-symbols-outlined">chevron_right</span>
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 新建进货单对话框 -->
    <el-dialog
      v-model="dialogVisible"
      title="新建进货单"
      width="600px"
    >
      <el-form :model="form" label-width="100px">
        <el-form-item label="农产品名称">
          <el-input v-model="form.goodsName" placeholder="请输入农产品名称"></el-input>
        </el-form-item>
        <el-form-item label="进货数量">
          <el-input-number v-model="form.num" :min="1" placeholder="请输入进货数量"></el-input-number>
        </el-form-item>
        <el-form-item label="单价(元)">
          <el-input-number v-model="form.unitPrice" :min="0" :precision="2" :step="0.1" placeholder="请输入单价"></el-input-number>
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
        <el-form-item label="进货日期">
          <el-date-picker v-model="form.date" type="date" placeholder="选择日期" value-format="YYYY-MM-DD"></el-date-picker>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.comment" placeholder="请输入备注信息"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import request from '@/utils/request';
import { ElMessage } from 'element-plus';
import { PageHeader } from '@/components/common';

// 数据
const dialogVisible = ref(false);
const selectedPeriod = ref('7');
const currentPage = ref(1);
const totalItems = ref(0);
const itemsPerPage = ref(10);

// 统计数据
const monthlyPurchaseAmount = ref('0.00');
const pendingBatches = ref(0);
const coreSuppliers = ref(0);
const aaaSuppliers = ref(0);
const deliveryRate = ref(0);

// 图表数据
const chartData = ref([]);
const chartLabels = ref([]);

// 进货明细数据
const purchaseItems = ref([]);

// 表单数据
const form = ref({
  goodsId: '',
  goodsName: '',
  num: 1,
  unitPrice: 0,
  supplierName: '',
  supplierPhone: '',
  channel: '',
  date: '',
  comment: ''
});

// 产品和供应商数据
const products = ref([]);

// 计算属性
const startIndex = computed(() => (currentPage.value - 1) * itemsPerPage.value + 1);
const endIndex = computed(() => Math.min(currentPage.value * itemsPerPage.value, totalItems.value));
const totalPages = computed(() => Math.ceil(totalItems.value / itemsPerPage.value));

// 方法
const handleAddPurchase = () => {
  dialogVisible.value = true;
};

const handleSubmit = async () => {
  // 验证表单
  if (!form.value.goodsName || !form.value.num || !form.value.channel || !form.value.date) {
    ElMessage.warning('请填写完整信息');
    return;
  }

  try {
    // 调用后端接口
    const response = await request.post('/api/goodsStock/add', form.value);
    if (response.code === 200) {
      ElMessage.success('新建进货单成功');
      dialogVisible.value = false;
      // 重置表单
      form.value = {
        goodsId: '',
        goodsName: '',
        num: '',
        channel: '',
        date: '',
        comment: ''
      };
      // 刷新数据
      loadPurchaseItems();
      loadStatistics();
    }
  } catch (error) {
    console.error('提交失败:', error);
    ElMessage.error('操作失败');
  }
};

// 加载进货明细
const loadPurchaseItems = async () => {
  try {
    // 调用管理员的进货数据接口
    const response = await request.get('/api/goodsStock/selectPage', {
      params: {
        pageNum: currentPage.value,
        pageSize: itemsPerPage.value
      }
    });
    if (response.code === 200) {
      const data = response.data;
      purchaseItems.value = data.list.map((item, index) => ({
        id: item.id,
        name: item.goodsName,
        supplier: item.supplierName || item.channel,
        quantity: item.num,
        unit: 'kg',
        price: item.unitPrice || '0.00',
        total: item.totalAmount || '0.00',
        date: item.date || formatDate(item.createTime),
        status: item.status || '已入库',
        statusClass: 'status-imported',
        dotClass: 'dot-green',
        alt: index % 2 === 1,
        image: item.goodsImage || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=product%20icon&image_size=square'
      }));
      totalItems.value = data.total;
    }
  } catch (error) {
    console.error('加载进货明细失败:', error);
    ElMessage.error('加载失败');
  }
};

// 加载统计数据
const loadStatistics = async () => {
  try {
    // 这里应该调用后端接口获取统计数据
    // 由于后端没有提供统计接口，暂时使用模拟数据
    monthlyPurchaseAmount.value = '0.00';
    pendingBatches.value = 0;
    coreSuppliers.value = 0;
    aaaSuppliers.value = 0;
    deliveryRate.value = 0;

    chartLabels.value = ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'];
    chartData.value = [
      { height: 0, active: false },
      { height: 0, active: false },
      { height: 0, active: false },
      { height: 0, active: false },
      { height: 0, active: false },
      { height: 0, active: false },
      { height: 0, active: false }
    ];
  } catch (error) {
    console.error('加载统计数据失败:', error);
  }
};

// 加载产品数据
const loadProducts = async () => {
  try {
    // 调用后端接口获取产品数据
    const response = await request.get('/api/goods/selectAll');
    if (response.code === 200) {
      products.value = response.data;
    }
  } catch (error) {
    console.error('加载产品数据失败:', error);
  }
};

// 初始加载
onMounted(() => {
  loadPurchaseItems();
  loadStatistics();
  loadProducts();
});

// 分页处理
const handlePageChange = (page) => {
  currentPage.value = page;
  loadPurchaseItems();
};

// 切换时间周期
const handlePeriodChange = (period) => {
  selectedPeriod.value = period;
  // 这里应该重新加载图表数据
  loadStatistics();
};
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

.app-container {
  background: var(--bg-page);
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

/* 统计卡片 */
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

/* 分析网格 */
.analysis-grid {
  display: grid;
  grid-template-columns: 3fr 2fr;
  gap: 24px;
  margin-bottom: 32px;
}

/* 趋势图 */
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
}

.chart-bars {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 8px;
  height: 192px;
  padding: 0 8px;
}

.bar {
  width: 100%;
  background-color: rgba(26, 51, 23, 0.2);
  border-radius: 4px 4px 0 0;
  position: relative;
  transition: background-color 0.2s;
  cursor: pointer;
}

.bar:hover {
  background-color: rgba(26, 51, 23, 0.4);
}

.bar.active {
  background-color: #1a3317;
}

.tooltip {
  position: absolute;
  bottom: 100%;
  left: 50%;
  transform: translateX(-50%);
  background-color: #1a1c19;
  color: #faf9f4;
  font-size: 10px;
  padding: 4px 8px;
  border-radius: 4px;
  white-space: nowrap;
  opacity: 0;
  pointer-events: none;
  transition: opacity 0.2s;
  margin-bottom: 8px;
}

.bar:hover .tooltip {
  opacity: 1;
}

.chart-labels {
  display: flex;
  justify-content: space-between;
  margin-top: 16px;
  font-size: 10px;
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  color: #434840;
  padding: 0 8px;
}

/* 供应商卡片 */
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

/* 表格容器 */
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
}

.table-title {
  font-family: 'Manrope', sans-serif;
  font-size: 18px;
  font-weight: 700;
  color: #1a1c19;
}

.filter-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  background: none;
  border: none;
  font-size: 14px;
  font-weight: 700;
  color: #051e05;
  cursor: pointer;
}

.filter-btn .material-symbols-outlined {
  font-size: 16px;
}

.table-wrapper {
  overflow-x: auto;
}

.purchase-table {
  width: 100%;
  border-collapse: collapse;
  min-width: 800px;
}

.purchase-table th {
  padding: 16px 24px;
  text-align: left;
  font-size: 10px;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  color: #434840;
  background-color: rgba(218, 218, 213, 0.3);
}

.purchase-table th.text-right {
  text-align: right;
}

.purchase-table td {
  padding: 16px 24px;
  border-bottom: 1px solid rgba(195, 200, 189, 0.05);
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

.supplier {
  font-size: 14px;
  color: #434840;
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

.status-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 4px 12px;
  border-radius: 999px;
  font-size: 10px;
  font-weight: 700;
}

.status-imported {
  background-color: #ccebc2;
  color: #082107;
}

.status-shipping {
  background-color: #d7e3d0;
  color: #3f4a3b;
}

.status-pending {
  background-color: #ffdad6;
  color: #93000a;
}

.status-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
}

.dot-green {
  background-color: #051e05;
}

.dot-blue {
  background-color: #566252;
}

.dot-red {
  background-color: #ba1a1a;
}

.more-btn {
  background: none;
  border: none;
  cursor: pointer;
  color: #434840;
  transition: color 0.2s;
}

.more-btn:hover {
  color: #051e05;
}

/* 表格底部 */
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

.page-nav:hover {
  background-color: #e9e8e3;
}

/* 响应式 */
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