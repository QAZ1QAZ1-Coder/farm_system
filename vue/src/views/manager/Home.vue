<template>
  <div class="app-container">
    <main class="main-container">
      <section class="banner-section">
        <div class="carousel-container">
          <div class="carousel-slides" :style="{ transform: `translateX(-${currentSlide * 100}%)` }">
            <div class="carousel-slide" v-for="(slide, index) in bannerSlides" :key="'banner-' + index">
              <img :alt="slide.title" class="banner-img" :src="slide.image" />
              <div class="banner-overlay"></div>
              <div class="banner-content">
                <div class="banner-tags">
                  <span v-for="(tag, i) in slide.tags" :key="i" :class="['tag', tag.type]">{{ tag.text }}</span>
                </div>
                <h1 class="banner-title">{{ slide.title }}</h1>
                <p class="banner-desc">{{ slide.desc }}</p>
                <button class="banner-btn" @click="goToBuy">{{ slide.btnText }}</button>
              </div>
            </div>
          </div>
          <button class="carousel-arrow left" @click="prevSlide">
            <span class="material-symbols-outlined">chevron_left</span>
          </button>
          <button class="carousel-arrow right" @click="nextSlide">
            <span class="material-symbols-outlined">chevron_right</span>
          </button>
          <div class="carousel-dots">
            <span v-for="(slide, index) in bannerSlides" :key="'dot-' + index"
                  :class="['dot', { active: currentSlide === index }]"
                  @click="goToSlide(index)"></span>
          </div>
        </div>
      </section>

      <section class="category-grid">
        <div class="category-item" v-for="cat in categoryList" :key="cat.id" @click="goToBuyWithCategory(cat)">
          <div class="category-icon"><span class="material-symbols-outlined">{{ cat.icon }}</span></div>
          <span class="category-name">{{ cat.name }}</span>
        </div>
      </section>

      <section class="limited-section">
        <div class="section-header">
          <div class="header-left">
            <h2 class="section-title">限时特惠</h2>
            <div class="countdown-badge">
              <span class="countdown-label">距结束</span>
              <span class="countdown-time">{{ countdown }}</span>
            </div>
          </div>
          <a href="/buy" class="view-all">查看全部 ›</a>
        </div>
        <div class="promo-grid">
          <div class="promo-card" v-for="product in data.flashProducts" :key="product.id" @click="goToProductDetail(product.id)">
            <div class="promo-img-wrapper">
              <img class="promo-img" :alt="product.name" :src="getImageUrl(product.img)" />
              <div class="promo-badge">{{ getDiscountTag(product.price, product.originalPrice || (product.price * 1.5)) }}</div>
            </div>
            <div class="promo-info">
              <h3 class="promo-title">{{ product.name }}</h3>
              <p class="promo-sub">{{ product.descr || '优质农产品，新鲜直达' }}</p>
              <div class="promo-price">
                <span class="current-price">¥{{ product.price }}</span>
                <span class="old-price">¥{{ product.originalPrice || (product.price * 1.5).toFixed(1) }}</span>
              </div>
            </div>
          </div>
          <div v-if="data.flashProducts.length === 0" class="no-data-hint">暂无秒杀商品</div>
        </div>
      </section>

      <section class="recommend-section">
        <div class="section-header between">
          <h2 class="section-title">今日推荐</h2>
          <div class="filter-tabs">
            <span class="filter-tab" :class="{ active: activeFilter === 'all' }" @click="activeFilter = 'all'">精选全部</span>
            <span class="filter-tab" :class="{ active: activeFilter === 'new' }" @click="activeFilter = 'new'">新品上市</span>
            <span class="filter-tab" :class="{ active: activeFilter === 'hot' }" @click="activeFilter = 'hot'">热销排行</span>
          </div>
        </div>
        <div class="product-grid">
          <div class="product-card" v-for="product in filteredProducts" :key="product.id" @click="goToProductDetail(product.id)">
            <div class="product-img-wrapper">
              <img class="product-img" :alt="product.name" :src="getImageUrl(product.img)" />
              <div class="product-badge">{{ product.specials || '有机认证' }}</div>
            </div>
            <div class="product-info">
              <span class="product-origin">{{ product.origin || '产地优选' }}</span>
              <h3 class="product-name">{{ product.name }}</h3>
              <p class="product-desc">{{ product.descr || '优质农产品，新鲜直达' }}</p>
              <div class="sales-info">月售 {{ product.sold || 0 }}</div>
              <div class="price-action">
                <div>
                  <span class="product-price">¥{{ product.price }}</span>
                  <span class="product-old-price">¥{{ (product.price * 1.25).toFixed(1) }}</span>
                </div>
                <button class="add-cart-btn" @click="(e) => { e.stopPropagation(); addToCartQuick(product); }">
                  <span class="material-symbols-outlined">add_shopping_cart</span>
                </button>
              </div>
            </div>
          </div>
          <div v-if="filteredProducts.length === 0" class="no-data-hint">暂无推荐商品</div>
        </div>
      </section>

      <!-- 加载骨架屏 -->
      <section v-if="data.loading" class="skeleton-section">
        <div class="skeleton-header">
          <div class="skeleton-title-line"></div>
          <div class="skeleton-tabs-line">
            <div class="skeleton-tab"></div>
            <div class="skeleton-tab"></div>
            <div class="skeleton-tab"></div>
          </div>
        </div>
        <div class="skeleton-grid">
          <div class="skeleton-card" v-for="i in 8" :key="i">
            <div class="skeleton-image"></div>
            <div class="skeleton-info">
              <div class="skeleton-line skeleton-title"></div>
              <div class="skeleton-line skeleton-desc"></div>
              <div class="skeleton-footer">
                <div class="skeleton-price"></div>
                <div class="skeleton-sold"></div>
              </div>
            </div>
          </div>
        </div>
      </section>

      <section class="advantages-grid">
        <div class="advantage-item">
          <div class="advantage-icon"><span class="material-symbols-outlined">speed</span></div>
          <div>
            <h4 class="advantage-title">新鲜直达</h4>
            <p class="advantage-desc">产地直发 极速配送</p>
          </div>
        </div>
        <div class="advantage-item">
          <div class="advantage-icon"><span class="material-symbols-outlined">agriculture</span></div>
          <div>
            <h4 class="advantage-title">农场直供</h4>
            <p class="advantage-desc">溯源直采 减去中间商</p>
          </div>
        </div>
        <div class="advantage-item">
          <div class="advantage-icon"><span class="material-symbols-outlined">verified_user</span></div>
          <div>
            <h4 class="advantage-title">品质保障</h4>
            <p class="advantage-desc">严格质检 坏损包赔</p>
          </div>
        </div>
        <div class="advantage-item">
          <div class="advantage-icon"><span class="material-symbols-outlined">local_shipping</span></div>
          <div>
            <h4 class="advantage-title">全国配送</h4>
            <p class="advantage-desc">冷链运输 鲜活到家</p>
          </div>
        </div>
      </section>
    </main>

    <footer class="footer">
      <div class="footer-container">
        <div class="footer-col">
          <span class="footer-logo">禾作计划</span>
          <p class="footer-about">禾作计划 - 让新鲜变得简单。我们致力于连接优质农场与千万家庭，提供高品质、可溯源的新鲜食材。</p>
        </div>
        <div class="footer-col">
          <h4 class="footer-title">快速链接</h4>
          <ul class="footer-links">
            <li><a href="#">关于我们</a></li>
            <li><a href="#">联系方式</a></li>
            <li><a href="#">帮助中心</a></li>
          </ul>
        </div>
        <div class="footer-col">
          <h4 class="footer-title">服务政策</h4>
          <ul class="footer-links">
            <li><a href="#">配送说明</a></li>
            <li><a href="#">隐私政策</a></li>
            <li><a href="#">售后服务</a></li>
          </ul>
        </div>
        <div class="footer-col">
          <h4 class="footer-title">关注我们</h4>
          <div class="social-icons">
            <button class="social-btn"><span class="material-symbols-outlined">rss_feed</span></button>
            <button class="social-btn"><span class="material-symbols-outlined">mail</span></button>
            <button class="social-btn"><span class="material-symbols-outlined">call</span></button>
          </div>
        </div>
      </div>
      <div class="footer-bottom">
        <p>© 2024 禾作计划 (Hezuo Jihua). All rights reserved. Providing fresh farm-to-table produce nationwide.</p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { reactive, onMounted, ref, computed, onUnmounted } from "vue";
