<template>
  <div class="merchant-page" v-loading="loading">
    <div class="page-container">
      <PageHeader title="商家经营概览" description="实时监控您的店铺运营数据、销售状况和业务指标。">
        <template #actions>
          <button class="saas-btn saas-btn-outline" @click="loadDashboard">
            <span class="material-symbols-outlined">refresh</span>
            刷新数据
          </button>
        </template>
      </PageHeader>

      <div v-if="dashboard.vipStatus === 1" class="vip-banner saas-card">
        <div class="vip-banner-inner">
          <div class="vip-banner-left">
            <div class="vip-banner-icon">
              <span class="material-symbols-outlined">workspace_premium</span>
            </div>
            <div class="vip-banner-info">
              <h4>VIP 商家</h4>
              <p>有效期至 {{ dashboard.vipExpireTime || '-' }} · 佣金 {{ dashboard.commissionRate || 8 }}%</p>
            </div>
          </div>
          <button class="saas-btn saas-btn-primary" @click="go('/merchant/vip')">
            <span class="material-symbols-outlined">autorenew</span>
            续费
          </button>
        </div>
      </div>

      <div class="saas-pending-section">
        <div class="saas-pending-header">
          <span class="material-symbols-outlined">notifications_active</span>
          待处理事项
        </div>
        <div class="saas-pending-grid">
          <div class="saas-pending-item" @click="go('/merchant/orders')">
            <div class="saas-pending-icon" style="background: rgba(245, 158, 11, 0.1); color: #D97706;">
              <span class="material-symbols-outlined">local_shipping</span>
            </div>
            <div class="saas-pending-info">
              <span class="saas-pending-count">{{ dashboard.pendingShipmentCount || 0 }}</span>
              <span class="saas-pending-label">待发货订单</span>
            </div>
          </div>
          <div class="saas-pending-item" @click="go('/merchant/orders')">
            <div class="saas-pending-icon" style="background: rgba(239, 68, 68, 0.1); color: #DC2626;">
              <span class="material-symbols-outlined">assignment_return</span>
            </div>
            <div class="saas-pending-info">
              <span class="saas-pending-count">{{ dashboard.refundCount || 0 }}</span>
              <span class="saas-pending-label">退款申请</span>
            </div>
          </div>
          <div class="saas-pending-item" @click="go('/merchant/inventory-warning')">
            <div class="saas-pending-icon" style="background: rgba(239, 68, 68, 0.1); color: #EF4444;">
              <span class="material-symbols-outlined">warning</span>
            </div>
            <div class="saas-pending-info">
              <span class="saas-pending-count">{{ dashboard.lowStockCount || 0 }}</span>
              <span class="saas-pending-label">库存预警</span>
            </div>
          </div>
        </div>
      </div>

      <section class="stats-grid">
        <StatCard icon="shopping_basket" :value="formatInt(dashboard.todayOrderCount)" label="今日订单数" color="#0F5C2E" bg-color="rgba(15,92,46,0.1)" :hoverable="true" @click="go('/merchant/orders')" />
        <StatCard icon="payments" :value="formatCurrency(dashboard.todaySales)" label="今日销售额" color="#059669" bg-color="rgba(5,150,105,0.1)" :hoverable="true" @click="go('/merchant/financial')" />
        <StatCard icon="inventory_2" :value="formatInt(dashboard.productCount)" label="商品总数" color="#2563EB" bg-color="rgba(37,99,235,0.1)" :hoverable="true" @click="go('/merchant/goods')" />
        <StatCard icon="account_balance_wallet" :value="formatCurrency(dashboard.totalSales)" label="累计销售额" color="#D97706" bg-color="rgba(217,119,6,0.1)" :hoverable="true" @click="go('/merchant/financial')" />
      </section>

      <section class="charts-grid">
        <div class="saas-card">
          <div class="saas-card-header">
            <div class="saas-card-title">
              <span class="material-symbols-outlined">show_chart</span>
              最近7天销售额趋势
            </div>
            <span class="saas-status saas-status-success">近7天</span>
          </div>
          <div class="chart-wrapper" ref="salesTrendChartRef"></div>
        </div>
        <div class="saas-card">
          <div class="saas-card-header">
            <div class="saas-card-title">
              <span class="material-symbols-outlined">bar_chart</span>
              商品销量排行
            </div>
          </div>
          <div class="chart-wrapper" ref="topProductsChartRef"></div>
        </div>
      </section>

      <section class="bottom-grid">
        <div class="saas-card">
          <div class="saas-card-header">
            <div class="saas-card-title">
              <span class="material-symbols-outlined">donut_large</span>
              订单状态统计
            </div>
          </div>
          <div class="chart-wrapper" ref="orderStatusChartRef"></div>
        </div>
        <div class="saas-card">
          <div class="saas-card-header">
            <div class="saas-card-title">
              <span class="material-symbols-outlined">notifications_active</span>
              近期动态
            </div>
          </div>
          <div class="activity-list" v-if="dashboard.recentActivities && dashboard.recentActivities.length > 0">
            <div class="activity-item" v-for="activity in dashboard.recentActivities" :key="activity.id">
              <div class="activity-icon" :class="activity.type">
                <span class="material-symbols-outlined">{{ activity.icon }}</span>
              </div>
              <div class="activity-content">
                <div class="activity-title">{{ activity.title }}</div>
                <div class="activity-desc">{{ activity.description }}</div>
                <div class="activity-time">{{ formatTime(activity.time) }}</div>
              </div>
            </div>
          </div>
          <div v-else class="saas-empty">
            <span class="material-symbols-outlined">notifications</span>
            <p>暂无近期动态</p>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { onMounted, onBeforeUnmount, reactive, ref, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'
import { PageHeader, StatCard } from '@/components/common'
import * as echarts from 'echarts/core'
import { LineChart, BarChart, PieChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, GridComponent, LegendComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
echarts.use([LineChart, BarChart, PieChart, TitleComponent, TooltipComponent, GridComponent, LegendComponent, CanvasRenderer])

const router = useRouter()
const loading = ref(false)

const salesTrendChartRef = ref(null)
const topProductsChartRef = ref(null)
const orderStatusChartRef = ref(null)

let salesTrendChart = null
let topProductsChart = null
let orderStatusChart = null

const dashboard = reactive({
  todayOrderCount: 0,
  todaySales: 0,
  totalSales: 0,
  productCount: 0,
  pendingShipmentCount: 0,
  lowStockCount: 0,
  refundCount: 0,
  salesGrowthRate: 0,
  salesTrend: [],
  topProducts: [],
  orderStatusStats: {},
  vipStatus: 0,
  vipExpireTime: '',
  commissionRate: 8,
  recentActivities: []
})

const formatCurrency = (val) => `¥${Number(val || 0).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}`
const formatInt = (val) => Number(val || 0).toLocaleString('zh-CN')

const formatTime = (timeStr) => {
  if (!timeStr) return '-'
  try {
    const date = new Date(timeStr)
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    const hours = String(date.getHours()).padStart(2, '0')
    const minutes = String(date.getMinutes()).padStart(2, '0')
    return `${year}-${month}-${day} ${hours}:${minutes}`
  } catch (e) {
    return timeStr
  }
}

const go = (path) => router.push(path)

const initSalesTrendChart = () => {
  if (!salesTrendChartRef.value) return
  if (salesTrendChart) salesTrendChart.dispose()
  salesTrendChart = echarts.init(salesTrendChartRef.value)

  const labels = dashboard.salesTrend.map(item => item.label)
  const values = dashboard.salesTrend.map(item => Number(item.value || 0))

  salesTrendChart.setOption({
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255,255,255,0.96)',
      borderColor: '#E5E7EB',
      borderWidth: 1,
      textStyle: { color: '#1F2937', fontSize: 13 },
      formatter: (params) => {
        const p = params[0]
        return `${p.name}<br/><span style="font-weight:700;color:#0F5C2E">¥${Number(p.value).toLocaleString('zh-CN', { minimumFractionDigits: 2 })}</span>`
      }
    },
    grid: { top: 20, right: 16, bottom: 24, left: 56 },
    xAxis: {
      type: 'category',
      data: labels,
      axisLine: { lineStyle: { color: '#E5E7EB' } },
      axisLabel: { color: '#6B7280', fontSize: 12 },
      axisTick: { show: false }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      axisLabel: {
        color: '#6B7280',
        fontSize: 11,
        formatter: (val) => val >= 1000 ? (val / 1000).toFixed(1) + 'k' : val
      },
      splitLine: { lineStyle: { color: '#F3F4F6', type: 'dashed' } }
    },
    series: [{
      type: 'line',
      data: values,
      smooth: true,
      symbol: 'circle',
      symbolSize: 6,
      lineStyle: { color: '#0F5C2E', width: 2.5 },
      itemStyle: { color: '#0F5C2E', borderColor: '#fff', borderWidth: 2 },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(15, 92, 46, 0.15)' },
          { offset: 1, color: 'rgba(15, 92, 46, 0.01)' }
        ])
      }
    }]
  })
}

