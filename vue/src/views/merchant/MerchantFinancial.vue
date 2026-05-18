<template>
  <div class="merchant-page">
    <div class="page-container">
      <PageHeader title="资金管理" description="管理您的店铺资金、查看收支明细和提现记录。">
        <template #actions>
          <button class="saas-btn saas-btn-primary" @click="showWithdrawDialog">
            <span class="material-symbols-outlined">account_balance</span>
            提现
          </button>
        </template>
      </PageHeader>

      <div class="balance-grid">
        <StatCard icon="account_balance_wallet" :value="'¥ ' + availableBalance" label="可用余额" color="#0F5C2E" bg-color="rgba(15,92,46,0.1)" />
        <StatCard icon="pending_actions" :value="'¥ ' + pendingSettlement" label="待结算金额" color="#D97706" bg-color="rgba(217,119,6,0.1)" />
        <StatCard icon="trending_up" :value="'¥ ' + monthlyIncome" label="本月累计收入" color="#059669" bg-color="rgba(5,150,105,0.1)" />
      </div>

        <SaasCard title="收支明细" icon="receipt_long">
        <template #actions>
          <button class="saas-btn saas-btn-outline" style="height:36px; padding:0 12px; font-size:13px;" @click="toggleFilter">
            <span class="material-symbols-outlined" style="font-size:16px;">filter_list</span>
            筛选
          </button>
          <button class="saas-btn saas-btn-outline" style="height:36px; padding:0 12px; font-size:13px;" @click="exportTransactions">
            <span class="material-symbols-outlined" style="font-size:16px;">download</span>
            导出
          </button>
        </template>

        <div v-if="showFilterPanel" class="filter-panel">
          <div class="filter-row">
            <div class="saas-filter-group">
              <span class="saas-filter-label">交易类型</span>
              <select v-model="filterForm.type" class="saas-select" @change="applyFilter">
                <option value="">全部</option>
                <option value="income">收入</option>
                <option value="refund">退款</option>
              </select>
            </div>
            <div class="saas-filter-group">
              <span class="saas-filter-label">交易状态</span>
              <select v-model="filterForm.status" class="saas-select" @change="applyFilter">
                <option value="">全部</option>
                <option value="success">成功</option>
                <option value="pending">待处理</option>
                <option value="failed">失败</option>
              </select>
            </div>
            <div class="saas-filter-group">
              <span class="saas-filter-label">日期范围</span>
              <div style="display:flex;gap:8px;align-items:center;">
                <input type="date" v-model="filterForm.startDate" class="saas-input" @change="applyFilter" />
                <span style="color:var(--color-text-muted);">至</span>
                <input type="date" v-model="filterForm.endDate" class="saas-input" @change="applyFilter" />
              </div>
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
                  <th>交易类型</th>
                  <th>日期时间</th>
                  <th class="text-right">金额</th>
                  <th>状态</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="transaction in transactions" :key="transaction.id" class="table-row">
                  <td>
                    <div class="type-cell">
                      <div v-if="transaction.goodsImg" class="goods-img">
                        <img :src="getGoodsImgUrl(transaction.goodsImg)" :alt="transaction.subtitle" @error="handleImgError" />
                      </div>
                      <div v-else :class="['type-icon', transaction.type === 'income' ? 'income-icon' : 'withdraw-icon']">
                        <span class="material-symbols-outlined">{{ transaction.icon }}</span>
                      </div>
                      <div>
                        <p class="type-title">{{ transaction.title }}</p>
                        <p class="type-sub">{{ transaction.subtitle }}</p>
                      </div>
                    </div>
                  </td>
                  <td>
                    <p class="date">{{ transaction.date }}</p>
                    <p class="time">{{ transaction.time }}</p>
                  </td>
                  <td class="text-right">
                    <p :class="transaction.type === 'income' ? 'amount-positive' : 'amount-refund'">
                      {{ transaction.type === 'income' ? '+' : '-' }}¥ {{ transaction.amount }}
                    </p>
                  </td>
                  <td>
                    <div>
                      <span :class="['status-badge', transaction.status]">{{ transaction.statusText }}</span>
                      <p v-if="transaction.status === 'cancelled' && transaction.failReason" class="fail-reason">
                        拒绝原因: {{ transaction.failReason }}
                      </p>
                    </div>
                  </td>
                </tr>
                <tr v-if="transactions.length === 0">
                  <td colspan="4" style="text-align: center; padding: 2rem;">
                    暂无交易记录
                  </td>
                </tr>
              </tbody>
            </table>
          </div>

          <div class="saas-pagination">
            <p class="pagination-info">显示 {{ (currentPage - 1) * pageSize + 1 }}-{{ Math.min(currentPage * pageSize, totalTransactions) }} 条，共 {{ totalTransactions }} 条记录</p>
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
    </div>

    <!-- 提现弹窗 -->
    <div v-if="showWithdraw" class="withdraw-dialog-overlay">
      <div class="withdraw-dialog">
        <div class="withdraw-dialog-header">
          <h3>提现申请</h3>
          <button class="close-btn" @click="showWithdraw = false">
            <span class="material-symbols-outlined">close</span>
          </button>
        </div>
        <div class="withdraw-dialog-content">
          <div class="form-group">
            <label>提现金额</label>
            <input 
              type="number" 
              v-model="withdrawForm.amount" 
              placeholder="请输入提现金额" 
              step="0.01"
              min="0.01"
            />
            <p class="form-hint">可用余额: ¥{{ availableBalance }}</p>
          </div>
          
          <div class="form-group">
            <label>提现方式</label>
            <div class="withdraw-type-options">
              <div 
                class="type-option" 
                :class="{ active: withdrawForm.withdrawType === 'bank' }"
                @click="withdrawForm.withdrawType = 'bank'"
              >
                <span class="material-symbols-outlined">account_balance</span>
                <span>银行卡</span>
              </div>
              <div 
                class="type-option" 
                :class="{ active: withdrawForm.withdrawType === 'wechat' }"
                @click="withdrawForm.withdrawType = 'wechat'"
              >
                <span class="material-symbols-outlined">chat</span>
                <span>微信</span>
              </div>
              <div 
                class="type-option" 
                :class="{ active: withdrawForm.withdrawType === 'alipay' }"
                @click="withdrawForm.withdrawType = 'alipay'"
              >
                <span class="material-symbols-outlined">payment</span>
                <span>支付宝</span>
              </div>
            </div>
          </div>

          <div class="form-group">
            <label>真实姓名</label>
            <input type="text" v-model="withdrawForm.realName" placeholder="请输入收款人真实姓名" />
          </div>

          <template v-if="withdrawForm.withdrawType === 'bank'">
            <div class="form-group">
              <label>银行名称</label>
              <input type="text" v-model="withdrawForm.bankName" placeholder="请输入银行名称" />
            </div>
            <div class="form-group">
              <label>银行卡号</label>
              <input type="text" v-model="withdrawForm.bankCardNumber" placeholder="请输入银行卡号" />
            </div>
          </template>

          <template v-if="withdrawForm.withdrawType === 'wechat'">
            <div class="form-group">
              <label>微信账号</label>
              <input type="text" v-model="withdrawForm.wechatAccount" placeholder="请输入微信号/手机号" />
            </div>
          </template>

          <template v-if="withdrawForm.withdrawType === 'alipay'">
            <div class="form-group">
              <label>支付宝账号</label>
              <input type="text" v-model="withdrawForm.alipayAccount" placeholder="请输入支付宝账号/手机号" />
            </div>
          </template>
        </div>
        <div class="withdraw-dialog-footer">
          <button class="cancel-btn" @click="showWithdraw = false">取消</button>
          <button class="confirm-btn" @click="submitWithdraw" :disabled="loading">
            {{ loading ? '处理中...' : '确认提现' }}
          </button>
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

