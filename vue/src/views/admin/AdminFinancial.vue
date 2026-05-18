<template>
  <div class="admin-page">
    <div class="page-container">
      <PageHeader title="平台资金管理" description="查看平台整体财务数据、佣金收入和商家结算情况。">
      </PageHeader>

      <SaasCard title="佣金收入趋势" icon="trending_up">
        <div class="trend-summary">
          <div class="trend-item">
            <span class="trend-label">今日佣金</span>
            <span class="trend-value today">¥ {{ todayCommission }}</span>
          </div>
          <div class="trend-item">
            <span class="trend-label">本周佣金</span>
            <span class="trend-value week">¥ {{ weekCommission }}</span>
          </div>
          <div class="trend-item">
            <span class="trend-label">本月佣金</span>
            <span class="trend-value month">¥ {{ monthCommission }}</span>
          </div>
          <div class="trend-item">
            <span class="trend-label">总佣金</span>
            <span class="trend-value total">¥ {{ totalCommission }}</span>
          </div>
        </div>
      </SaasCard>

      <SaasCard title="提现审核" icon="account_balance_wallet">
        <template #actions>
          <div style="display:flex;gap:8px;">
            <button :class="['saas-btn', withdrawStatus === '' ? 'saas-btn-primary' : 'saas-btn-outline']" style="height:32px;padding:0 12px;font-size:12px;" @click="withdrawStatus='';loadWithdrawals()">全部</button>
            <button :class="['saas-btn', withdrawStatus === 'pending' ? 'saas-btn-primary' : 'saas-btn-outline']" style="height:32px;padding:0 12px;font-size:12px;" @click="withdrawStatus='pending';loadWithdrawals()">待审核</button>
            <button :class="['saas-btn', withdrawStatus === 'approved' ? 'saas-btn-primary' : 'saas-btn-outline']" style="height:32px;padding:0 12px;font-size:12px;" @click="withdrawStatus='approved';loadWithdrawals()">已通过</button>
            <button :class="['saas-btn', withdrawStatus === 'rejected' ? 'saas-btn-primary' : 'saas-btn-outline']" style="height:32px;padding:0 12px;font-size:12px;" @click="withdrawStatus='rejected';loadWithdrawals()">已拒绝</button>
          </div>
        </template>

        <div class="withdraw-stats" v-if="withdrawStats.pendingCount > 0" style="background:rgba(217,119,6,0.1);border-radius:8px;padding:12px 16px;margin-bottom:16px;display:flex;align-items:center;gap:8px;">
          <span class="material-symbols-outlined" style="color:#D97706;">warning</span>
          <span style="color:#D97706;font-weight:500;">当前有 {{ withdrawStats.pendingCount }} 笔提现申请待审核，总金额 ¥{{ withdrawStats.pendingAmount || '0.00' }}</span>
        </div>

        <div class="table-container">
          <table class="saas-table">
            <thead>
              <tr>
                <th>商家名称</th>
                <th>提现金额</th>
                <th>提现方式</th>
                <th>账户信息</th>
                <th>申请时间</th>
                <th>状态</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in withdrawList" :key="item.id" class="table-row">
                <td><span style="font-weight:500;">{{ item.shopName || '未知商家' }}</span></td>
                <td><span style="color:#0F5C2E;font-weight:600;font-size:15px;">¥{{ item.amount }}</span></td>
                <td>
                  <span :class="['status-badge', item.withdrawType === 'wechat' ? 'success' : item.withdrawType === 'alipay' ? 'info' : 'warning']">
                    {{ item.withdrawType === 'wechat' ? '微信' : item.withdrawType === 'alipay' ? '支付宝' : '银行卡' }}
                  </span>
                </td>
                <td>
                  <span v-if="item.withdrawType === 'bank'" style="font-size:12px;">{{ item.bankName }} ****{{ (item.bankCardNumber || '').slice(-4) }}</span>
                  <span v-else-if="item.withdrawType === 'wechat'" style="font-size:12px;">{{ item.wechatAccount }}</span>
                  <span v-else-if="item.withdrawType === 'alipay'" style="font-size:12px;">{{ item.alipayAccount }}</span>
                  <span v-else style="font-size:12px;">-</span>
                </td>
                <td><span style="font-size:12px;color:#666;">{{ item.applyTime }}</span></td>
                <td>
                  <span :class="['status-badge', item.status === 'pending' ? 'warning' : item.status === 'approved' || item.status === 'success' ? 'success' : 'disabled']">
                    {{ item.status === 'pending' ? '待审核' : item.status === 'approved' || item.status === 'success' ? '已通过' : item.status === 'rejected' ? '已拒绝' : item.status === 'failed' ? '已失败' : item.status }}
                  </span>
                </td>
                <td>
                  <template v-if="item.status === 'pending'">
                    <button class="saas-btn saas-btn-primary saas-btn-sm" style="margin-right:4px;" @click="auditWithdraw(item, 'approved')">通过</button>
                    <button class="saas-btn saas-btn-outline saas-btn-sm" style="color:#DC2626;border-color:#DC2626;" @click="auditWithdraw(item, 'rejected')">拒绝</button>
                  </template>
                  <span v-else style="font-size:12px;color:#999;">已处理</span>
                </td>
              </tr>
              <tr v-if="withdrawList.length === 0">
                <td colspan="7" style="text-align:center;padding:2rem;color:#999;">暂无提现申请</td>
              </tr>
            </tbody>
          </table>
        </div>
      </SaasCard>

      <div class="balance-grid">
        <StatCard icon="account_balance_wallet" :value="totalRevenue" label="平台总交易额" color="#0F5C2E" bg-color="rgba(15,92,46,0.1)" />
        <StatCard icon="percent" :value="totalCommission" label="平台佣金收入" color="#059669" bg-color="rgba(5,150,105,0.1)" />
        <StatCard icon="workspace_premium" :value="platformFund" label="公积金收入" color="#D97706" bg-color="rgba(217,119,6,0.1)" />
        <StatCard icon="storefront" :value="merchantSettlement" label="商家待结算" color="#2563EB" bg-color="rgba(37,99,235,0.1)" />
      </div>

      <SaasCard title="商家资金概览" icon="storefront">
        <template #actions>
          <button class="saas-btn saas-btn-outline" style="height:36px; padding:0 12px; font-size:13px;" @click="toggleFilter">
            <span class="material-symbols-outlined" style="font-size:16px;">filter_list</span>
            筛选
          </button>
        </template>

        <div v-if="showFilterPanel" class="filter-panel">
          <div class="filter-row">
            <div class="saas-filter-group">
              <span class="saas-filter-label">商家名称</span>
              <input type="text" v-model="filterForm.shopName" class="saas-input" placeholder="输入商家名称" @keyup.enter="applyFilter" />
            </div>
            <div class="saas-filter-group">
              <span class="saas-filter-label">状态</span>
              <select v-model="filterForm.status" class="saas-select" @change="applyFilter">
                <option value="">全部</option>
                <option value="active">正常营业</option>
                <option value="disabled">已停用</option>
              </select>
            </div>
            <div class="saas-filter-group" style="flex-direction:row;align-items:flex-end;">
              <button class="saas-btn saas-btn-outline" style="height:40px;" @click="resetFilter">重置</button>
            </div>
          </div>
        </div>

        <div class="table-container">
          <table class="saas-table">
              <thead>
                <tr>
                  <th>商家信息</th>
                  <th>总销售额</th>
                  <th>订单数</th>
                  <th>佣金比例</th>
                  <th>佣金收入</th>
                  <th>待结算</th>
                  <th>状态</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="item in merchantList" :key="item.id" class="table-row">
                  <td>
                    <div class="merchant-cell">
                      <div class="merchant-logo-wrapper">
                        <img v-if="item.logo" :src="getLogoUrl(item.logo)" class="merchant-logo" @error="handleImgError($event, true)" />
                        <div v-else class="merchant-logo-placeholder">
                          <span class="material-symbols-outlined">storefront</span>
                        </div>
                      </div>
                      <div>
                        <p class="merchant-name">
                          {{ item.shopName || item.name }}
                          <span v-if="item.isVip" class="vip-badge">
                            <span class="material-symbols-outlined vip-icon">workspace_premium</span>
                            VIP
                          </span>
                        </p>
                      </div>
                    </div>
                  </td>
                  <td>
                    <p class="amount-value">{{ item.totalSales }}</p>
                  </td>
                  <td>
                    <p class="order-count">{{ item.orderCount }} 单</p>
                  </td>
                  <td>
                    <span :class="['rate-badge', item.isVip ? 'vip-rate' : 'normal-rate']">
                      {{ (item.commissionRate * 100).toFixed(1) }}%
                    </span>
                  </td>
                  <td>
                    <p class="commission-value">+¥ {{ item.commission }}</p>
                  </td>
                  <td>
                    <p class="pending-value">¥ {{ item.pendingSettlement }}</p>
                  </td>
                  <td>
                    <span :class="['status-badge', item.status === 'active' ? 'success' : 'disabled']">
                      {{ item.status === 'active' ? '正常' : '停用' }}
                    </span>
                  </td>
                  <td>
                    <button class="saas-btn saas-btn-outline saas-btn-sm" @click="viewDetail(item)">详情</button>
                  </td>
                </tr>
                <tr v-if="merchantList.length === 0">
                  <td colspan="8" style="text-align: center; padding: 2rem;">
                    暂无商家数据
                  </td>
                </tr>
              </tbody>
            </table>
          </div>

          <div class="saas-pagination">
            <p class="pagination-info">显示 {{ (currentPage - 1) * pageSize + 1 }}-{{ Math.min(currentPage * pageSize, totalMerchants) }} 条，共 {{ totalMerchants }} 条记录</p>
            <div class="pagination">
              <button class="page-btn" @click="changePage(currentPage - 1)" :disabled="currentPage === 1">
                <span class="material-symbols-outlined">chevron_left</span>
              </button>
              <button
                v-for="page in pageCount"
                :key="page"
                class="page-btn"
                :class="{ active: currentPage === page }"
                @click="changePage(page)"
              >
                {{ page }}
              </button>
              <button class="page-btn" @click="changePage(currentPage + 1)" :disabled="currentPage === pageCount">
                <span class="material-symbols-outlined">chevron_right</span>
              </button>
            </div>
          </div>
      </SaasCard>

    <div v-if="showDetailDialog" class="dialog-overlay" @click.self="showDetailDialog = false">
      <div class="detail-dialog">
        <div class="detail-header">
          <h3>商家资金详情</h3>
          <button class="close-btn" @click="showDetailDialog = false">
            <span class="material-symbols-outlined">close</span>
          </button>
        </div>
        <div class="detail-content" v-if="detailData">
          <div class="detail-merchant-info">
            <div class="detail-logo-wrapper">
              <img v-if="detailData.logo" :src="getLogoUrl(detailData.logo)" class="detail-logo" @error="handleImgError($event, false)" />
              <div v-else class="detail-logo-placeholder">
                <span class="material-symbols-outlined">storefront</span>
              </div>
            </div>
            <div>
              <h4>{{ detailData.shopName }}
                <span v-if="detailData.isVip" class="vip-badge-lg">
                  <span class="material-symbols-outlined">workspace_premium</span>
                  VIP会员
                </span>
              </h4>
            </div>
          </div>

          <div class="detail-stats-grid">
            <div class="detail-stat-card">
              <span class="detail-stat-label">总销售额</span>
              <span class="detail-stat-value primary">¥ {{ detailData.totalSales }}</span>
            </div>
            <div class="detail-stat-card">
              <span class="detail-stat-label">订单数量</span>
              <span class="detail-stat-value">{{ detailData.orderCount }} 单</span>
            </div>
            <div class="detail-stat-card">
              <span class="detail-stat-label">佣金比例</span>
              <span :class="['detail-stat-value', detailData.isVip ? 'vip' : 'normal']">
                {{ (detailData.commissionRate * 100).toFixed(1) }}%
              </span>
            </div>
            <div class="detail-stat-card">
              <span class="detail-stat-label">平台佣金</span>
              <span class="detail-stat-value success">+¥ {{ detailData.commission }}</span>
            </div>
            <div class="detail-stat-card">
              <span class="detail-stat-label">待结算金额</span>
              <span class="detail-stat-value warning">¥ {{ detailData.pendingSettlement }}</span>
            </div>
            <div class="detail-stat-card">
              <span class="detail-stat-label">商家实际收入</span>
              <span class="detail-stat-value info">¥ {{ calculateMerchantIncome(detailData) }}</span>
            </div>
          </div>

          <div class="detail-commission-info" v-if="detailData.isVip">
            <div class="info-icon"><span class="material-symbols-outlined">info</span></div>
            <div class="info-text">
              <strong>VIP会员特权：</strong>享受更低的佣金比例（{{ (detailData.commissionRate * 100).toFixed(1) }}%），相比普通商家节省更多成本。
            </div>
          </div>
        </div>
      </div>
    </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import request from '@/utils/request';