const initTopProductsChart = () => {
  if (!topProductsChartRef.value) return
  if (topProductsChart) topProductsChart.dispose()
  topProductsChart = echarts.init(topProductsChartRef.value)

  const names = dashboard.topProducts.map(item => item.name || '未知商品')
  const salesCounts = dashboard.topProducts.map(item => Number(item.salesCount || 0))

  topProductsChart.setOption({
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255,255,255,0.96)',
      borderColor: '#E5E7EB',
      borderWidth: 1,
      textStyle: { color: '#1F2937', fontSize: 13 }
    },
    grid: { top: 20, right: 20, bottom: 24, left: 100 },
    xAxis: {
      type: 'value',
      axisLine: { show: false },
      axisLabel: { color: '#6B7280', fontSize: 11 },
      splitLine: { lineStyle: { color: '#F3F4F6', type: 'dashed' } }
    },
    yAxis: {
      type: 'category',
      data: names.reverse(),
      axisLine: { lineStyle: { color: '#E5E7EB' } },
      axisLabel: { color: '#374151', fontSize: 12, width: 80, overflow: 'truncate', ellipsis: '...' },
      axisTick: { show: false }
    },
    series: [{
      type: 'bar',
      data: salesCounts.reverse(),
      barWidth: 18,
      itemStyle: {
        borderRadius: [0, 6, 6, 0],
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: '#0F5C2E' },
          { offset: 1, color: '#22C55E' }
        ])
      }
    }]
  })
}

