<template>
  <div class="eve-market-container">
    <div class="market-header">
      <h2>EVE Online Jita 市场查询</h2>
      <div class="search-box">
        <input v-model="searchKeyword" @keyup.enter="handleSearch" placeholder="输入物品名称或ID（如：Tritanium 或 34）"
          class="search-input" :disabled="searching" />
        <button @click="handleSearch" class="search-btn" :disabled="searching">
          {{ searching ? '搜索中...' : '搜索' }}
        </button>
      </div>

      <!-- 加载提示 -->
      <div v-if="searching" class="loading">
        正在搜索并同步数据，请稍候...
      </div>
    </div>

    <!-- 显示上次更新时间 -->
    <div v-if="lastUpdateTime" class="update-info">
      上次更新: {{ formatTime(lastUpdateTime) }}
    </div>

    <!-- 搜索结果 -->
    <div v-if="searchResults.length > 0" class="search-results">
      <h3>搜索结果</h3>
      <div class="item-list">
        <div v-for="item in searchResults" :key="item.typeId" @click="selectItem(item.typeId)" class="item-card">
          <span class="item-name">{{ item.typeName }}</span>
          <span class="item-volume">体积: {{ item.volume }} m³</span>
        </div>
      </div>
    </div>

    <!-- 价格汇总 -->
    <div v-if="priceSummary.typeId" class="price-summary">
      <h3>{{ priceSummary.typeName }} - 价格汇总</h3>
      <div class="summary-grid">
        <div class="summary-item buy">
          <label>最高买价</label>
          <span class="price">{{ formatPrice(priceSummary.maxBuyPrice) }}</span>
          <small>{{ priceSummary.buyOrderCount }} 个订单</small>
        </div>
        <div class="summary-item sell">
          <label>最低卖价</label>
          <span class="price">{{ formatPrice(priceSummary.minSellPrice) }}</span>
          <small>{{ priceSummary.sellOrderCount }} 个订单</small>
        </div>
        <div class="summary-item mid">
          <label>中间价</label>
          <span class="price">{{ formatPrice(priceSummary.midPrice) }}</span>
        </div>
      </div>
    </div>

    <!-- 订单列表 -->
    <div v-if="priceSummary.typeId" class="orders-section">
      <div class="orders-grid">
        <!-- 卖单列表 -->
        <div class="order-panel sell-orders">
          <h3>卖单 (Sell Orders) - 从低到高</h3>
          <table class="order-table">
            <thead>
              <tr>
                <th>价格 (ISK)</th>
                <th>数量</th>
                <th>最小购买量</th>
                <th>位置</th>
                <th>剩余时间</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="order in topSellOrders" :key="order.orderId">
                <td class="price-cell sell-price">{{ formatPrice(order.price) }}</td>
                <td>{{ formatNumber(order.volumeRemain) }}</td>
                <td>{{ order.minVolume }}</td>
                <td>{{ getStationName(order.locationId) }}</td>
                <td>{{ getRemainingTime(order.issued, order.duration) }}</td>
              </tr>
            </tbody>
          </table>
          <button v-if="sellOrders.length > 5" @click="showAllSell = !showAllSell" class="show-more">
            {{ showAllSell ? '收起' : '显示全部卖单' }}
          </button>
        </div>

        <!-- 买单列表 -->
        <div class="order-panel buy-orders">
          <h3>买单 (Buy Orders) - 从高到低</h3>
          <table class="order-table">
            <thead>
              <tr>
                <th>价格 (ISK)</th>
                <th>数量</th>
                <th>最小购买量</th>
                <th>范围</th>
                <th>剩余时间</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="order in topBuyOrders" :key="order.orderId">
                <td class="price-cell buy-price">{{ formatPrice(order.price) }}</td>
                <td>{{ formatNumber(order.volumeRemain) }}</td>
                <td>{{ order.minVolume }}</td>
                <td>{{ order.orderRange || '-' }}</td>
                <td>{{ getRemainingTime(order.issued, order.duration) }}</td>
              </tr>
            </tbody>
          </table>
          <button v-if="buyOrders.length > 5" @click="showAllBuy = !showAllBuy" class="show-more">
            {{ showAllBuy ? '收起' : '显示全部买单' }}
          </button>
        </div>
      </div>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading">
      加载中...
    </div>

    <!-- 错误提示 -->
    <div v-if="error" class="error-message">
      {{ error }}
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { eveMarketApi } from '../utils/eveMarketRequest'