import { ElMessage, ElMessageBox } from 'element-plus';
import { PageHeader, StatCard, SaasCard } from '@/components/common';

const totalRevenue = ref('¥ 0.00');
const totalCommission = ref('¥ 0.00');
const platformFund = ref('¥ 0.00');
const merchantSettlement = ref('¥ 0.00');

const todayCommission = ref('0.00');
const weekCommission = ref('0.00');
const monthCommission = ref('0.00');

const merchantList = ref([]);
const totalMerchants = ref(0);
const currentPage = ref(1);
const pageSize = ref(10);

const showFilterPanel = ref(false);
const filterForm = ref({
  shopName: '',
  status: ''
});

const showDetailDialog = ref(false);
const detailData = ref(null);

const withdrawList = ref([]);
const withdrawStatus = ref('');
const withdrawStats = ref({
  pendingCount: 0,
  pendingAmount: '0.00',
  approvedCount: 0,
  rejectedCount: 0
});

const loadFinancialSummary = async () => {
  try {
    const response = await request.get('/api/admin/financial/platform');
    if (response.code === '200') {
      totalRevenue.value = response.data.totalRevenue || '¥ 0.00';
      totalCommission.value = response.data.totalCommission || '¥ 0.00';
      platformFund.value = response.data.platformFund || '¥ 0.00';
      merchantSettlement.value = response.data.merchantSettlement || '¥ 0.00';

      todayCommission.value = response.data.todayCommission || '0.00';
      weekCommission.value = response.data.weekCommission || '0.00';
      monthCommission.value = response.data.monthCommission || '0.00';
    }
  } catch (error) {
    console.error('加载财务汇总失败:', error);
  }
};

