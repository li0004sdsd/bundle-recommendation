<template>
  <div>
    <el-row :gutter="16" style="margin-bottom:16px;">
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-number" style="color:#409EFF;">{{ stats.products }}</div>
            <div class="stat-label">商品总数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-number" style="color:#67C23A;">{{ stats.bundles }}</div>
            <div class="stat-label">组合总数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-number" style="color:#E6A23C;">{{ stats.orders }}</div>
            <div class="stat-label">订单总数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-number" style="color:#F56C6C;">¥{{ stats.revenue }}</div>
            <div class="stat-label">组合总营收</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="16">
      <el-col :span="12">
        <el-card>
          <template #header>组合转化率对比</template>
          <v-chart :option="conversionChartOption" style="height:300px;" autoresize />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>Top 5 组合营收</template>
          <v-chart :option="revenueChartOption" style="height:300px;" autoresize />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { BarChart, PieChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'
import { productAPI, bundleAPI, analyticsAPI } from '../api'

use([CanvasRenderer, BarChart, PieChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent])

const stats = ref({ products: 0, bundles: 0, orders: 0, revenue: '0' })
const conversionChartOption = ref({})
const revenueChartOption = ref({})

onMounted(async () => {
  const [products, bundles, analytics] = await Promise.all([
    productAPI.getAll(),
    bundleAPI.getAll(),
    analyticsAPI.getBundleAnalytics()
  ])
  const totalRevenue = analytics.reduce((sum, a) => sum + (a.totalRevenue || 0), 0)
  stats.value = {
    products: products.length,
    bundles: bundles.length,
    orders: 0,
    revenue: totalRevenue.toFixed(0)
  }
  conversionChartOption.value = {
    tooltip: { trigger: 'axis' },
    legend: { data: ['浏览转购物车率', '购物车转购买率'] },
    xAxis: { type: 'category', data: analytics.slice(0,5).map(a => a.bundleName), axisLabel: { rotate: 15, interval: 0 } },
    yAxis: { type: 'value', axisLabel: { formatter: v => (v * 100).toFixed(0) + '%' } },
    series: [
      { name: '浏览转购物车率', type: 'bar', data: analytics.slice(0,5).map(a => a.viewToCartRate) },
      { name: '购物车转购买率', type: 'bar', data: analytics.slice(0,5).map(a => a.cartToPurchaseRate) }
    ]
  }
  revenueChartOption.value = {
    tooltip: { trigger: 'item', formatter: '{b}: ¥{c}' },
    legend: { orient: 'vertical', right: 10 },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      data: analytics.sort((a,b) => b.totalRevenue - a.totalRevenue).slice(0,5).map(a => ({ name: a.bundleName, value: a.totalRevenue }))
    }]
  }
})
</script>

<style scoped>
.stat-card { text-align: center; padding: 8px 0; }
.stat-number { font-size: 32px; font-weight: 700; }
.stat-label { color: #909399; margin-top: 4px; }
</style>
