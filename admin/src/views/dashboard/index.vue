<template>
  <div class="dashboard">
    <!-- 数据统计卡片 -->
    <el-row :gutter="20" class="stats-cards">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-icon blue">
              <el-icon size="32"><House /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.propertyCount }}</div>
              <div class="stat-label">楼盘总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-icon green">
              <el-icon size="32"><User /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.userCount }}</div>
              <div class="stat-label">用户总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-icon orange">
              <el-icon size="32"><Calendar /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.appointmentCount }}</div>
              <div class="stat-label">今日预约</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-icon red">
              <el-icon size="32"><View /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.viewCount }}</div>
              <div class="stat-label">今日浏览</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" class="charts">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>楼盘类型分布</span>
            </div>
          </template>
          <div class="chart-container">
            <v-chart :option="propertyTypeOption" style="height: 300px;" />
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>近7日预约趋势</span>
            </div>
          </template>
          <div class="chart-container">
            <v-chart :option="appointmentTrendOption" style="height: 300px;" />
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 最新动态 -->
    <el-row :gutter="20" class="recent-sections">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>最新预约</span>
              <el-button type="text" @click="$router.push('/appointments')">查看全部</el-button>
            </div>
          </template>
          <el-table :data="recentAppointments" style="width: 100%">
            <el-table-column prop="property.name" label="楼盘" width="120" />
            <el-table-column prop="contactName" label="联系人" width="100" />
            <el-table-column prop="contactPhone" label="联系电话" width="120" />
            <el-table-column prop="appointmentTime" label="预约时间">
              <template #default="scope">
                {{ formatTime(scope.row.appointmentTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态">
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.status)">
                  {{ scope.row.status }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>热门楼盘</span>
              <el-button type="text" @click="$router.push('/properties')">查看全部</el-button>
            </div>
          </template>
          <el-table :data="hotProperties" style="width: 100%">
            <el-table-column prop="name" label="楼盘名称" width="180" />
            <el-table-column prop="price" label="价格（元/㎡）" width="120">
              <template #default="scope">
                {{ formatPrice(scope.row.price) }}
              </template>
            </el-table-column>
            <el-table-column prop="district" label="区域" width="100" />
            <el-table-column prop="viewCount" label="浏览次数" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import VChart from 'vue-echarts'
import dayjs from 'dayjs'

export default {
  name: 'Dashboard',
  components: {
    VChart
  },
  setup() {
    const stats = ref({
      propertyCount: 0,
      userCount: 0,
      appointmentCount: 0,
      viewCount: 0
    })
    
    const recentAppointments = ref([])
    const hotProperties = ref([])
    
    // 楼盘类型分布图表配置
    const propertyTypeOption = ref({
      tooltip: {
        trigger: 'item',
        formatter: '{a} <br/>{b}: {c} ({d}%)'
      },
      legend: {
        orient: 'vertical',
        left: 'left'
      },
      series: [
        {
          name: '楼盘类型',
          type: 'pie',
          radius: '60%',
          data: [
            { value: 45, name: '住宅' },
            { value: 20, name: '商业' },
            { value: 15, name: '别墅' },
            { value: 12, name: '公寓' },
            { value: 8, name: '写字楼' }
          ],
          emphasis: {
            itemStyle: {
              shadowBlur: 10,
              shadowOffsetX: 0,
              shadowColor: 'rgba(0, 0, 0, 0.5)'
            }
          }
        }
      ]
    })
    
    // 预约趋势图表配置
    const appointmentTrendOption = ref({
      tooltip: {
        trigger: 'axis'
      },
      xAxis: {
        type: 'category',
        data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
      },
      yAxis: {
        type: 'value'
      },
      series: [
        {
          name: '预约数',
          type: 'line',
          data: [12, 19, 15, 25, 22, 30, 28],
          smooth: true,
          areaStyle: {
            opacity: 0.3
          }
        }
      ]
    })
    
    // 获取统计数据
    const fetchStats = async () => {
      // 这里应该调用API获取真实数据
      stats.value = {
        propertyCount: 156,
        userCount: 2340,
        appointmentCount: 23,
        viewCount: 567
      }
    }
    
    // 获取最新预约
    const fetchRecentAppointments = async () => {
      // 这里应该调用API获取真实数据
      recentAppointments.value = [
        {
          property: { name: '万科城市花园' },
          contactName: '张三',
          contactPhone: '13800000001',
          appointmentTime: '2023-08-20 14:30:00',
          status: '待确认'
        },
        {
          property: { name: '碧桂园凤凰城' },
          contactName: '李四',
          contactPhone: '13800000002',
          appointmentTime: '2023-08-20 15:00:00',
          status: '已确认'
        }
      ]
    }
    
    // 获取热门楼盘
    const fetchHotProperties = async () => {
      // 这里应该调用API获取真实数据
      hotProperties.value = [
        {
          name: '万科城市花园',
          price: 68000,
          district: '朝阳',
          viewCount: 234
        },
        {
          name: '碧桂园凤凰城',
          price: 75000,
          district: '浦东新区',
          viewCount: 198
        }
      ]
    }
    
    // 格式化时间
    const formatTime = (time) => {
      return dayjs(time).format('MM-DD HH:mm')
    }
    
    // 格式化价格
    const formatPrice = (price) => {
      return price ? price.toLocaleString() : '待定'
    }
    
    // 获取状态类型
    const getStatusType = (status) => {
      const statusMap = {
        '待确认': 'warning',
        '已确认': 'success',
        '已取消': 'danger',
        '已完成': 'info'
      }
      return statusMap[status] || 'info'
    }
    
    onMounted(() => {
      fetchStats()
      fetchRecentAppointments()
      fetchHotProperties()
    })
    
    return {
      stats,
      recentAppointments,
      hotProperties,
      propertyTypeOption,
      appointmentTrendOption,
      formatTime,
      formatPrice,
      getStatusType
    }
  }
}
</script>

<style lang="scss" scoped>
.dashboard {
  .stats-cards {
    margin-bottom: 20px;
  }
  
  .stat-card {
    .stat-item {
      display: flex;
      align-items: center;
      
      .stat-icon {
        width: 60px;
        height: 60px;
        border-radius: 8px;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: 16px;
        
        &.blue {
          background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
          color: #fff;
        }
        
        &.green {
          background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
          color: #fff;
        }
        
        &.orange {
          background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
          color: #fff;
        }
        
        &.red {
          background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%);
          color: #fff;
        }
      }
      
      .stat-content {
        .stat-value {
          font-size: 28px;
          font-weight: bold;
          color: #303133;
          line-height: 1;
        }
        
        .stat-label {
          font-size: 14px;
          color: #909399;
          margin-top: 8px;
        }
      }
    }
  }
  
  .charts {
    margin-bottom: 20px;
  }
  
  .chart-container {
    height: 300px;
  }
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .recent-sections {
    .el-table {
      font-size: 13px;
    }
  }
}
</style>