import { useRouter } from "vue-router";
import request from "@/utils/request";
import { ElMessage } from "element-plus";
import { getImageUrl } from '@/utils/image';

const router = useRouter();
const countdown = ref('02:14:55');
let countdownTimer = null;
const activeFilter = ref('all');
const currentSlide = ref(0);
let slideInterval = null;

const bannerSlides = [
  {
    image: 'https://lh3.googleusercontent.com/aida-public/AB6AXuDk8OTThmwi5FyCEGBToCltZjm0dq2PlWYkpFPboN9DC6Z-J4OATLJzAynyhb_5utdL00lrey-zickLzq2ht05tS37XU4bDSaM2872rTbUuOSpyQ09JrV_xZf40tvVjkpJ0QELZ6IwYOYIbhJEgkyhRzyIOXi3-gyU9b9WlnMa8ONiI2WYsPUauH046382Q5ysS_SD15SmTvPBDwBJCYC4MeN4SGTBWq9X0SRzXmF43Ng3bFEeNIc_O4JlFQsVLOpq1rYSdZwNPuZxw',
    title: '产地直达，新鲜每一刻',
    desc: '加入禾作计划，享首单 8 折优惠，把大自然的馈赠带回家。',
    btnText: '立即购买',
    tags: [{ text: '今日特惠', type: 'hot' }, { text: '新人优惠', type: 'new' }]
  },
  {
    image: 'https://preview.qiantucdn.com/auto_machine/20240617/8082b869-6407-4982-8244-5388e2b20681.jpg!qt_h320_webp',
    title: '新鲜蔬果，每日直达',
    desc: '精选当季有机农产品，从农场到餐桌仅需24小时。',
    btnText: '立即选购',
    tags: [{ text: '限时抢购', type: 'hot' }]
  },
  {
    image: 'https://images.unsplash.com/photo-1464226184884-fa280b87c399?w=1200&q=80',
    title: '助农扶贫，共建美好乡村',
    desc: '每一份购买都是对农民的支持，让优质农产品走出大山。',
    btnText: '了解更多',
    tags: [{ text: '公益助农', type: 'new' }]
  }
];

