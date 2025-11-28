<template>
  <div class="map-search">
    <!-- 搜索栏 -->
    <div class="search-header">
      <van-search
        v-model="searchKeyword"
        placeholder="搜索区域、楼盘"
        @search="onSearch"
        show-action
      >
        <template #action>
          <div @click="onSearch">搜索</div>
        </template>
      </van-search>
    </div>

    <!-- 地图容器 -->
    <div id="map-container" class="map-container"></div>

    <!-- 楼盘列表（底部滑动） -->
    <div class="property-panel" :class="{ 'expanded': isPanelExpanded }">
      <div class="panel-header" @click="togglePanel">
        <van-icon name="arrow-down" :class="{ 'rotated': isPanelExpanded }" />
        <span>附近楼盘 ({{ properties.length }})</span>
      </div>
      
      <div class="panel-content">
        <div class="filter-tags">
          <van-tag
            v-for="tag in filterTags"
            :key="tag.value"
            :type="activeFilters.includes(tag.value) ? 'primary' : 'default'"
            size="small"
            @click="toggleFilter(tag.value)"
          >
            {{ tag.label }}
          </van-tag>
        </div>
        
        <div class="property-list">
          <div
            v-for="property in filteredProperties"
            :key="property.id"
            class="property-item"
            @click="selectProperty(property)"
          >
            <div class="property-info">
              <h4>{{ property.name }}</h4>
              <p class="location">{{ property.district }} · {{ property.areaMin }}-{{ property.areaMax }}㎡</p>
              <p class="price">{{ formatPrice(property.price) }}元/㎡起</p>
            </div>
            <div class="property-distance" v-if="property.distance">
              {{ property.distance }}
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 楼盘详情弹窗 -->
    <van-popup
      v-model:show="showDetail"
      position="bottom"
      :style="{ height: '80%' }"
      round
    >
      <div class="property-detail" v-if="selectedProperty">
        <div class="detail-header">
          <h3>{{ selectedProperty.name }}</h3>
          <van-icon name="cross" @click="showDetail = false" />
        </div>
        
        <div class="detail-content">
          <div class="detail-item">
            <span class="label">价格：</span>
            <span class="value price">{{ formatPrice(selectedProperty.price) }}元/㎡起</span>
          </div>
          <div class="detail-item">
            <span class="label">地址：</span>
            <span class="value">{{ selectedProperty.address }}</span>
          </div>
          <div class="detail-item">
            <span class="label">开发商：</span>
            <span class="value">{{ selectedProperty.developer }}</span>
          </div>
          <div class="detail-item">
            <span class="label">物业类型：</span>
            <span class="value">{{ selectedProperty.propertyType }}</span>
          </div>
          
          <div class="description" v-if="selectedProperty.description">
            <h4>楼盘简介</h4>
            <p>{{ selectedProperty.description }}</p>
          </div>
        </div>
        
        <div class="detail-actions">
          <van-button type="primary" block @click="goToDetail(selectedProperty.id)">
            查看详情
          </van-button>
        </div>
      </div>
    </van-popup>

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
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { getPropertiesByMap, getPropertyDetail } from '@/api/property'

