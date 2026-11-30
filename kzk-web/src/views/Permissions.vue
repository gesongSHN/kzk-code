<script setup lang="ts">
/**
 * 文件作用：权限标识查询页面。
 * 展示菜单及按钮权限标识，支持按关键字和权限类型筛选。
 * 具体接口鉴权仍必须由后端执行，前端列表仅用于权限配置查看。
 */
import { onMounted, ref, computed } from 'vue'
import { api } from '../api/common'
import { ElMessage } from 'element-plus'

const rows = ref<any[]>([])
const keyword = ref('')
const type = ref('')
const loading = ref(false)
const filtered = computed(() => rows.value.filter(row => {
  const q = keyword.value.trim().toLowerCase()
  const matchText = !q || `${row.name || ''} ${row.permission || ''} ${row.path || ''}`.toLowerCase().includes(q)
  const matchType = !type.value || row.type === type.value
  return matchText && matchType
}))
async function load() {
  loading.value = true
  try { const result:any = await api.permissions(); rows.value = result.data || [] }
  catch(e:any) { ElMessage.error(e.message || '权限列表加载失败') }
  finally { loading.value = false }
}
function reset() { keyword.value=''; type.value=''; }
onMounted(load)
</script>

<template>
  <h2 class="page-title">权限管理</h2>
  <div class="panel">
    <el-form inline @submit.prevent>
      <el-form-item label="关键词"><el-input v-model="keyword" clearable placeholder="权限名称、标识或路由" @keyup.enter="load"/></el-form-item>
      <el-form-item label="权限类型">
        <el-select v-model="type" clearable placeholder="全部类型">
          <el-option label="页面菜单" value="MENU"/><el-option label="按钮权限" value="BUTTON"/>
        </el-select>
      </el-form-item>
      <el-form-item><el-button type="primary" @click="load">查询</el-button><el-button @click="reset">重置</el-button></el-form-item>
    </el-form>
    <el-table :data="filtered" v-loading="loading">
      <el-table-column prop="name" label="权限名称" min-width="160"/>
      <el-table-column prop="type" label="类型" width="120"/>
      <el-table-column prop="permission" label="权限标识" min-width="200"/>
      <el-table-column prop="path" label="路由地址" min-width="180"/>
      <template #empty><el-empty description="暂无权限数据"/></template>
    </el-table>
  </div>
</template>