const nextSlide = () => {
  currentSlide.value = (currentSlide.value + 1) % bannerSlides.length;
};

const prevSlide = () => {
  currentSlide.value = (currentSlide.value - 1 + bannerSlides.length) % bannerSlides.length;
};

const goToSlide = (index) => {
  currentSlide.value = index;
};

const startAutoSlide = () => {
  slideInterval = setInterval(() => {
    nextSlide();
  }, 5000);
};

const stopAutoSlide = () => {
  if (slideInterval) {
    clearInterval(slideInterval);
    slideInterval = null;
  }
};

const categoryList = ref([])

const loadCategories = async () => {
  try {
    const res = await request.get('/api/category/selectAll')
    if (res.code === '200' && res.data) {
      categoryList.value = res.data.map(cat => ({
        id: cat.id,
        name: cat.name,
        icon: getCategoryIcon(cat.name)
      }))
    }
  } catch (error) {
    console.error('加载分类失败:', error)
  }
}

const getCategoryIcon = (name) => {
  const iconMap = {
    '蔬菜': 'eco',
    '水果': 'nutrition',
    '肉': 'egg',
    '禽': 'egg',
    '蛋': 'egg',
    '水产': 'set_meal',
    '海鲜': 'set_meal',
    '粮油': 'bakery_dining',
    '调味': 'bakery_dining',
    '菌菇': 'agriculture',
    '农副产品': 'agriculture',
    '豆制品': 'bakery_dining'
  }
  
  for (const key in iconMap) {
    if (name.includes(key)) {
      return iconMap[key]
    }
  }
  return 'agriculture'
}

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  noticeList: [],
  featuredProducts: [],
  flashProducts: [],
  newProducts: [],
  hotProducts: [],
  flashProductIds: [],
  loading: true
})

