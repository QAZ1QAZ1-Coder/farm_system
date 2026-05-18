<template>
  <view class="append-container">
    <scroll-view class="content-scroll" scroll-y="true">
      <!-- 商品摘要卡片 -->
      <view class="goods-card" v-if="commentInfo">
        <image class="goods-img" :src="getImageUrl(commentInfo.goodsImg)" mode="aspectFill" />
        <view class="goods-detail">
          <text class="goods-name">{{ commentInfo.goodsName }}</text>
          <text class="goods-price">¥{{ commentInfo.price }}</text>
        </view>
      </view>

      <!-- 原评价内-->
      <view class="original-comment" v-if="commentInfo">
        <view class="comment-header">
          <text class="comment-date">{{ formatDate(commentInfo.date || commentInfo.createTime) }}</text>
          <text class="comment-type">{{ commentInfo.isAnonymous ? '匿名评价' : '公开评价' }} | 商品评分 {{ commentInfo.rating || 5 }}星</text>
        </view>
        <text class="comment-content">{{ commentInfo.content }}</text>
      </view>

      <!-- 追评文本输入区域 -->
      <view class="content-section">
        <textarea 
          class="content-input"
          v-model="content"
          placeholder="分享您的追评内容..."
          :maxlength="500"
        />
      </view>

      <!-- 上传图片区域 -->
      <view class="image-section">
        <view class="section-header">
          <text class="section-title">上传图片</text>
          <text class="image-count">{{ imageList.length }} / 9</text>
        </view>
        <view class="image-grid">
          <view class="image-item" v-for="(img, index) in imageList" :key="index">
            <image :src="img" mode="aspectFill" class="preview-img" />
            <view class="delete-btn" @click="deleteImage(index)">
              <uni-icons type="close" size="20" color="#ffffff"></uni-icons>
            </view>
          </view>
          <view class="add-image" v-if="imageList.length < 9" @click="showImageSource">
            <uni-icons type="camera" size="32" color="#0f5238"></uni-icons>
          </view>
        </view>
      </view>
    </scroll-view>

    <!-- 底部提交按钮 -->
    <view class="submit-section">
      <view class="button-group">
        <button class="cancel-btn" @click="cancelAppend">
          <text>取消</text>
        </button>
        <button class="submit-btn" :class="{ disabled: !canSubmit }" @click="submitAppend">
          <text>发送</text>
        </button>
      </view>
    </view>
  </view>
</template>

<script>
	import BASE_URL from '../../utils/config.js'
	import { getImageUrl } from '../../utils/image.js'

