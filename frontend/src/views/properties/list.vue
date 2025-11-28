<template>
  <div class="property-list">
    <!-- 搜索和筛选栏 -->
    <van-sticky>
      <div class="filter-bar">
        <van-search
          v-model="searchForm.keyword"
          placeholder="搜索楼盘名称"
          @search="onSearch"
          @clear="onSearch"
        />
        
        <div class="filter-tabs">
          <van-dropdown-menu>
            <van-dropdown-item
              v-model="searchForm.city"
              :options="cityOptions"
              title="城市"
            />
            <van-dropdown-item
              v-model="searchForm.district"
              :options="districtOptions"
              title="区域"
            />
            <van-dropdown-item
              v-model="searchForm.propertyType"
              :options="propertyTypeOptions"
              title="类型"
            />
            <van-dropdown-item
              v-model="priceRange"
              :options="priceOptions"
              title="价格"
              @change="onPriceChange"
            />
          </van-dropdown-menu>
        </div>
      </div>
    </van-sticky>

    <!-- 楼盘列表 -->
    <div class="list-container">
      <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
        <van-list
          v-model:loading="loading"
          :finished="finished"
          finished-text="没有更多了"
          @load="onLoad"
        >
          <PropertyCard
            v-for="property in properties"
            :key="property.id"
            :property="property"
            @click="goToDetail(property.id)"
          />
        </van-list>
      </van-pull-refresh>
      
      <!-- 空状态 -->
      <van-empty
        v-if="!loading && !properties.length"
        description="暂无楼盘信息"
      />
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
import { ref, reactive, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { getPropertyList } from '@/api/property'
import PropertyCard from '@/components/PropertyCard.vue'

export default {
  name: 'PropertyList',
  components: {
    PropertyCard
  },
  setup() {
    const router = useRouter()
    
    const activeTab = ref(1)
    const loading = ref(false)
    const finished = ref(false)
    const refreshing = ref(false)
    const properties = ref([])
    const currentPage = ref(1)
    const pageSize = 10
    
    const searchForm = reactive({
      keyword: '',
      city: '',
      district: '',
      propertyType: '',
      minPrice: null,
      maxPrice: null
    })
    
    const priceRange = ref('')
    
    // 城市选项
    const cityOptions = [
      { text: '全部', value: '' },
      { text: '北京', value: '北京' },
      { text: '上海', value: '上海' },
      { text: '广州', value: '广州' },
      { text: '深圳', value: '深圳' }
    ]
    
    // 区域选项（根据城市动态变化）
    const districtOptions = ref([
      { text: '全部', value: '' }
    ])
    
    // 物业类型选项
    const propertyTypeOptions = [
      { text: '全部', value: '' },
      { text: '住宅', value: '住宅' },
      { text: '商业', value: '商业' },
      { text: '别墅', value: '别墅' },
      { text: '公寓', value: '公寓' },
      { text: '写字楼', value: '写字楼' }
    ]
    
    // 价格选项
    const priceOptions = [
      { text: '不限', value: '' },
      { text: '2万以下', value: '0-20000' },
      { text: '2-3万', value: '20000-30000' },
      { text: '3-4万', value: '30000-40000' },
      { text: '4-5万', value: '40000-50000' },
      { text: '5万以上', value: '50000-999999' }
    ]
    
    // 获取楼盘列表
    const fetchProperties = async (refresh = false) => {
      if (refresh) {
        currentPage.value = 1
        properties.value = []
        finished.value = false
      }
      
      loading.value = true
      
      try {
        const params = {
          current: currentPage.value,
          size: pageSize,
          ...searchForm
        }
        
        const response = await getPropertyList(params)
        const { records, total } = response.data
        
        if (refresh) {
          properties.value = records
        } else {
          properties.value.push(...records)
        }
        
        const totalPages = Math.ceil(total / pageSize)
        finished.value = currentPage.value >= totalPages
        
        if (!refresh) {
          currentPage.value++
        }
      } catch (error) {
        console.error('获取楼盘列表失败:', error)
        finished.value = true
      } finally {
        loading.value = false
        refreshing.value = false
      }
    }
    
    // 加载更多
    const onLoad = () => {
      fetchProperties()
    }
    
    // 刷新
    const onRefresh = () => {
      fetchProperties(true)
    }
    
    // 搜索
    const onSearch = () => {
      fetchProperties(true)
    }
    
    // 价格变化
    const onPriceChange = (value) => {
      if (value) {
        const [min, max] = value.split('-')
        searchForm.minPrice = Number(min)
        searchForm.maxPrice = Number(max)
      } else {
        searchForm.minPrice = null
        searchForm.maxPrice = null
      }
      onSearch()
    }
    
    // 跳转到详情页
    const goToDetail = (id) => {
      router.push(`/properties/${id}`)
    }
    
    // 监听搜索条件变化
    watch(() => searchForm.city, (newCity) => {
      // 根据城市更新区域选项
      if (newCity === '北京') {
        districtOptions.value = [
          { text: '全部', value: '' },
          { text: '朝阳', value: '朝阳' },
          { text: '海淀', value: '海淀' },
          { text: '丰台', value: '丰台' },
          { text: '西城', value: '西城' },
          { text: '东城', value: '东城' }
        ]
      } else if (newCity === '上海') {
        districtOptions.value = [
          { text: '全部', value: '' },
          { text: '浦东新区', value: '浦东新区' },
          { text: '黄浦区', value: '黄浦区' },
          { text: '静安区', value: '静安区' },
          { text: '徐汇区', value: '徐汇区' },
          { text: '长宁区', value: '长宁区' }
        ]
      } else {
        districtOptions.value = [{ text: '全部', value: '' }]
      }
      
      searchForm.district = ''
      onSearch()
    })
    
    watch(() => searchForm.district, onSearch)
    watch(() => searchForm.propertyType, onSearch)
    
    onMounted(() => {
      // 从路由查询参数初始化搜索条件
      const route = useRoute()
      if (route.query.keyword) {
        searchForm.keyword = route.query.keyword
      }
      if (route.query.city) {
        searchForm.city = route.query.city
      }
      if (route.query.propertyType) {
        searchForm.propertyType = route.query.propertyType
      }
      
      fetchProperties(true)
    })
    
    return {
      activeTab,
      loading,
      finished,
      refreshing,
      properties,
      searchForm,
      priceRange,
      cityOptions,
      districtOptions,
      propertyTypeOptions,
      priceOptions,
      onLoad,
      onRefresh,
      onSearch,
      onPriceChange,
      goToDetail
    }
  }
}
</script>

<style lang="scss" scoped>
.property-list {
  padding-bottom: 50px;
  min-height: 100vh;
  background: #f5f5f5;
}

.filter-bar {
  background: #fff;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.filter-tabs {
  border-top: 1px solid #f0f0f0;
}

.list-container {
  padding: 16px;
  
  .property-card {
    margin-bottom: 16px;
    
    &:last-child {
      margin-bottom: 0;
    }
  }
}
</style>