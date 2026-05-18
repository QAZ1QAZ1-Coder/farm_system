<template>
  <div class="admin-page" v-loading="loading">
    <div class="page-container">
      <PageHeader title="平台运营中心" description="实时监控平台运营数据，快速处理待办事项。">
        <template #actions>
          <button class="saas-btn saas-btn-outline" @click="loadDashboard">
            <span class="material-symbols-outlined">refresh</span>
            刷新
          </button>
        </template>
      </PageHeader>

      <div class="saas-quick-actions">
        <button class="saas-quick-action" @click="go('/admin/notice')">
          <span class="material-symbols-outlined">campaign</span>
          发布公告
        </button>
        <button class="saas-quick-action" @click="go('/admin/goods')">
          <span class="material-symbols-outlined">fact_check</span>
          审核商品
        </button>
        <button class="saas-quick-action" @click="go('/admin/merchant')">
          <span class="material-symbols-outlined">storefront</span>
          审核商家
        </button>
        <button class="saas-quick-action" @click="go('/admin/appeal')">
          <span class="material-symbols-outlined">report</span>
          查看申述
        </button>
        <button class="saas-quick-action" @click="go('/admin/orders')">
          <span class="material-symbols-outlined">download</span>
          导出订单
        </button>
      </div>

      <div class="saas-pending-section">
        <div class="saas-pending-header">
          <span class="material-symbols-outlined">notifications_active</span>
          待处理事项
        </div>
        <div class="saas-pending-grid">
          <div class="saas-pending-item" @click="go('/admin/goods')">
            <div class="saas-pending-icon" style="background: rgba(245, 158, 11, 0.1); color: #D97706;">
              <span class="material-symbols-outlined">pending_actions</span>
            </div>
            <div class="saas-pending-info">
              <span class="saas-pending-count">{{ metrics.pendingProducts || 0 }}</span>
              <span class="saas-pending-label">待审核商品</span>
            </div>
          </div>
          <div class="saas-pending-item" @click="go('/admin/merchant')">
            <div class="saas-pending-icon" style="background: rgba(59, 130, 246, 0.1); color: #2563EB;">
              <span class="material-symbols-outlined">store</span>
            </div>
            <div class="saas-pending-info">
              <span class="saas-pending-count">{{ metrics.pendingMerchants || 0 }}</span>
              <span class="saas-pending-label">待审核商家</span>
            </div>
          </div>
          <div class="saas-pending-item" @click="go('/admin/orders')">
            <div class="saas-pending-icon" style="background: rgba(239, 68, 68, 0.1); color: #DC2626;">
              <span class="material-symbols-outlined">assignment_return</span>
            </div>
            <div class="saas-pending-info">
              <span class="saas-pending-count">{{ metrics.refundCount || 0 }}</span>
              <span class="saas-pending-label">退款申请</span>
            </div>
          </div>
          <div class="saas-pending-item" @click="go('/admin/appeal')">
            <div class="saas-pending-icon" style="background: rgba(139, 92, 246, 0.1); color: #7C3AED;">
              <span class="material-symbols-outlined">gavel</span>
            </div>
            <div class="saas-pending-info">
              <span class="saas-pending-count">{{ metrics.complaintCount || 0 }}</span>
              <span class="saas-pending-label">申述数量</span>
            </div>
          </div>
        </div>
      </div>

      <section class="stats-row">
        <StatCard icon="shopping_cart" :value="formatInt(metrics.todayOrders || 0)" label="今日订单数" color="#0F5C2E" bg-color="rgba(15,92,46,0.1)" :hoverable="true" @click="go('/admin/orders')" />
        <StatCard icon="payments" :value="formatCurrency(metrics.todaySales || 0)" label="今日销售额" color="#059669" bg-color="rgba(5,150,105,0.1)" :hoverable="true" @click="go('/admin/financial')" />
        <StatCard icon="storefront" :value="formatInt(metrics.merchantCount || 0)" label="商家总数" color="#2563EB" bg-color="rgba(37,99,235,0.1)" :hoverable="true" @click="go('/admin/merchant')" />
        <StatCard icon="account_balance_wallet" :value="formatCurrency(metrics.totalProfit || 0)" label="平台总收入" color="#D97706" bg-color="rgba(217,119,6,0.1)" :hoverable="true" @click="go('/admin/financial')" />
      </section>

      <section class="charts-row">
        <div class="saas-card">
          <div class="saas-card-header">
            <div class="saas-card-title">
              <span class="material-symbols-outlined">show_chart</span>
              销售趋势
            </div>
            <span class="saas-status saas-status-success">近7天</span>
          </div>
          <div ref="salesTrendChartRef" class="chart-box"></div>
        </div>
        <div class="saas-card">
          <div class="saas-card-header">
            <div class="saas-card-title">
              <span class="material-symbols-outlined">donut_large</span>
              订单状态统计
            </div>
          </div>
          <div ref="orderStatusChartRef" class="chart-box"></div>
        </div>
      </section>

      <section class="biz-row">
        <div class="saas-card">
          <div class="saas-card-header">
            <div class="saas-card-title">
              <span class="material-symbols-outlined">analytics</span>
              业务运营指标
            </div>
          </div>
          <div class="biz-grid">
            <div class="biz-item" @click="go('/admin/orders')">
              <div class="biz-icon" style="background: rgba(15,92,46,0.1); color: #0F5C2E;">
                <span class="material-symbols-outlined">shopping_basket</span>
              </div>
              <div class="biz-text">
                <span class="biz-label">本月新增订单</span>
                <span class="biz-value">{{ formatInt(metrics.newOrders) }}</span>
              </div>
              <div class="biz-trend" :class="metrics.orderGrowthRate >= 0 ? 'positive' : 'negative'">
                <span class="material-symbols-outlined">{{ metrics.orderGrowthRate >= 0 ? 'trending_up' : 'trending_down' }}</span>
                {{ formatRate(metrics.orderGrowthRate) }}
              </div>
            </div>
            <div class="biz-item" @click="go('/admin/user')">
              <div class="biz-icon" style="background: rgba(59,130,246,0.1); color: #2563EB;">
                <span class="material-symbols-outlined">group</span>
              </div>
              <div class="biz-text">
                <span class="biz-label">活跃用户数</span>
                <span class="biz-value">{{ formatInt(metrics.activeUsers) }}</span>
              </div>
              <div class="biz-trend" :class="metrics.userGrowthRate >= 0 ? 'positive' : 'negative'">
                <span class="material-symbols-outlined">{{ metrics.userGrowthRate >= 0 ? 'trending_up' : 'trending_down' }}</span>
                {{ formatRate(metrics.userGrowthRate) }}
              </div>
            </div>
            <div class="biz-item" @click="go('/admin/goods')">
              <div class="biz-icon" style="background: rgba(245,158,11,0.1); color: #D97706;">
                <span class="material-symbols-outlined">inventory_2</span>
              </div>
              <div class="biz-text">
                <span class="biz-label">在售商品</span>
                <span class="biz-value">{{ formatInt(metrics.productCount || 0) }}</span>
              </div>
              <span class="biz-extra">待审核 {{ metrics.pendingProducts || 0 }}</span>
            </div>
            <div class="biz-item" @click="go('/admin/orders')">
              <div class="biz-icon" style="background: rgba(139,92,246,0.1); color: #7C3AED;">
                <span class="material-symbols-outlined">receipt</span>
              </div>
              <div class="biz-text">
                <span class="biz-label">平均客单价</span>
                <span class="biz-value">{{ formatCurrency(metrics.avgOrderValue) }}</span>
              </div>
              <span class="biz-extra">完成率 {{ metrics.completionRate || '0.0' }}%</span>
            </div>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { onMounted, onBeforeUnmount, reactive, ref, nextTick } from "vue";