export default {
  data() {
    return {
      commentId: null,
      commentInfo: null,
      content: '',
      imageList: []
    }
  },
  computed: {
    canSubmit() {
      return this.content.trim().length >= 1
    }
  },
  onLoad(options) {
    this.commentId = parseInt(options.commentId)
    this.loadCommentInfo()
  },
  methods: {
    getImageUrl,
    
    formatDate(dateStr) {
      if (!dateStr) return ''
      // 处理不同格式的日期字符串
      let date
      try {
        // 尝试直接解析
        date = new Date(dateStr)
        // 如果解析失败（返回Invalid Date），尝试处理不同格式
        if (isNaN(date.getTime())) {
          // 处理 "2026/3/29 12:45:48" 格式
          if (dateStr.includes('/')) {
            const parts = dateStr.split(' ')[0].split('/')
            if (parts.length === 3) {
              date = new Date(parts[0], parts[1] - 1, parts[2])
            }
          }
        }
      } catch (e) {
        date = new Date()
      }
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      return `${day}/${month}月`
    },
    
    async loadCommentInfo() {
      try {
        const res = await this.$request.get(`/comment/selectById/${this.commentId}`)
        if (res.code === '200') {
          this.commentInfo = res.data
        } else {
          uni.showToast({ title: '获取评论信息失败', icon: 'none' })
        }
      } catch (error) {
        console.error('获取评论信息失败:', error)
        uni.showToast({ title: '网络错误', icon: 'none' })
      }
    },
    
    showImageSource() {
      uni.showActionSheet({
        itemList: ['从相册选择', '拍照'],
        success: (res) => {
          if (res.tapIndex === 0) {
            this.chooseImage('album')
          } else if (res.tapIndex === 1) {
            this.chooseImage('camera')
          }
        }
      })
    },
    
    chooseImage(sourceType) {
      uni.chooseImage({
        count: 9 - this.imageList.length,
        sizeType: ['compressed'],
        sourceType: [sourceType],
        success: (res) => {
          this.imageList = [...this.imageList, ...res.tempFilePaths]
        }
      })
    },
    
    deleteImage(index) {
      this.imageList.splice(index, 1)
    },
    
    async uploadImages() {
      if (this.imageList.length === 0) return ''
      
      const uploadedUrls = []
      for (let i = 0; i < this.imageList.length; i++) {
        try {
          const res = await new Promise((resolve, reject) => {
            uni.uploadFile({
              url: BASE_URL + '/api/files/upload',
              filePath: this.imageList[i],
              name: 'file',
              header: {
                'Authorization': `Bearer ${uni.getStorageSync('token')}`
              },
              success: (uploadRes) => {
                if (uploadRes.statusCode === 200) {
                  const data = JSON.parse(uploadRes.data)
                  resolve(data.data)
                } else {
                  reject(new Error('上传失败'))
                }
              },
              fail: reject
            })
          })
          const fileName = res.split('/').pop()
          uploadedUrls.push(fileName)
        } catch (e) {
          console.error('上传图片失败:', e)
        }
      }
      return uploadedUrls.join(',')
    },
    
    cancelAppend() {
      uni.navigateBack()
    },
    
    async submitAppend() {
      if (!this.canSubmit) {
        uni.showToast({
          title: '请输入追评内容',
          icon: 'none'
        })
        return
      }
      
      // 禁用提交按钮，防止重复点击
      this.canSubmit = false
      
      uni.showLoading({ title: '发布中...' })
      
      try {
        const images = await this.uploadImages()
        
        const user = uni.getStorageSync('user') || {}
        const appendData = {
          commentId: this.commentId,
          userId: user.id,
          content: this.content.trim(),
          images: images
        }
        
        const res = await this.$request.post('/comment/append', appendData)
        
        uni.hideLoading()
        
        if (res.code === '200') {
          uni.showToast({
            title: '追评成功',
            icon: 'success',
            duration: 1500
          })
          
          // 使用 setTimeout 确保 toast 显示完成后再返回
          setTimeout(() => {
            uni.navigateBack()
          }, 1500)
        } else {
          uni.showToast({
            title: res.msg || '追评失败',
            icon: 'none',
            duration: 1500
          })
          // 恢复提交按钮
          this.canSubmit = true
        }
      } catch (e) {
        uni.hideLoading()
        console.error('发布追评失败:', e)
        uni.showToast({
          title: '发布失败，请重试',
          icon: 'none',
          duration: 1500
        })
        // 恢复提交按钮
        this.canSubmit = true
      }
    }
  }
}
</script>

<style scoped>
.append-container {
  min-height: 100vh;
  background: #fafaf5;
}

/* 内容滚动区域 */
.content-scroll {
  height: calc(100vh - 120rpx);
  padding: 30rpx 30rpx 120rpx;
}

/* 商品摘要卡片 */
.goods-card {
  display: flex;
  align-items: center;
  gap: 24rpx;
  background: #f4f4ef;
  border-radius: 24rpx;
  padding: 24rpx;
  margin-bottom: 30rpx;
  box-shadow: 0 4rpx 20rpx rgba(15, 82, 56, 0.04);
}