const initCountdown = () => {
  let seconds = 8095;
  countdownTimer = setInterval(() => {
    seconds--;
    if (seconds < 0) seconds = 15 * 60 * 60;
    const hours = Math.floor(seconds / 3600);
    const minutes = Math.floor((seconds % 3600) / 60);
    const remainingSeconds = seconds % 60;
    countdown.value = `${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${remainingSeconds.toString().padStart(2, '0')}`;
  }, 1000);
};

const getDiscountTag = (price, originalPrice) => {
  const discount = (price / originalPrice * 10).toFixed(1);
  if (discount >= 6 && discount < 7) return `${discount}折`;
  if (discount >= 7 && discount < 9) return `${discount}折`;
  if (discount >= 9) return '特惠中';
  return '限时秒杀';
};

const filteredProducts = computed(() => {
  if (activeFilter.value === 'new') {
    return data.newProducts.slice(0, 10);
  } else if (activeFilter.value === 'hot') {
    return data.hotProducts.slice(0, 10);
  }
  return data.featuredProducts.slice(0, 10);
});

const loadUserInfo = async () => {
  try {
    const localUser = JSON.parse(localStorage.getItem('system-user') || '{}')
    const localMerchant = JSON.parse(localStorage.getItem('system-merchant') || '{}')

    if (localUser.id) {
      data.user = { ...localUser }
      return
    }

    if (localMerchant.id) {
      console.log('商家已登录，跳过获取用户信息')
      return
    }

    const res = await request.get('/api/user/currentUser')
    if (res.code === '200' && res.data) {
      const updatedUser = { ...res.data, token: localUser.token }
      data.user = updatedUser
      localStorage.setItem('system-user', JSON.stringify(updatedUser))
    }
  } catch (error) {
    console.error('获取用户信息异常:', error)
  }
}

const goToProductDetail = (productId) => {
  router.push(`/goodsDetail?id=${productId}`)
}

const goToCart = () => {
  router.push('/cart')
}

const goToLogin = () => {
  router.push('/login')
}

const goToBuy = () => {
  router.push('/buy')
}

const goToBuyWithCategory = (category) => {
  router.push({ path: '/buy', query: { categoryId: category.id, categoryName: category.name } });
}

const addToCartQuick = (goods) => {
  const user = JSON.parse(localStorage.getItem('system-user') || '{}');

  if (!user.id) {
    ElMessage.warning('请先登录');
    router.push('/login');
    return;
  }

  const cartData = {
    userId: user.id,
    goodsId: goods.id,
    num: 1,
    price: goods.price,
    addressId: 1
  };

  request.post('/api/cart/add', cartData).then(res => {
    if (res.code === '200') {
      ElMessage.success('已加入购物车');
    } else {
      ElMessage.error(res.msg || '加入购物车失败');
    }
  }).catch(err => {
    console.error('加入购物车失败:', err);
    ElMessage.error('加入购物车失败');
  });
}

const loadFlashProducts = () => {
  request.get('/api/goods/selectPage', {
    params: { pageNum: 1, pageSize: 5 }
  }).then(res => {
    if (res.code === '200' && res.data?.list) {
      data.flashProducts = res.data.list.map(product => ({
        ...product,
        originalPrice: (product.price * 1.5).toFixed(2)
      }));
      data.flashProductIds = res.data.list.map(p => p.id);
    } else {
      data.flashProducts = [];
      data.flashProductIds = [];
    }
    loadFeaturedProducts();
  }).catch(err => {
    console.error('获取秒杀商品异常:', err);
    data.flashProducts = [];
    data.flashProductIds = [];
    loadFeaturedProducts();
  })
}

