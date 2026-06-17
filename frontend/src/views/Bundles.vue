<template>
  <el-card>
    <template #header>
      <div style="display:flex;justify-content:space-between;align-items:center;">
        <span>组合管理</span>
        <el-button type="primary" @click="openDialog()">新建组合</el-button>
      </div>
    </template>
    <el-table :data="bundles" stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="name" label="组合名称" min-width="150" />
      <el-table-column label="原价" width="100">
        <template #default="{ row }">¥{{ row.originalPrice?.toFixed(2) }}</template>
      </el-table-column>
      <el-table-column label="折后价" width="100">
        <template #default="{ row }">¥{{ row.bundlePrice?.toFixed(2) }}</template>
      </el-table-column>
      <el-table-column label="折扣" width="80">
        <template #default="{ row }">{{ ((row.discountRate || 0) * 100).toFixed(0) }}%折扣</template>
      </el-table-column>
      <el-table-column label="类型" width="90">
        <template #default="{ row }">
          <el-tag :type="row.bundleType === 'AUTO' ? 'warning' : 'primary'">{{ row.bundleType === 'AUTO' ? '自动生成' : '手动创建' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.active ? 'success' : 'danger'">{{ row.active ? '启用' : '禁用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="浏览/加购/购买" width="140">
        <template #default="{ row }">{{ row.viewCount }}/{{ row.cartCount }}/{{ row.purchaseCount }}</template>
      </el-table-column>
      <el-table-column label="操作" width="220">
        <template #default="{ row }">
          <el-button size="small" @click="viewDetail(row)">详情</el-button>
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑组合' : '新建组合'" width="700px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="组合名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" rows="2" />
        </el-form-item>
        <el-form-item label="折扣率">
          <el-input-number v-model="form.discountRate" :min="0" :max="0.99" :step="0.01" :precision="2" />
          <span style="margin-left:8px;color:#909399;">（如 0.10 表示打9折）</span>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.active" active-text="启用" inactive-text="禁用" />
        </el-form-item>
        <el-form-item label="组合商品">
          <div v-for="(bp, idx) in form.products" :key="idx" style="display:flex;gap:8px;margin-bottom:8px;">
            <el-select v-model="bp.productId" placeholder="选择商品" style="width:250px;">
              <el-option v-for="p in allProducts" :key="p.id" :label="`${p.name} (¥${p.price})`" :value="p.id" />
            </el-select>
            <el-input-number v-model="bp.quantity" :min="1" :max="99" style="width:100px;" />
            <el-button type="danger" circle @click="form.products.splice(idx, 1)"><el-icon><Delete /></el-icon></el-button>
          </div>
          <el-button @click="form.products.push({ productId: null, quantity: 1 })">+ 添加商品</el-button>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="组合详情" width="500px">
      <div v-if="detailBundle">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="组合名称">{{ detailBundle.name }}</el-descriptions-item>
          <el-descriptions-item label="类型">{{ detailBundle.bundleType }}</el-descriptions-item>
          <el-descriptions-item label="原价">¥{{ detailBundle.originalPrice?.toFixed(2) }}</el-descriptions-item>
          <el-descriptions-item label="折后价">¥{{ detailBundle.bundlePrice?.toFixed(2) }}</el-descriptions-item>
          <el-descriptions-item label="浏览量">{{ detailBundle.viewCount }}</el-descriptions-item>
          <el-descriptions-item label="加购数">{{ detailBundle.cartCount }}</el-descriptions-item>
          <el-descriptions-item label="购买数">{{ detailBundle.purchaseCount }}</el-descriptions-item>
          <el-descriptions-item label="总营收">¥{{ detailBundle.totalRevenue }}</el-descriptions-item>
        </el-descriptions>
        <el-divider>组合商品</el-divider>
        <el-table :data="detailBundle.products" size="small">
          <el-table-column prop="productName" label="商品名称" />
          <el-table-column label="单价">
            <template #default="{ row }">¥{{ row.productPrice }}</template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" width="80" />
        </el-table>
      </div>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { bundleAPI, productAPI } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const bundles = ref([])
const allProducts = ref([])
const dialogVisible = ref(false)
const detailVisible = ref(false)
const detailBundle = ref(null)
const form = ref({ id: null, name: '', description: '', discountRate: 0, active: true, products: [] })

async function loadBundles() {
  bundles.value = await bundleAPI.getAll()
}

function openDialog(row = null) {
  if (row) {
    form.value = { ...row, products: row.products ? row.products.map(p => ({ productId: p.productId, quantity: p.quantity })) : [] }
  } else {
    form.value = { id: null, name: '', description: '', discountRate: 0, active: true, products: [] }
  }
  dialogVisible.value = true
}

async function viewDetail(row) {
  detailBundle.value = await bundleAPI.getById(row.id)
  detailVisible.value = true
}

async function handleSave() {
  const payload = { ...form.value }
  if (payload.id) {
    await bundleAPI.update(payload.id, payload)
    ElMessage.success('更新成功')
  } else {
    await bundleAPI.create(payload)
    ElMessage.success('创建成功')
  }
  dialogVisible.value = false
  loadBundles()
}

async function handleDelete(id) {
  await ElMessageBox.confirm('确定删除此组合吗？', '提示', { type: 'warning' })
  await bundleAPI.delete(id)
  ElMessage.success('删除成功')
  loadBundles()
}

onMounted(async () => {
  [bundles.value, allProducts.value] = await Promise.all([bundleAPI.getAll(), productAPI.getActive()])
})
</script>
