<template>
  <div>
    <div class="card" style="margin-bottom: 5px;">
      <el-select v-model="data.queryType" style="width: 140px; margin-right: 10px" placeholder="查询类型">
        <el-option label="按订单编号" value="orderNo"></el-option>
        <el-option label="按农产品名称" value="goodsName"></el-option>
        <el-option v-if="data.user.role === 'ADMIN'" label="按下单人" value="userName"></el-option>
        <el-option label="按订单状态" value="status"></el-option>
      </el-select>

      <template v-if="data.queryType === 'status'">
        <el-select v-model="data.queryValue" style="width: 300px; margin-right: 10px" placeholder="请选择订单状态" clearable>
          <el-option label="待支付" value="待支付"></el-option>
          <el-option label="待发货" value="待发货"></el-option>
          <el-option label="已发货" value="已发货"></el-option>
          <el-option label="已完成" value="已完成"></el-option>
          <el-option label="已取消" value="已取消"></el-option>
          <el-option label="已退款" value="已退款"></el-option>
        </el-select>
      </template>
      <template v-else>
        <el-input v-model="data.queryValue" style="width: 300px; margin-right: 10px" :placeholder="getPlaceholder()"></el-input>
      </template>

      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="info" style="margin: 0 10px" @click="reset">重置</el-button>
    </div>

    <div class="card" style="margin-bottom: 5px">
      <el-table :data="data.tableData" stripe @row-click="handleRowClick">
        <el-table-column label="订单编号" prop="orderNo" width="180"></el-table-column>
        <el-table-column label="农产品名称" prop="goodsName"></el-table-column>
        <el-table-column label="农产品图片" prop="goodsImg" width="100">
          <template #default="scope">
            <el-image style="width: 50px; height: 50px; border-radius: 5px" :src="scope.row.goodsImg"
                      :preview-src-list="[scope.row.goodsImg]" preview-teleported></el-image>
          </template>
        </el-table-column>
        <el-table-column label="单价" prop="price" width="80">
          <template #default="scope">
            ¥{{ scope.row.price }}
          </template>
        </el-table-column>
        <el-table-column label="数量" prop="num" width="60"></el-table-column>
        <el-table-column label="总价" width="100">
          <template #default="scope">
            <span style="color: #e74c3c; font-weight: bold;">¥{{ (scope.row.price * scope.row.num).toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="下单人" prop="userName" width="100"></el-table-column>

        <el-table-column label="收货地址" prop="addressInfo" min-width="180">
          <template #default="scope">
            <div v-if="scope.row.addressInfo">
              <el-tooltip :content="scope.row.addressInfo" placement="top">
                <span class="address-text">{{ scope.row.addressInfo }}</span>
              </el-tooltip>
            </div>
            <div v-else style="color: #999">无地址信息</div>
          </template>
        </el-table-column>

        <el-table-column label="订单状态" prop="status" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.status === '已取消'" type="info">已取消</el-tag>
            <el-tag v-if="scope.row.status === '待支付'" type="warning">待支付</el-tag>
            <el-tag v-if="scope.row.status === '待发货'" type="primary">待发货</el-tag>
            <el-tag v-if="scope.row.status === '已发货'" type="">已发货</el-tag>
            <el-tag v-if="scope.row.status === '已完成'" type="success">已完成</el-tag>
            <el-tag v-if="scope.row.status === '已退款'" type="danger">已退款</el-tag>
          </template>
        </el-table-column>
        
        <el-table-column label="退款状态" prop="refundStatus" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.refundStatus === '待审核'" type="warning">待审核</el-tag>
            <el-tag v-else-if="scope.row.refundStatus === '已同意'" type="success">已同意</el-tag>
            <el-tag v-else-if="scope.row.refundStatus === '已拒绝'" type="danger">已拒绝</el-tag>
            <span v-else style="color: #999;">-</span>
          </template>
        </el-table-column>
        
        <el-table-column label="支付方式" prop="paymentMethod" width="100">
          <template #default="scope">
            <span v-if="scope.row.paymentMethod === 'wechat'">微信支付</span>
            <span v-else-if="scope.row.paymentMethod === 'alipay'">支付宝</span>
            <span v-else-if="scope.row.paymentMethod === 'bank'">银行卡</span>
            <span v-else style="color: #999;">-</span>
          </template>
        </el-table-column>
        
        <el-table-column label="下单时间" prop="time" width="160"></el-table-column>
        
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <div class="action-buttons">
              <template v-if="data.user.role === 'USER'">
                <el-button v-if="scope.row.status === '待支付'" type="primary" size="small" @click="payOrder(scope.row)">支付</el-button>
                <el-button v-if="scope.row.status === '待支付'" type="danger" size="small" @click="cancelOrder(scope.row)">取消</el-button>
                <el-button v-if="scope.row.status === '待发货'" type="warning" size="small" @click="applyRefund(scope.row)">申请退款</el-button>
                <el-button v-if="scope.row.status === '已发货'" type="success" size="small" @click="confirmReceipt(scope.row)">确认收货</el-button>
                <el-button v-if="scope.row.status === '已发货'" type="warning" size="small" @click="applyRefund(scope.row)">申请退款</el-button>
                <el-button v-if="scope.row.status === '已完成'" type="warning" size="small" @click="applyRefund(scope.row)">申请退款</el-button>
                <el-button v-if="scope.row.refundStatus === '待审核'" type="info" size="small" @click="cancelRefund(scope.row)">取消退款</el-button>
              </template>
              <template v-if="data.user.role === 'ADMIN'">
                <el-button v-if="scope.row.status === '待发货' && !scope.row.refundStatus" type="primary" size="small" @click="deliver(scope.row)">发货</el-button>
                <el-button v-if="scope.row.refundStatus === '待审核'" type="warning" size="small" @click="auditRefund(scope.row)">审核退款</el-button>
                <el-button type="danger" size="small" @click="handleDelete(scope.row.id)">删除</el-button>
              </template>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="card" v-if="data.total">
      <el-pagination
          background
          :page-sizes="[5, 10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          v-model:page-size="data.pageSize"
          v-model:current-page="data.pageNum"
          :total="data.total"
          @current-change="handleCurrentChange"
          @size-change="handleSizeChange"
      />
    </div>

    <el-dialog v-model="data.refundVisible" title="申请退款" width="500px">
      <el-form :model="data.refundForm" label-width="100px">
        <el-form-item label="退款原因">
          <el-select v-model="data.refundForm.refundReason" placeholder="请选择退款原因" style="width: 100%">
            <el-option label="不想要了" value="不想要了"></el-option>
            <el-option label="商品与描述不符" value="商品与描述不符"></el-option>
            <el-option label="商品质量问题" value="商品质量问题"></el-option>
            <el-option label="商品损坏" value="商品损坏"></el-option>
            <el-option label="发错货/漏发" value="发错货/漏发"></el-option>
            <el-option label="物流太慢" value="物流太慢"></el-option>
            <el-option label="其他原因" value="其他原因"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="详细说明" v-if="data.refundForm.refundReason === '其他原因'">
          <el-input 
            v-model="data.refundForm.refundDetail" 
            type="textarea" 
            :rows="3"
            placeholder="请详细描述退款原因"
          ></el-input>
        </el-form-item>
        <el-form-item label="退款方式">
          <el-radio-group v-model="data.refundForm.refundType">
            <el-radio label="wechat">退回微信</el-radio>
            <el-radio label="alipay">退回支付宝</el-radio>
            <el-radio label="bank">退回银行卡</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="退款金额">
          <span style="color: #e74c3c; font-size: 18px; font-weight: bold;">
            ¥{{ (data.refundForm.price * data.refundForm.num).toFixed(2) }}
          </span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="data.refundVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRefund">提交申请</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="data.auditVisible" title="审核退款" width="500px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="订单编号">{{ data.auditForm.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="商品名称">{{ data.auditForm.goodsName }}</el-descriptions-item>
        <el-descriptions-item label="退款原因">{{ data.auditForm.refundReason }}</el-descriptions-item>
        <el-descriptions-item label="退款金额">
          <span style="color: #e74c3c; font-weight: bold;">¥{{ (data.auditForm.price * data.auditForm.num).toFixed(2) }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="退款方式">
          <span v-if="data.auditForm.paymentMethod === 'wechat'">微信支付</span>
          <span v-else-if="data.auditForm.paymentMethod === 'alipay'">支付宝</span>
          <span v-else-if="data.auditForm.paymentMethod === 'bank'">银行卡</span>
        </el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ data.auditForm.refundTime }}</el-descriptions-item>
      </el-descriptions>
      <el-form :model="data.auditForm" label-width="100px" style="margin-top: 20px;">
        <el-form-item label="审核结果">
          <el-radio-group v-model="data.auditForm.refundStatus">
            <el-radio label="已同意">同意退款</el-radio>
            <el-radio label="已拒绝">拒绝退款</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="拒绝原因" v-if="data.auditForm.refundStatus === '已拒绝'">
          <el-input 
            v-model="data.auditForm.refundRejectReason" 
            type="textarea" 
            :rows="3"
            placeholder="请输入拒绝原因"
          ></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="data.auditVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAudit">确认审核</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import request from "@/utils/request";
import {reactive} from "vue";
import {ElMessageBox, ElMessage} from "element-plus";
import {useRouter} from "vue-router";

const router = useRouter()

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  pageNum: 1,
  pageSize: 10,
  total: 0,
  tableData: [],
  queryType: 'orderNo',
  queryValue: null,
  refundVisible: false,
  refundForm: {},
  auditVisible: false,
  auditForm: {}
})