// 资金数据
const availableBalance = ref('0.00');
const pendingSettlement = ref('0.00');
const monthlyIncome = ref('0.00');
const incomeGrowth = ref(0);

// 交易记录
const transactions = ref([]);
const totalTransactions = ref(0);
const currentPage = ref(1);
const pageSize = ref(10);

// 筛选相关
const showFilterPanel = ref(false);
const filterForm = ref({
  type: '',
  status: '',
  startDate: '',
  endDate: ''
});

// 提现相关
const showWithdraw = ref(false);
const loading = ref(false);
const withdrawForm = ref({
  amount: '',
  withdrawType: 'bank',
  bankName: '',
  bankCardNumber: '',
  cardHolderName: '',
  wechatAccount: '',
  alipayAccount: '',
  realName: ''
});

// 计算总页数
const pageCount = computed(() => {
  return Math.ceil(totalTransactions.value / pageSize.value);
});

// 加载资金数据
const loadFinancialData = async () => {
  try {
    const response = await request.get('/api/merchant/financial/info');
    if (response.code === '200') {
      availableBalance.value = response.data.availableBalance || '0.00';
      pendingSettlement.value = response.data.pendingSettlement || '0.00';
      monthlyIncome.value = response.data.monthlyIncome || '0.00';
      incomeGrowth.value = response.data.incomeGrowth || 0;
    }
  } catch (error) {
    console.error('加载资金数据失败:', error);
    availableBalance.value = '0.00';
    pendingSettlement.value = '0.00';
    monthlyIncome.value = '0.00';
    incomeGrowth.value = 0;
  }
};