const loadMerchants = async () => {
  try {
    const params = {
      pageNum: currentPage.value,
      pageSize: pageSize.value
    };

    if (filterForm.value.shopName) {
      params.shopName = filterForm.value.shopName;
    }
    if (filterForm.value.status) {
      params.status = filterForm.value.status;
    }

    const response = await request.get('/api/admin/financial/merchants', { params });
    if (response.code === '200') {
      merchantList.value = response.data.list || [];
      totalMerchants.value = response.data.total || 0;
    }
  } catch (error) {
    console.error('加载商家列表失败:', error);
    merchantList.value = [];
    totalMerchants.value = 0;
  }
};

const loadWithdrawals = async () => {
  try {
    console.log('🚀 [提现审核] 开始加载提现审核列表...');

    const params = {
      page: 1,
      size: 100
    };

    if (withdrawStatus.value) {
      params.status = withdrawStatus.value;
    }

    console.log('📋 [提现审核] 请求参数:', params);
    console.log('📋 [提现审核] 请求URL: /api/admin/financial/withdraws');

    const response = await request.get('/api/admin/financial/withdraws', { params });

    console.log('📋 [提现审核] 原始响应:', response);
    console.log('📋 [提现审核] 响应状态码:', response?.code);
    console.log('📋 [提现审核] 响应数据:', response?.data);

    if (response && response.code === '200') {
      const list = Array.isArray(response.data) ? response.data : (response.data?.list || []);
      console.log('✅ [提现审核] 解析后的列表数据:', list);
      console.log('✅ [提现审核] 列表长度:', list.length);

      withdrawList.value = list;

      let pendingCount = 0;
      let pendingAmount = 0;
      let approvedCount = 0;
      let rejectedCount = 0;

      list.forEach(item => {
        if (item.status === 'pending') {
          pendingCount++;
          pendingAmount += parseFloat(item.amount) || 0;
        } else if (item.status === 'approved' || item.status === 'success') {
          approvedCount++;
        } else if (item.status === 'rejected' || item.status === 'failed') {
          rejectedCount++;
        }
      });

      withdrawStats.value = {
        pendingCount,
        pendingAmount: pendingAmount.toFixed(2),
        approvedCount,
        rejectedCount
      };

      console.log('✅ [提现审核] 数据加载成功!');
      console.log('   - 总记录数:', list.length);
      console.log('   - 待审核:', pendingCount, '笔,', pendingAmount.toFixed(2), '元');
      console.log('   - 已通过:', approvedCount, '笔');
      console.log('   - 已拒绝:', rejectedCount, '笔');
    } else {
      console.warn('⚠️ [提现审核] 响应异常:', response);
      withdrawList.value = [];
    }
  } catch (error) {
    console.error('❌ [提现审核] 加载失败:');
    console.error('   错误信息:', error.message);
    console.error('   错误对象:', error);
    console.error('   错误响应:', error.response?.data);
    withdrawList.value = [];

    // 显示用户友好的错误提示
    if (error.response?.status === 401) {
      console.warn('⚠️ [提现审核] 未授权，请检查管理员登录状态');
    } else if (error.response?.status === 403) {
      console.warn('⚠️ [提现审核] 无权限访问');
    } else if (error.response?.status === 500) {
      console.error('❌ [提现审核] 服务器内部错误');
    }
  }
};

