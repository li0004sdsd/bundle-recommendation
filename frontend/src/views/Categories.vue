<template>
  <el-card>
    <template #header>
      <div style="display:flex;justify-content:space-between;align-items:center;">
        <span>分类管理</span>
        <el-button type="primary" @click="openDialog()">新增分类</el-button>
      </div>
    </template>
    <el-table :data="categories" stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="分类名称" />
      <el-table-column prop="description" label="描述" />
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑分类' : '新增分类'" width="400px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="分类名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" rows="3" />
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
import { categoryAPI } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const categories = ref([])
const dialogVisible = ref(false)
const form = ref({ id: null, name: '', description: '' })

async function loadCategories() {
  categories.value = await categoryAPI.getAll()
}

function openDialog(row = null) {
  form.value = row ? { ...row } : { id: null, name: '', description: '' }
  dialogVisible.value = true
}

async function handleSave() {
  if (form.value.id) {
    await categoryAPI.update(form.value.id, form.value)
    ElMessage.success('更新成功')
  } else {
    await categoryAPI.create(form.value)
    ElMessage.success('创建成功')
  }
  dialogVisible.value = false
  loadCategories()
}

async function handleDelete(id) {
  await ElMessageBox.confirm('确定删除此分类吗？', '提示', { type: 'warning' })
  await categoryAPI.delete(id)
  ElMessage.success('删除成功')
  loadCategories()
}

onMounted(loadCategories)
</script>
