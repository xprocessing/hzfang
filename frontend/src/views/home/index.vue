<template>
  <div class="home">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <van-search
        v-model="searchKeyword"
        placeholder="搜索楼盘、商圈"
        @search="onSearch"
        @focus="onSearchFocus"
      />
    </div>

    <!-- 轮播图 -->
    <van-swipe class="banner" :autoplay="3000" indicator-color="white">
      <van-swipe-item v-for="(banner, index) in banners" :key="index">
        <img :src="banner.image" :alt="banner.title" />
      </van-swipe-item>
    </van-swipe>

    <!-- 快捷入口 -->
    <div class="quick-nav">
      <van-grid :column-num="4" :border="false">
        <van-grid-item
          v-for="nav in quickNavs"
          :key="nav.name"
          :icon="nav.icon"
          :text="nav.name"
          @click="onNavClick(nav)"
        />
      </van-grid>
    </div>

    <!-- 热门楼盘 -->
    <div class="section">
      <div class="section-header">
        <h3>热门楼盘</h3>
        <van-button plain size="small" type="primary" @click="$router.push('/properties')">
          查看更多
        </van-button>
      </div>
      <div class="property-list">
        <PropertyCard
          v-for="property in hotProperties"
          :key="property.id"
          :property="property"
          @click="goToDetail(property.id)"
        />
      </div>
    </div>

    <!-- 推荐楼盘 -->
    <div class="section">
      <div class="section-header">
        <h3>为您推荐</h3>
      </div>
      <div class="property-list">
        <PropertyCard
          v-for="property in recommendedProperties"
          :key="property.id"
          :property="property"
          @click="goToDetail(property.id)"
        />
      </div>
    </div>

    <!-- 底部导航 -->
    <van-tabbar v-model="activeTab">
      <van-tabbar-item icon="home-o" to="/">首页</van-tabbar-item>
      <van-tabbar-item icon="list-switch" to="/properties">楼盘</van-tabbar-item>
      <van-tabbar-item icon="map-marked" to="/map">地图找房</van-tabbar-item>
      <van-tabbar-item icon="user-o" to="/profile">我的</van-tabbar-item>
    </van-tabbar>
  </div>
</template>

<script>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { getHotProperties, getRecommendedProperties } from '@/api/property'
import PropertyCard from '@/components/PropertyCard.vue'

export default {
  name: 'Home',
  components: {
    PropertyCard
  },
  setup() {
    const router = useRouter()
    const store = useStore()
    
    const searchKeyword = ref('')
    const activeTab = ref(0)
    const hotProperties = ref([])
    const recommendedProperties = ref([])
    
    // 轮播图数据
    const banners = ref([
      {
        image: 'https://picsum.photos/seed/banner1/375/200.jpg',
        title: '精选楼盘'
      },
      {
        image: 'https://picsum.photos/seed/banner2/375/200.jpg',
        title: '优质推荐'
      }
    ])
    
    // 快捷导航
    const quickNavs = ref([
      { name: '新房', icon: 'home-o', path: '/properties?propertyType=住宅' },
      { name: '地图找房', icon: 'map-marked', path: '/map' },
      { name: '房价计算', icon: 'calculator-o', path: '/calculator' },
      { name: '房产资讯', icon: 'newspaper-o', path: '/news' }
    ])
    
    // 获取热门楼盘
    const fetchHotProperties = async () => {
      try {
        const response = await getHotProperties({ limit: 5 })
        hotProperties.value = response.data
      } catch (error) {
        console.error('获取热门楼盘失败:', error)
      }
    }
    
    // 获取推荐楼盘
    const fetchRecommendedProperties = async () => {
      try {
        const response = await getRecommendedProperties({ limit: 5 })
        recommendedProperties.value = response.data
      } catch (error) {
        console.error('获取推荐楼盘失败:', error)
      }
    }
    
    // 搜索
    const onSearch = (keyword) => {
      router.push({
        path: '/properties',
        query: { keyword }
      })
    }
    
    // 搜索框聚焦
    const onSearchFocus = () => {
      router.push('/search')
    }
    
    // 导航点击
    const onNavClick = (nav) => {
      if (nav.path.startsWith('/')) {
        router.push(nav.path)
      }
    }
    
    // 跳转到详情页
    const goToDetail = (id) => {
      router.push(`/properties/${id}`)
    }
    
    onMounted(() => {
      fetchHotProperties()
      fetchRecommendedProperties()
    })
    
    return {
      searchKeyword,
      activeTab,
      banners,
      quickNavs,
      hotProperties,
      recommendedProperties,
      onSearch,
      onSearchFocus,
      onNavClick,
      goToDetail
    }
  }
}
</script>

<style lang="scss" scoped>
.home {
  padding-bottom: 50px;
}

.search-bar {
  padding: 10px 16px;
  background: #fff;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.banner {
  height: 200px;
  
  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
}

.quick-nav {
  margin: 16px 0;
  background: #fff;
  padding: 16px 0;
}

.section {
  margin: 16px 16px 0;
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  
  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
    
    h3 {
      font-size: 18px;
      font-weight: 600;
      color: #333;
      margin: 0;
    }
  }
}

.property-list {
  .property-card {
    margin-bottom: 16px;
    
    &:last-child {
      margin-bottom: 0;
    }
  }
}
</style>