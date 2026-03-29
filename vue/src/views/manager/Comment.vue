<template>
  <div>
    <div class="card" style="margin-bottom: 5px;">
      <el-select v-model="data.queryType" style="width: 140px; margin-right: 10px" placeholder="查询类型">
        <el-option label="按商品名称" value="goodsName"></el-option>
        <el-option label="按用户名称" value="userName"></el-option>
        <el-option label="按评分" value="rating"></el-option>
      </el-select>

      <template v-if="data.queryType === 'rating'">
        <el-select v-model="data.queryValue" style="width: 200px; margin-right: 10px" placeholder="请选择评分" clearable>
          <el-option label="5星" :value="5"></el-option>
          <el-option label="4星" :value="4"></el-option>
          <el-option label="3星" :value="3"></el-option>
          <el-option label="2星" :value="2"></el-option>
          <el-option label="1星" :value="1"></el-option>
        </el-select>
      </template>
      <template v-else>
        <el-input v-model="data.queryValue" style="width: 300px; margin-right: 10px" :placeholder="getPlaceholder()"></el-input>
      </template>

      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="info" style="margin: 0 10px" @click="reset">重置</el-button>
    </div>

    <div class="card" style="margin-bottom: 5px">
      <el-table :data="data.tableData" stripe>
        <el-table-column label="商品信息" min-width="200">
          <template #default="scope">
            <div style="display: flex; align-items: center;">
              <el-image 
                style="width: 60px; height: 60px; border-radius: 5px" 
                :src="getImageUrl(scope.row.goodsImg)"
                :preview-src-list="[getImageUrl(scope.row.goodsImg)]" 
                preview-teleported
              />
              <div style="margin-left: 10px;">
                <div style="font-weight: bold;">{{ scope.row.goodsName }}</div>
                <div style="color: #999; font-size: 12px;">商品ID: {{ scope.row.goodsId }}</div>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="用户信息" width="150">
          <template #default="scope">
            <div v-if="scope.row.isAnonymous" style="color: #999;">
              <el-icon><User /></el-icon>
              <span>匿名用户</span>
            </div>
            <div v-else>
              <div style="display: flex; align-items: center;">
                <el-avatar :size="30" :src="getImageUrl(scope.row.userAvatar)" />
                <span style="margin-left: 5px;">{{ scope.row.userName }}</span>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="评分" width="150" align="center">
          <template #default="scope">
            <div style="display: flex; align-items: center; justify-content: center;">
              <el-rate 
                v-model="scope.row.rating" 
                disabled 
                :colors="['#99A9BF', '#F7BA2A', '#FF9900']"
              />
            </div>
          </template>
        </el-table-column>

        <el-table-column label="评论内容" min-width="250">
          <template #default="scope">
            <div class="comment-content">
              <div class="main-comment">
                <text>{{ scope.row.content }}</text>
              </div>
              
              <div class="comment-images" v-if="scope.row.images">
                <el-image 
                  v-for="(img, index) in scope.row.images.split(',')" 
                  :key="index"
                  style="width: 50px; height: 50px; margin-right: 5px; border-radius: 4px;"
                  :src="getImageUrl(img)"
                  :preview-src-list="getPreviewList(scope.row.images)"
                  :initial-index="index"
                  preview-teleported
                />
              </div>

              <div class="append-list" v-if="scope.row.appendList && scope.row.appendList.length > 0">
                <div 
                  v-for="append in scope.row.appendList" 
                  :key="append.id" 
                  class="append-item"
                >
                  <el-tag type="warning" size="small">追评</el-tag>
                  <text style="margin-left: 8px;">{{ append.content }}</text>
                  <text class="append-time">{{ formatTime(append.createTime) }}</text>
                </div>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="管理员回复" min-width="200">
          <template #default="scope">
            <div v-if="scope.row.adminReply" class="admin-reply-box">
              <div class="reply-content">{{ scope.row.adminReply }}</div>
              <div class="reply-time">回复时间: {{ formatTime(scope.row.adminReplyTime) }}</div>
            </div>
            <div v-else style="color: #999;">
              <el-tag type="info" size="small">暂未回复</el-tag>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="评论时间" prop="createTime" width="160">
          <template #default="scope">
            {{ formatTime(scope.row.createTime) }}
          </template>
        </el-table-column>

        <el-table-column label="操作" width="120" fixed="right">
          <template #default="scope">
            <el-button 
              type="primary" 
              size="small" 
              @click="openReplyDialog(scope.row)"
            >
              {{ scope.row.adminReply ? '修改回复' : '回复' }}
            </el-button>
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

    <el-dialog v-model="data.replyVisible" title="回复评论" width="600px">
      <div class="reply-dialog-content">
        <div class="original-comment">
          <div class="comment-header">
            <text class="label">原评论内容：</text>
            <el-rate 
              v-model="data.replyForm.rating" 
              disabled 
              :colors="['#99A9BF', '#F7BA2A', '#FF9900']"
            />
          </div>
          <div class="comment-text">{{ data.replyForm.content }}</div>
          <div class="comment-images" v-if="data.replyForm.images">
            <el-image 
              v-for="(img, index) in data.replyForm.images.split(',')" 
              :key="index"
              style="width: 60px; height: 60px; margin-right: 5px; border-radius: 4px;"
              :src="getImageUrl(img)"
              :preview-src-list="getPreviewList(data.replyForm.images)"
              :initial-index="index"
              preview-teleported
            />
          </div>
          <div class="append-info" v-if="data.replyForm.appendList && data.replyForm.appendList.length > 0">
            <el-divider content-position="left">追评内容</el-divider>
            <div v-for="append in data.replyForm.appendList" :key="append.id" class="append-detail">
              <text>{{ append.content }}</text>
              <text class="append-time">({{ formatTime(append.createTime) }})</text>
            </div>
          </div>
        </div>

        <el-divider />

        <el-form :model="data.replyForm" label-width="80px">
          <el-form-item label="回复内容">
            <el-input 
              v-model="data.replyForm.adminReply" 
              type="textarea" 
              :rows="4"
              placeholder="请输入回复内容..."
              :maxlength="500"
              show-word-limit
            />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="data.replyVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReply">提交回复</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import request from "@/utils/request";