// 加载交易记录
const loadTransactions = async () => {
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value
    };
    
    // 添加筛选条件
    if (filterForm.value.type) {
      params.type = filterForm.value.type;
    }
    if (filterForm.value.status) {
      params.status = filterForm.value.status;
    }
    if (filterForm.value.startDate) {
      params.startDate = filterForm.value.startDate;
    }
    if (filterForm.value.endDate) {
      params.endDate = filterForm.value.endDate;
    }
    
    const response = await request.get('/api/merchant/financial/transactions', { params });
    if (response.code === '200') {
      transactions.value = response.data.list || [];
      totalTransactions.value = response.data.total || 0;
    }
  } catch (error) {
    console.error('加载交易记录失败:', error);
    transactions.value = [];
    totalTransactions.value = 0;
  }
};

// 切换筛选面板
const toggleFilter = () => {
  showFilterPanel.value = !showFilterPanel.value;
};

// 应用筛选
const applyFilter = () => {
  currentPage.value = 1;
  loadTransactions();
};

// 重置筛选
const resetFilter = () => {
  filterForm.value = {
    type: '',
    status: '',
    startDate: '',
    endDate: ''
  };
  currentPage.value = 1;
  loadTransactions();
};

// 图片加载错误处理
const handleImgError = (event) => {
  event.target.style.display = 'none';
};

// 获取商品图片URL
const getGoodsImgUrl = (imgPath) => {
  if (!imgPath) return '';
  if (imgPath.startsWith('http')) return imgPath;
  if (imgPath.startsWith('/api/files/preview/')) return imgPath;
  return '/api/files/preview/' + imgPath;
};

// 显示提现弹窗
const showWithdrawDialog = () => {
  showWithdraw.value = true;
  withdrawForm.value = {
    amount: '',
    withdrawType: 'bank',
    bankName: '',
    bankCardNumber: '',
    cardHolderName: '',
    wechatAccount: '',
    alipayAccount: '',
    realName: ''
  };
};