export default {
  name: 'MapSearch',
  setup() {
    const router = useRouter()
    
    const searchKeyword = ref('')
    const activeTab = ref(2)
    const isPanelExpanded = ref(false)
    const showDetail = ref(false)
    const properties = ref([])
    const selectedProperty = ref(null)
    const map = ref(null)
    const markers = ref([])
    
    const activeFilters = ref([])
    const filterTags = ref([
      { label: '住宅', value: '住宅' },
      { label: '商业', value: '商业' },
      { label: '别墅', value: '别墅' },
      { label: '公寓', value: '公寓' }
    ])
    
    // 过滤后的楼盘列表
    const filteredProperties = computed(() => {
      if (activeFilters.value.length === 0) {
        return properties.value
      }
      return properties.value.filter(property => 
        activeFilters.value.includes(property.propertyType)
      )
    })
    
    // 初始化地图
    const initMap = () => {
      // 使用高德地图API
      window.AMap.load(['AMap.ToolBar', 'AMap.Scale'], () => {
        map.value = new window.AMap.Map('map-container', {
          zoom: 11,
          center: [116.397428, 39.90923], // 北京市中心
          mapStyle: 'amap://styles/normal'
        })
        
        // 添加控件
        map.value.addControl(new window.AMap.Scale())
        map.value.addControl(new window.AMap.ToolBar())
        
        // 监听地图变化
        map.value.on('moveend', onMapChange)
        map.value.on('zoomend', onMapChange)
        
        // 获取当前位置
        getCurrentLocation()
        
        // 初始加载数据
        loadMapProperties()
      })
    }
    
    // 获取当前位置
    const getCurrentLocation = () => {
      if (navigator.geolocation) {
        navigator.geolocation.getCurrentPosition(
          (position) => {
            const { latitude, longitude } = position.coords
            map.value.setCenter([longitude, latitude])
            
            // 添加当前位置标记
            const marker = new window.AMap.Marker({
              position: [longitude, latitude],
              icon: new window.AMap.Icon({
                image: 'https://webapi.amap.com/theme/v1.3/markers/n/mark_b.png',
                size: [25, 34]
              }),
              title: '我的位置'
            })
            map.value.add(marker)
          },
          (error) => {
            console.error('获取位置失败:', error)
          }
        )
      }
    }
    
    // 地图变化事件
    const onMapChange = () => {
      loadMapProperties()
    }
    
    // 加载地图区域内的楼盘
    const loadMapProperties = async () => {
      if (!map.value) return
      
      const bounds = map.value.getBounds()
      const minLng = bounds.southwest.lng
      const maxLng = bounds.northeast.lng
      const minLat = bounds.southwest.lat
      const maxLat = bounds.northeast.lat
      
      try {
        const response = await getPropertiesByMap({
          minLng,
          maxLng,
          minLat,
          maxLat
        })
        
        properties.value = response.data || []
        addMarkers()
      } catch (error) {
        console.error('获取地图楼盘失败:', error)
      }
    }
    
    // 添加地图标记
    const addMarkers = () => {
      // 清除现有标记
      markers.value.forEach(marker => map.value.remove(marker))
      markers.value = []
      
      // 添加新标记
      properties.value.forEach(property => {
        if (property.longitude && property.latitude) {
          const marker = new window.AMap.Marker({
            position: [property.longitude, property.latitude],
            icon: new window.AMap.Icon({
              image: 'https://webapi.amap.com/theme/v1.3/markers/n/mark_r.png',
              size: [25, 34]
            }),
            title: property.name
          })
          
          marker.on('click', () => {
            selectProperty(property)
          })
          
          map.value.add(marker)
          markers.value.push(marker)
        }
      })
    }
    
    // 搜索
    const onSearch = () => {
      if (!searchKeyword.value.trim()) return
      
      // 使用地理编码服务搜索位置
      window.AMap.plugin('AMap.Geocoder', () => {
        const geocoder = new window.AMap.Geocoder()
        geocoder.getLocation(searchKeyword.value, (status, result) => {
          if (status === 'complete' && result.geocodes.length > 0) {
            const location = result.geocodes[0].location
            map.value.setCenter([location.lng, location.lat])
            map.value.setZoom(13)
          } else {
            console.warn('未找到相关位置')
          }
        })
      })
    }
    
    // 切换面板展开状态
    const togglePanel = () => {
      isPanelExpanded.value = !isPanelExpanded.value
    }
    
    // 切换筛选条件
    const toggleFilter = (value) => {
      const index = activeFilters.value.indexOf(value)
      if (index > -1) {
        activeFilters.value.splice(index, 1)
      } else {
        activeFilters.value.push(value)
      }
    }
    
    // 选择楼盘
    const selectProperty = async (property) => {
      try {
        const response = await getPropertyDetail(property.id)
        selectedProperty.value = response.data
        showDetail.value = true
        
        // 地图定位到该楼盘
        if (property.longitude && property.latitude) {
          map.value.setCenter([property.longitude, property.latitude])
          map.value.setZoom(15)
        }
      } catch (error) {
        console.error('获取楼盘详情失败:', error)
      }
    }
    
    // 跳转到详情页
    const goToDetail = (id) => {
      router.push(`/properties/${id}`)
    }
    
    // 格式化价格
    const formatPrice = (price) => {
      if (!price) return '待定'
      return price.toLocaleString()
    }
    
    onMounted(() => {
      // 动态加载高德地图JS
      const script = document.createElement('script')
      script.src = 'https://webapi.amap.com/maps?v=2.0&key=your-amap-key'
      script.async = true
      script.onload = initMap
      document.head.appendChild(script)
    })
    
    onUnmounted(() => {
      if (map.value) {
        map.value.destroy()
      }
    })
    
    return {
      searchKeyword,
      activeTab,
      isPanelExpanded,
      showDetail,
      properties,
      selectedProperty,
      activeFilters,
      filterTags,
      filteredProperties,
      onSearch,
      togglePanel,
      toggleFilter,
      selectProperty,
      goToDetail,
      formatPrice
    }
  }
}
</script>

