<template>
  <view class="my-comment-container">
    <!-- 总体评分 -->
    <view class="overall-rating" v-if="goodsId">
      <view class="rating-header">
        <text class="rating-score">{{ overallRating }}</text>
        <text class="rating-max">/5</text>
      </view>
      <uni-rate :value="Math.round(overallRating)" :size="24" readonly />
      <text class="rating-count">{{ commentList.length }}条评价</text>
      
      <!-- 评分分布 -->
      <view class="rating-distribution">
        <view class="rating-item" v-for="(item, index) in ratingDistribution" :key="index">
          <text class="rating-label">{{ 5 - index }}星</text>
          <view class="rating-bar">
            <view class="rating-progress" :style="{ width: item.percentage + '%' }"></view>
          </view>
          <text class="rating-value">{{ item.count }}</text>
        </view>
      </view>
      
      <!-- 评价分类 -->
    <view class="comment-tabs">
      <text 
        class="tab-item" 
        :class="{ active: activeTab === 'all' }" 
        @click="loadCommentsByType('all')"
      >
        全部({{ commentList.length }})
      </text>
      <text 
        class="tab-item" 
        :class="{ active: activeTab === 'image' }" 
        @click="loadCommentsByType('image')"
      >
        有图({{ imageCount }})
      </text>
      <text 
        class="tab-item" 
        :class="{ active: activeTab === 'positive' }" 
        @click="loadCommentsByType('positive')"
      >
        好评({{ positiveCount }})
      </text>
      <text 
        class="tab-item" 
        :class="{ active: activeTab === 'negative' }" 
        @click="loadCommentsByType('negative')"
      >
        差评({{ negativeCount }})
      </text>
    </view>
    </view>

    <!-- 评价列表 -->
    <view class="comment-list" v-if="filteredComments.length > 0">
      <view class="comment-item" v-for="item in filteredComments" :key="item.id">
        <!-- 用户信息 -->
        <view class="user-info">
          <image class="user-avatar" :src="getAvatarUrl(item.userId)" mode="aspectFill" />
          <text class="user-name">{{ item.userName }}</text>
          <uni-rate :value="item.rating" :size="16" readonly />
          <text class="comment-time">{{ formatTime(item.createTime) }}</text>
        </view>
        
        <!-- 评价内容 -->
        <text class="comment-content">{{ item.content }}</text>

        <!-- 追评 -->
        <view class="append-list" v-if="item.appendList && item.appendList.length > 0">
          <view class="append-item" v-for="append in item.appendList" :key="append.id">
            <view class="append-header">
              <text class="append-tag">追评</text>
              <text class="append-time">{{ formatTime(append.createTime) }}</text>
            </view>
            <text class="append-content">{{ append.content }}</text>
          </view>
        </view>

        <!-- 商家回复 -->
        <view class="merchant-reply" v-if="item.merchantReply">
          <view class="reply-header">
            <text class="reply-tag merchant">商家回复</text>
          </view>
          <text class="reply-content">{{ item.merchantReply }}</text>
        </view>

        <!-- 用户回复 -->
        <view class="user-reply-list" v-if="item.replyList && item.replyList.length > 0">
          <view class="user-reply-item" v-for="reply in item.replyList" :key="reply.id">
            <view class="reply-header">
              <text class="reply-user">{{ reply.userName }}</text>
              <text class="reply-time">{{ formatTime(reply.createTime) }}</text>
            </view>
            <text class="reply-content">{{ reply.content }}</text>
          </view>
        </view>

        <!-- 评价图片 -->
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
        
        <!-- 操作按钮 -->
        <view class="comment-actions">
          <view class="action-item" @click="likeComment(item.id)">
            <uni-icons :type="item.isLiked ? 'star-filled' : 'star'" size="24" :color="item.isLiked ? '#ff9500' : '#999'" />
            <text class="action-text">{{ item.likeCount || 0 }}</text>
          </view>
          <view class="action-item" @click="showReplyInput(item)">
            <uni-icons type="chatbubble" size="24" color="#999" />
            <text class="action-text">{{ item.commentCount || 0 }}</text>
          </view>
        </view>

        <!-- 操作按钮 -->
        <view class="action-btns" v-if="!goodsId">
          <text class="action-btn" @click="showAppendInput(item)" v-if="item.status !== 'deleted'">追评</text>
          <text class="action-btn delete" @click="deleteComment(item)" v-if="item.status !== 'deleted'">删除</text>
        </view>
      </view>
    </view>

    <view class="empty-comment" v-else>
      <image src="/static/images/default-avatar.png" class="empty-img" />
      <text>{{ goodsId ? '暂无评价' : '暂无评价记录' }}</text>
    </view>

    <!-- 加载更多 -->
    <view class="load-more" v-if="filteredComments.length > 0" @click="loadMore">
      <text>加载更多评价</text>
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
          <view class="confirm-btn" @click="currentComment && currentComment.isReply ? submitReply() : submitAppend()">
            {{ currentComment && currentComment.isReply ? '提交回复' : '提交追评' }}
          </view>
        </view>
      </view>
    </uni-popup>
  </view>