const getPlaceholder = () => {
  switch(data.queryType) {
    case 'orderNo': return '请输入订单编号查询'
    case 'goodsName': return '请输入农产品名称查询'
    case 'userName': return '请输入下单人姓名查询'
    case 'status': return '请选择订单状态'
    default: return '请输入查询内容'
  }
}

const handleCurrentChange = (pageNum) => {
  data.pageNum = pageNum
  load()
}

const handleSizeChange = (pageSize) => {
  data.pageSize = pageSize
  data.pageNum = 1
  load()
}

const load = () => {
  const params = {
    pageNum: data.pageNum,
    pageSize: data.pageSize
  }

  if (data.queryValue) {
    params[data.queryType] = data.queryValue
  }

  if (data.user.role === 'USER') {
    params.userId = data.user.id
  }

  request.get('/orders/selectPage', {
    params: params
  }).then(res => {
    data.tableData = res.data?.list
    data.total = res.data?.total
  })
}

const payOrder = (row) => {
  ElMessageBox.confirm('确认支付该订单吗？', '支付确认', { type: 'info' }).then(() => {
    request.post('/orders/pay', {
      orderId: row.id,
      paymentMethod: 'wechat'
    }).then(res => {
      if (res.code === '200') {
        ElMessage.success('支付成功')
        load()
      } else {
        ElMessage.error(res.msg || '支付失败')
      }
    })
  }).catch(() => {})
}