// 提交提现申请
const submitWithdraw = async () => {
  if (!withdrawForm.value.amount || parseFloat(withdrawForm.value.amount) <= 0) {
    ElMessage.warning('请输入有效的提现金额');
    return;
  }
  if (!withdrawForm.value.realName) {
    ElMessage.warning('请输入收款人真实姓名');
    return;
  }

  const withdrawType = withdrawForm.value.withdrawType;
  if (withdrawType === 'bank') {
    if (!withdrawForm.value.bankName) {
      ElMessage.warning('请输入银行名称');
      return;
    }
    if (!withdrawForm.value.bankCardNumber) {
      ElMessage.warning('请输入银行卡号');
      return;
    }
  } else if (withdrawType === 'wechat') {
    if (!withdrawForm.value.wechatAccount) {
      ElMessage.warning('请输入微信账号');
      return;
    }
  } else if (withdrawType === 'alipay') {
    if (!withdrawForm.value.alipayAccount) {
      ElMessage.warning('请输入支付宝账号');
      return;
    }
  }

  // 构建确认信息
  let accountInfo = '';
  if (withdrawType === 'bank') {
    // 银行卡：完整显示卡号
    accountInfo = `${withdrawForm.value.bankName || '未知银行'} (${withdrawForm.value.bankCardNumber || '未填写'})`;
  } else if (withdrawType === 'wechat') {
    // 微信：完整显示账号
    accountInfo = `微信: ${withdrawForm.value.wechatAccount || '未填写'}`;
  } else if (withdrawType === 'alipay') {
    // 支付宝：完整显示账号
    accountInfo = `支付宝: ${withdrawForm.value.alipayAccount || '未填写'}`;
  }
  const typeNames = {
    bank: '银行卡',
    wechat: '微信',
    alipay: '支付宝'
  };

  // 弹出二次确认对话框
  try {
    await ElMessageBox.confirm(
      `<div style="text-align: left; padding: 10px 0;">
        <div style="margin-bottom: 12px;">
          <strong>提现金额：</strong>
          <span style="color: #0F5C2E; font-size: 18px; font-weight: bold;">¥ ${parseFloat(withdrawForm.value.amount).toFixed(2)}</span>
        </div>
        <div style="margin-bottom: 12px;">
          <strong>提现方式：</strong>${typeNames[withdrawType] || withdrawType}
        </div>
        <div style="margin-bottom: 12px;">
          <strong>收款账户：</strong>${accountInfo}
        </div>
        <div style="margin-bottom: 8px;">
          <strong>收款人：</strong>${withdrawForm.value.realName}
        </div>
        <div style="margin-top: 16px; padding: 10px; background-color: #FFF3CD; border-radius: 4px; color: #856404; font-size: 13px;">
          ⚠️ 请确认以上信息无误，提现申请提交后将在1-3个工作日内处理
        </div>
      </div>`,
      '确认提现申请',
      {
        confirmButtonText: '确认提现',
        cancelButtonText: '取消',
        type: 'warning',
        dangerouslyUseHTMLString: true,
        customClass: 'withdraw-confirm-dialog'
      }
    );
  } catch {
    console.log('用户取消了提现申请');
    return;
  }

  try {
    loading.value = true;
    
    console.log('=== 开始提现申请 ===');
    console.log('提现表单数据:', JSON.parse(JSON.stringify(withdrawForm.value)));
    console.log('提现金额:', withdrawForm.value.amount);
    console.log('提现方式:', withdrawForm.value.withdrawType);
    
    const response = await request.post('/api/merchant/financial/withdraw', withdrawForm.value);
    
    console.log('✅ 提现响应成功:');
    console.log('响应数据:', response);
    console.log('状态码:', response.code);
    console.log('消息:', response.msg);
    
    if (response.code === '200') {
      ElMessage.success('提现申请成功');
      showWithdraw.value = false;
      loadFinancialData();
      loadTransactions();
      console.log('💰 提现申请成功完成');
    } else {
      const errorMsg = response.msg || '提现申请失败';
      console.error('❌ 提现申请失败（业务错误）:');
      console.error('错误代码:', response.code);
      console.error('错误消息:', errorMsg);
      console.error('完整响应:', response);
      ElMessage.error(errorMsg);
    }
  } catch (error) {
    console.error('=== 提现申请异常 ===');
    console.error('错误对象:', error);
    console.error('错误消息:', error.message);
    console.error('错误代码:', error.code);
    console.error('响应状态:', error.response?.status);
    console.error('响应数据:', error.response?.data);
    
    let showErrorMsg = '提现申请失败，请稍后重试';
    
    if (error.message?.includes('timeout') || error.code === 'ECONNABORTED') {
      showErrorMsg = '提现请求超时，请检查网络后重试';
    } else if (error.message?.includes('Network Error') || error.message?.includes('Failed to fetch')) {
      showErrorMsg = '网络连接失败，请检查网络设置';
      
      if (window.location.hostname === 'localhost' || window.location.hostname === '127.0.0.1') {
        showErrorMsg += '（后端服务可能未启动）';
      }
    } else if (error.response?.status === 401) {
      showErrorMsg = '登录已过期，请重新登录';
    } else if (error.response?.status >= 500) {
      const serverError = error.response.data?.msg || error.response.data?.message || '服务器错误';
      showErrorMsg = `服务器异常: ${serverError}`;
    } else if (error.message) {
      showErrorMsg = `提现失败: ${error.message}`;
    }

    console.error('显示错误信息:', showErrorMsg);
    ElMessage.error(showErrorMsg);
  } finally {
    loading.value = false;
  }
};

// 充值功能
const topupFunds = () => {
  // 实现充值逻辑
  console.log('充值功能');
  ElMessage.info('充值功能暂未实现');
};

// 导出交易记录
const exportTransactions = () => {
  // 实现导出逻辑
  console.log('导出交易记录');
  ElMessage.info('导出功能暂未实现');
};

