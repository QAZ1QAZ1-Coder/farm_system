<template>
  <view class="my-comment-container">
    <view class="comment-list" v-if="commentList.length > 0">
      <view class="comment-item" v-for="item in commentList" :key="item.id">
        <view class="goods-info" @click="goToGoods(item.goodsId)">
          <image class="goods-img" :src="getImageUrl(item.goodsImg)" mode="aspectFill" />
          <view class="goods-detail">
            <text class="goods-name">{{ item.goodsName }}</text>
            <view class="rating-row">
              <uni-rate :value="item.rating" :size="12" readonly />
            </view>
          </view>
        </view>
        
        <view class="comment-content">
          <text>{{ item.content }}</text>
        </view>

        <view class="comment-images" v-if="item.images">
          <image 
            v-for="(img, index) in item.images.split(',')" 
            :key="index"
            :src="getImageUrl(img)" 
            mode="aspectFill"
            class="comment-img"
            @click="previewImage(item.images, index)"
          />
        </view>

        <view class="append-list" v-if="item.appendList && item.appendList.length > 0">
          <view class="append-item" v-for="append in item.appendList" :key="append.id">
            <view class="append-header">
              <text class="append-tag">追评</text>
              <text class="append-time">{{ formatTime(append.createTime) }}</text>
            </view>
            <text class="append-content">{{ append.content }}</text>
          </view>
        </view>

        <view class="admin-reply" v-if="item.adminReply">
          <view class="reply-header">
            <text class="reply-tag">商家回复</text>
          </view>
          <text class="reply-content">{{ item.adminReply }}</text>
        </view>

        <view class="comment-footer">
          <text class="comment-time">{{ formatTime(item.createTime) }}</text>
          <view class="action-btns">
            <text class="action-btn" @click="showAppendInput(item)" v-if="item.status !== 'deleted'">追评</text>
            <text class="action-btn delete" @click="deleteComment(item)" v-if="item.status !== 'deleted'">删除</text>
          </view>
        </view>
      </view>
    </view>

    <view class="empty-comment" v-else>
      <image src="/static/images/default-avatar.png" class="empty-img" />
      <text>暂无评价记录</text>
    </view>

    <uni-popup ref="appendPopup" type="bottom" background-color="#fff">
      <view class="append-popup">
        <view class="popup-header">
          <text class="popup-title">追加评价</text>
          <text class="popup-close" @click="closeAppendPopup">×</text>
        </view>
        <textarea 
          class="append-input"
          v-model="appendContent"
          placeholder="输入追评内容..."
          :maxlength="300"
        />
        <view class="popup-btns">
          <view class="cancel-btn" @click="closeAppendPopup">取消</view>
          <view class="confirm-btn" @click="submitAppend">提交追评</view>
        </view>
      </view>
    </uni-popup>
  </view>
</template>

<script>
export default {
  data() {
    return {
      commentList: [],
      currentComment: null,
      appendContent: ''
    }
  },
  onShow() {
    this.loadComments()
  },
  onPullDownRefresh() {
    this.loadComments()
    setTimeout(() => {
      uni.stopPullDownRefresh()
    }, 500)
  },
  methods: {
    async loadComments() {
      const user = uni.getStorageSync('user') || {}
      if (!user.id) {
        uni.showToast({
          title: '请先登录',
          icon: 'none'
        })
        return
      }
      
      try {
        const res = await this.$request.get(`/comment/selectByUserId/${user.id}`)
        if (res.code === '200') {
          this.commentList = res.data || []
        }
      } catch (e) {
        console.error('加载评论失败:', e)
      }
    },
    
    getImageUrl(img) {
      if (!img) return '/static/images/product-default.png'
      if (img.startsWith('http')) return img
      return `http://192.168.88.1:9090/files/preview/${img}`
    },
    
    formatTime(time) {
      if (!time) return ''
      const date = new Date(time)
      return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
    },
    
    previewImage(images, index) {
      const urls = images.split(',').map(img => this.getImageUrl(img))
      uni.previewImage({
        urls: urls,
        current: index
      })
    },
    
    goToGoods(goodsId) {
      uni.navigateTo({
        url: `/pages/product/detail?id=${goodsId}`
      })
    },
    
    showAppendInput(item) {
      this.currentComment = item
      this.appendContent = ''
      this.$refs.appendPopup.open()
    },
    
    closeAppendPopup() {
      this.$refs.appendPopup.close()
    },
    
    async submitAppend() {
      if (!this.appendContent.trim()) {
        uni.showToast({
          title: '请输入追评内容',
          icon: 'none'
        })
        return
      }
      
      const user = uni.getStorageSync('user') || {}
      
      try {
        const res = await this.$request.post('/comment/append', {
          commentId: this.currentComment.id,
          userId: user.id,
          content: this.appendContent.trim()
        })
        
        if (res.code === '200') {
          uni.showToast({
            title: '追评成功',
            icon: 'success'
          })
          this.closeAppendPopup()
          this.loadComments()
        } else {
          uni.showToast({
            title: res.msg || '追评失败',
            icon: 'none'
          })
        }
      } catch (e) {
        console.error('追评失败:', e)
        uni.showToast({
          title: '追评失败',
          icon: 'none'
        })
      }
    },
    
    deleteComment(item) {
      uni.showModal({
        title: '提示',
        content: '确定删除该评价吗？',
        success: async (res) => {
          if (res.confirm) {
            const user = uni.getStorageSync('user') || {}
            try {
              const result = await this.$request.delete(`/comment/delete/${item.id}?userId=${user.id}`)
              if (result.code === '200') {
                uni.showToast({
                  title: '删除成功',
                  icon: 'success'
                })
                this.loadComments()
              } else {
                uni.showToast({
                  title: result.msg || '删除失败',
                  icon: 'none'
                })
              }
            } catch (e) {
              console.error('删除失败:', e)
              uni.showToast({
                title: '删除失败',
                icon: 'none'
              })
            }
          }
        }
      })
    }
  }
}
</script>