const cancelOrder = (row) => {
  ElMessageBox.confirm('确定取消该订单吗？取消后库存将恢复', '取消订单', { type: 'warning' }).then(() => {
    request.put(`/orders/cancel/${row.id}`).then(res => {
      if (res.code === '200') {
        ElMessage.success('订单已取消')
        load()
      } else {
        ElMessage.error(res.msg || '取消失败')
      }
    })
  }).catch(() => {})
}

const applyRefund = (row) => {
  data.refundForm = {
    id: row.id,
    price: row.price,
    num: row.num,
    refundReason: '',
    refundDetail: '',
    refundType: row.paymentMethod || 'wechat'
  }
  data.refundVisible = true
}

const submitRefund = () => {
  if (!data.refundForm.refundReason) {
    ElMessage.warning('请选择退款原因')
    return
  }
  
  if (data.refundForm.refundReason === '其他原因' && !data.refundForm.refundDetail) {
    ElMessage.warning('请填写详细说明')
    return
  }
  
  const refundData = {
    id: data.refundForm.id,
    refundReason: data.refundForm.refundReason === '其他原因' 
      ? data.refundForm.refundDetail 
      : data.refundForm.refundReason
  }
  
  request.post('/orders/applyRefund', refundData).then(res => {
    if (res.code === '200') {
      ElMessage.success('退款申请已提交，请等待审核')
      data.refundVisible = false
      load()
    } else {
      ElMessage.error(res.msg || '申请失败')
    }
  })
}

