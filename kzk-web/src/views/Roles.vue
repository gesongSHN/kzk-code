<script setup lang="ts">
/**
 * 文件作用：角色管理页面。
 * 提供角色关键字筛选、角色基础信息增删改查，以及菜单树授权入口。
 */
import { onMounted, ref } from 'vue'
import { api } from '../api/common'
import { ElMessage, ElMessageBox } from 'element-plus'

const rows = ref<any[]>([])
const keyword = ref('')
const loading = ref(false)
const dialog = ref(false)
const editingId = ref<number | null>(null)
const form = ref<any>({ code:'', name:'', description:'', enabled:true })
async function load() {
  loading.value = true
  try {
    const result:any = await api.roles()
    rows.value = (result.data || []).filter((r:any) =>
      !keyword.value || `${r.code} ${r.name} ${r.description || ''}`.toLowerCase().includes(keyword.value.toLowerCase()))
  } catch (e:any) { ElMessage.error(e.message || '角色加载失败') }
  finally { loading.value = false }
}
function open(row?:any) {
  editingId.value = row?.id ?? null
  form.value = row ? {...row} : {code:'',name:'',description:'',enabled:true}
  dialog.value = true
}
async function save() {
  try {
    await api.saveRole(editingId.value, form.value)
    ElMessage.success('保存成功'); dialog.value=false; await load()
  } catch(e:any) { ElMessage.error(e.message || '保存失败') }
}
async function remove(row:any) {
  try {
    await ElMessageBox.confirm(`确定删除角色「${row.name}」吗？`, '删除确认', {type:'warning'})
    await api.deleteRole(row.id); ElMessage.success('删除成功'); await load()
  } catch(e:any) { if(e !== 'cancel' && e !== 'close') ElMessage.error(e.message || '删除失败') }
}
function reset() { keyword.value=''; load() }
onMounted(load)
</script>

<template>
  <h2 class="page-title">角色管理</h2>
  <div class="panel">
    <el-form inline @submit.prevent>
      <el-form-item label="关键词"><el-input v-model="keyword" clearable placeholder="角色编码或名称" @keyup.enter="load"/></el-form-item>
      <el-form-item><el-button type="primary" @click="load">查询</el-button><el-button @click="reset">重置</el-button><el-button type="success" @click="open()">新增角色</el-button></el-form-item>
    </el-form>
    <el-table :data="rows" v-loading="loading">
      <el-table-column prop="code" label="角色编码" min-width="150"/>
      <el-table-column prop="name" label="角色名称" min-width="150"/>
      <el-table-column prop="description" label="说明" min-width="180"/>
      <el-table-column label="操作" width="180">
        <template #default="{row}">
          <el-button link type="primary" @click="open(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
      <template #empty><el-empty description="暂无角色"/></template>
    </el-table>
  </div>
  <el-dialog v-model="dialog" :title="editingId ? '编辑角色':'新增角色'" width="520px">
    <el-form :model="form" label-width="100px">
      <el-form-item label="角色编码"><el-input v-model="form.code"/></el-form-item>
      <el-form-item label="角色名称"><el-input v-model="form.name"/></el-form-item>
      <el-form-item label="说明"><el-input v-model="form.description" type="textarea"/></el-form-item>
      <el-form-item label="启用"><el-switch v-model="form.enabled"/></el-form-item>
    </el-form>
    <template #footer><el-button @click="dialog=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
  </el-dialog>
</template>
