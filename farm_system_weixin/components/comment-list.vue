<template>
  <view class="comment-container">
    <view class="comment-stats" v-if="stats.count > 0">
      <view class="stats-left">
        <text class="avg-rating">{{ stats.avgRating }}</text>
        <view class="stars">
          <uni-rate :value="stats.avgRating" :size="16" readonly />
        </view>
        <text class="comment-count">{{ stats.count }}条评价</text>
      </view>
    </view>

    <view class="comment-list" v-if="commentList.length > 0">
      <view class="comment-item" v-for="item in commentList" :key="item.id">
        <view class="comment-header">
          <image 
            class="user-avatar" 
            :src="item.isAnonymous ? '/static/images/default-avatar.png' : getUserAvatar(item.userAvatar)" 
            mode="aspectFill"
          />
          <view class="user-info">
            <text class="user-name">{{ item.isAnonymous ? '匿名用户' : item.userName }}</text>
            <view class="rating-row">
              <uni-rate :value="item.rating" :size="12" readonly />
            </view>
          </view>
          <text class="comment-time">{{ formatTime(item.createTime) }}</text>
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
            <text class="reply-time">{{ formatTime(item.adminReplyTime) }}</text>
          </view>
          <text class="reply-content">{{ item.adminReply }}</text>
        </view>
      </view>
    </view>

    <view class="empty-comment" v-else>
      <text>暂无评价</text>
    </view>
  </view>
</template>

<script>
export default {
  name: 'CommentList',
  props: {
    goodsId: {
      type: Number,
      required: true
    }
  },
  data() {
    return {
      commentList: [],
      stats: {
        count: 0,
        avgRating: 5.0
      }
    }
  },
  mounted() {
    this.loadComments()
  },
  methods: {
    async loadComments() {
      try {
        const res = await this.$request.get(`/comment/selectByGoodsId/${this.goodsId}`)
        if (res.code === '200') {
          this.commentList = res.data || []
        }
        
        const statsRes = await this.$request.get(`/comment/stats/${this.goodsId}`)
        if (statsRes.code === '200') {
          this.stats = statsRes.data
        }
      } catch (e) {
        console.error('加载评论失败:', e)
      }
    },
    
    getUserAvatar(avatar) {
      if (!avatar) return '/static/images/default-avatar.png'
      if (avatar.startsWith('http')) return avatar
      return `http://192.168.88.1:9090/files/preview/${avatar}`
    },
    
    getImageUrl(img) {
      if (!img) return ''
      if (img.startsWith('http')) return img
      return `http://192.168.88.1:9090/files/preview/${img}`
    },
    
    formatTime(time) {
      if (!time) return ''
      const date = new Date(time)
      const now = new Date()
      const diff = now - date
      
      if (diff < 60000) return '刚刚'
      if (diff < 3600000) return Math.floor(diff / 60000) + '分钟前'
      if (diff < 86400000) return Math.floor(diff / 3600000) + '小时前'
      if (diff < 2592000000) return Math.floor(diff / 86400000) + '天前'
      
      return `${date.getMonth() + 1}-${date.getDate()}`
    },
    
    previewImage(images, index) {
      const urls = images.split(',').map(img => this.getImageUrl(img))
      uni.previewImage({
        urls: urls,
        current: index
      })
    }
  }
}
</script>

<style scoped>
.comment-container {
  padding: 20rpx;
  background: #fff;
}

.comment-stats {
  display: flex;
  align-items: center;
  padding: 20rpx 0;
  border-bottom: 1rpx solid #eee;
  margin-bottom: 20rpx;
}

.stats-left {
  display: flex;
  align-items: center;
}

.avg-rating {
  font-size: 48rpx;
  font-weight: bold;
  color: #ff6b6b;
  margin-right: 20rpx;
}

.stars {
  margin-right: 20rpx;
}

.comment-count {
  color: #999;
  font-size: 24rpx;
}

.comment-list {
  
}

.comment-item {
  padding: 20rpx 0;
  border-bottom: 1rpx solid #f5f5f5;
}

.comment-header {
  display: flex;
  align-items: center;
  margin-bottom: 15rpx;
}

.user-avatar {
  width: 70rpx;
  height: 70rpx;
  border-radius: 50%;
  margin-right: 20rpx;
}

.user-info {
  flex: 1;
}

.user-name {
  font-size: 28rpx;
  color: #333;
  margin-bottom: 5rpx;
}

.rating-row {
  
}

.comment-time {
  font-size: 24rpx;
  color: #999;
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
  width: 160rpx;
  height: 160rpx;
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
}

.reply-header {
  display: flex;
  align-items: center;
  margin-bottom: 10rpx;
}

.reply-tag {
  background: #67c23a;
  color: #fff;
  font-size: 22rpx;
  padding: 4rpx 12rpx;
  border-radius: 4rpx;
  margin-right: 15rpx;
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

.empty-comment {
  text-align: center;
  padding: 60rpx 0;
  color: #999;
}
</style>