<style scoped>
.my-comment-container {
  min-height: 100vh;
  background: #f5f5f5;
  padding: 20rpx;
}

.comment-list {
  
}

.comment-item {
  background: #fff;
  border-radius: 12rpx;
  padding: 20rpx;
  margin-bottom: 20rpx;
}

.goods-info {
  display: flex;
  align-items: center;
  margin-bottom: 15rpx;
}

.goods-img {
  width: 100rpx;
  height: 100rpx;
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

.rating-row {
  
}

.comment-content {
  font-size: 28rpx;
  color: #333;
  line-height: 1.6;
  margin-bottom: 15rpx;
}

.comment-images {
  display: flex;
  flex-wrap: wrap;
  gap: 10rpx;
  margin-bottom: 15rpx;
}

.comment-img {
  width: 140rpx;
  height: 140rpx;
  border-radius: 8rpx;
}

.append-list {
  background: #f8f8f8;
  padding: 15rpx;
  border-radius: 8rpx;
  margin-bottom: 15rpx;
}

.append-item {
  
}

.append-header {
  display: flex;
  align-items: center;
  margin-bottom: 10rpx;
}

.append-tag {
  background: #ff9500;
  color: #fff;
  font-size: 22rpx;
  padding: 4rpx 12rpx;
  border-radius: 4rpx;
  margin-right: 15rpx;
}

.append-time {
  font-size: 22rpx;
  color: #999;
}

.append-content {
  font-size: 26rpx;
  color: #666;
  line-height: 1.5;
}

.admin-reply {
  background: #f0f9eb;
  padding: 15rpx;
  border-radius: 8rpx;
  margin-bottom: 15rpx;
}

.reply-header {
  margin-bottom: 10rpx;
}

.reply-tag {
  background: #67c23a;
  color: #fff;
  font-size: 22rpx;
  padding: 4rpx 12rpx;
  border-radius: 4rpx;
}

.reply-content {
  font-size: 26rpx;
  color: #666;
  line-height: 1.5;
}

.comment-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 15rpx;
  border-top: 1rpx solid #f5f5f5;
}

.comment-time {
  font-size: 24rpx;
  color: #999;
}

.action-btns {
  display: flex;
  gap: 20rpx;
}

.action-btn {
  font-size: 24rpx;
  color: #666;
  padding: 8rpx 20rpx;
  background: #f5f5f5;
  border-radius: 20rpx;
}

.action-btn.delete {
  color: #ff6b6b;
}

.empty-comment {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100rpx 0;
}

.empty-img {
  width: 200rpx;
  height: 200rpx;
  opacity: 0.5;
  margin-bottom: 20rpx;
}

.empty-comment text {
  color: #999;
  font-size: 28rpx;
}

.append-popup {
  padding: 30rpx;
}

.popup-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}

.popup-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}

.popup-close {
  font-size: 40rpx;
  color: #999;
}

.append-input {
  width: 100%;
  height: 200rpx;
  padding: 20rpx;
  background: #f8f8f8;
  border-radius: 8rpx;
  font-size: 28rpx;
  margin-bottom: 20rpx;
}

.popup-btns {
  display: flex;
  gap: 20rpx;
}

.cancel-btn,
.confirm-btn {
  flex: 1;
  height: 80rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 40rpx;
  font-size: 28rpx;
}

.cancel-btn {
  background: #f5f5f5;
  color: #666;
}

.confirm-btn {
  background: linear-gradient(to right, #39bf23, #2aa515);
  color: #fff;
}
</style>