const loadFeaturedProducts = () => {
  request.get('/api/goods/selectPage', {
    params: { pageNum: 1, pageSize: 10, sortField: 'sold', sortOrder: 'desc' }
  }).then(res => {
    if (res.code === '200' && res.data?.list) {
      const excludeIds = new Set(data.flashProductIds);
      let products = res.data.list.filter(p => !excludeIds.has(p.id));
      if (products.length < 10) {
        const needMore = 10 - products.length;
        request.get('/api/goods/selectPage', {
          params: { pageNum: 2, pageSize: needMore, sortField: 'sold', sortOrder: 'desc' }
        }).then(res2 => {
          if (res2.code === '200' && res2.data?.list) {
            const moreProducts = res2.data.list.filter(p => !excludeIds.has(p.id));
            products = [...products, ...moreProducts].slice(0, 10);
          }
          data.featuredProducts = products.map(product => ({ ...product, num: 0, total: 0 }));
          data.loading = false;
        });
      } else {
        products = products.slice(0, 10);
        data.featuredProducts = products.map(product => ({ ...product, num: 0, total: 0 }));
        data.loading = false;
      }
    } else {
      data.featuredProducts = [];
      data.loading = false;
    }
  }).catch(err => {
    console.error('获取精选商品异常:', err);
    data.featuredProducts = [];
    data.loading = false;
  })
}

const loadNewProducts = () => {
  request.get('/api/goods/selectPage', {
    params: { pageNum: 1, pageSize: 10, sortBy: 'newest' }
  }).then(res => {
    if (res.code === '200' && res.data?.list) {
      data.newProducts = res.data.list.slice(0, 10).map(product => ({ ...product, num: 0, total: 0 }));
    } else {
      data.newProducts = [];
    }
  }).catch(err => {
    console.error('获取新品上市异常:', err);
    data.newProducts = [];
  })
}

const loadHotProducts = () => {
  request.get('/api/goods/selectPage', {
    params: { pageNum: 1, pageSize: 10, sortBy: 'sales' }
  }).then(res => {
    if (res.code === '200' && res.data?.list) {
      data.hotProducts = res.data.list.slice(0, 10).map(product => ({ ...product, num: 0, total: 0 }));
    } else {
      data.hotProducts = [];
    }
  }).catch(err => {
    console.error('获取热销排行异常:', err);
    data.hotProducts = [];
  })
}

const loadNotices = () => {
  request.get('/api/notice/selectAll').then(res => {
    if (res.code === '200') {
      data.noticeList = res.data || [];
    }
  }).catch(err => {
    console.error('获取公告异常:', err);
  })
}

onMounted(async () => {
  initCountdown();
  startAutoSlide();
  await loadUserInfo();
  loadCategories();
  loadFlashProducts();
  loadNewProducts();
  loadHotProducts();
  loadNotices();
});

onUnmounted(() => {
  stopAutoSlide();
});
</script>

<style scoped>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.app-container {
  min-height: 100vh;
  background-color: #f8f9fa;
  color: #191c1d;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
}

.material-symbols-outlined {
  font-variation-settings: 'FILL' 0, 'wght' 400, 'GRAD' 0, 'opsz' 24;
  display: inline-block;
  line-height: 1;
}

.main-container {
  width: 100%;
  margin: 0 auto;
  padding: 2rem;
  display: flex;
  flex-direction: column;
  gap: 3rem;
}

.banner-section {
  position: relative;
  border-radius: 1.25rem;
  overflow: hidden;
  box-shadow: 0 20px 50px -12px rgba(0, 76, 34, 0.15);
}

