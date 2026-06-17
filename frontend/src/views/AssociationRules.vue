<template>
  <div>
    <el-card style="margin-bottom:16px;">
      <template #header>关联规则挖掘参数</template>
      <el-form :model="params" inline>
        <el-form-item label="最小支持度">
          <el-input-number v-model="params.minSupport" :min="0.01" :max="1" :step="0.01" :precision="2" />
        </el-form-item>
        <el-form-item label="最小置信度">
          <el-input-number v-model="params.minConfidence" :min="0.01" :max="1" :step="0.01" :precision="2" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadRules" :loading="loading">开始挖掘</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    <el-card style="margin-bottom:16px;">
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center;">
          <span>关联规则结果</span>
          <el-button type="success" @click="autoGenerateBundles" :loading="generating">一键生成推荐组合</el-button>
        </div>
      </template>
      <el-table :data="rules" stripe>
        <el-table-column label="商品A" min-width="150" prop="productAName" />
        <el-table-column label="→" width="40" align="center" />
        <el-table-column label="商品B" min-width="150" prop="productBName" />
        <el-table-column label="支持度" width="100">
          <template #default="{ row }">{{ (row.support * 100).toFixed(2) }}%</template>
        </el-table-column>
        <el-table-column label="置信度" width="100">
          <template #default="{ row }">{{ (row.confidence * 100).toFixed(2) }}%</template>
        </el-table-column>
        <el-table-column label="提升度" width="100" prop="lift" />
        <el-table-column label="共现次数" width="100" prop="coOccurrenceCount" />
        <el-table-column label="置信度条形" width="160">
          <template #default="{ row }">
            <el-progress :percentage="Math.round(row.confidence * 100)" :stroke-width="12" />
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    <el-card>
      <template #header>支持度-置信度散点图</template>
      <v-chart :option="scatterOption" style="height:350px;" autoresize />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { ScatterChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, GridComponent } from 'echarts/components'
import { rulesAPI, bundleAPI, productAPI } from '../api'
import { ElMessage } from 'element-plus'

use([CanvasRenderer, ScatterChart, TitleComponent, TooltipComponent, GridComponent])

const rules = ref([])
const loading = ref(false)
const generating = ref(false)
const params = ref({ minSupport: 0.1, minConfidence: 0.3 })
const scatterOption = ref({})

async function loadRules() {
  loading.value = true
  try {
    rules.value = await rulesAPI.getRules(params.value.minSupport, params.value.minConfidence)
    updateScatterChart()
  } finally {
    loading.value = false
  }
}

function updateScatterChart() {
  scatterOption.value = {
    tooltip: {
      trigger: 'item',
      formatter: params => {
        const d = params.data
        return `${d[3]} → ${d[4]}<br/>支持度: ${(d[0]*100).toFixed(2)}%<br/>置信度: ${(d[1]*100).toFixed(2)}%<br/>提升度: ${d[2]}`
      }
    },
    xAxis: { name: '支持度', type: 'value', axisLabel: { formatter: v => (v*100).toFixed(0)+'%' } },
    yAxis: { name: '置信度', type: 'value', axisLabel: { formatter: v => (v*100).toFixed(0)+'%' } },
    series: [{
      type: 'scatter',
      symbolSize: d => Math.max(10, d[2] * 8),
      data: rules.value.map(r => [r.support, r.confidence, r.lift, r.productAName, r.productBName]),
      itemStyle: { color: '#409EFF', opacity: 0.7 }
    }]
  }
}

async function autoGenerateBundles() {
  generating.value = true
  try {
    const topRules = rules.value.filter(r => r.lift > 1).slice(0, 5)
    const allProducts = await productAPI.getActive()
    const productMap = Object.fromEntries(allProducts.map(p => [p.id, p]))
    for (const rule of topRules) {
      const pA = productMap[rule.productAId]
      const pB = productMap[rule.productBId]
      if (pA && pB) {
        await bundleAPI.create({
          name: `${pA.name} + ${pB.name} 推荐组合`,
          description: `基于关联规则自动生成，置信度${(rule.confidence*100).toFixed(0)}%`,
          discountRate: 0.05,
          bundleType: 'AUTO',
          active: true,
          products: [{ productId: pA.id, quantity: 1 }, { productId: pB.id, quantity: 1 }]
        })
      }
    }
    ElMessage.success(`成功生成 ${topRules.length} 个推荐组合`)
  } catch (e) {
    ElMessage.error('生成失败，请先挖掘关联规则')
  } finally {
    generating.value = false
  }
}

onMounted(loadRules)
</script>