</template>

<script>
	import BASE_URL from '../../utils/config.js'
	import { getImageUrl, getAvatarUrl } from '../../utils/image.js'

	export default {
  data() {
    return {
      commentList: [],
      currentComment: null,
      appendContent: '',
      goodsId: '',
      activeTab: 'all',
      overallRating: 0,
      ratingDistribution: [
        { count: 0, percentage: 0 },
        { count: 0, percentage: 0 },
        { count: 0, percentage: 0 },
        { count: 0, percentage: 0 },
        { count: 0, percentage: 0 }
      ]
    }
  },
  onLoad(options) {
    if (options.goodsId) {
      this.goodsId = options.goodsId
      // 设置页面标题为商品评价
      uni.setNavigationBarTitle({
        title: '商品评价'
      })
    } else {
      // 设置页面标题为我的评价
      uni.setNavigationBarTitle({
        title: '我的评价'
      })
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
  computed: {
    // 过滤后的评价列表
    filteredComments() {
      let comments = [...this.commentList]
      
      switch (this.activeTab) {
        case 'image':
          comments = comments.filter(item => item.images && item.images.length > 0)
          break
        case 'positive':
          comments = comments.filter(item => item.rating >= 4)
          break
        case 'negative':
          comments = comments.filter(item => item.rating <= 2)
          break
        default:
          break
      }
      
      return comments
    },
    
    // 有图评价数量
    imageCount() {
      return this.commentList.filter(item => item.images && item.images.length > 0).length
    },
    
    // 好评数量
    positiveCount() {
      return this.commentList.filter(item => item.rating >= 4).length
    },
    
    // 差评数量
    negativeCount() {
      return this.commentList.filter(item => item.rating <= 2).length
    }
  },
  
  methods: {
    async loadComments() {
      if (this.goodsId) {
        // 加载特定商品的所有评价
        const user = uni.getStorageSync('user') || {}
        try {
          const res = await this.$request.get(`/comment/selectByGoodsId/${this.goodsId}`, {
            params: {
              userId: user.id
            }
          })
          if (res.code === '200') {
            this.commentList = res.data || []
            this.calculateRating()
          }
        } catch (e) {
          console.error('加载商品评价失败:', e)
        }
      } else {
        // 加载用户的所有评价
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
      }
    },
    
    // 计算总体评分和评分分布
    calculateRating() {
      if (this.commentList.length === 0) {
        this.overallRating = 0
        this.ratingDistribution = [
          { count: 0, percentage: 0 },
          { count: 0, percentage: 0 },
          { count: 0, percentage: 0 },
          { count: 0, percentage: 0 },
          { count: 0, percentage: 0 }
        ]
        return
      }
      
      // 计算总体评分
      const totalRating = this.commentList.reduce((sum, item) => sum + (item.rating || 0), 0)
      this.overallRating = (totalRating / this.commentList.length).toFixed(1)
      
      // 计算评分分布
      const distribution = [0, 0, 0, 0, 0]
      this.commentList.forEach(item => {
        const rating = item.rating || 0
        if (rating >= 1 && rating <= 5) {
          distribution[5 - rating]++
        }
      })
      
      this.ratingDistribution = distribution.map((count, index) => ({
        count,
        percentage: ((count / this.commentList.length) * 100).toFixed(0)
      }))
    },
    
    // 根据类型加载评价
    async loadCommentsByType(type) {
      this.activeTab = type
      
      if (!this.goodsId) return
      
      const user = uni.getStorageSync('user') || {}
      try {
        const res = await this.$request.get(`/comment/selectByGoodsId/${this.goodsId}`, {
          params: { 
            type,
            userId: user.id
          }
        })
        
        if (res.code === '200') {
          this.commentList = res.data || []
          this.calculateRating()
        }
      } catch (e) {
        console.error('加载评价失败:', e)
      }
    },
    
    getAvatarUrl,
    
    // 加购商品
    addToCart(goodsId) {
      uni.showToast({
        title: '已加入购物车',
        icon: 'success'
      })
      // 实际项目中应该调用添加到购物车的API
    },
    
    // 加载更多评价
    loadMore() {
      // 实际项目中应该实现分页加载
      uni.showToast({
        title: '已加载全部评价',
        icon: 'none'
      })
    },
    
    // 点赞评论
    async likeComment(commentId) {
      try {
        const user = uni.getStorageSync('user') || {}
        if (!user.id) {
          uni.showToast({
            title: '请先登录',
            icon: 'none'
          })
          return
        }
        
        const res = await this.$request.post('/comment/toggleLike', {
          commentId,
          userId: user.id
        })
        
        if (res.code === '200') {
          // 更新本地评论数据
          const comment = this.commentList.find(item => item.id === commentId)
          if (comment) {
            comment.isLiked = !comment.isLiked
            comment.likeCount = comment.isLiked ? (comment.likeCount || 0) + 1 : (comment.likeCount || 1) - 1
            uni.showToast({
              title: comment && comment.isLiked ? '点赞成功' : '取消点赞',
              icon: 'success'
            })
          } else {
            uni.showToast({
              title: res.msg || '操作失败',
              icon: 'none'
            })
          }
        } else {
          uni.showToast({
            title: res.msg || '操作失败',
            icon: 'none'
          })
        }
      } catch (e) {
        console.error('点赞失败:', e)
        uni.showToast({
          title: '点赞失败',
          icon: 'none'
        })
      }
    },
    
    // 显示回复输入框
    showReplyInput(item) {
      this.currentComment = { ...item, isReply: true }
      this.appendContent = ''
      this.$refs.appendPopup.open()
    },
    
    // 提交回复
    async submitReply() {
      if (!this.appendContent.trim()) {
        uni.showToast({
          title: '请输入回复内容',
          icon: 'none'
        })
        return
      }
      
      const user = uni.getStorageSync('user') || {}
      
      try {
        const res = await this.$request.post('/comment/reply', {
          parentId: this.currentComment.id,
          userId: user.id,
          content: this.appendContent.trim(),
          goodsId: this.currentComment.goodsId,
          rating: this.currentComment.rating
        })
        
        if (res.code === '200') {
          uni.showToast({
            title: '回复成功',
            icon: 'success'
          })
          this.closeAppendPopup()
          this.loadComments()
        } else {
          uni.showToast({
            title: res.msg || '回复失败',
            icon: 'none'
          })
        }
      } catch (e) {
        console.error('回复失败:', e)
        uni.showToast({
          title: '回复失败',
          icon: 'none'
        })
      }
    },
    
    getImageUrl,
    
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
}

/* 总体评分 */
.overall-rating {
  background: #fff;
  padding: 30rpx;
  margin-bottom: 20rpx;
}

.rating-header {
  display: flex;
  align-items: baseline;
  margin-bottom: 15rpx;
}

.rating-score {
  font-size: 60rpx;
  font-weight: bold;
  color: #ff9500;
  margin-right: 10rpx;
}

.rating-max {
  font-size: 28rpx;
  color: #999;
}

.rating-count {
  font-size: 24rpx;
  color: #999;
  margin-top: 10rpx;
  margin-bottom: 20rpx;
}

/* 评分分布 */
.rating-distribution {
  margin-bottom: 30rpx;
}

.rating-item {
  display: flex;
  align-items: center;
  margin-bottom: 15rpx;
}

.rating-label {
  width: 50rpx;
  font-size: 24rpx;
  color: #666;
}

.rating-bar {
  flex: 1;
  height: 10rpx;
  background: #f5f5f5;
  border-radius: 5rpx;
  margin: 0 15rpx;
  overflow: hidden;
}

.rating-progress {
  height: 100%;
  background: linear-gradient(to right, #ffd700, #ff9500);
  border-radius: 5rpx;
}

.rating-value {
  width: 50rpx;
  font-size: 24rpx;
  color: #999;
  text-align: right;
}

/* 评价分类标签 */
.comment-tabs {
  display: flex;
  border-top: 1rpx solid #f5f5f5;
  padding-top: 20rpx;
}

.tab-item {
  flex: 1;
  font-size: 24rpx;
  color: #666;
  text-align: center;
  padding: 10rpx 0;
  position: relative;
}

.tab-item.active {
  color: #ff9500;
  font-weight: bold;
}

.tab-item.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 40rpx;
  height: 4rpx;
  background: #ff9500;
  border-radius: 2rpx;
}

/* 评价列表 */
.comment-list {
  padding: 20rpx;
}

.comment-item {
  background: #fff;
  border-radius: 12rpx;
  padding: 20rpx;
  margin-bottom: 20rpx;
}

/* 用户信息 */
.user-info {
  display: flex;
  align-items: center;
  margin-bottom: 15rpx;
}

.user-avatar {
  width: 60rpx;
  height: 60rpx;
  border-radius: 50%;
  margin-right: 15rpx;
}

.user-name {
  font-size: 26rpx;
  color: #333;
  font-weight: bold;
  margin-right: 20rpx;
  flex: 1;
}

.comment-time {
  font-size: 22rpx;
  color: #999;
}

/* 评价内容 */
.comment-content {
  font-size: 28rpx;
  color: #333;
  line-height: 1.6;
  margin-bottom: 15rpx;
}

/* 评价图片 */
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

/* 追评 */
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

/* 商家回复 */
.merchant-reply {
  background: #f0f9eb;
  padding: 15rpx;
  border-radius: 8rpx;
  margin-bottom: 15rpx;
}

/* 平台回复 */
.admin-reply {
  background: #fdf6ec;
  padding: 15rpx;
  border-radius: 8rpx;
  margin-bottom: 15rpx;
}

.reply-tag {
  font-size: 22rpx;
  padding: 4rpx 12rpx;
  border-radius: 4rpx;
  font-weight: 600;
}

.reply-tag.merchant {
  background: #67c23a;
  color: white;
}

.reply-tag.admin {
  background: #e6a23c;
  color: white;
}

/* 用户回复 */
.user-reply-list {
  background: #f8f8f8;
  padding: 15rpx;
  border-radius: 8rpx;
  margin-bottom: 15rpx;
}

.user-reply-item {
  margin-bottom: 15rpx;
}

.user-reply-item:last-child {
  margin-bottom: 0;
}

.reply-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10rpx;
}

.reply-tag {
  background: #67c23a;
  color: #fff;
  font-size: 22rpx;
  padding: 4rpx 12rpx;
  border-radius: 4rpx;
}

.reply-user {
  font-size: 24rpx;
  font-weight: bold;
  color: #333;
}

.reply-time {
  font-size: 22rpx;
  color: #999;
}

.reply-content {
  font-size: 26rpx;
  color: #666;
  line-height: 1.5;
}

/* 商品信息 */
.product-info {
  display: flex;
  align-items: center;
  background: #f8f8f8;
  padding: 15rpx;
  border-radius: 8rpx;
  margin-bottom: 15rpx;
}

.product-image {
  width: 80rpx;
  height: 80rpx;
  border-radius: 8rpx;
  margin-right: 15rpx;
}

.product-details {
  flex: 1;
}

.product-name {
  font-size: 24rpx;
  color: #333;
  margin-bottom: 5rpx;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.product-price {
  font-size: 24rpx;
  color: #ff6b6b;
  font-weight: bold;
}

.add-to-cart {
  font-size: 24rpx;
  color: #ff9500;
  padding: 8rpx 20rpx;
  border: 1rpx solid #ff9500;
  border-radius: 20rpx;
}

/* 评论操作 */
.comment-actions {
  display: flex;
  gap: 40rpx;
  padding-top: 15rpx;
  border-top: 1rpx solid #f5f5f5;
}

.action-item {
  display: flex;
  align-items: center;
  gap: 8rpx;
  font-size: 24rpx;
  color: #999;
}

.action-text {
  font-size: 22rpx;
}

/* 操作按钮 */
.action-btns {
  display: flex;
  gap: 20rpx;
  justify-content: flex-end;
  padding-top: 15rpx;
  border-top: 1rpx solid #f5f5f5;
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

/* 加载更多 */
.load-more {
  text-align: center;
  padding: 30rpx 0;
  color: #999;
  font-size: 24rpx;
}

/* 空评*/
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

/* 追评弹窗 */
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
