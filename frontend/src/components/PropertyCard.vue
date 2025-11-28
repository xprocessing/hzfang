<template>
  <div class="property-card" @click="$emit('click')">
    <div class="property-image">
      <img :src="property.mainImage || defaultImage" :alt="property.name" />
      <div class="property-status" v-if="property.saleStatus">
        {{ property.saleStatus }}
      </div>
    </div>
    
    <div class="property-info">
      <h3 class="property-name">{{ property.name }}</h3>
      <div class="property-location">
        <van-icon name="location-o" />
        {{ property.district }} · {{ property.areaMin }}-{{ property.areaMax }}㎡
      </div>
      
      <div class="property-tags" v-if="features.length > 0">
        <van-tag
          v-for="tag in features.slice(0, 3)"
          :key="tag"
          type="primary"
          size="small"
          plain
        >
          {{ tag }}
        </van-tag>
      </div>
      
      <div class="property-price">
        <span class="price">{{ formatPrice(property.price) }}</span>
        <span class="price-unit">元/㎡起</span>
      </div>
    </div>
  </div>
</template>

<script>
import { computed } from 'vue'

export default {
  name: 'PropertyCard',
  props: {
    property: {
      type: Object,
      required: true
    }
  },
  emits: ['click'],
  setup(props) {
    const defaultImage = 'https://picsum.photos/seed/default-property/300/200.jpg'
    
    const features = computed(() => {
      if (props.property.features) {
        try {
          return JSON.parse(props.property.features)
        } catch {
          return []
        }
      }
      return []
    })
    
    const formatPrice = (price) => {
      if (!price) return '待定'
      return price.toLocaleString()
    }
    
    return {
      defaultImage,
      features,
      formatPrice
    }
  }
}
</script>

<style lang="scss" scoped>
.property-card {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
  cursor: pointer;
  transition: transform 0.2s;
  
  &:hover {
    transform: translateY(-2px);
  }
}

.property-image {
  position: relative;
  height: 180px;
  overflow: hidden;
  
  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
  
  .property-status {
    position: absolute;
    top: 8px;
    right: 8px;
    background: rgba(0, 0, 0, 0.6);
    color: #fff;
    padding: 4px 8px;
    border-radius: 4px;
    font-size: 12px;
  }
}

.property-info {
  padding: 16px;
}

.property-name {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0 0 8px;
  line-height: 1.4;
}

.property-location {
  display: flex;
  align-items: center;
  font-size: 12px;
  color: #666;
  margin-bottom: 8px;
  
  .van-icon {
    font-size: 12px;
    margin-right: 4px;
  }
}

.property-tags {
  margin-bottom: 12px;
  
  .van-tag {
    margin-right: 8px;
    margin-bottom: 4px;
  }
}

.property-price {
  .price {
    font-size: 18px;
    font-weight: 600;
    color: #ff6b6b;
  }
  
  .price-unit {
    font-size: 12px;
    color: #999;
    margin-left: 4px;
  }
}
</style>