// 分页
const changePage = (page) => {
  if (page >= 1 && page <= pageCount.value) {
    currentPage.value = page;
    loadTransactions();
  }
};

// 初始化
onMounted(() => {
  loadFinancialData();
  loadTransactions();
});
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

.balance-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: var(--spacing-lg);
  margin-bottom: var(--spacing-lg);
}

.filter-panel {
  background: var(--bg-card);
  padding: var(--spacing-lg);
  border-radius: var(--radius-lg);
  margin-bottom: var(--spacing-md);
  border: 1px solid var(--border-color);
}

.filter-row {
  display: flex;
  align-items: flex-end;
  gap: var(--spacing-md);
  flex-wrap: wrap;
}

.table-container {
  overflow-x: auto;
}

.type-cell {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.type-icon {
  width: 40px;
  height: 40px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
}

.income-icon {
  background: rgba(15, 92, 46, 0.08);
  color: var(--color-primary);
}

.withdraw-icon {
  background: #FEF2F2;
  color: #DC2626;
}

.goods-img {
  width: 40px;
  height: 40px;
  border-radius: var(--radius-md);
  overflow: hidden;
  background: rgba(15, 92, 46, 0.08);
}

.goods-img img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.type-title {
  font-size: var(--font-size-base);
  font-weight: 600;
  color: var(--color-text-title);
}

.type-sub {
  font-size: var(--font-size-xs);
  color: var(--color-text-secondary);
}

.date {
  font-size: var(--font-size-sm);
  color: var(--color-text-title);
}

.time {
  font-size: var(--font-size-xs);
  color: var(--color-text-secondary);
}

.text-right {
  text-align: right;
}

.amount-positive {
  font-size: var(--font-size-base);
  font-weight: 700;
  color: var(--color-primary);
}

.amount-refund {
  font-size: var(--font-size-base);
  font-weight: 700;
  color: #DC2626;
}

.status-badge {
  display: inline-flex;
  align-items: center;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: var(--font-size-xs);
  font-weight: 600;
}

.status-badge.success {
  background: #ECFDF5;
  color: #059669;
}

.status-badge.pending {
  background: #F3F4F6;
  color: var(--color-text-secondary);
}

.status-badge.cancelled {
  background: #FEF2F2;
  color: #DC2626;
}

.status-badge.frozen {
  background: #FEF3C7;
  color: #D97706;
}

.fail-reason {
  font-size: 12px;
  color: #DC2626;
  margin-top: 4px;
  margin-bottom: 0;
}

.pagination-info {
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
}

.pagination {
  display: flex;
  align-items: center;
  gap: 4px;
}

.page-btn {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--radius-sm);
  background: transparent;
  border: 1px solid var(--border-color-light);
  cursor: pointer;
  transition: all 0.2s;
  font-size: var(--font-size-sm);
  font-weight: 600;
  color: var(--color-text-body);
}

.page-btn:hover:not(:disabled) {
  border-color: var(--color-primary);
  color: var(--color-primary);
}

.page-btn.active {
  background: var(--color-primary);
  color: white;
  border-color: var(--color-primary);
}

.page-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.page-btn .material-symbols-outlined {
  font-size: 16px;
}

.withdraw-dialog-overlay {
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
}

.withdraw-dialog {
  background: var(--bg-card);
  border-radius: var(--radius-xl);
  width: 90%;
  max-width: 500px;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
  overflow: hidden;
}

.withdraw-dialog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--spacing-lg) var(--spacing-xl);
  border-bottom: 1px solid var(--border-color);
}

.withdraw-dialog-header h3 {
  font-size: var(--font-size-lg);
  font-weight: 700;
  color: var(--color-text-title);
  margin: 0;
}

.close-btn {
  background: transparent;
  border: none;
  cursor: pointer;
  color: var(--color-text-secondary);
  transition: color 0.2s;
}

.close-btn:hover {
  color: var(--color-primary);
}

.withdraw-dialog-content {
  padding: var(--spacing-xl);
}

.form-group {
  margin-bottom: var(--spacing-lg);
}

.form-group label {
  display: block;
  font-size: var(--font-size-sm);
  font-weight: 600;
  color: var(--color-text-title);
  margin-bottom: var(--spacing-sm);
}

.form-group input {
  width: 100%;
  padding: 12px 16px;
  border: 1px solid var(--border-color-light);
  border-radius: var(--radius-md);
  font-size: var(--font-size-base);
  transition: border-color 0.2s;
}