// 响应式数据
const searchKeyword = ref('')
const searchResults = ref([])
const priceSummary = ref({})
const sellOrders = ref([])
const buyOrders = ref([])
const loading = ref(false)
const error = ref('')
const showAllSell = ref(false)
const showAllBuy = ref(false)
// 新增响应式数据
const currentTypeId = ref(null)
const refreshing = ref(false)
const lastUpdateTime = ref(null)
const searching = ref(false)




// 计算属性：显示的订单列表
const topSellOrders = computed(() => {
  return showAllSell.value ? sellOrders.value : sellOrders.value.slice(0, 5)
})

const topBuyOrders = computed(() => {
  return showAllBuy.value ? buyOrders.value : buyOrders.value.slice(0, 5)
})

// 搜索物品
const handleSearch = async () => {
  if (!searchKeyword.value.trim()) {
    alert('请输入搜索关键词')
    return
  }

  searching.value = true
  searchResults.value = []
  error.value = ''

  try {
    const res = await eveMarketApi.searchItems(searchKeyword.value)
    if (res.code === '200' || res.code === 200) {
      searchResults.value = res.data || []

      if (searchResults.value.length === 0) {
        error.value = '未找到该物品，请尝试输入物品ID（如：34）'
      }
    } else {
      error.value = res.msg || '搜索失败'
    }
  } catch (err) {
    error.value = '网络错误'
    console.error(err)
  } finally {
    searching.value = false
  }
}

// 选择物品查看详情
const selectItem = async (typeId) => {
  currentTypeId.value = typeId
  loading.value = true
  error.value = ''
  searchResults.value = [] // 清空搜索结果

  try {
    // 获取完整数据
    const res = await eveMarketApi.getMarketDetail(typeId)
    if (res.code === '200') {
      const data = res.data
      priceSummary.value = data.summary || {}
      sellOrders.value = data.sellOrders || []
      buyOrders.value = data.buyOrders || []
    } else {
      error.value = res.msg || '获取数据失败'
    }
  } catch (err) {
    error.value = '网络错误，请稍后重试'
    console.error(err)
  } finally {
    loading.value = false
  }

  await loadMarketData(typeId)
}

// 格式化价格（添加千分位分隔符）
const formatPrice = (price) => {
  if (!price || price === 0) return '-'
  return new Intl.NumberFormat('en-US', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  }).format(price) + ' ISK'
}

// 刷新数据方法
const refreshData = async () => {
  if (!currentTypeId.value) {
    alert('请先选择物品')
    return
  }

  refreshing.value = true
  try {
    const res = await eveMarketApi.syncMarketData(currentTypeId.value)
    console.log('同步响应:', res)  // 调试用

    // 判断成功（适配你的 Result 结构）
    if (res && (res.code === '200' || res.code === 200)) {
      // 等待 1 秒后重新加载数据（给数据库写入时间）
      setTimeout(async () => {
        await loadMarketData(currentTypeId.value)
        lastUpdateTime.value = new Date()
        alert('价格更新成功')
      }, 1000)
    } else {
      alert('更新失败: ' + (res?.msg || '未知错误'))
    }
  } catch (err) {
    console.error('请求错误:', err)
    alert('请求失败: ' + (err.message || '网络错误'))
  } finally {
    refreshing.value = false  // 确保无论如何都关闭loading
  }
}
// 格式化时间
const formatTime = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleString()
}

// 格式化数字（添加千分位）
const formatNumber = (num) => {
  if (!num) return '0'
  return new Intl.NumberFormat('en-US').format(num)
}

// 获取空间站名称（简化版，实际应该映射ID到名称）
const getStationName = (locationId) => {
  const stations = {
    60003760: 'Jita IV - Moon 4 - Caldari Navy Assembly Plant',
    60003759: 'Jita IV - Moon 4 - Caldari Business Tribunal Bureau',
  }
  return stations[locationId] || `Station ${locationId}`
}

// 计算剩余时间
const getRemainingTime = (issued, duration) => {
  if (!issued || !duration) return '-'
  const issuedDate = new Date(issued)
  const expiryDate = new Date(issuedDate.getTime() + duration * 24 * 60 * 60 * 1000)
  const now = new Date()
  const diff = expiryDate - now

  if (diff <= 0) return '已过期'

  const days = Math.floor(diff / (1000 * 60 * 60 * 24))
  const hours = Math.floor((diff % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60))

  if (days > 0) return `${days}天 ${hours}小时`
  return `${hours}小时`
}