import { useRouter } from "vue-router";
import request from "@/utils/request";
import { ElMessage } from "element-plus";
import * as echarts from "echarts";
import { PageHeader, StatCard } from '@/components/common';

const router = useRouter();
const loading = ref(false);

const metrics = reactive({
  totalSales: 0,
  salesGrowthRate: 0,
  platformCommission: 0,
  vipIncome: 0,
  vipPaidCount: 0,
  totalProfit: 0,
  newOrders: 0,
  orderGrowthRate: 0,
  activeUsers: 0,
  userGrowthRate: 0,
  merchantCount: 0,
  pendingMerchants: 0,
  approvedMerchants: 0,
  productCount: 0,
  pendingProducts: 0,
  approvedProducts: 0,
  avgOrderValue: 0,
  completionRate: 0,
  todayOrders: 0,
  todaySales: 0,
  refundCount: 0,
  cancelledRefunded: 0,
  complaintCount: 0,
  salesTrend: [],
  recentOrders: [],
  dailySalesTrend: [],
  topProducts: [],
  orderStatusStats: {}
});

const salesTrendChartRef = ref(null);
const orderStatusChartRef = ref(null);

let salesTrendChart = null;
let orderStatusChart = null;

const initSalesTrendChart = () => {
  if (!salesTrendChartRef.value) return;
  if (salesTrendChart) salesTrendChart.dispose();
  salesTrendChart = echarts.init(salesTrendChartRef.value);

  const data = metrics.dailySalesTrend || [];
  const labels = data.map(item => item.label);
  const values = data.map(item => Number(item.value || 0));

  salesTrendChart.setOption({
    tooltip: {
      trigger: "axis",
      backgroundColor: "rgba(255,255,255,0.96)",
      borderColor: "#E5E7EB",
      borderWidth: 1,
      textStyle: { color: "#1F2937", fontSize: 13 },
      formatter: (params) => {
        const p = params[0];
        return `${p.name}<br/><span style="font-weight:700;color:#0F5C2E">¥${Number(p.value).toLocaleString("zh-CN", { minimumFractionDigits: 2 })}</span>`;
      }
    },
    grid: { top: 20, right: 16, bottom: 24, left: 56 },
    xAxis: {
      type: "category",
      data: labels,
      axisLine: { lineStyle: { color: "#E5E7EB" } },
      axisLabel: { color: "#6B7280", fontSize: 12 },
      axisTick: { show: false }
    },
    yAxis: {
      type: "value",
      axisLine: { show: false },
      axisLabel: {
        color: "#6B7280",
        fontSize: 11,
        formatter: (val) => (val >= 1000 ? (val / 1000).toFixed(1) + "k" : val)
      },
      splitLine: { lineStyle: { color: "#F3F4F6", type: "dashed" } }
    },
    series: [
      {
        type: "line",
        data: values,
        smooth: true,
        symbol: "circle",
        symbolSize: 6,
        lineStyle: { color: "#0F5C2E", width: 2.5 },
        itemStyle: { color: "#0F5C2E", borderColor: "#fff", borderWidth: 2 },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: "rgba(15, 92, 46, 0.15)" },
            { offset: 1, color: "rgba(15, 92, 46, 0.01)" }
          ])
        }
      }
    ]
  });
};