const toggleFilter = () => {
  showFilterPanel.value = !showFilterPanel.value;
};

const applyFilter = () => {
  currentPage.value = 1;
  loadMerchants();
};

const resetFilter = () => {
  filterForm.value = {
    shopName: '',
    status: ''
  };
  currentPage.value = 1;
  loadMerchants();
};

const changePage = (page) => {
  currentPage.value = page;
  loadMerchants();
};

const pageCount = computed(() => {
  return Math.ceil(totalMerchants.value / pageSize.value);
});

const viewDetail = (item) => {
  detailData.value = item;
  showDetailDialog.value = true;
};

const getLogoUrl = (logoPath) => {
  if (!logoPath) return '';
  if (logoPath.startsWith('http')) return logoPath;
  if (logoPath.startsWith('/api/files/preview/')) return logoPath;
  return '/api/files/preview/' + logoPath;
};

const handleImgError = (event, showPlaceholder = false) => {
  if (showPlaceholder) {
    event.target.style.display = 'none';
    const placeholder = document.createElement('div');
    placeholder.className = 'merchant-logo-placeholder';
    placeholder.innerHTML = '<span class="material-symbols-outlined">storefront</span>';
    event.target.parentNode.appendChild(placeholder);
  } else {
    event.target.style.display = 'none';
  }
};

