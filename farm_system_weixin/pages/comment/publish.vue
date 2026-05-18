<template>
  <view class="publish-container">
    <scroll-view class="content-scroll" scroll-y="true">
      <!-- 商品摘要卡片 -->
      <view class="goods-card" v-if="goodsInfo">
        <image class="goods-img" :src="getImageUrl(goodsInfo.goodsImg)" mode="aspectFill" />
        <view class="goods-detail">
          <text class="goods-name">{{ goodsInfo.goodsName || 'Organic Heirloom Vine Tomatoes' }}</text>
          <text class="goods-price">¥{{ goodsInfo.price || '0.00' }}</text>
        </view>
      </view>

      <!-- 整体评价 -->
      <view class="rating-section">
        <text class="rating-label">整体评价</text>
        <view class="rating-stars">
          <uni-icons 
            v-for="star in 5" 
            :key="star"
            :type="star <= rating ? 'star-filled' : 'star' " 
            :size="48" 
            :color="star <= rating ? '#FFD700' : '#bfc9c1'"
            @click="setRating(star)"
            class="star-icon"
          ></uni-icons>
        </view>
      </view>

      <!-- 评价文本输入区域 -->
      <view class="content-section">
        <textarea 
          class="content-input"
          v-model="content"
          placeholder="分享您的使用感受..."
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
        
        <!-- 匿名发布 -->
        <view class="anonymous-section">
          <view class="anonymous-left">
            <uni-icons type="visibility-off" size="20" color="#0f5238"></uni-icons>
            <text class="anonymous-text">匿名发布</text>
          </view>
          <switch :checked="isAnonymous" @change="onAnonymousChange" color="#0f5238" />
        </view>
      </view>
    </scroll-view>

    <!-- 底部提交按钮 -->
    <view class="submit-section">
      <button class="submit-btn" :class="{ disabled: !canSubmit }" @click="submitComment">
        <text>提交评价</text>
        <uni-icons type="arrow-right" size="20" color="#ffffff"></uni-icons>
      </button>
    </view>
  </view>
</template>

<script>
	import BASE_URL from '../../utils/config.js'
	import { getImageUrl } from '../../utils/image.js'