// 加载市场数据（从详情接口获取）
const loadMarketData = async (typeId) => {
  try {
    const res = await eveMarketApi.getMarketDetail(typeId)
    if (res && (res.code === '200' || res.code === 200)) {
      const data = res.data
      priceSummary.value = data.summary || {}
      sellOrders.value = data.sellOrders || []
      buyOrders.value = data.buyOrders || []
    }
  } catch (err) {
    console.error('加载数据失败:', err)
  }
}

// 默认加载一个示例物品（可选）
onMounted(() => {
  // 可以默认加载一个热门物品，如 Tritanium (34)
  // selectItem(34)
})
</script>

<style scoped>
.eve-market-container {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;
}

.market-header {
  text-align: center;
  margin-bottom: 30px;
}

.market-header h2 {
  color: #333;
  margin-bottom: 20px;
}

.search-box {
  display: flex;
  justify-content: center;
  gap: 10px;
  max-width: 600px;
  margin: 0 auto;
}

.search-input {
  flex: 1;
  padding: 12px 16px;
  border: 2px solid #ddd;
  border-radius: 8px;
  font-size: 14px;
  transition: border-color 0.3s;
}

.search-input:focus {
  outline: none;
  border-color: #409eff;
}

.search-btn {
  padding: 12px 24px;
  background: #409eff;
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
  transition: background 0.3s;
}

.search-btn:hover {
  background: #66b1ff;
}

.search-results {
  margin-bottom: 30px;
  background: #f5f7fa;
  padding: 20px;
  border-radius: 8px;
}

.item-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 15px;
}

.item-card {
  background: white;
  padding: 12px 16px;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s;
  border: 1px solid #e4e7ed;
  display: flex;
  flex-direction: column;
  min-width: 150px;
}

.item-card:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  border-color: #409eff;
}

.item-name {
  font-weight: bold;
  color: #303133;
  margin-bottom: 4px;
}

.item-volume {
  font-size: 12px;
  color: #909399;
}

.price-summary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 25px;
  border-radius: 12px;
  margin-bottom: 30px;
}

.price-summary h3 {
  margin-bottom: 20px;
  font-size: 18px;
}

.summary-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.summary-item {
  background: rgba(255, 255, 255, 0.15);
  padding: 20px;
  border-radius: 8px;
  text-align: center;
  backdrop-filter: blur(10px);
}

.summary-item label {
  display: block;
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 8px;
}

.summary-item .price {
  display: block;
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 5px;
}

.summary-item small {
  font-size: 12px;
  opacity: 0.8;
}

.orders-section {
  margin-top: 20px;
}

.orders-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 30px;
}

.order-panel {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.order-panel h3 {
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 2px solid #e4e7ed;
  color: #303133;
}

.sell-orders h3 {
  border-bottom-color: #f56c6c;
}

.buy-orders h3 {
  border-bottom-color: #67c23a;
}

.order-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 13px;
}

.order-table th,
.order-table td {
  padding: 12px;
  text-align: left;
  border-bottom: 1px solid #ebeef5;
}

.order-table th {
  background: #f5f7fa;
  font-weight: 600;
  color: #606266;
}

.order-table tr:hover {
  background: #f5f7fa;
}

.price-cell {
  font-weight: bold;
  font-family: 'Courier New', monospace;
}

.sell-price {
  color: #f56c6c;
}

.buy-price {
  color: #67c23a;
}

.show-more {
  width: 100%;
  padding: 10px;
  margin-top: 10px;
  background: #f5f7fa;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  cursor: pointer;
  color: #606266;
  transition: all 0.3s;
}

.show-more:hover {
  background: #ecf5ff;
  border-color: #409eff;
  color: #409eff;
}

.loading {
  text-align: center;
  padding: 40px;
  color: #909399;
}

.error-message {
  background: #fef0f0;
  color: #f56c6c;
  padding: 15px;
  border-radius: 8px;
  margin: 20px 0;
  border: 1px solid #fde2e2;
}

@media (max-width: 1024px) {
  .orders-grid {
    grid-template-columns: 1fr;
  }

  .summary-grid {
    grid-template-columns: 1fr;
  }
}

/* 添加刷新按钮样式 */
.refresh-btn {
  padding: 12px 24px;
  background: #67c23a;
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  margin-left: 10px;
  transition: background 0.3s;
}

.refresh-btn:hover {
  background: #85ce61;
}

.refresh-btn:disabled {
  background: #a6c9e2;
  cursor: not-allowed;
}

.update-info {
  text-align: center;
  color: #909399;
  font-size: 12px;
  margin-bottom: 10px;
}
</style>