const calculateMerchantIncome = (data) => {
  if (!data) return '0.00';
  const income = parseFloat(data.totalSales || 0) * (1 - parseFloat(data.commissionRate || 0));
  return income.toFixed(2);
};

const auditWithdraw = async (item, status) => {
  const actionText = status === 'approved' ? '通过' : '拒绝';
  try {
    let failReason = '';
    
    // 如果是拒绝操作，弹出输入拒绝原因的对话框
    if (status === 'rejected') {
      const { value: reason } = await ElMessageBox.prompt(
        '请输入拒绝原因：',
        '确认拒绝',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          inputPlaceholder: '请输入拒绝提现申请的原因',
          inputValidator: (value) => {
            if (!value || value.trim() === '') {
              return '请输入拒绝原因';
            }
            return true;
          }
        }
      );
      failReason = reason.trim();
    } else {
      await ElMessageBox.confirm(
        `确定${actionText}「${item.shopName || '未知商家'}」的提现申请 ¥${item.amount} 吗？`,
        `确认${actionText}`,
        { confirmButtonText: '确定', cancelButtonText: '取消', type: 'success' }
      );
    }

    const res = await request.put('/api/admin/financial/withdraw/audit', {
      id: item.id,
      status: status,
      failReason: failReason
    });

    if (res.code === '200') {
      ElMessage.success(`${actionText}成功`);
      loadWithdrawals();
      loadMerchants();
    } else {
      ElMessage.error(res.message || `${actionText}失败`);
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('审核提现失败:', error);
      ElMessage.error('操作失败，请重试');
    }
  }
};

onMounted(() => {
  loadFinancialSummary();
  loadMerchants();
  loadWithdrawals();
});
</script>

