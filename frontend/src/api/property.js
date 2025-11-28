import request from '@/utils/request'

// 获取楼盘列表
export function getPropertyList(params) {
  return request({
    url: '/properties/list',
    method: 'get',
    params
  })
}

// 获取楼盘详情
export function getPropertyDetail(id) {
  return request({
    url: `/properties/detail/${id}`,
    method: 'get'
  })
}

// 地图找房
export function getPropertiesByMap(params) {
  return request({
    url: '/properties/map',
    method: 'get',
    params
  })
}

// 获取热门楼盘
export function getHotProperties(params) {
  return request({
    url: '/properties/hot',
    method: 'get',
    params
  })
}

// 获取推荐楼盘
export function getRecommendedProperties(params) {
  return request({
    url: '/properties/recommended',
    method: 'get',
    params
  })
}