const cancelRefund = (row) => {
  ElMessageBox.confirm('确定取消退款申请吗？', '取消退款', { type: 'warning' }).then(() => {
    request.put(`/orders/cancelRefund/${row.id}`).then(res => {
      if (res.code === '200') {
        ElMessage.success('退款申请已取消')
        load()
      } else {
        ElMessage.error(res.msg || '取消失败')
      }
    })
  }).catch(() => {})
}

const confirmReceipt = (row) => {
  ElMessageBox.confirm('确认已收到商品吗？', '确认收货', { type: 'info' }).then(() => {
    request.put(`/orders/confirmReceipt/${row.id}`).then(res => {
      if (res.code === '200') {
        ElMessage.success('已确认收货')
        load()
      } else {
        ElMessage.error(res.msg || '操作失败')
      }
    })
  }).catch(() => {})
}

const deliver = (row) => {
  ElMessageBox.confirm('确认发货吗？', '发货确认', { type: 'info' }).then(() => {
    request.put(`/orders/deliver/${row.id}`).then(res => {
      if (res.code === '200') {
        ElMessage.success('发货成功')
        load()
      } else {
        ElMessage.error(res.msg || '发货失败')
      }
    })
  }).catch(() => {})
}

const auditRefund = (row) => {
  data.auditForm = {
    id: row.id,
    orderNo: row.orderNo,
    goodsName: row.goodsName,
    price: row.price,
    num: row.num,
    refundReason: row.refundReason,
    paymentMethod: row.paymentMethod,
    refundTime: row.refundTime,
    refundStatus: '已同意',
    refundRejectReason: ''
  }
  data.auditVisible = true
}

const submitAudit = () => {
  if (data.auditForm.refundStatus === '已拒绝' && !data.auditForm.refundRejectReason) {
    ElMessage.warning('请填写拒绝原因')
    return
  }
  
  request.put('/orders/auditRefund', data.auditForm).then(res => {
    if (res.code === '200') {
      ElMessage.success('审核完成')
      data.auditVisible = false
      load()
    } else {
      ElMessage.error(res.msg || '审核失败')
    }
  })
}

const handleDelete = (id) => {
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(res => {
    request.delete('/orders/delete/' + id).then(res => {
      if (res.code === '200') {
        load()
        ElMessage.success('操作成功')
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err => {})
}

const reset = () => {
  data.queryValue = null
  data.pageNum = 1
  load()
}

const handleRowClick = (row) => {
  router.push({
    path: '/orderDetail',
    query: { id: row.id }
  })
}

load()
</script>

<style scoped>
.address-text {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
  line-height: 1.4;
}

.action-buttons {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
}

.action-buttons .el-button {
  margin: 0;
}

:deep(.el-table__row) {
  cursor: pointer;
}

:deep(.el-table__row:hover) {
  background-color: #f5f7fa;
}
</style>
