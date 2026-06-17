<template>
  <div>
    <el-row :gutter="16" style="margin-bottom:16px;">
      <el-col :span="24">
        <el-card>
          <template #header>组合分析总览</template>
          <el-table :data="analytics" stripe>
            <el-table-column prop="bundleName" label="组合名称" min-width="150" />
            <el-table-column prop="viewCount" label="浏览量" width="90" sortable />
            <el-table-column prop="cartCount" label="加购数" width="90" sortable />
            <el-table-column prop="purchaseCount" label="购买数" width="90" sortable />
            <el-table-column label="营收" width="120" sortable>
              <template #default="{ row }">¥{{ row.totalRevenue?.toFixed(2) }}</template>
            </el-table-column>
            <el-table-column label="浏览→加购" width="120">
              <template #default="{ row }">
                <el-progress :percentage="Math.round(row.viewToCartRate * 100)" size="small" :stroke-width="8" />
              </template>
            </el-table-column>
            <el-table-column label="加购→购买" width="120">
              <template #default="{ row }">
                <el-progress :percentage="Math.round(row.cartToPurchaseRate * 100)" size="small" :stroke-width="8" status="success" />
              </template>
            </el-table-column>
            <el-table-column label="总转化率" width="120">
              <template #default="{ row }">
                <el-progress :percentage="Math.round(row.conversionRate * 100)" size="small" :stroke-width="8" status="warning" />
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="16">
      <el-col :span="12">
        <el-card>
          <template #header>各组合营收对比</template>
          <v-chart :option="revenueBarOption" style="height:320px;" autoresize />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>转化漏斗（Top 3 组合）</template>
          <v-chart :option="funnelOption" style="height:320px;" autoresize />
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
import { BarChart, FunnelChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'
import { analyticsAPI } from '../api'

use([CanvasRenderer, BarChart, FunnelChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent])

const analytics = ref([])
const revenueBarOption = ref({})
const funnelOption = ref({})

onMounted(async () => {
  analytics.value = await analyticsAPI.getBundleAnalytics()
  const sorted = [...analytics.value].sort((a, b) => b.totalRevenue - a.totalRevenue)
  revenueBarOption.value = {
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: sorted.map(a => a.bundleName), axisLabel: { rotate: 20, interval: 0 } },
    yAxis: { type: 'value', name: '营收 (¥)' },
    series: [{
      type: 'bar',
      data: sorted.map(a => a.totalRevenue),
      itemStyle: { color: '#409EFF' }
    }]
  }
  funnelOption.value = {
    tooltip: { trigger: 'item', formatter: '{b}: {c}' },
    series: [{
      type: 'funnel',
      left: '10%',
      width: '80%',
      data: [
        { value: analytics.value.reduce((s, a) => s + a.viewCount, 0), name: '浏览量' },
        { value: analytics.value.reduce((s, a) => s + a.cartCount, 0), name: '加购数' },
        { value: analytics.value.reduce((s, a) => s + a.purchaseCount, 0), name: '购买数' }
      ]
    }]
  }
})
</script>