.carousel-container {
  position: relative;
  height: 420px;
  overflow: hidden;
}

.carousel-slides {
  display: flex;
  height: 100%;
  transition: transform 0.6s cubic-bezier(0.4, 0, 0.2, 1);
}

.carousel-slide {
  min-width: 100%;
  height: 100%;
  position: relative;
}

.banner-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.banner-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, rgba(0, 76, 34, 0.85) 0%, rgba(0, 76, 34, 0.4) 60%, transparent 100%);
}

.banner-content {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 3rem;
  z-index: 2;
}

.carousel-arrow {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(8px);
  border: none;
  width: 44px;
  height: 44px;
  border-radius: 50%;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 10;
  transition: all 0.25s ease;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.carousel-arrow:hover {
  background: white;
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.2);
  transform: translateY(-50%) scale(1.05);
}

.carousel-arrow.left {
  left: 1rem;
}

.carousel-arrow.right {
  right: 1rem;
}

.carousel-dots {
  position: absolute;
  bottom: 1.25rem;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 0.5rem;
  z-index: 10;
}

.dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.5);
  cursor: pointer;
  transition: all 0.3s ease;
}

.dot.active {
  background: white;
  width: 28px;
  border-radius: 5px;
}

.banner-tags {
  display: flex;
  gap: 0.75rem;
  margin-bottom: 1.25rem;
}

.tag {
  padding: 0.35rem 1rem;
  border-radius: 9999px;
  font-size: 0.75rem;
  font-weight: 700;
  letter-spacing: 0.02em;
}

.tag.hot {
  background: #f97316;
  color: white;
}

.tag.new {
  background: #10b981;
  color: white;
}

.banner-title {
  font-size: 2.75rem;
  font-weight: 900;
  color: white;
  line-height: 1.15;
  margin-bottom: 1rem;
  letter-spacing: -0.03em;
}

.banner-desc {
  font-size: 1.125rem;
  color: rgba(255, 255, 255, 0.9);
  max-width: 36rem;
  margin-bottom: 2rem;
  line-height: 1.6;
}

.banner-btn {
  background: #f97316;
  color: white;
  border: none;
  padding: 0.875rem 2.25rem;
  border-radius: 0.75rem;
  font-weight: 700;
  font-size: 1rem;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
  align-self: flex-start;
}

.banner-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(249, 115, 22, 0.35);
}

.category-grid {
  display: flex;
  justify-content: space-around;
  align-items: stretch;
  gap: 0.75rem;
  padding: 0.5rem 0;
}

.category-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.75rem;
  padding: 1.5rem 1rem;
  background: white;
  border-radius: 1rem;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
  border: 1px solid #eef2ee;
}

.category-item:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 76, 34, 0.08);
}

.category-icon {
  width: 56px;
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f0fdf4, #dcfce7);
  border-radius: 12px;
  color: #15803d;
  font-size: 1.75rem;
}

.category-name {
  font-size: 0.9rem;
  font-weight: 600;
  color: #191c1d;
  text-align: center;
  white-space: nowrap;
}

.limited-section {
  background: white;
  border-radius: 1.25rem;
  padding: 2rem;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
}

.section-header.between {
  flex-wrap: wrap;
  gap: 1rem;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.section-title {
  font-size: 1.5rem;
  font-weight: 800;
  color: #191c1d;
  letter-spacing: -0.02em;
}

.countdown-badge {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  background: #fef2f2;
  border: 1px solid #fecaca;
  padding: 0.375rem 0.875rem;
  border-radius: 0.5rem;
}

.countdown-label {
  font-size: 0.75rem;
  font-weight: 600;
  color: #dc2626;
}

.countdown-time {
  font-size: 0.875rem;
  font-weight: 800;
  color: #dc2626;
  font-variant-numeric: tabular-nums;
  letter-spacing: 0.03em;
}

.view-all {
  font-size: 0.875rem;
  font-weight: 600;
  color: #004c22;
  text-decoration: none;
  transition: color 0.2s;
}

.view-all:hover {
  color: #15803d;
}

.promo-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 1.25rem;
}

