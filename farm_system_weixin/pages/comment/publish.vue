<template>
  <view class="publish-container">
    <view class="goods-info" v-if="goodsInfo">
      <image class="goods-img" :src="getImageUrl(goodsInfo.goodsImg)" mode="aspectFill" />
      <view class="goods-detail">
        <text class="goods-name">{{ goodsInfo.goodsName }}</text>
        <text class="goods-price">¥{{ goodsInfo.price }}</text>
      </view>
    </view>

    <view class="rating-section">
      <text class="section-title">评分</text>
      <view class="rating-stars">
        <uni-rate 
          :value="rating" 
          :size="32" 
          @change="onRatingChange"
          activeColor="#ff6b6b"
        />
        <text class="rating-text">{{ ratingText }}</text>
      </view>
    </view>

    <view class="content-section">
      <text class="section-title">评价内容</text>
      <textarea 
        class="content-input"
        v-model="content"
        placeholder="分享您的购物体验吧~"
        :maxlength="500"
      />
      <text class="word-count">{{ content.length }}/500</text>
    </view>

    <view class="image-section">
      <text class="section-title">上传图片（选填）</text>
      <view class="image-list">
        <view class="image-item" v-for="(img, index) in imageList" :key="index">
          <image :src="img" mode="aspectFill" class="preview-img" />
          <view class="delete-btn" @click="deleteImage(index)">
            <text>×</text>
          </view>
        </view>
        <view class="add-image" v-if="imageList.length < 9" @click="chooseImage">
          <text class="add-icon">+</text>
          <text class="add-text">添加图片</text>
        </view>
      </view>
    </view>

    <view class="anonymous-section">
      <view class="anonymous-left">
        <text>匿名评价</text>
        <text class="anonymous-tip">开启后，其他用户将看不到您的昵称和头像</text>
      </view>
      <switch :checked="isAnonymous" @change="onAnonymousChange" color="#39bf23" />
    </view>

    <view class="submit-btn" :class="{ disabled: !canSubmit }" @click="submitComment">
      发布评价
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      goodsId: null,
      orderId: null,
      goodsInfo: null,
      rating: 5,
      content: '',
      imageList: [],
      isAnonymous: false
    }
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
    this.goodsInfo = {
      goodsId: this.goodsId,
      goodsName: decodeURIComponent(options.goodsName || ''),
      goodsImg: decodeURIComponent(options.goodsImg || ''),
      price: options.price || '0'
    }
  },
  methods: {
    getImageUrl(img) {
      if (!img) return '/static/images/product-default.png'
      if (img.startsWith('http')) return img
      return `http://192.168.88.1:9090/files/preview/${img}`
    },
    
    onRatingChange(e) {
      this.rating = e.value
    },
    
    onAnonymousChange(e) {
      this.isAnonymous = e.detail.value
    },
    
    chooseImage() {
      uni.chooseImage({
        count: 9 - this.imageList.length,
        sizeType: ['compressed'],
        sourceType: ['album', 'camera'],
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
              url: 'http://192.168.88.1:9090/files/upload',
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
            title: '评价成功',
            icon: 'success'
          })
          
          setTimeout(() => {
            uni.navigateBack()
          }, 1500)
        } else {
          uni.showToast({
            title: res.msg || '评价失败',
            icon: 'none'
          })
        }
      } catch (e) {
        uni.hideLoading()
        console.error('发布评价失败:', e)
        uni.showToast({
          title: '发布失败，请重试',
          icon: 'none'
        })
      }
    }
  }
}
</script>

<style scoped>
.publish-container {
  min-height: 100vh;
  background: #f5f5f5;
  padding: 20rpx;
  padding-bottom: 120rpx;
}

.goods-info {
  display: flex;
  align-items: center;
  background: #fff;
  padding: 20rpx;
  border-radius: 12rpx;
  margin-bottom: 20rpx;
}

.goods-img {
  width: 120rpx;
  height: 120rpx;
  border-radius: 8rpx;
  margin-right: 20rpx;
}

.goods-detail {
  flex: 1;
}

.goods-name {
  font-size: 28rpx;
  color: #333;
  margin-bottom: 10rpx;
  display: block;
}

.goods-price {
  font-size: 32rpx;
  color: #ff6b6b;
  font-weight: bold;
}

.rating-section,
.content-section,
.image-section {
  background: #fff;
  padding: 20rpx;
  border-radius: 12rpx;
  margin-bottom: 20rpx;
}

.section-title {
  font-size: 28rpx;
  color: #333;
  font-weight: bold;
  margin-bottom: 20rpx;
  display: block;
}

.rating-stars {
  display: flex;
  align-items: center;
}

.rating-text {
  margin-left: 30rpx;
  font-size: 28rpx;
  color: #ff6b6b;
}

.content-input {
  width: 100%;
  height: 200rpx;
  padding: 20rpx;
  background: #f8f8f8;
  border-radius: 8rpx;
  font-size: 28rpx;
}

.word-count {
  text-align: right;
  font-size: 24rpx;
  color: #999;
  margin-top: 10rpx;
}

.image-list {
  display: flex;
  flex-wrap: wrap;
  gap: 15rpx;
}

.image-item {
  position: relative;
  width: 180rpx;
  height: 180rpx;
}

.preview-img {
  width: 100%;
  height: 100%;
  border-radius: 8rpx;
}

.delete-btn {
  position: absolute;
  top: -10rpx;
  right: -10rpx;
  width: 40rpx;
  height: 40rpx;
  background: rgba(0, 0, 0, 0.5);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.delete-btn text {
  color: #fff;
  font-size: 28rpx;
}

.add-image {
  width: 180rpx;
  height: 180rpx;
  background: #f8f8f8;
  border-radius: 8rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border: 2rpx dashed #ddd;
}

.add-icon {
  font-size: 60rpx;
  color: #999;
}

.add-text {
  font-size: 24rpx;
  color: #999;
  margin-top: 10rpx;
}

.anonymous-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #fff;
  padding: 20rpx;
  border-radius: 12rpx;
  margin-bottom: 20rpx;
}

.anonymous-left {
  flex: 1;
}

.anonymous-left text:first-child {
  font-size: 28rpx;
  color: #333;
  display: block;
}

.anonymous-tip {
  font-size: 24rpx;
  color: #999;
  margin-top: 5rpx;
}

.submit-btn {
  position: fixed;
  bottom: 30rpx;
  left: 20rpx;
  right: 20rpx;
  height: 88rpx;
  background: linear-gradient(to right, #39bf23, #2aa515);
  border-radius: 44rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 32rpx;
  font-weight: bold;
}

.submit-btn.disabled {
  background: #ccc;
}
</style>
