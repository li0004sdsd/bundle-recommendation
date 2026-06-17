<template>
  <el-card>
    <template #header>
      <div style="display:flex;justify-content:space-between;align-items:center;">
        <span>商品管理</span>
        <div style="display:flex;gap:8px;">
          <el-input v-model="searchKeyword" placeholder="搜索商品" style="width:200px;" clearable @clear="loadProducts" @keyup.enter="handleSearch" />
          <el-select v-model="filterCategory" placeholder="按分类筛选" clearable style="width:150px;" @change="handleCategoryFilter">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
          <el-button type="primary" @click="openDialog()">新增商品</el-button>
        </div>
      </div>
    </template>
    <el-table :data="products" stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="name" label="商品名称" min-width="150" />
      <el-table-column prop="categoryName" label="分类" width="100" />
      <el-table-column label="价格" width="100">
        <template #default="{ row }">¥{{ row.price }}</template>
      </el-table-column>
      <el-table-column prop="stock" label="库存" width="80" />
      <el-table-column label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.active ? 'success' : 'danger'">{{ row.active ? '上架' : '下架' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row.id)">下架</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑商品' : '新增商品'" width="500px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="商品名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="form.categoryId" style="width:100%;">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="价格">
          <el-input-number v-model="form.price" :precision="2" :step="1" style="width:100%;" />
        </el-form-item>
        <el-form-item label="库存">
          <el-input-number v-model="form.stock" :min="0" style="width:100%;" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" rows="3" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.active" active-text="上架" inactive-text="下架" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { productAPI, categoryAPI } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const products = ref([])
const categories = ref([])
const dialogVisible = ref(false)
const searchKeyword = ref('')
const filterCategory = ref(null)
const form = ref({ id: null, name: '', categoryId: null, price: 0, stock: 0, description: '', active: true })

async function loadProducts() {
  products.value = await productAPI.getAll()
}

async function handleSearch() {
  if (searchKeyword.value) {
    products.value = await productAPI.search(searchKeyword.value)
  } else {
    loadProducts()
  }
}

async function handleCategoryFilter(id) {
  if (id) {
    products.value = await productAPI.getByCategory(id)
  } else {
    loadProducts()
  }
}

function openDialog(row = null) {
  form.value = row ? { ...row } : { id: null, name: '', categoryId: null, price: 0, stock: 0, description: '', active: true }
  dialogVisible.value = true
}

async function handleSave() {
  if (form.value.id) {
    await productAPI.update(form.value.id, form.value)
    ElMessage.success('更新成功')
  } else {
    await productAPI.create(form.value)
    ElMessage.success('创建成功')
  }
  dialogVisible.value = false
  loadProducts()
}

async function handleDelete(id) {
  await ElMessageBox.confirm('确定下架此商品吗？', '提示', { type: 'warning' })
  await productAPI.delete(id)
  ElMessage.success('已下架')
  loadProducts()
}

onMounted(async () => {
  [products.value, categories.value] = await Promise.all([productAPI.getAll(), categoryAPI.getAll()])
})
</script>