<style scoped>
.admin-page {
  min-height: 100vh;
  background: var(--bg-body, #F5F5F5);
}

.page-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: var(--spacing-xl, 24px);
}

.page-container > :deep(.saas-card) {
  margin-bottom: 24px;
}

.page-container > :deep(.saas-card:first-of-type) {
  margin-top: 16px;
}

.balance-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: var(--spacing-md, 16px);
  margin-bottom: var(--spacing-xl, 24px);
}

.merchant-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.merchant-logo-wrapper {
  width: 44px;
  height: 44px;
  border-radius: var(--radius-lg, 10px);
  overflow: hidden;
  background: var(--bg-light, #F5F5F5);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.merchant-logo {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.merchant-logo-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.merchant-logo-placeholder .material-symbols-outlined {
  font-size: 24px;
}

.merchant-name {
  font-weight: 600;
  font-size: 14px;
  color: var(--color-text-body, #333);
  margin: 0;
  line-height: 1.4;
}

.vip-badge {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  background: linear-gradient(135deg, #FFD700 0%, #FFA500 100%);
  color: white;
  font-size: 11px;
  font-weight: 600;
  padding: 2px 8px;
  border-radius: 20px;
  margin-left: 8px;
}

.vip-icon {
  font-size: 14px;
}

.amount-value {
  font-weight: 600;
  font-size: 15px;
  color: var(--color-text-body, #333);
  margin: 0;
}

.order-count {
  font-size: 13px;
  color: var(--color-text-muted, #666);
  margin: 0;
}

.rate-badge {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 600;
}

.vip-rate {
  background: rgba(255, 215, 0, 0.15);
  color: #D97706;
}

.normal-rate {
  background: rgba(59, 130, 246, 0.1);
  color: #2563EB;
}

.commission-value {
  font-weight: 600;
  font-size: 14px;
  color: var(--color-success, #059669);
  margin: 0;
}

.pending-value {
  font-size: 13px;
  color: var(--color-warning, #D97706);
  margin: 0;
}

.dialog-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  backdrop-filter: blur(4px);
}

.detail-dialog {
  background: white;
  border-radius: 16px;
  width: 90%;
  max-width: 800px;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24px 28px;
  border-bottom: 1px solid var(--border-color-light, #E5E7EB);
}

.detail-header h3 {
  margin: 0;
  font-size: 20px;
  font-weight: 700;
  color: var(--color-text-body, #111827);
}

.close-btn {
  width: 36px;
  height: 36px;
  border: none;
  background: var(--bg-light, #F3F4F6);
  border-radius: 50%;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
}

.close-btn:hover {
  background: var(--color-error, #DC2626);
  color: white;
}

.detail-content {
  padding: 28px;
}

.detail-merchant-info {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
  padding-bottom: 20px;
  border-bottom: 1px solid var(--border-color-light, #E5E7EB);
}

.detail-logo-wrapper {
  width: 64px;
  height: 64px;
  border-radius: 14px;
  overflow: hidden;
  background: var(--bg-light, #F3F4F6);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.detail-logo {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.detail-logo-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.detail-merchant-info h4 {
  margin: 0;
  font-size: 18px;
  font-weight: 700;
  color: var(--color-text-body, #111827);
}

.vip-badge-lg {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  background: linear-gradient(135deg, #FFD700 0%, #FFA500 100%);
  color: white;
  font-size: 13px;
  font-weight: 600;
  padding: 4px 12px;
  border-radius: 20px;
  margin-left: 10px;
}

.detail-stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
  margin-bottom: 24px;
}

.detail-stat-card {
  background: var(--bg-light, #F9FAFB);
  border: 1px solid var(--border-color-light, #E5E7EB);
  border-radius: 12px;
  padding: 18px;
  text-align: center;
}

.detail-stat-label {
  display: block;
  font-size: 13px;
  color: var(--color-text-muted, #6B7280);
  margin-bottom: 8px;
  font-weight: 500;
}

.detail-stat-value {
  display: block;
  font-size: 22px;
  font-weight: 700;
  color: var(--color-text-body, #111827);
}

.detail-stat-value.primary {
  color: var(--color-primary, #0F5C2E);
}

.detail-stat-value.success {
  color: var(--color-success, #059669);
}

.detail-stat-value.warning {
  color: var(--color-warning, #D97706);
}

.detail-stat-value.info {
  color: var(--color-info, #2563EB);
}

.detail-stat-value.vip {
  color: #D97706;
}

.detail-stat-value.normal {
  color: #2563EB;
}

.detail-commission-info {
  background: linear-gradient(135deg, rgba(255, 215, 0, 0.08) 0%, rgba(255, 165, 0, 0.08) 100%);
  border: 1px solid rgba(217, 119, 6, 0.2);
  border-radius: 12px;
  padding: 16px 20px;
  display: flex;
  gap: 12px;
  align-items: flex-start;
}

.info-icon {
  width: 32px;
  height: 32px;
  background: rgba(217, 119, 6, 0.1);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.info-icon .material-symbols-outlined {
  font-size: 18px;
  color: #D97706;
}

.info-text {
  font-size: 14px;
  color: var(--color-text-body, #374151);
  line-height: 1.6;
  flex: 1;
}

.info-text strong {
  color: #D97706;
}

.trend-summary {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  padding: 20px;
}

.trend-item {
  text-align: center;
  padding: 16px;
  background: var(--bg-light, #F9FAFB);
  border-radius: 12px;
  border: 1px solid var(--border-color-light, #E5E7EB);
}

.trend-label {
  display: block;
  font-size: 13px;
  color: var(--color-text-muted, #6B7280);
  margin-bottom: 8px;
  font-weight: 500;
}

.trend-value {
  display: block;
  font-size: 24px;
  font-weight: 700;
  color: var(--color-primary, #0F5C2E);
}

.trend-value.today {
  color: #059669;
}

.trend-value.week {
  color: #2563EB;
}

.trend-value.month {
  color: #D97706;
}

.trend-value.total {
  color: #0F5C2E;
}

.filter-panel {
  background: var(--bg-light, #F9FAFB);
  border: 1px solid var(--border-color-light, #E5E7EB);
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
}

.filter-row {
  display: flex;
  gap: 16px;
  align-items: flex-end;
  flex-wrap: wrap;
}

.table-container {
  overflow-x: auto;
  margin-top: 16px;
}

.saas-table {
  width: 100%;
  border-collapse: collapse;
  background: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.saas-table thead {
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
}

.saas-table th {
  padding: 14px 16px;
  text-align: left;
  font-size: 13px;
  font-weight: 600;
  color: var(--color-text-body, #374151);
  border-bottom: 2px solid var(--border-color-light, #E5E7EB);
  white-space: nowrap;
}

.saas-table td {
  padding: 14px 16px;
  border-bottom: 1px solid var(--border-color-light, #E5E7EB);
  vertical-align: middle;
}

.table-row:hover {
  background-color: rgba(15, 92, 46, 0.03);
}

.status-badge {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
}

.status-badge.success {
  background: rgba(5, 150, 105, 0.1);
  color: #059669;
}

.status-badge.warning {
  background: rgba(217, 119, 6, 0.1);
  color: #D97706;
}

.status-badge.disabled {
  background: rgba(107, 114, 128, 0.1);
  color: #6B7280;
}

.status-badge.info {
  background: rgba(37, 99, 235, 0.1);
  color: #2563EB;
}

.saas-pagination {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20px;
  padding: 16px 0;
  flex-wrap: wrap;
  gap: 12px;
}

.pagination-info {
  font-size: 13px;
  color: var(--color-text-muted, #6B7280);
  margin: 0;
}

.pagination {
  display: flex;
  gap: 4px;
  align-items: center;
}

.page-btn {
  min-width: 36px;
  height: 36px;
  padding: 0 10px;
  border: 1px solid var(--border-color-light, #E5E7EB);
  background: white;
  color: var(--color-text-body, #374151);
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.2s;
  display: flex;
  align-items: center;
  justify-content: center;
}

.page-btn:hover:not(:disabled) {
  border-color: var(--color-primary, #0F5C2E);
  color: var(--color-primary, #0F5C2E);
  background: rgba(15, 92, 46, 0.04);
}

.page-btn.active {
  background: var(--color-primary, #0F5C2E);
  color: white;
  border-color: var(--color-primary, #0F5C2E);
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
</style>
