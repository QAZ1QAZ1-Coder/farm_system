<template>
  <div class="comment-publish-container">
    <!-- 主内容区域 -->
    <div class="main-content">
      <!-- 头部区域 -->
      <header class="content-header">
        <div class="header-text">
          <h2 class="page-title">评价商品</h2>
          <p class="page-subtitle">分享您的购物体验，帮助其他用户做出选择</p>
        </div>
      </header>

      <!-- 评价表单 -->
      <div class="comment-form">
        <!-- 商品信息 -->
        <div class="goods-info">
          <div class="goods-image">
            <img :src="getImageUrl(goodsInfo.goodsImg)" :alt="goodsInfo.goodsName" />
          </div>
          <div class="goods-details">
            <h3 class="goods-name">{{ goodsInfo.goodsName }}</h3>
            <p class="goods-price">¥{{ goodsInfo.price }}</p>
          </div>
        </div>

        <!-- 评分 -->
        <div class="rating-section">
          <h4 class="section-title">商品评分</h4>
          <div class="rating-stars">
            <span 
              v-for="i in 5" 
              :key="i"
              class="star" 
              :class="{ 'active': i <= rating }"
              @click="rating = i"
            >
              ★
            </span>
          </div>
          <p class="rating-text">{{ getRatingText(rating) }}</p>
        </div>

        <!-- 评价内容 -->
        <div class="content-section">
          <h4 class="section-title">评价内容</h4>
          <el-input 
            v-model="form.content" 
            type="textarea" 
            :rows="5"
            placeholder="请分享您对商品的使用体验，如质量、口感、包装等..."
            maxlength="500"
            show-word-limit
          ></el-input>
        </div>

        <!-- 上传图片 -->
        <div class="image-section">
          <h4 class="section-title">上传图片（可选）</h4>
          <div class="upload-container">
            <el-upload
              class="upload-demo"
              :action="uploadUrl"
              :headers="getUploadHeaders()"
              :on-success="handleImageUpload"
              :on-error="handleImageUploadError"
              :file-list="imageList"
              :limit="9"
              list-type="picture-card"
            >
              <template #default>
                <el-icon><Plus /></el-icon>
                <div class="el-upload__text">上传图片</div>
              </template>
              <template #file="{ file }">
                <div class="upload-file">
                  <img :src="file.url" alt="" class="upload-img" />
                  <el-icon class="el-upload-list__item-delete" @click="removeImage(file)">
                    <Delete />
                  </el-icon>
                </div>
              </template>
            </el-upload>
          </div>
          <p class="upload-tip">最多上传9张图片</p>
        </div>

        <!-- 匿名评价 -->
        <div class="anonymous-section">
          <el-checkbox v-model="form.anonymous">匿名评价</el-checkbox>
        </div>

        <!-- 提交按钮 -->
        <div class="submit-section">
          <el-button type="primary" size="large" @click="submitComment" :loading="loading">
            提交评价
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import request from "@/utils/request";
import {reactive, ref, onMounted} from "vue";
import {ElMessage} from "element-plus";
import {useRouter, useRoute} from "vue-router";
import {Plus, Delete} from "@element-plus/icons-vue";

const router = useRouter()
const route = useRoute()

const goodsInfo = reactive({
  goodsId: '',
  goodsName: '',
  goodsImg: '',
  price: '',
  orderId: ''
})

const rating = ref(5)
const form = reactive({
  content: '',
  anonymous: false
})

const imageList = ref([])
const loading = ref(false)

const uploadUrl = ref('/api/files/upload')
const uploadHeaders = ref(() => {
  const user = JSON.parse(localStorage.getItem('system-user') || '{}')
  return {
    'Authorization': user.token ? 'Bearer ' + user.token : ''
  }
})

const getUploadHeaders = () => {
  const user = JSON.parse(localStorage.getItem('system-user') || '{}')
  return {
    'Authorization': user.token ? 'Bearer ' + user.token : ''
  }
}

const getImageUrl = (img) => {
  if (!img) {
    return 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
  }

  if (img.startsWith('http')) {
    return img
  }

  if (img.startsWith('/api/files/preview/')) {
    return `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}${img}`
  }

  if (img.startsWith('/api/files/')) {
    return `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}${img}`
  }

  if (img.startsWith('/files/')) {
    return `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}/api${img}`
  }

  return `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}/api/files/preview/${img}`
}

const getRatingText = (rating) => {
  const texts = ['', '很差', '较差', '一般', '满意', '非常满意']
  return texts[rating]
}

const handleImageUpload = (response, file, fileList) => {
  if (response.code === '200') {
    const imgUrl = response.data
    imageList.value = fileList.map(item => ({
      ...item,
      url: getImageUrl(imgUrl)
    }))
  } else {
    ElMessage.error('图片上传失败')
  }
}

const handleImageUploadError = (error) => {
  console.error('图片上传失败:', error)
  ElMessage.error('图片上传失败')
}

const removeImage = (file) => {
  imageList.value = imageList.value.filter(item => item.uid !== file.uid)
}

