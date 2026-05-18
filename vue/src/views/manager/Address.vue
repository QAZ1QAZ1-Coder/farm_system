<template>
  <div class="address-management-container">
    <!-- 主内容区域 -->
    <div class="main-content">
      <!-- 顶部横幅 -->
      <div class="hero-banner">
        <h1 class="hero-title">送达您的新鲜</h1>
        <p class="hero-subtitle">让自然的气息穿过城市，直接停留在您的餐桌。</p>
      </div>

      <!-- 页面标题 -->
      <div class="page-header">
        <h2 class="page-title">收货地址管理</h2>
        <span class="address-count">共{{ data.tableData.length }}个已保存地址</span>
      </div>

      <!-- 地址列表 -->
      <div class="address-grid">
        <!-- 地址卡片 -->
        <div 
          v-for="item in data.tableData" 
          :key="item.id" 
          class="address-card"
        >
          <div class="address-card-header">
            <div class="address-info">
              <h3 class="consignee">{{ item.consignee }}</h3>
              <p class="phone">{{ formatPhone(item.phone) }}</p>
              <p class="address-detail">{{ getFullAddress(item) }}</p>
            </div>
            <span v-if="item.isDefault" class="default-badge">默认地址</span>
          </div>
          <div class="address-card-footer">
            <div class="default-toggle">
              <span>{{ item.isDefault ? '默认' : '设为默认' }}</span>
              <el-switch 
                v-model="item.isDefault" 
                @change="handleDefaultChange(item)"
                :active-color="'#154212'"
                :inactive-color="'#e0e0e0'"
              />
            </div>
            <div class="address-actions">
              <button class="action-btn edit-btn" @click="handleEdit(item)">
                <span class="material-symbols-outlined">edit</span>
                编辑
              </button>
              <button class="action-btn delete-btn" @click="handleDelete(item)">
                <span class="material-symbols-outlined">delete</span>
                删除
              </button>
            </div>
          </div>
        </div>
      </div>

      <!-- 添加新地址按钮 -->
      <div class="add-address-card" @click="handleAdd">
        <div class="add-icon">
          <span class="material-symbols-outlined">add</span>
        </div>
        <p class="add-text">添加新地址</p>
      </div>

      <!-- 新增/编辑地址弹窗 -->
      <el-dialog
          :title="data.dialogTitle"
          v-model="data.dialogVisible"
          width="600px"
          @close="handleDialogClose"
          custom-class="address-dialog"
      >
        <el-form
            ref="formRef"
            :model="data.form"
            :rules="data.rules"
            label-width="100px"
            class="address-form"
        >
          <el-form-item label="收货人" prop="consignee">
            <el-input 
              v-model="data.form.consignee" 
              placeholder="请输入收货人姓名" 
              class="form-input"
            />
          </el-form-item>

          <el-form-item label="手机号" prop="phone">
            <el-input 
              v-model="data.form.phone" 
              placeholder="请输入手机号码" 
              class="form-input"
            />
          </el-form-item>

          <el-row :gutter="16">
            <el-col :span="8">
              <el-form-item label="省份" prop="province">
                <el-input 
                  v-model="data.form.province" 
                  placeholder="省" 
                  class="form-input"
                />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="城市" prop="city">
                <el-input 
                  v-model="data.form.city" 
                  placeholder="市" 
                  class="form-input"
                />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="区域" prop="district">
                <el-input 
                  v-model="data.form.district" 
                  placeholder="区/县" 
                  class="form-input"
                />
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item label="详细地址" prop="detail">
            <el-input
                v-model="data.form.detail"
                type="textarea"
                :rows="4"
                placeholder="请输入详细地址（街道、门牌号等）"
                class="form-textarea"
            />
          </el-form-item>

          <el-form-item label="默认地址">
            <el-checkbox v-model="data.form.isDefault" class="default-checkbox">
              设为默认收货地址
            </el-checkbox>
          </el-form-item>
        </el-form>

        <template #footer>
          <el-button @click="data.dialogVisible = false" class="dialog-btn cancel-btn">取消</el-button>
          <el-button type="primary" @click="handleSubmit" class="dialog-btn confirm-btn">确定</el-button>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { reactive, onMounted, ref } from "vue";