const initOrderStatusChart = () => {
  if (!orderStatusChartRef.value) return;
  if (orderStatusChart) orderStatusChart.dispose();
  orderStatusChart = echarts.init(orderStatusChartRef.value);

  const stats = metrics.orderStatusStats || {};
  const statusLabels = ["待付款", "待发货", "已发货", "已完成", "已取消"];
  const statusKeys = ["待支付", "待发货", "已发货", "已完成", "已取消"];
  const pieColors = ["#F59E0B", "#3B82F6", "#8B5CF6", "#22C55E", "#EF4444"];

  const pieData = statusLabels.map((label, i) => ({
    name: label,
    value: Number(stats[statusKeys[i]] || 0),
    itemStyle: { color: pieColors[i] }
  }));

  orderStatusChart.setOption({
    tooltip: {
      trigger: "item",
      backgroundColor: "rgba(255,255,255,0.96)",
      borderColor: "#E5E7EB",
      borderWidth: 1,
      textStyle: { color: "#1F2937", fontSize: 13 },
      formatter: (p) => `${p.name}: <span style="font-weight:700">${p.value}单</span> (${p.percent}%)`
    },
    legend: {
      orient: "horizontal",
      bottom: 0,
      itemWidth: 10,
      itemHeight: 10,
      itemGap: 16,
      textStyle: { color: "#6B7280", fontSize: 12 }
    },
    series: [
      {
        type: "pie",
        radius: ["45%", "70%"],
        center: ["50%", "45%"],
        avoidLabelOverlap: true,
        itemStyle: {
          borderRadius: 4,
          borderColor: "#fff",
          borderWidth: 2
        },
        label: {
          show: true,
          formatter: "{b}\n{d}%",
          fontSize: 11,
          color: "#374151",
          lineHeight: 16
        },
        labelLine: { length: 10, length2: 6 },
        emphasis: {
          label: { show: true, fontSize: 13, fontWeight: "bold" },
          itemStyle: { shadowBlur: 8, shadowOffsetX: 0, shadowColor: "rgba(0,0,0,0.1)" }
        },
        data: pieData
      }
    ]
  });
};