.form-group input:focus {
  outline: none;
  border-color: var(--color-primary);
  box-shadow: 0 0 0 3px rgba(15, 92, 46, 0.1);
}

.form-hint {
  font-size: var(--font-size-xs);
  color: var(--color-text-secondary);
  margin-top: 4px;
  margin-bottom: 0;
}

.withdraw-type-options {
  display: flex;
  gap: var(--spacing-sm);
  margin-top: var(--spacing-sm);
}

.type-option {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--spacing-sm);
  padding: var(--spacing-md);
  border: 2px solid var(--border-color-light);
  border-radius: var(--radius-lg);
  cursor: pointer;
  transition: all 0.2s;
  background: var(--bg-card);
}

.type-option:hover {
  border-color: var(--color-primary);
  background: var(--color-primary-light);
}

.type-option.active {
  border-color: var(--color-primary);
  background: var(--color-primary-light);
}

.type-option .material-symbols-outlined {
  font-size: 28px;
  color: var(--color-text-secondary);
}

.type-option.active .material-symbols-outlined {
  color: var(--color-primary);
}

.type-option span:last-child {
  font-size: var(--font-size-sm);
  font-weight: 600;
  color: var(--color-text-body);
}

.type-option.active span:last-child {
  color: var(--color-primary);
}

.withdraw-dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: var(--spacing-sm);
  padding: var(--spacing-lg) var(--spacing-xl);
  border-top: 1px solid var(--border-color);
  background: #FAFBFA;
}

.cancel-btn {
  padding: 10px 20px;
  border: 1px solid var(--border-color-light);
  border-radius: var(--radius-md);
  background: var(--bg-card);
  color: var(--color-text-body);
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.cancel-btn:hover {
  background: #F3F4F6;
}

.confirm-btn {
  padding: 10px 20px;
  border: none;
  border-radius: var(--radius-md);
  background: var(--color-primary);
  color: white;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.confirm-btn:hover:not(:disabled) {
  background: var(--color-primary-hover);
}

.confirm-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

@media (max-width: 1200px) {
  .merchant-page {
    padding: var(--spacing-lg);
  }
}

@media (max-width: 768px) {
  .merchant-page {
    padding: var(--spacing-md);
  }

  .balance-grid {
    grid-template-columns: 1fr;
  }

  .withdraw-dialog {
    width: 95%;
    max-width: 400px;
  }

  .filter-row {
    flex-direction: column;
    align-items: stretch;
  }
}
</style>

<style>
/* 提现确认对话框自定义样式 */
.withdraw-confirm-dialog {
  width: 420px !important;
  border-radius: 12px !important;
  overflow: hidden;
}

.withdraw-confirm-dialog .el-message-box__header {
  padding: 20px 24px 16px;
  background: linear-gradient(135deg, #0F5C2E 0%, #14A85B 100%);
}

.withdraw-confirm-dialog .el-message-box__title {
  color: white !important;
  font-size: 18px !important;
  font-weight: 700 !important;
}

.withdraw-confirm-dialog .el-message-box__headerbtn .el-message-box__close {
  color: rgba(255, 255, 255, 0.8) !important;
}

.withdraw-confirm-dialog .el-message-box__headerbtn:hover .el-message-box__close {
  color: white !important;
}

.withdraw-confirm-dialog .el-message-box__content {
  padding: 24px !important;
}

.withdraw-confirm-dialog .el-message-box__message {
  font-size: 14px !important;
  line-height: 1.6 !important;
}

.withdraw-confirm-dialog .el-message-box__btns {
  padding: 16px 24px 20px !important;
  background: #FAFBFA !important;
}

.withdraw-confirm-dialog .el-button--primary {
  background: #0F5C2E !important;
  border-color: #0F5C2E !important;
  font-weight: 600 !important;
  padding: 10px 24px !important;
}

.withdraw-confirm-dialog .el-button--primary:hover {
  background: #14A85B !important;
  border-color: #14A85B !important;
}

.withdraw-confirm-dialog .el-button--default {
  font-weight: 600 !important;
  padding: 10px 24px !important;
  border-color: #D1D5DB !important;
  color: #374151 !important;
}

.withdraw-confirm-dialog .el-button--default:hover {
  border-color: #0F5C2E !important;
  color: #0F5C2E !important;
}
</style>
