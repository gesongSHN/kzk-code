<script setup lang="ts">
/**
 * 文件作用：用户映射管理页面。
 * 只维护公司 SSO 外部用户与 KZK 内部角色的映射关系，不提供本地用户注册。
 */
import { onMounted, ref } from 'vue'
import { api } from '../api/common'
import { ElMessage } from 'element-plus'

const rows = ref<any[]>([])
const loading = ref(false)
const keyword = ref('')
const status = ref('')
async function load() {
  loading.value = true
  try {
    const result: any = await api.users({ keyword: keyword.value, status: status.value })
    rows.value = result.data || []
  } catch (error: any) {
    ElMessage.error(error.message || '用户映射加载失败')
  } finally { loading.value = false }
}
function reset() { keyword.value = ''; status.value = ''; load() }
onMounted(load)
</script>

<template>
  <h2 class="page-title">用户映射</h2>
  <div class="panel">
    <el-form inline @submit.prevent>
      <el-form-item label="关键词"><el-input v-model="keyword" clearable placeholder="外部用户ID或用户名" @keyup.enter="load" /></el-form-item>
      <el-form-item label="状态">
        <el-select v-model="status" clearable placeholder="全部状态">
          <el-option label="启用" value="enabled"/><el-option label="停用" value="disabled"/>
        </el-select>
      </el-form-item>
      <el-form-item><el-button type="primary" @click="load">查询</el-button><el-button @click="reset">重置</el-button></el-form-item>
    </el-form>
    <el-table :data="rows" v-loading="loading">
      <el-table-column prop="externalUserId" label="SSO用户ID" min-width="180"/>
      <el-table-column prop="username" label="用户名" min-width="140"/>
      <el-table-column prop="displayName" label="显示名称" min-width="140"/>
      <el-table-column prop="status" label="状态" width="100"/>
      <template #empty><el-empty description="暂无用户映射记录"/></template>
    </el-table>
  </div>
</template>
