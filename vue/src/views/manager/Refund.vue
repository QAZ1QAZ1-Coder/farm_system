<template>
  <div>
    <div class="card" style="margin-bottom: 5px;">
      <div style="display: flex; align-items: center; gap: 10px;">
        <span style="font-size: 18px; font-weight: bold;">退货退款审核</span>
        <el-tag type="warning">待审核: {{ data.tableData.length }}</el-tag>
      </div>
    </div>

    <div class="card" style="margin-bottom: 5px">
      <el-table :data="data.tableData" stripe>
        <el-table-column label="订单编号" prop="orderNo" width="180"></el-table-column>
        <el-table-column label="商品名称" prop="goodsName"></el-table-column>
        <el-table-column label="商品图片" prop="goodsImg" width="100">
          <template #default="scope">
            <el-image style="width: 50px; height: 50px; border-radius: 5px" :src="scope.row.goodsImg"
                      :preview-src-list="[scope.row.goodsImg]" preview-teleported></el-image>
          </template>
        </el-table-column>
        <el-table-column label="单价" prop="price" width="80">
          <template #default="scope">¥{{ scope.row.price }}</template>
        </el-table-column>
        <el-table-column label="数量" prop="num" width="60"></el-table-column>
        <el-table-column label="退款金额" width="100">
          <template #default="scope">
            <span style="color: #e74c3c; font-weight: bold;">¥{{ (scope.row.price * scope.row.num).toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="申请人" prop="userName" width="100"></el-table-column>
        <el-table-column label="退款原因" prop="refundReason" min-width="150">
          <template #default="scope">
            <el-tooltip :content="scope.row.refundReason" placement="top">
              <span class="reason-text">{{ scope.row.refundReason }}</span>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="支付方式" width="100">
          <template #default="scope">
            <span v-if="scope.row.paymentMethod === 'wechat'">微信支付</span>
            <span v-else-if="scope.row.paymentMethod === 'alipay'">支付宝</span>
            <span v-else-if="scope.row.paymentMethod === 'bank'">银行卡</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="申请时间" prop="refundTime" width="160"></el-table-column>
        <el-table-column label="订单状态" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.status === '待发货'" type="primary">待发货</el-tag>
            <el-tag v-else-if="scope.row.status === '已发货'" type="">已发货</el-tag>
            <el-tag v-else-if="scope.row.status === '已完成'" type="success">已完成</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="openAuditDialog(scope.row)">审核</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="data.auditVisible" title="审核退款申请" width="550px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单编号" :span="2">{{ data.auditForm.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="商品名称">{{ data.auditForm.goodsName }}</el-descriptions-item>
        <el-descriptions-item label="购买数量">{{ data.auditForm.num }}</el-descriptions-item>
        <el-descriptions-item label="单价">¥{{ data.auditForm.price }}</el-descriptions-item>
        <el-descriptions-item label="退款金额">
          <span style="color: #e74c3c; font-weight: bold; font-size: 16px;">
            ¥{{ (data.auditForm.price * data.auditForm.num).toFixed(2) }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="申请人">{{ data.auditForm.userName }}</el-descriptions-item>
        <el-descriptions-item label="订单状态">{{ data.auditForm.status }}</el-descriptions-item>
        <el-descriptions-item label="退款原因" :span="2">{{ data.auditForm.refundReason }}</el-descriptions-item>
        <el-descriptions-item label="原支付方式">
          <span v-if="data.auditForm.paymentMethod === 'wechat'">微信支付</span>
          <span v-else-if="data.auditForm.paymentMethod === 'alipay'">支付宝</span>
          <span v-else-if="data.auditForm.paymentMethod === 'bank'">银行卡</span>
          <span v-else>-</span>
        </el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ data.auditForm.refundTime }}</el-descriptions-item>
      </el-descriptions>

      <el-divider>审核操作</el-divider>

      <el-form :model="data.auditForm" label-width="100px">
        <el-form-item label="审核结果">
          <el-radio-group v-model="data.auditForm.refundStatus">
            <el-radio label="已同意">
              <span style="color: #67c23a;">同意退款</span>
            </el-radio>
            <el-radio label="已拒绝">
              <span style="color: #f56c6c;">拒绝退款</span>
            </el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="退款方式" v-if="data.auditForm.refundStatus === '已同意'">
          <el-radio-group v-model="data.auditForm.refundType">
            <el-radio label="wechat">退回微信</el-radio>
            <el-radio label="alipay">退回支付宝</el-radio>
            <el-radio label="bank">退回银行卡</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="拒绝原因" v-if="data.auditForm.refundStatus === '已拒绝'">
          <el-select v-model="data.auditForm.refundRejectReason" placeholder="请选择拒绝原因" style="width: 100%">
            <el-option label="退款原因不成立" value="退款原因不成立"></el-option>
            <el-option label="商品已使用/损坏" value="商品已使用/损坏"></el-option>
            <el-option label="超过退款期限" value="超过退款期限"></el-option>
            <el-option label="商品非本店销售" value="商品非本店销售"></el-option>
            <el-option label="其他原因" value="其他原因"></el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item label="详细说明" v-if="data.auditForm.refundStatus === '已拒绝' && data.auditForm.refundRejectReason === '其他原因'">
          <el-input 
            v-model="data.auditForm.rejectDetail" 
            type="textarea" 
            :rows="3"
            placeholder="请详细说明拒绝原因"
          ></el-input>
        </el-form-item>
      </el-form>

      <div class="refund-tips" v-if="data.auditForm.refundStatus === '已同意'">
        <el-alert title="退款提示" type="warning" :closable="false">
          <template #default>
            <p>1. 同意退款后，订单状态将变为"已退款"</p>
            <p>2. 商品库存将自动恢复</p>
            <p>3. 退款将原路返回到用户的支付账户</p>
          </template>
        </el-alert>
      </div>

      <template #footer>
        <el-button @click="data.auditVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAudit">确认提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import request from "@/utils/request";
import { reactive, onMounted } from "vue";
import { ElMessage } from "element-plus";

const data = reactive({
  tableData: [],
  auditVisible: false,
  auditForm: {
    refundStatus: '已同意',
    refundType: 'wechat',
    refundRejectReason: '',
    rejectDetail: ''
  }
})

const load = () => {
  request.get('/api/orders/refundOrders').then(res => {
    if (res.code === '200') {
      data.tableData = res.data || []
    }
  })
}

const openAuditDialog = (row) => {
  data.auditForm = {
    id: row.id,
    orderNo: row.orderNo,
    goodsName: row.goodsName,
    goodsImg: row.goodsImg,
    price: row.price,
    num: row.num,
    userName: row.userName,
    status: row.status,
    refundReason: row.refundReason,
    paymentMethod: row.paymentMethod,
    refundTime: row.refundTime,
    refundStatus: '已同意',
    refundType: row.paymentMethod || 'wechat',
    refundRejectReason: '',
    rejectDetail: ''
  }
  data.auditVisible = true
}

const submitAudit = () => {
  if (data.auditForm.refundStatus === '已拒绝') {
    if (!data.auditForm.refundRejectReason) {
      ElMessage.warning('请选择拒绝原因')
      return
    }
    if (data.auditForm.refundRejectReason === '其他原因' && !data.auditForm.rejectDetail) {
      ElMessage.warning('请填写详细说明')
      return
    }
  }

  const submitData = {
    id: data.auditForm.id,
    refundStatus: data.auditForm.refundStatus,
    refundRejectReason: data.auditForm.refundStatus === '已拒绝' 
      ? (data.auditForm.refundRejectReason === '其他原因' ? data.auditForm.rejectDetail : data.auditForm.refundRejectReason)
      : null
  }

  request.put('/api/orders/auditRefund', submitData).then(res => {
    if (res.code === '200') {
      ElMessage.success('审核完成')
      data.auditVisible = false
      load()
    } else {
      ElMessage.error(res.msg || '审核失败')
    }
  })
}

onMounted(() => {
  load()
})
</script>

<style scoped>
.reason-text {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.refund-tips {
  margin-top: 15px;
}

.refund-tips p {
  margin: 5px 0;
  font-size: 13px;
}
</style>