import { reactive } from "vue";
import { ElMessage } from "element-plus";
import { User } from '@element-plus/icons-vue'

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  pageNum: 1,
  pageSize: 10,
  total: 0,
  tableData: [],
  queryType: 'goodsName',
  queryValue: null,
  replyVisible: false,
  replyForm: {}
})

const getPlaceholder = () => {
  switch(data.queryType) {
    case 'goodsName': return '请输入商品名称查询'
    case 'userName': return '请输入用户名称查询'
    case 'rating': return '请选择评分'
    default: return '请输入查询内容'
  }
}

const getImageUrl = (url) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  if (url.startsWith('/files/')) return `http://192.168.88.1:9090${url}`
  return `http://192.168.88.1:9090/files/preview/${url}`
}

const getPreviewList = (images) => {
  if (!images) return []
  return images.split(',').map(img => getImageUrl(img))
}

const formatTime = (time) => {
  if (!time) return ''
  if (typeof time === 'string') return time.replace('T', ' ').substring(0, 16)
  return time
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

  if (data.queryValue !== null && data.queryValue !== '') {
    params[data.queryType] = data.queryValue
  }

  request.get('/comment/selectPage', {
    params: params
  }).then(res => {
    if (res.code === '200') {
      data.tableData = res.data?.list || []
      data.total = res.data?.total || 0
    } else {
      ElMessage.error(res.msg || '获取数据失败')
    }
  })
}

const openReplyDialog = (row) => {
  data.replyForm = {
    id: row.id,
    goodsName: row.goodsName,
    goodsImg: row.goodsImg,
    userName: row.isAnonymous ? '匿名用户' : row.userName,
    rating: row.rating,
    content: row.content,
    images: row.images,
    appendList: row.appendList || [],
    adminReply: row.adminReply || ''
  }
  data.replyVisible = true
}

const submitReply = () => {
  if (!data.replyForm.adminReply || !data.replyForm.adminReply.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }

  request.put('/comment/adminReply', null, {
    params: {
      commentId: data.replyForm.id,
      adminReply: data.replyForm.adminReply.trim()
    }
  }).then(res => {
    if (res.code === '200') {
      ElMessage.success('回复成功')
      data.replyVisible = false
      load()
    } else {
      ElMessage.error(res.msg || '回复失败')
    }
  })
}

const reset = () => {
  data.queryValue = null
  data.pageNum = 1
  load()
}

load()
</script>

<style scoped>
.comment-content {
  padding: 5px 0;
}

.main-comment {
  line-height: 1.6;
  word-break: break-all;
}

.comment-images {
  margin-top: 8px;
  display: flex;
  flex-wrap: wrap;
}

.append-list {
  margin-top: 10px;
  padding: 8px;
  background-color: #f9f9f9;
  border-radius: 4px;
}

.append-item {
  padding: 5px 0;
  border-bottom: 1px dashed #eee;
}

.append-item:last-child {
  border-bottom: none;
}

.append-time {
  color: #999;
  font-size: 12px;
  margin-left: 10px;
}

.admin-reply-box {
  background-color: #f0f9eb;
  padding: 8px;
  border-radius: 4px;
  border-left: 3px solid #67c23a;
}

.reply-content {
  line-height: 1.5;
  word-break: break-all;
}

.reply-time {
  color: #999;
  font-size: 12px;
  margin-top: 5px;
}

.reply-dialog-content {
  max-height: 500px;
  overflow-y: auto;
}

.original-comment {
  background-color: #f5f7fa;
  padding: 15px;
  border-radius: 8px;
}

.comment-header {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}

.comment-header .label {
  font-weight: bold;
  margin-right: 10px;
}

.comment-text {
  line-height: 1.6;
  word-break: break-all;
  margin-bottom: 10px;
}

.append-info {
  margin-top: 15px;
}

.append-detail {
  padding: 8px;
  background-color: #fff;
  border-radius: 4px;
  margin-bottom: 8px;
}
</style>