export default {
  data() {
    return {
      goodsId: null,
      orderId: null,
      goodsInfo: null,
      rating: 0,
      content: '',
      imageList: [],
      isAnonymous: false
    }
  },
  onBackPress() {
    // 检查评价是否已完成
    if (this.content.trim() || this.rating > 0 || this.imageList.length > 0) {
      uni.showModal({
        title: '提示',
        content: '此次评价未完成，是否确认退出？',
        success: (res) => {
          if (res.confirm) {
            uni.navigateBack()
          }
        }
      })
      return true // 阻止默认返回行为
    }
    return false // 允许默认返回行为
  },
  computed: {
    ratingText() {
      const texts = {
        1: '非常差',
        2: '比较差',
        3: '一般般',
        4: '比较好',
        5: '非常好'
      }
      return texts[this.rating] || '非常好'
    },
    canSubmit() {
      return this.content.trim().length >= 1
    }
  },
  onLoad(options) {
    this.goodsId = parseInt(options.goodsId)
    this.orderId = options.orderId ? parseInt(options.orderId) : null
    
    // 处理可能的乱码问题
    let goodsName = options.goodsName || ''
    let goodsImg = options.goodsImg || ''
    let price = options.price || '0'
    let batch = options.batch || 'TV-2023-OCT'
    
    try {
      // 尝试解码URL编码的参数
      if (goodsName) {
        goodsName = decodeURIComponent(goodsName)
      }
      if (goodsImg) {
        goodsImg = decodeURIComponent(goodsImg)
      }
      if (price) {
        price = decodeURIComponent(price)
      }
      if (batch) {
        batch = decodeURIComponent(batch)
      }
    } catch (e) {
      // 如果解码失败，使用原始值
      console.error('解码参数失败:', e)
    }
    
    // 确保商品名称有默认值
    goodsName = goodsName || '番茄'
    batch = batch || 'TV-2023-OCT'
    
    this.goodsInfo = {
      goodsId: this.goodsId,
      goodsName: goodsName,
      goodsImg: goodsImg,
      price: price,
      batch: batch
    }
  },
  methods: {
    getImageUrl,
    
    goBack() {
      uni.navigateBack()
    },
    
    setRating(star) {
      this.rating = star
    },
    
    onRatingChange(e) {
      this.rating = e.value
    },
    
    onAnonymousChange(e) {
      this.isAnonymous = e.detail.value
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
    
    async submitComment() {
      if (!this.canSubmit) {
        uni.showToast({
          title: '请输入评价内容',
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
        const commentData = {
          userId: user.id,
          goodsId: this.goodsId,
          orderId: this.orderId,
          content: this.content.trim(),
          rating: this.rating,
          images: images,
          isAnonymous: this.isAnonymous
        }
        
        const res = await this.$request.post('/comment/add', commentData)
        
        uni.hideLoading()
        
        if (res.code === '200') {
          uni.showToast({
            title: '评价成功可前往评价中心查看',
            icon: 'success',
            duration: 1500
          })
          
          // 使用 setTimeout 确保 toast 显示完成后再返回
          setTimeout(() => {
            uni.navigateBack()
          }, 1500)
        } else {
          uni.showToast({
            title: res.msg || '评价失败',
            icon: 'none',
            duration: 1500
          })
          // 恢复提交按钮
          this.canSubmit = true
        }
      } catch (e) {
        uni.hideLoading()
        console.error('发布评价失败:', e)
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
.publish-container {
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
  margin-bottom: 40rpx;
  box-shadow: 0 4rpx 20rpx rgba(15, 82, 56, 0.04);
}

.goods-img {
  width: 160rpx;
  height: 160rpx;
  border-radius: 16rpx;
  flex-shrink: 0;
  background: #eeeee9;
}

.goods-detail {
  flex: 1;
}

.goods-name {
  font-size: 32rpx;
  font-weight: 700;
  color: #0f5238;
  margin-bottom: 8rpx;
  display: block;
  letter-spacing: -1rpx;
}

.goods-price {
  font-size: 28rpx;
  color: #0f5238;
  font-weight: 700;
}

.star-icon {
  transition: all 0.2s ease;
}

.star-icon:active {
  transform: scale(1.1);
}

/* 评分区域 */
.rating-section {
  text-align: center;
  margin-bottom: 50rpx;
}

.rating-label {
  display: block;
  font-size: 24rpx;
  color: #707973;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 2rpx;
  margin-bottom: 24rpx;
  opacity: 0.6;
}

.rating-stars {
  display: flex;
  justify-content: center;
  gap: 24rpx;
}

.star-icon {
  transition: all 0.2s ease;
}

.star-icon:active {
  transform: scale(1.1);
}

/* 评价文本输入区域 */
.content-section {
  margin-bottom: 40rpx;
}

.content-input {
  width: 100%;
  min-height: 320rpx;
  padding: 32rpx;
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
  font-size: 32rpx;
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

/* 匿名发布 */
.anonymous-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #f4f4ef;
  padding: 16rpx 20rpx;
  border-radius: 16rpx;
  margin-top: 20rpx;
}

.anonymous-left {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.anonymous-text {
  font-size: 24rpx;
  font-weight: 600;
  color: #1a1c19;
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

.submit-btn {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  background: linear-gradient(135deg, #0f5238 0%, #2d6a4f 100%);
  color: #ffffff;
  font-size: 24rpx;
  font-weight: 700;
  border-radius: 20rpx;
  padding: 16rpx 0;
  box-shadow: 0 4rpx 20rpx rgba(15, 82, 56, 0.2);
  border: none;
  transition: all 0.3s ease;
}

.submit-btn:active {
  transform: translateY(2rpx);
  box-shadow: 0 4rpx 16rpx rgba(15, 82, 56, 0.2);
}

.submit-btn.disabled {
  background: #c7c7c7;
  box-shadow: none;
}
</style>
