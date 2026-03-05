import request from './request'

// EVE 市场查询 API
export const eveMarketApi = {
  // 获取价格汇总
  getPriceSummary(typeId) {
    return request.get(`/api/eve-market/price/${typeId}`)
  },
  
  // 获取卖单列表
  getSellOrders(typeId) {
    return request.get(`/api/eve-market/sell/${typeId}`)
  },
  
  // 获取买单列表
  getBuyOrders(typeId) {
    return request.get(`/api/eve-market/buy/${typeId}`)
  },
  
  // 搜索物品
  searchItems(keyword) {
    return request.get(`/api/eve-market/search?keyword=${encodeURIComponent(keyword)}`)
  },
  
  // 获取完整市场数据
  getMarketDetail(typeId) {
    return request.get(`/api/eve-market/detail/${typeId}`)
  },

  // 手动触发同步（新增）
  syncMarketData(typeId) {
    return request.post(`/api/eve-market/sync/${typeId}`)
  }
}