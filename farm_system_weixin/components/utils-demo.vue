<template>
  <view class="example-container">
    <view class="section">
      <text class="section-title">图片处理示例</text>
      
      <view class="image-demo">
        <view class="image-item">
          <text class="label">商品图片：</text>
          <image 
            :src="getImageUrl(exampleProductImg)" 
            mode="aspectFill"
            class="demo-image"
          />
        </view>
        
        <view class="image-item">
          <text class="label">用户头像：</text>
          <image 
            :src="getAvatarUrl(exampleAvatar)" 
            mode="aspectFill"
            class="demo-avatar"
          />
        </view>
      </view>
    </view>
    
    <view class="section">
      <text class="section-title">加载状态示例</text>
      
      <view class="button-group">
        <button @click="testLoading" class="demo-btn">测试加载</button>
        <button @click="testSuccess" class="demo-btn success">成功提示</button>
        <button @click="testError" class="demo-btn error">错误提示</button>
        <button @click="testConfirm" class="demo-btn warning">确认对话框</button>
      </view>
    </view>
    
    <view class="section">
      <text class="section-title">请求重试示例</text>
      
      <view class="button-group">
        <button @click="testNormalRequest" class="demo-btn">普通请求</button>
        <button @click="testRetryRequest" class="demo-btn primary">带重试请求</button>
      </view>
      
      <view class="result-area" v-if="requestResult">
        <text class="result-text">{{ requestResult }}</text>
      </view>
    </view>
  </view>
</template>

<script>
import { getImageUrl, getAvatarUrl } from '../../utils/image.js'
import { showLoading, hideLoading, showSuccess, showError, showInfo, showConfirm } from '../../utils/loading.js'

export default {
  data() {
    return {
      exampleProductImg: '/files/products/example.jpg',
      exampleAvatar: '/files/avatars/user123.jpg',
      requestResult: ''
    }
  },
  
  methods: {
    getImageUrl,
    getAvatarUrl,
    
    async testLoading() {
      showLoading('加载中...', true)
      
      setTimeout(() => {
        hideLoading()
        showSuccess('加载完成')
      }, 2000)
    },
    
    testSuccess() {
      showSuccess('操作成功！')
    },
    
    testError() {
      showError('操作失败，请重试')
    },
    
    async testConfirm() {
      const confirmed = await showConfirm('确认操作', '确定要执行此操作吗？')
      
      if (confirmed) {
        showSuccess('已确认')
      } else {
        showInfo('已取消')
      }
    },
    
    async testNormalRequest() {
      showLoading('请求中...')
      
      try {
        const res = await uni.$request.get('/user/currentUser')
        hideLoading()
        
        this.requestResult = '请求成功：' + JSON.stringify(res)
        showSuccess('请求成功')
      } catch (err) {
        hideLoading()
        this.requestResult = '请求失败：' + err.errMsg
        showError('请求失败')
      }
    },
    
    async testRetryRequest() {
      showLoading('请求中（带重试）...')
      
      try {
        const res = await uni.$request.retry('/user/currentUser', {
          method: 'GET',
          maxRetry: 2,
          retryDelay: 1000
        })
        
        hideLoading()
        this.requestResult = '请求成功（重试后）：' + JSON.stringify(res)
        showSuccess('请求成功')
      } catch (err) {
        hideLoading()
        this.requestResult = '请求失败（已重试2次）：' + err.errMsg
        showError('请求失败')
      }
    }
  }
}
</script>

<style scoped>
.example-container {
  padding: 30rpx;
  background: #f5f5f5;
  min-height: 100vh;
}

.section {
  background: #fff;
  border-radius: 20rpx;
  padding: 30rpx;
  margin-bottom: 30rpx;
}

.section-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 30rpx;
  display: block;
}

.image-demo {
  display: flex;
  flex-direction: column;
  gap: 30rpx;
}

.image-item {
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.label {
  font-size: 28rpx;
  color: #666;
  width: 150rpx;
}

.demo-image {
  width: 200rpx;
  height: 200rpx;
  border-radius: 10rpx;
  background: #f0f0f0;
}

.demo-avatar {
  width: 100rpx;
  height: 100rpx;
  border-radius: 50%;
  background: #f0f0f0;
}

.button-group {
  display: flex;
  flex-wrap: wrap;
  gap: 20rpx;
}

.demo-btn {
  flex: 1;
  min-width: 200rpx;
  height: 80rpx;
  line-height: 80rpx;
  border-radius: 10rpx;
  font-size: 28rpx;
  background: #f0f0f0;
  color: #333;
  border: none;
}

.demo-btn.primary {
  background: #0f5238;
  color: #fff;
}

.demo-btn.success {
  background: #4CAF50;
  color: #fff;
}

.demo-btn.error {
  background: #f44336;
  color: #fff;
}

.demo-btn.warning {
  background: #ff9800;
  color: #fff;
}

.result-area {
  margin-top: 30rpx;
  padding: 20rpx;
  background: #f9f9f9;
  border-radius: 10rpx;
  border: 1rpx solid #e0e0e0;
}

.result-text {
  font-size: 24rpx;
  color: #666;
  word-break: break-all;
}
</style>