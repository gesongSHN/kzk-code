<script setup lang="ts">
/**
 * 文件作用：系统菜单管理页面。
 * 提供菜单树查询、新增、编辑、删除，以及父级菜单选择。
 * 父级通过树形下拉选择，不再要求管理员手工输入数据库 ID。
 */
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { api } from '../api/common'

interface MenuRow {
  id: number
  parentId: number | null
  name: string
  nameJa?: string
  nameEn?: string
  type: 'DIRECTORY' | 'MENU' | 'BUTTON'
  path?: string
  component?: string
  permission?: string
  icon?: string
  sort?: number
  enabled?: boolean | number
  children?: MenuRow[]
}

const allRows = ref<MenuRow[]>([])
const keyword = ref('')
const typeFilter = ref('')
const statusFilter = ref('')
const dialogVisible = ref(false)
const saving = ref(false)
const editingId = ref<number | null>(null)

const emptyForm = () => ({
  parentId: 0,
  name: '',
  nameJa: '',
  nameEn: '',
  type: 'MENU' as MenuRow['type'],
  path: '',
  component: '',
  permission: '',
  icon: '',
  sort: 10,
  enabled: true
})
const form = ref(emptyForm())

/** 把接口返回的平级菜单整理为树，供表格和父级选择器共用。 */
function toTree(rows: MenuRow[], excludedId?: number): MenuRow[] {
  const nodes = new Map<number, MenuRow>()
  rows.filter(row => row.id !== excludedId).forEach(row => {
    nodes.set(row.id, { ...row, children: [] })
  })
  const tree: MenuRow[] = []
  nodes.forEach(node => {
    const parent = node.parentId ? nodes.get(Number(node.parentId)) : undefined
    if (parent) parent.children!.push(node)
    else tree.push(node)
  })
  const sort = (items: MenuRow[]) => {
    items.sort((a, b) => (a.sort ?? 0) - (b.sort ?? 0) || a.id - b.id)
    items.forEach(item => sort(item.children || []))
  }
  sort(tree)
  return tree
}

const menuTree = computed(() => toTree(allRows.value))

/** 编辑菜单时不允许把自己或自己的后代选为父级，避免形成循环引用。 */
function parentOptions() {
  // 编辑时排除当前节点及其全部后代，防止把节点挂到自己的子孙下面形成循环。
  if (editingId.value == null) return toTree(allRows.value)

  const tree = toTree(allRows.value)
  const forbidden = new Set<number>([editingId.value])
  const collectDescendants = (items: MenuRow[]) => {
    for (const item of items) {
      if (forbidden.has(item.id)) {
        const mark = (children: MenuRow[]) => children.forEach(child => {
          forbidden.add(child.id)
          mark(child.children || [])
        })
        mark(item.children || [])
        return
      }
      collectDescendants(item.children || [])
    }
  }
  collectDescendants(tree)
  return toTree(allRows.value.filter(row => !forbidden.has(row.id)))
}

/** 过滤支持名称、路由、权限标识，并可按菜单类型和启用状态筛选。 */
const filteredTree = computed(() => {
  const q = keyword.value.trim().toLowerCase()
  const matches = (node: MenuRow): MenuRow | null => {
    const ownMatch = (!q ||
      [node.name, node.nameJa, node.nameEn, node.path, node.permission]
        .some(value => String(value || '').toLowerCase().includes(q))) &&
      (!typeFilter.value || node.type === typeFilter.value) &&
      (!statusFilter.value ||
        (statusFilter.value === 'enabled'
          ? node.enabled === true || node.enabled === 1
          : node.enabled === false || node.enabled === 0))
    const children = (node.children || []).map(matches).filter(Boolean) as MenuRow[]
    if (!ownMatch && children.length === 0) return null
    return { ...node, children }
  }
  return menuTree.value.map(matches).filter(Boolean) as MenuRow[]
})

async function load() {
  const result: any = await api.menus()
  if (result?.code !== 0) throw new Error(result?.message || '菜单加载失败')
  allRows.value = result.data || []
}

function openCreate(parentId = 0) {
  editingId.value = null
  form.value = { ...emptyForm(), parentId }
  dialogVisible.value = true
}

function openEdit(row: MenuRow) {
  editingId.value = row.id
  form.value = {
    ...emptyForm(),
    ...row,
    parentId: row.parentId ?? 0,
    enabled: row.enabled === true || row.enabled === 1
  }
  dialogVisible.value = true
}

const parentTreeProps = { value: 'id', label: 'name', children: 'children', disabled: 'disabled' }

async function save() {
  if (!form.value.name.trim()) {
    ElMessage.warning('请填写中文菜单名称')
    return
  }
  if (form.value.type === 'MENU' && !form.value.path?.trim()) {
    ElMessage.warning('页面菜单需要填写路由地址')
    return
  }
  saving.value = true
  try {
    await api.saveMenu(editingId.value, { ...form.value })
    ElMessage.success(editingId.value ? '菜单修改成功' : '菜单创建成功')
    dialogVisible.value = false
    await load()
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || error.message || '保存失败')
  } finally {
    saving.value = false
  }
}