.promo-card {
  background: #fafafa;
  border-radius: 1rem;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
  border: 1px solid #eee;
}

.promo-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.1);
}

.promo-img-wrapper {
  position: relative;
  height: 180px;
  overflow: hidden;
}

.promo-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.promo-card:hover .promo-img {
  transform: scale(1.06);
}

.promo-badge {
  position: absolute;
  top: 0.75rem;
  left: 0.75rem;
  background: #dc2626;
  color: white;
  padding: 0.25rem 0.75rem;
  border-radius: 0.375rem;
  font-size: 0.75rem;
  font-weight: 700;
}

.promo-info {
  padding: 1rem 1.25rem;
}

.promo-title {
  font-size: 1rem;
  font-weight: 700;
  color: #191c1d;
  margin-bottom: 0.375rem;
  line-height: 1.4;
}

.promo-sub {
  font-size: 0.8125rem;
  color: #707a6f;
  margin-bottom: 0.75rem;
}

.promo-price {
  display: flex;
  align-items: baseline;
  gap: 0.625rem;
}

.current-price {
  font-size: 1.375rem;
  font-weight: 800;
  color: #dc2626;
}

.old-price {
  font-size: 0.875rem;
  color: #9ca3af;
  text-decoration: line-through;
}

.recommend-section {
  background: white;
  border-radius: 1.25rem;
  padding: 2rem;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.filter-tabs {
  display: flex;
  gap: 0.5rem;
}

.filter-tab {
  padding: 0.5rem 1rem;
  border-radius: 0.5rem;
  font-size: 0.8125rem;
  font-weight: 600;
  color: #6b7280;
  cursor: pointer;
  transition: all 0.2s;
  border: 1px solid transparent;
}

.filter-tab:hover {
  color: #004c22;
  background: #f0fdf4;
}

.filter-tab.active {
  color: #004c22;
  background: #004c22;
  color: white;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 1.25rem;
  margin-top: 1.5rem;
}

.product-card {
  background: #fafafa;
  border-radius: 1rem;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
  border: 1px solid #eee;
}

.product-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.1);
}

.product-img-wrapper {
  position: relative;
  height: 200px;
  overflow: hidden;
}

.product-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.product-card:hover .product-img {
  transform: scale(1.06);
}

.product-badge {
  position: absolute;
  top: 0.75rem;
  left: 0.75rem;
  background: #15803d;
  color: white;
  padding: 0.25rem 0.625rem;
  border-radius: 0.375rem;
  font-size: 0.7rem;
  font-weight: 700;
}

.product-info {
  padding: 1rem 1.125rem;
}

.product-origin {
  display: inline-block;
  font-size: 0.7rem;
  font-weight: 600;
  color: #059669;
  background: #ecfdf5;
  padding: 0.2rem 0.5rem;
  border-radius: 0.25rem;
  margin-bottom: 0.5rem;
}