const submitComment = async () => {
  if (rating.value === 0) {
    ElMessage.warning('请给商品评分')
    return
  }
  
  if (!form.content.trim()) {
    ElMessage.warning('请输入评价内容')
    return
  }
  
  const user = JSON.parse(localStorage.getItem('system-user') || '{}')
  if (!user.id) {
    ElMessage.warning('请先登录')
    return
  }
  
  loading.value = true
  
  try {
    // 构建图片路径字符串
    const imagePaths = imageList.value.map(item => {
      // 从完整URL中提取图片路径
      if (item.url.includes('/files/preview/')) {
        return item.url.split('/files/preview/')[1]
      }
      return item.url
    }).join(',')
    
    const commentData = {
      userId: user.id,
      goodsId: goodsInfo.goodsId,
      orderId: goodsInfo.orderId,
      rating: rating.value,
      content: form.content.trim(),
      images: imagePaths,
      anonymous: form.anonymous
    }
    
    const res = await request.post('/api/comment/add', commentData)
    
    if (res.code === '200') {
      ElMessage.success('评价成功')
      // 跳转到评价列表页面
      router.push('/commentList')
    } else {
      ElMessage.error(res.msg || '评价失败')
    }
  } catch (error) {
    console.error('评价失败:', error)
    ElMessage.error('评价失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  // 从路由参数中获取商品信息
  const params = route.query
  if (params) {
    goodsInfo.goodsId = params.goodsId || ''
    goodsInfo.goodsName = params.goodsName || ''
    goodsInfo.goodsImg = params.goodsImg || ''
    goodsInfo.price = params.price || ''
    goodsInfo.orderId = params.orderId || ''
  }
})
</script>

<style scoped>
/* Google Fonts 导入 */
@import url('https://fonts.googleapis.com/css2?family=Epilogue:wght@700;800;900&family=Manrope:wght@400;500;600;700&display=swap');

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Manrope', sans-serif;
  background-color: #f4f4f0;
  color: #1b1c1a;
}

.comment-publish-container {
  min-height: 100vh;
  background-color: #f4f4f0;
  position: relative;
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
  --tertiary: #715c00;
  --secondary-container: #ffca98;
  --on-secondary-container: #7a532a;
}

/* 主内容区域 */
.main-content {
  padding: 48px 24px 96px;
  background-color: white;
  box-shadow: -12px 0 32px rgba(0, 0, 0, 0.03);
  position: relative;
  min-height: 100vh;
  margin-left: 0;
}

@media (min-width: 1024px) {
  .main-content {
    padding: 48px 48px 48px;
  }
}

/* 头部 */
.content-header {
  margin-bottom: 48px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  gap: 24px;
}

@media (min-width: 768px) {
  .content-header {
    flex-direction: row;
    align-items: flex-end;
  }
}

.page-title {
  font-family: 'Epilogue', sans-serif;
  font-size: 2.25rem;
  font-weight: 800;
  color: var(--primary);
  letter-spacing: -0.025em;
  margin-bottom: 12px;
}

@media (min-width: 768px) {
  .page-title {
    font-size: 3rem;
  }
}

.page-subtitle {
  color: var(--on-surface-variant);
  font-weight: 500;
  font-size: 1.125rem;
}

/* 评价表单 */
.comment-form {
  max-width: 800px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  gap: 32px;
}

/* 商品信息 */
.goods-info {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 24px;
  background-color: var(--surface-container-low);
  border-radius: 16px;
}

.goods-image {
  width: 100px;
  height: 100px;
  background-color: var(--surface-container);
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
}

.goods-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.goods-details {
  flex: 1;
}

.goods-name {
  font-weight: 600;
  color: var(--on-surface);
  margin-bottom: 8px;
  font-size: 18px;
}

.goods-price {
  font-size: 16px;
  color: var(--primary);
  font-weight: 700;
}

/* 评分 */
.rating-section {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--on-surface);
}

.rating-stars {
  display: flex;
  gap: 16px;
}

.star {
  font-size: 32px;
  color: #e0e0e0;
  cursor: pointer;
  transition: color 0.2s;
}

.star:hover,
.star.active {
  color: #ffc107;
}

.rating-text {
  font-size: 16px;
  color: var(--on-surface-variant);
  font-weight: 500;
}

/* 评价内容 */
.content-section {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

/* 上传图片 */
.image-section {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.upload-container {
  margin-top: 8px;
}

.upload-file {
  position: relative;
  display: inline-block;
}

.upload-img {
  width: 100px;
  height: 100px;
  object-fit: cover;
  border-radius: 8px;
}

.el-upload-list__item-delete {
  position: absolute;
  top: -8px;
  right: -8px;
  background-color: rgba(0, 0, 0, 0.6);
  border-radius: 50%;
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  cursor: pointer;
}

.upload-tip {
  font-size: 14px;
  color: var(--on-surface-variant);
  margin-top: 8px;
}

/* 匿名评价 */
.anonymous-section {
  margin: 16px 0;
}

/* 提交按钮 */
.submit-section {
  margin-top: 32px;
}

.submit-section .el-button {
  width: 100%;
  padding: 16px;
  font-size: 18px;
  font-weight: 600;
  border-radius: 9999px;
  background: linear-gradient(to bottom right, var(--primary), var(--primary-container));
  border: none;
  box-shadow: 0 10px 15px -3px rgba(21, 66, 18, 0.2);
  transition: all 0.2s;
}

.submit-section .el-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 15px 20px -5px rgba(21, 66, 18, 0.3);
}
</style>