async function remove(row: MenuRow) {
  try {
    await ElMessageBox.confirm(
      `确定删除「${row.name}」吗？如果存在子菜单或角色授权，后端可能会拒绝删除。`,
      '删除确认',
      { type: 'warning' }
    )
    await api.deleteMenu(row.id)
    ElMessage.success('删除成功')
    await load()
  } catch (error: any) {
    if (error !== 'cancel' && error !== 'close') {
      ElMessage.error(error.response?.data?.message || error.message || '删除失败')
    }
  }
}

onMounted(() => load().catch(error => ElMessage.error(error.message || '菜单加载失败')))
</script>

<template>
  <div class="page-toolbar">
    <div>
      <h2 class="page-title">菜单管理</h2>
      <div class="muted">维护系统目录、页面菜单和按钮权限的层级关系</div>
    </div>
    <el-button type="primary" @click="openCreate()">
      <el-icon><Plus /></el-icon> 新增根菜单
    </el-button>
  </div>

  <div class="panel">
    <!-- 筛选区：关键词、类型、状态；重置可恢复全部菜单。 -->
    <el-form inline class="filter-form" @submit.prevent>
      <el-form-item label="关键词">
        <el-input v-model="keyword" clearable placeholder="名称、路由或权限标识" style="width:220px" />
      </el-form-item>
      <el-form-item label="菜单类型">
        <el-select v-model="typeFilter" clearable placeholder="全部类型" style="width:140px">
          <el-option label="目录" value="DIRECTORY" />
          <el-option label="页面菜单" value="MENU" />
          <el-option label="按钮权限" value="BUTTON" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="statusFilter" clearable placeholder="全部状态" style="width:120px">
          <el-option label="启用" value="enabled" />
          <el-option label="停用" value="disabled" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="load">刷新</el-button>
        <el-button @click="keyword=''; typeFilter=''; statusFilter=''">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="filteredTree" row-key="id" default-expand-all :tree-props="{ children: 'children' }">
      <el-table-column prop="name" label="菜单名称" min-width="180" />
      <el-table-column prop="type" label="类型" width="120">
        <template #default="{ row }">
          {{ row.type === 'DIRECTORY' ? '目录' : row.type === 'MENU' ? '页面菜单' : '按钮权限' }}
        </template>
      </el-table-column>
      <el-table-column prop="path" label="路由地址" min-width="160" />
      <el-table-column prop="permission" label="权限标识" min-width="160" />
      <el-table-column prop="sort" label="排序" width="80" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.enabled === false || row.enabled === 0 ? 'info' : 'success'">
            {{ row.enabled === false || row.enabled === 0 ? '停用' : '启用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" fixed="right" width="230">
        <template #default="{ row }">
          <el-button link type="primary" @click="openCreate(row.id)" v-if="row.type !== 'BUTTON'">添加下级</el-button>
          <el-button link @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
      <template #empty><el-empty description="暂无菜单数据" /></template>
    </el-table>
  </div>

  <el-dialog v-model="dialogVisible" :title="editingId ? '编辑菜单' : '新增菜单'" width="680px" destroy-on-close>
    <el-form :model="form" label-width="110px">
      <el-form-item label="父级菜单">
        <!-- 使用树形下拉；选项显示菜单名称与层级，不暴露数据库 ID 给操作者。 -->
        <el-tree-select
          v-model="form.parentId"
          :data="parentOptions()"
          :props="parentTreeProps"
          node-key="id"
          check-strictly
          default-expand-all
          clearable
          placeholder="选择父级；不选择表示根菜单"
          style="width:100%"
        />
        <div class="form-tip">可选择任意层级的目录作为父级；新增子菜单也可从列表的「添加下级」进入。</div>
      </el-form-item>
      <el-form-item label="菜单类型">
        <el-radio-group v-model="form.type">
          <el-radio-button value="DIRECTORY">目录</el-radio-button>
          <el-radio-button value="MENU">页面菜单</el-radio-button>
          <el-radio-button value="BUTTON">按钮权限</el-radio-button>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="中文名称" required><el-input v-model="form.name" maxlength="50" /></el-form-item>
      <el-form-item label="日文名称"><el-input v-model="form.nameJa" maxlength="50" /></el-form-item>
      <el-form-item label="英文名称"><el-input v-model="form.nameEn" maxlength="50" /></el-form-item>
      <el-form-item v-if="form.type === 'MENU'" label="路由地址" required><el-input v-model="form.path" placeholder="/system/users" /></el-form-item>
      <el-form-item v-if="form.type === 'MENU'" label="页面组件"><el-input v-model="form.component" placeholder="system/users/index" /></el-form-item>
      <el-form-item v-if="form.type === 'BUTTON'" label="权限标识" required><el-input v-model="form.permission" placeholder="system:user:add" /></el-form-item>
      <el-form-item label="图标名称"><el-input v-model="form.icon" placeholder="Setting、User、Folder 等图标白名单名称" /></el-form-item>
      <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" :max="9999" /></el-form-item>
      <el-form-item label="启用状态"><el-switch v-model="form.enabled" active-text="启用" inactive-text="停用" /></el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible=false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="save">保存</el-button>
    </template>
  </el-dialog>
</template>

<style scoped>
.page-toolbar { display:flex; justify-content:space-between; align-items:flex-start; margin-bottom:16px; }
.page-toolbar .page-title { margin-bottom:6px; }
.filter-form { margin-bottom:12px; }
.form-tip { color:var(--el-text-color-secondary); font-size:12px; line-height:1.5; margin-top:5px; }
</style>
