<script setup lang="ts">
/**
 * 文件作用：若依式递归菜单节点。
 * DIRECTORY 或包含子节点的菜单渲染为可展开子菜单；MENU 渲染为路由入口。
 * 目录点击只展开/收起，不触发路由跳转；叶子菜单点击才切换页面。
 */
import type { MenuNode } from '../../layout/menu-types'
import { resolveMenuIcon } from '../../layout/icon-map'

defineOptions({ name: 'SidebarMenuItem' })

defineProps<{
  item: MenuNode
  locale: string
}>()

const emit = defineEmits<{ select: [path: string] }>()

function menuLabel(item: MenuNode, locale: string) {
  if (locale === 'ja-JP') return item.nameJa || item.name
  if (locale === 'en-US') return item.nameEn || item.name
  return item.name
}

function hasChildren(item: MenuNode) {
  return item.type === 'DIRECTORY' || item.children.length > 0
}
</script>

<template>
  <el-sub-menu v-if="hasChildren(item)" :index="`dir-${item.id}`">
    <template #title>
      <el-icon><component :is="resolveMenuIcon(item.icon)" /></el-icon>
      <span>{{ menuLabel(item, locale) }}</span>
    </template>

    <SidebarMenuItem
      v-for="child in item.children"
      :key="child.id"
      :item="child"
      :locale="locale"
      @select="emit('select', $event)"
    />
  </el-sub-menu>

  <el-menu-item
    v-else-if="item.type === 'MENU' && item.path"
    :index="item.path"
    @click="emit('select', item.path!)"
  >
    <el-icon><component :is="resolveMenuIcon(item.icon)" /></el-icon>
    <template #title>{{ menuLabel(item, locale) }}</template>
  </el-menu-item>
</template>