import { ElMessage, ElMessageBox } from 'element-plus';
import request from "@/utils/request";
import { useRouter } from 'vue-router';

const formRef = ref();
const router = useRouter();

const data = reactive({
  tableData: [],
  dialogVisible: false,
  dialogTitle: '新增地址',
  form: {
    id: null,
    consignee: '',
    phone: '',
    province: '',
    city: '',
    district: '',
    detail: '',
    isDefault: false
  },
  rules: {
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
  }
});

// 格式化手机号（隐藏中间4位）
const formatPhone = (phone) => {
  if (!phone) return '';
  return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2');
};

// 获取完整地址
const getFullAddress = (item) => {
  return `${item.province}${item.city}${item.district}${item.detail}`;
};

// 获取当前用户
const getUser = () => {
  return JSON.parse(localStorage.getItem('system-user') || '{}');
};

// 检查用户权限
const checkPermission = () => {
  const user = getUser();
  if (user.role === 'ADMIN') {
    ElMessage.warning('管理员请使用用户地址管理功能');
    router.push('/adminAddress');
    return false;
  }

  if (!user.id) {
    ElMessage.warning('请先登录');
    router.push('/login');
    return false;
  }

  return true;
};

// 加载地址列表
const loadAddressList = () => {
  if (!checkPermission()) return;

  const user = getUser();
  if (!user.id) return;

  request.get(`/api/address/selectByUserId/${user.id}`).then(res => {
    let addressList = res.data || [];
    // 排序：默认地址排在最前面
    addressList.sort((a, b) => {
      if (a.isDefault && !b.isDefault) return -1;
      if (!a.isDefault && b.isDefault) return 1;
      return 0;
    });
    data.tableData = addressList;
  });
};

// 新增地址
const handleAdd = () => {
  if (!checkPermission()) return;
  data.dialogTitle = '新增地址';
  data.dialogVisible = true;
};

// 编辑地址
const handleEdit = (item) => {
  if (!checkPermission()) return;
  data.dialogTitle = '编辑地址';
  data.form = { ...item };
  data.dialogVisible = true;
};

// 删除地址
const handleDelete = (item) => {
  if (!checkPermission()) return;
  ElMessageBox.confirm('确定要删除这个地址吗？', '提示', {
    type: 'warning'
  }).then(() => {
    request.delete(`/api/address/delete/${item.id}`).then(res => {
      ElMessage.success('删除成功');
      loadAddressList();
    });
  }).catch(() => {});
};

// 设置默认地址
const handleDefaultChange = (item) => {
  if (!checkPermission()) return;
  
  // 如果是设置为默认地址，先将其他地址设为非默认
  if (item.isDefault) {
    // 先将所有地址设为非默认
    const updatePromises = data.tableData.map(addr => {
      if (addr.isDefault && addr.id !== item.id) {
        return request.put('/api/address/update', {
          ...addr,
          isDefault: false
        });
      }
      return Promise.resolve();
    });
    
    Promise.all(updatePromises).then(() => {
      // 再设置当前地址为默认
      request.put('/api/address/update', {
        ...item,
        isDefault: true
      }).then(res => {
        if (res.code === '200') {
          // 重新加载地址列表，确保只有一个默认地址
          loadAddressList();
        } else {
          ElMessage.error(res.msg || '设置失败');
          // 恢复原状态
          item.isDefault = !item.isDefault;
        }
      });
    });
  } else {
    // 如果是取消默认地址，直接更新
    request.put('/api/address/update', {
      ...item,
      isDefault: false
    }).then(res => {
      if (res.code === '200') {
        // 重新加载地址列表
        loadAddressList();
      } else {
        ElMessage.error(res.msg || '设置失败');
        // 恢复原状态
        item.isDefault = !item.isDefault;
      }
    });
  }
};

// 提交表单
const handleSubmit = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      const user = getUser();
      const formData = {
        ...data.form,
        userId: user.id
      };

      const requestPromise = data.form.id
          ? request.put('/api/address/update', formData)
          : request.post('/api/address/add', formData);

      requestPromise.then(res => {
        ElMessage.success(data.form.id ? '修改成功' : '新增成功');
        data.dialogVisible = false;
        loadAddressList();
      });
    }
  });
};