.product-name {
  font-size: 0.95rem;
  font-weight: 700;
  color: #191c1d;
  margin-bottom: 0.375rem;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.product-desc {
  font-size: 0.78rem;
  color: #9ca3af;
  margin-bottom: 0.625rem;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.sales-info {
  font-size: 0.75rem;
  color: #6b7280;
  margin-bottom: 0.75rem;
}

.price-action {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.product-price {
  font-size: 1.25rem;
  font-weight: 800;
  color: #dc2626;
}

.product-old-price {
  font-size: 0.8rem;
  color: #9ca3af;
  text-decoration: line-through;
  margin-left: 0.375rem;
}

.add-cart-btn {
  width: 38px;
  height: 38px;
  border-radius: 50%;
  background: #004c22;
  color: white;
  border: none;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background 0.2s, transform 0.2s;
}

.add-cart-btn:hover {
  background: #15803d;
  transform: scale(1.08);
}

.advantages-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1.25rem;
}

@media (min-width: 768px) {
  .advantages-grid {
    grid-template-columns: repeat(4, 1fr);
  }
}

.advantage-item {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1.5rem;
  background: white;
  border-radius: 1rem;
  border: 1px solid #eef2ee;
  transition: transform 0.2s, box-shadow 0.2s;
}

.advantage-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(0, 76, 34, 0.08);
}

.advantage-icon {
  width: 52px;
  height: 52px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f0fdf4, #dcfce7);
  border-radius: 12px;
  color: #15803d;
  font-size: 1.5rem;
  flex-shrink: 0;
}

.advantage-title {
  font-size: 0.95rem;
  font-weight: 700;
  color: #191c1d;
  margin-bottom: 0.25rem;
}

.advantage-desc {
  font-size: 0.78rem;
  color: #707a6f;
}

.footer {
  background: #191c1d;
  color: #d1d5db;
  margin-top: 3rem;
}

.footer-container {
  width: 100%;
  margin: 0 auto;
  padding: 3rem 2rem 2rem;
  display: grid;
  grid-template-columns: 1fr;
  gap: 2rem;
}

@media (min-width: 768px) {
  .footer-container {
    grid-template-columns: 2fr 1fr 1fr 1fr;
  }
}

.footer-logo {
  font-size: 1.25rem;
  font-weight: 700;
  color: white;
  display: block;
  margin-bottom: 0.75rem;
}

.footer-about {
  font-size: 0.875rem;
  line-height: 1.7;
  color: #9ca3af;
}

.footer-title {
  font-size: 0.95rem;
  font-weight: 700;
  color: white;
  margin-bottom: 1rem;
}

.footer-links {
  list-style: none;
  display: flex;
  flex-direction: column;
  gap: 0.625rem;
}

.footer-links a {
  font-size: 0.875rem;
  color: #9ca3af;
  text-decoration: none;
  transition: color 0.2s;
}

.footer-links a:hover {
  color: white;
}

.social-icons {
  display: flex;
  gap: 0.75rem;
}

.social-btn {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: #374151;
  color: #d1d5db;
  border: none;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background 0.2s;
}

.social-btn:hover {
  background: #4b5563;
}

.footer-bottom {
  border-top: 1px solid #374151;
  padding: 1.25rem 1.5rem;
  text-align: center;
}

.footer-bottom p {
  font-size: 0.8125rem;
  color: #6b7280;
}

.no-data-hint {
  text-align: center;
  padding: 3rem 1rem;
  color: #9ca3af;
  font-size: 0.9rem;
}

/* 骨架屏样式 */
.skeleton-section {
  background: white;
  border-radius: 1.25rem;
  padding: 2rem;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.skeleton-header {
  margin-bottom: 2rem;
}

.skeleton-title-line {
  height: 32px;
  width: 200px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
  border-radius: 8px;
  margin-bottom: 1rem;
}

.skeleton-tabs-line {
  display: flex;
  gap: 1rem;
}

.skeleton-tab {
  height: 36px;
  width: 100px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
  border-radius: 18px;
}

.skeleton-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 1.5rem;
}

.skeleton-card {
  background: #fafafa;
  border-radius: 1rem;
  overflow: hidden;
  border: 1px solid #eee;
}

.skeleton-image {
  height: 200px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
}

.skeleton-info {
  padding: 1rem 1.25rem;
}

.skeleton-line {
  height: 16px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
  border-radius: 4px;
  margin-bottom: 0.75rem;
}

.skeleton-title {
  width: 80%;
  height: 18px;
}

.skeleton-desc {
  width: 60%;
}

.skeleton-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 0.5rem;
}

.skeleton-price {
  width: 80px;
  height: 24px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
  border-radius: 4px;
}

.skeleton-sold {
  width: 60px;
  height: 14px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
  border-radius: 4px;
}

@keyframes shimmer {
  0% {
    background-position: -200% 0;
  }
  100% {
    background-position: 200% 0;
  }
}
</style>