const initOrderStatusChart = () => {
  if (!orderStatusChartRef.value) return
  if (orderStatusChart) orderStatusChart.dispose()
  orderStatusChart = echarts.init(orderStatusChartRef.value)

  const colorMap = {
    '待支付': '#F59E0B',
    '待发货': '#3B82F6',
    '已发货': '#8B5CF6',
    '已完成': '#22C55E',
    '已退款': '#EF4444'
  }

  const data = Object.entries(dashboard.orderStatusStats).map(([name, value]) => ({
    name,
    value: Number(value || 0),
    itemStyle: { color: colorMap[name] || '#6B7280' }
  })).filter(item => item.value > 0)

  orderStatusChart.setOption({
    tooltip: {
      trigger: 'item',
      backgroundColor: 'rgba(255,255,255,0.96)',
      borderColor: '#E5E7EB',
      borderWidth: 1,
      textStyle: { color: '#1F2937', fontSize: 13 },
      formatter: (p) => `${p.name}: <span style="font-weight:700">${p.value}单</span> (${p.percent}%)`
    },
    legend: {
      orient: 'horizontal',
      bottom: 0,
      itemWidth: 10,
      itemHeight: 10,
      itemGap: 16,
      textStyle: { color: '#6B7280', fontSize: 12 }
    },
    series: [{
      type: 'pie',
      radius: ['45%', '70%'],
      center: ['50%', '45%'],
      avoidLabelOverlap: true,
      itemStyle: {
        borderRadius: 4,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: {
        show: true,
        formatter: '{b}\n{d}%',
        fontSize: 11,
        color: '#374151',
        lineHeight: 16
      },
      labelLine: { length: 10, length2: 6 },
      emphasis: {
        label: { show: true, fontSize: 13, fontWeight: 'bold' },
        itemStyle: { shadowBlur: 8, shadowOffsetX: 0, shadowColor: 'rgba(0,0,0,0.1)' }
      },
      data: data
    }]
  })
}

const loadDashboard = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/merchant/dashboard')
    if (res.code !== '200' || !res.data) {
      ElMessage.error(res.msg || '首页数据加载失败')
      return
    }

    Object.keys(dashboard).forEach(key => {
      if (res.data[key] !== undefined) {
        dashboard[key] = res.data[key]
      }
    })

    await nextTick()
    initSalesTrendChart()
    initTopProductsChart()
    initOrderStatusChart()
  } catch (e) {
    ElMessage.error('首页数据请求异常')
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleResize = () => {
  salesTrendChart && salesTrendChart.resize()
  topProductsChart && topProductsChart.resize()
  orderStatusChart && orderStatusChart.resize()
}

onMounted(() => {
  loadDashboard()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  salesTrendChart && salesTrendChart.dispose()
  topProductsChart && topProductsChart.dispose()
  orderStatusChart && orderStatusChart.dispose()
})
</script>

<style scoped>
.merchant-page {
  min-height: 100vh;
  background: var(--bg-page);
  padding: var(--spacing-lg);
}

.page-container {
  max-width: var(--content-max-width);
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  gap: var(--spacing-lg);
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--spacing-md);
}