// 关闭弹窗
const handleDialogClose = () => {
  formRef.value?.resetFields();
  data.form = {
    id: null,
    consignee: '',
    phone: '',
    province: '',
    city: '',
    district: '',
    detail: '',
    isDefault: false
  };
};

// 初始化加载
onMounted(() => {
  loadAddressList();
});
</script>

<style scoped>
/* Google Fonts 导入 */
@import url('https://fonts.googleapis.com/css2?family=Epilogue:wght@700;800&family=Manrope:wght@400;500;600;700&display=swap');

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.address-management-container {
  min-height: 100vh;
  background-color: #faf9f5;
  --primary: #154212;
  --primary-container: #2d5a27;
  --on-primary: #ffffff;
  --on-surface: #1b1c1a;
  --on-surface-variant: #42493e;
  --surface: #faf9f5;
  --surface-container-lowest: #ffffff;
  --surface-container-low: #f4f4f0;
  --surface-container: #efeeea;
  --surface-container-high: #e9e8e4;
  --surface-container-highest: #e3e2df;
  --outline: #72796e;
  --outline-variant: #c2c9bb;
  --error: #ba1a1a;
}

/* 主内容区域 */
.main-content {
  padding: 48px 24px 96px;
  max-width: 1280px;
  margin: 0 auto;
}

@media (min-width: 1024px) {
  .main-content {
    padding: 48px 48px 48px;
  }
}

/* 顶部横幅 */
.hero-banner {
  background: linear-gradient(135deg, #154212 0%, #2d5a27 100%);
  color: white;
  padding: 48px 32px;
  border-radius: 16px;
  margin-bottom: 40px;
  text-align: center;
  box-shadow: 0 12px 32px -4px rgba(27, 28, 26, 0.1);
}

.hero-title {
  font-family: 'Epilogue', sans-serif;
  font-size: 2.25rem;
  font-weight: 800;
  margin-bottom: 12px;
}

.hero-subtitle {
  font-size: 1.125rem;
  opacity: 0.9;
}

/* 页面标题 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
}

.page-title {
  font-family: 'Epilogue', sans-serif;
  font-size: 1.875rem;
  font-weight: 800;
  color: var(--primary);
}

.address-count {
  color: var(--on-surface-variant);
  font-size: 0.875rem;
}

/* 地址网格 */
.address-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 24px;
  margin-bottom: 32px;
}

@media (min-width: 768px) {
  .address-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (min-width: 1024px) {
  .address-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

/* 地址卡片 */
.address-card {
  background-color: var(--surface-container-lowest);
  padding: 24px;
  border-radius: 12px;
  box-shadow: 0 8px 24px -4px rgba(27, 28, 26, 0.06);
  border: 1px solid rgba(194, 201, 187, 0.1);
  transition: transform 0.2s, box-shadow 0.2s;
}

.address-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 32px -4px rgba(27, 28, 26, 0.1);
}

.address-card-header {
  margin-bottom: 20px;
  position: relative;
}

.consignee {
  font-family: 'Epilogue', sans-serif;
  font-size: 1.125rem;
  font-weight: 700;
  color: var(--on-surface);
  margin-bottom: 8px;
}

.phone {
  color: var(--on-surface-variant);
  font-size: 0.875rem;
  margin-bottom: 12px;
}

.address-detail {
  color: var(--on-surface);
  font-size: 0.875rem;
  line-height: 1.5;
}

.default-badge {
  position: absolute;
  top: 0;
  right: 0;
  background-color: var(--primary);
  color: white;
  font-size: 0.75rem;
  font-weight: 600;
  padding: 4px 12px;
  border-radius: 9999px;
}

.address-card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16px;
  border-top: 1px solid rgba(194, 201, 187, 0.1);
}

.default-toggle {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 0.875rem;
  color: var(--on-surface-variant);
}

.address-actions {
  display: flex;
  gap: 12px;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  background: none;
  border: none;
  font-size: 0.75rem;
  color: var(--on-surface-variant);
  cursor: pointer;
  padding: 6px 12px;
  border-radius: 6px;
  transition: background-color 0.2s;
}

.action-btn:hover {
  background-color: var(--surface-container-low);
}

.edit-btn {
  color: var(--primary);
}