<style lang="scss" scoped>
.map-search {
  height: 100vh;
  position: relative;
}

.search-header {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  z-index: 100;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  padding: 8px 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.map-container {
  height: 100%;
  width: 100%;
}

.property-panel {
  position: absolute;
  bottom: 50px; // 留出底部导航空间
  left: 0;
  right: 0;
  background: white;
  border-radius: 16px 16px 0 0;
  box-shadow: 0 -2px 12px rgba(0, 0, 0, 0.1);
  z-index: 90;
  transition: transform 0.3s ease;
  
  &.expanded {
    transform: translateY(-100px);
  }
  
  .panel-header {
    padding: 16px;
    text-align: center;
    border-bottom: 1px solid #f0f0f0;
    cursor: pointer;
    
    .van-icon {
      transition: transform 0.3s;
      
      &.rotated {
        transform: rotate(180deg);
      }
    }
  }
}

.panel-content {
  max-height: 300px;
  overflow-y: auto;
  
  .filter-tags {
    padding: 12px 16px;
    border-bottom: 1px solid #f0f0f0;
    
    .van-tag {
      margin-right: 8px;
      margin-bottom: 8px;
      cursor: pointer;
    }
  }
}

.property-list {
  .property-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 16px;
    border-bottom: 1px solid #f0f0f0;
    cursor: pointer;
    transition: background-color 0.2s;
    
    &:hover {
      background-color: #f8f9fa;
    }
    
    .property-info {
      flex: 1;
      
      h4 {
        margin: 0 0 8px;
        font-size: 16px;
        font-weight: 600;
      }
      
      .location {
        margin: 4px 0;
        font-size: 12px;
        color: #666;
      }
      
      .price {
        margin: 4px 0;
        font-size: 14px;
        color: #ff6b6b;
        font-weight: 600;
      }
    }
    
    .property-distance {
      font-size: 12px;
      color: #999;
      text-align: right;
    }
  }
}

.property-detail {
  height: 100%;
  display: flex;
  flex-direction: column;
  
  .detail-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 16px;
    border-bottom: 1px solid #f0f0f0;
    
    h3 {
      margin: 0;
      font-size: 18px;
      font-weight: 600;
    }
    
    .van-icon {
      font-size: 20px;
      color: #666;
      cursor: pointer;
    }
  }
  
  .detail-content {
    flex: 1;
    padding: 16px;
    overflow-y: auto;
    
    .detail-item {
      margin-bottom: 12px;
      display: flex;
      
      .label {
        width: 80px;
        color: #666;
        font-size: 14px;
      }
      
      .value {
        flex: 1;
        font-size: 14px;
        
        &.price {
          color: #ff6b6b;
          font-weight: 600;
        }
      }
    }
    
    .description {
      margin-top: 20px;
      
      h4 {
        margin: 0 0 8px;
        font-size: 16px;
        font-weight: 600;
      }
      
      p {
        margin: 0;
        line-height: 1.6;
        color: #666;
      }
    }
  }
  
  .detail-actions {
    padding: 16px;
    border-top: 1px solid #f0f0f0;
  }
}
</style>