.goods-img {
  width: 120rpx;
  height: 120rpx;
  border-radius: 16rpx;
  flex-shrink: 0;
  background: #eeeee9;
}

.goods-detail {
  flex: 1;
}

.goods-name {
  font-size: 28rpx;
  font-weight: 700;
  color: #0f5238;
  margin-bottom: 8rpx;
  display: block;
}

.goods-price {
  font-size: 24rpx;
  color: #0f5238;
  font-weight: 600;
}

/* 原评价内*/
.original-comment {
  background: #ffffff;
  border-radius: 24rpx;
  padding: 24rpx;
  margin-bottom: 30rpx;
  box-shadow: 0 4rpx 20rpx rgba(15, 82, 56, 0.04);
}

.comment-header {
  margin-bottom: 16rpx;
}

.comment-date {
  font-size: 32rpx;
  font-weight: 700;
  color: #1a1c19;
  margin-bottom: 10rpx;
  display: block;
}

.comment-type {
  font-size: 22rpx;
  color: #707973;
  display: block;
}

.comment-content {
  font-size: 26rpx;
  color: #1a1c19;
  line-height: 1.5;
  margin-bottom: 16rpx;
}

.rating-info {
  display: flex;
  align-items: center;
}

.rating-text {
  font-size: 22rpx;
  color: #707973;
}

/* 评价文本输入区域 */
.content-section {
  margin-bottom: 30rpx;
}

.content-input {
  width: 100%;
  min-height: 240rpx;
  padding: 24rpx;
  background: #f4f4ef;
  border-radius: 24rpx;
  font-size: 28rpx;
  color: #1a1c19;
  border: 2rpx solid transparent;
  transition: all 0.3s ease;
}

.content-input:focus {
  border-color: rgba(15, 82, 56, 0.2);
  outline: none;
}

.content-input::placeholder {
  color: rgba(112, 121, 115, 0.5);
}

/* 上传图片区域 */
.image-section {
  margin-bottom: 40rpx;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24rpx;
  width: 100%;
  box-sizing: border-box;
  padding-right: 10rpx;
}

.section-title {
  font-size: 28rpx;
  font-weight: 700;
  color: #0f5238;
}

.image-count {
  font-size: 24rpx;
  font-weight: 700;
  color: #707973;
  background: #f4f4ef;
  border-radius: 20rpx;
  padding: 8rpx 20rpx;
  margin-right: 10rpx;
}

.image-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24rpx;
}

.image-item {
  position: relative;
  aspect-ratio: 1;
  border-radius: 16rpx;
  overflow: hidden;
}

.preview-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.delete-btn {
  position: absolute;
  top: 12rpx;
  right: 12rpx;
  width: 48rpx;
  height: 48rpx;
  background: rgba(0, 0, 0, 0.5);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.add-image {
  aspect-ratio: 1;
  background: #f4f4ef;
  border-radius: 16rpx;
  border: 2rpx dashed #bfc9c1;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.add-image:hover {
  background: rgba(15, 82, 56, 0.05);
}

/* 底部提交按钮 */
.submit-section {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 20rpx 30rpx;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(20rpx);
  z-index: 40;
}

.button-group {
  display: flex;
  gap: 16rpx;
}

.cancel-btn {
  flex: 1;
  background: #ffffff;
  color: #707973;
  font-size: 24rpx;
  font-weight: 700;
  border-radius: 8rpx;
  padding: 16rpx 0;
  border: 2rpx solid #e8efe9;
  transition: all 0.3s ease;
}

.cancel-btn:active {
  background: #fafaf5;
}

.submit-btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #0f5238;
  color: #ffffff;
  font-size: 24rpx;
  font-weight: 700;
  border-radius: 8rpx;
  padding: 16rpx 0;
  border: none;
  transition: all 0.3s ease;
}

.submit-btn:active {
  background: #0d4630;
}

.submit-btn.disabled {
  background: #c7c7c7;
}
</style>