.delete-btn {
  color: var(--error);
}

/* 添加新地址卡片 */
.add-address-card {
  background-color: var(--surface-container-low);
  border: 2px dashed var(--outline-variant);
  border-radius: 12px;
  padding: 48px 24px;
  text-align: center;
  cursor: pointer;
  transition: all 0.2s;
}

.add-address-card:hover {
  border-color: var(--primary);
  background-color: rgba(21, 66, 18, 0.05);
}

.add-icon {
  width: 48px;
  height: 48px;
  background-color: var(--surface-container);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 16px;
  color: var(--primary);
  font-size: 1.5rem;
  transition: all 0.2s;
}

.add-address-card:hover .add-icon {
  background-color: var(--primary);
  color: white;
  transform: scale(1.1);
}

.add-text {
  color: var(--on-surface-variant);
  font-size: 0.875rem;
  font-weight: 500;
}

/* 响应式 */
@media (max-width: 768px) {
  .main-content {
    padding: 24px 16px 48px;
  }

  .hero-banner {
    padding: 32px 24px;
  }

  .hero-title {
    font-size: 1.5rem;
  }

  .page-title {
    font-size: 1.5rem;
  }

  .address-grid {
    grid-template-columns: 1fr;
  }

  .address-card-footer {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .address-actions {
    align-self: flex-end;
  }
}

/* 弹窗样式 */
.address-dialog {
  border-radius: 12px;
  overflow: hidden;
}

.address-dialog .el-dialog__header {
  background-color: var(--primary);
  color: white;
  padding: 24px 32px;
  text-align: center;
}

.address-dialog .el-dialog__title {
  font-family: 'Epilogue', sans-serif;
  font-size: 1.25rem;
  font-weight: 700;
  color: white;
}

.address-dialog .el-dialog__body {
  padding: 32px;
  background-color: var(--surface-container-lowest);
}

.address-form {
  max-width: 100%;
}

.form-input {
  width: 100%;
  border-radius: 8px;
  border: 1px solid var(--outline-variant);
  transition: all 0.3s;
}

.form-input:focus {
  border-color: var(--primary);
  box-shadow: 0 0 0 2px rgba(21, 66, 18, 0.2);
}

.address-form .el-form-item {
  margin-bottom: 20px;
}

.form-input {
  width: 100%;
  border-radius: 8px;
  border: 1px solid var(--outline-variant);
  transition: all 0.3s;
}

.form-input:focus {
  border-color: var(--primary);
  box-shadow: 0 0 0 2px rgba(21, 66, 18, 0.2);
}

.form-textarea {
  width: 100%;
  border-radius: 8px;
  border: 1px solid var(--outline-variant);
  resize: vertical;
  min-height: 120px;
  transition: all 0.3s;
  outline: none;
}

.form-textarea:focus {
  border-color: var(--primary);
  box-shadow: 0 0 0 2px rgba(21, 66, 18, 0.2);
}

.default-checkbox .el-checkbox__label {
  font-size: 0.875rem;
  color: var(--on-surface-variant);
}

.default-checkbox .el-checkbox__input.is-checked .el-checkbox__inner {
  background-color: var(--primary);
  border-color: var(--primary);
}

.dialog-btn {
  padding: 10px 24px;
  border-radius: 8px;
  font-weight: 600;
  transition: all 0.3s;
}

.cancel-btn {
  border: 1px solid var(--outline-variant);
  color: var(--on-surface-variant);
}

.cancel-btn:hover {
  border-color: var(--primary);
  color: var(--primary);
}

.confirm-btn {
  background-color: var(--primary);
  border-color: var(--primary);
  color: white;
}

.confirm-btn:hover {
  background-color: var(--primary-container);
  border-color: var(--primary-container);
}

/* 弹窗响应式 */
@media (max-width: 768px) {
  .address-dialog {
    width: 95% !important;
    margin: 20px auto !important;
  }

  .address-dialog .el-dialog__header {
    padding: 20px 24px;
  }

  .address-dialog .el-dialog__body {
    padding: 24px;
  }

  .address-form {
    label-width: 80px !important;
  }

  .el-row {
    flex-direction: column;
  }

  .el-col {
    width: 100% !important;
    margin-bottom: 16px;
  }
}
</style>