.vip-banner {
  background: linear-gradient(135deg, #0F5C2E 0%, #1A7A3E 100%) !important;
  color: white;
  border: none !important;
}

.vip-banner-inner {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.vip-banner-left {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
}

.vip-banner-icon {
  width: 44px;
  height: 44px;
  border-radius: var(--radius-md);
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
}

.vip-banner-icon .material-symbols-outlined {
  font-size: 22px;
  color: white;
}

.vip-banner-info h4 {
  margin: 0;
  font-size: var(--font-size-md);
  font-weight: 700;
  color: white;
}

.vip-banner-info p {
  margin: 4px 0 0;
  font-size: var(--font-size-sm);
  color: rgba(255, 255, 255, 0.8);
}

.charts-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: var(--spacing-lg);
}

.bottom-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: var(--spacing-lg);
}

.chart-wrapper {
  height: 280px;
  width: 100%;
}

.activity-list {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-sm);
}

.activity-item {
  display: flex;
  gap: var(--spacing-md);
  padding: var(--spacing-sm) 0;
  border-bottom: 1px solid #F3F4F6;
}

.activity-item:last-child {
  border-bottom: none;
}

.activity-icon {
  width: 36px;
  height: 36px;
  border-radius: var(--radius-sm);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  background: var(--color-primary-light);
  color: var(--color-primary);
}

.activity-icon.order {
  background: rgba(37, 99, 235, 0.1);
  color: #2563EB;
}

.activity-icon.payment {
  background: rgba(5, 150, 105, 0.1);
  color: #059669;
}

.activity-icon.stock {
  background: rgba(239, 68, 68, 0.1);
  color: #EF4444;
}

.activity-icon .material-symbols-outlined {
  font-size: 18px;
}

.activity-content {
  flex: 1;
  min-width: 0;
}

.activity-title {
  font-size: var(--font-size-sm);
  font-weight: 600;
  color: var(--color-text-title);
}

.activity-desc {
  font-size: var(--font-size-xs);
  color: var(--color-text-secondary);
  margin-top: 2px;
}

.activity-time {
  font-size: var(--font-size-xs);
  color: var(--color-text-muted);
  margin-top: 4px;
}

@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .charts-grid,
  .bottom-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
}
</style>