const handleResize = () => {
  salesTrendChart && salesTrendChart.resize();
  orderStatusChart && orderStatusChart.resize();
};

const loadDashboard = async () => {
  loading.value = true;
  try {
    const res = await request.get("/api/admin/dashboard");
    if (res.code !== "200" || !res.data) {
      ElMessage.error(res.msg || "首页数据加载失败");
      return;
    }
    Object.keys(metrics).forEach((key) => {
      if (res.data[key] !== undefined) {
        metrics[key] = res.data[key];
      }
    });
    await nextTick();
    initSalesTrendChart();
    initOrderStatusChart();
  } catch (e) {
    ElMessage.error("首页数据请求异常");
    console.error(e);
  } finally {
    loading.value = false;
  }
};

const formatCurrency = (val) =>
  `¥${Number(val || 0).toLocaleString("zh-CN", { minimumFractionDigits: 2, maximumFractionDigits: 2 })}`;
const formatInt = (val) => Number(val || 0).toLocaleString("zh-CN");
const formatRate = (val) => `${Number(val || 0) >= 0 ? "+" : ""}${Number(val || 0).toFixed(1)}%`;

const go = (path) => router.push(path);

onMounted(() => {
  loadDashboard();
  window.addEventListener("resize", handleResize);
});

onBeforeUnmount(() => {
  window.removeEventListener("resize", handleResize);
  salesTrendChart && salesTrendChart.dispose();
  orderStatusChart && orderStatusChart.dispose();
});
</script>

<style scoped>
.admin-page {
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

.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--spacing-md);
}

.charts-row {
  display: grid;
  grid-template-columns: 3fr 2fr;
  gap: var(--spacing-lg);
}

.chart-box {
  width: 100%;
  height: 280px;
}

.biz-row {
  margin-bottom: var(--spacing-lg);
}

.biz-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: var(--spacing-md);
}

.biz-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  padding: var(--spacing-md);
  border-radius: var(--radius-md);
  background: var(--bg-page);
  cursor: pointer;
  transition: all 0.2s ease;
}

.biz-item:hover {
  background: var(--color-primary-light);
}

.biz-icon {
  width: 40px;
  height: 40px;
  border-radius: var(--radius-sm);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.biz-icon .material-symbols-outlined {
  font-size: 20px;
}

.biz-text {
  display: flex;
  flex-direction: column;
  flex: 1;
  min-width: 0;
}

.biz-label {
  font-size: var(--font-size-xs);
  color: var(--color-text-secondary);
  font-weight: 500;
}

.biz-value {
  font-size: var(--font-size-md);
  font-weight: 700;
  color: var(--color-text-title);
}

.biz-trend {
  font-size: var(--font-size-xs);
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 2px;
  white-space: nowrap;
  flex-shrink: 0;
}

.biz-trend .material-symbols-outlined {
  font-size: 14px;
}

.biz-trend.positive {
  color: #16A34A;
}

.biz-trend.negative {
  color: #DC2626;
}

.biz-extra {
  font-size: var(--font-size-xs);
  color: var(--color-text-muted);
  white-space: nowrap;
  flex-shrink: 0;
}

@media (max-width: 1400px) {
  .stats-row {
    grid-template-columns: repeat(2, 1fr);
  }

  .charts-row {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 1024px) {
  .biz-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .stats-row {
    grid-template-columns: 1fr;
  }

  .chart-box {
    height: 220px;
  }
}
</style>
