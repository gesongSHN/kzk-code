<script setup lang="ts">
/**
 * 文件作用：左侧导航栏。
 * - 读取后端菜单并转换成多级树。
 * - 支持折叠/展开、目录独立展开、当前路由高亮。
 * - 路由变化时自动展开当前页面的父级目录。
 */
import { computed, onMounted, ref, watch } from 'vue'
import { useI18n } from 'vue-i18n'
import { useRoute, useRouter } from 'vue-router'
import { api } from '../../api/common'
import SidebarMenuItem from '../../components/Sidebar/SidebarMenuItem.vue'
import { buildMenuTree, findMenuAncestors, type MenuNode } from '../menu-types'
import { House, Expand, Fold } from '@element-plus/icons-vue'

const props = defineProps<{ collapsed: boolean }>()
const emit = defineEmits<{ toggle: []; loaded: [menus: MenuNode[]] }>()
const { locale } = useI18n()
const route = useRoute()
const router = useRouter()

const menuTree = ref<MenuNode[]>([])
const loading = ref(false)
const activePath = computed(() => route.path)
const openedMenus = ref<string[]>([])
const menuRenderKey = ref(0)

async function loadMenus() {
  loading.value = true
  try {
    const result: any = await api.menus()
    if (result?.code !== 0) throw new Error(result?.message || '菜单接口返回异常')
    menuTree.value = buildMenuTree(result.data || [])
    emit('loaded', menuTree.value)
    openedMenus.value = findMenuAncestors(menuTree.value, route.path)
    menuRenderKey.value++
  } catch (error) {
    console.error('加载侧边栏菜单失败：', error)
    // 接口失败时不伪造业务菜单；保留工作台入口，方便定位后端问题。
    menuTree.value = []
  } finally {
    loading.value = false
  }
}

function selectMenu(path: string) {
  if (path && route.path !== path) router.push(path)
}

watch(() => route.path, path => {
  openedMenus.value = findMenuAncestors(menuTree.value, path)
  // Element Plus 的 default-openeds 只在初始化时读取，切换路由时通过 key 重新初始化展开状态。
  menuRenderKey.value++
})

onMounted(loadMenus)

defineExpose({ reload: loadMenus })
</script>

<template>
  <aside class="kzk-sidebar" :class="{ 'is-collapsed': collapsed }">
    <div class="sidebar-brand">
      <span class="brand-mark">K</span>
      <span v-if="!collapsed" class="brand-name">KZK 管理平台</span>
    </div>

    <div class="sidebar-scroll">
      <el-menu
        :key="menuRenderKey"
        :default-active="activePath"
        :default-openeds="openedMenus"
        :collapse="collapsed"
        :collapse-transition="false"
        :unique-opened="false"
        @select="selectMenu"
      >
        <el-menu-item index="/dashboard">
          <el-icon><House /></el-icon>
          <template #title>{{ locale === 'ja-JP' ? 'ダッシュボード' : locale === 'en-US' ? 'Dashboard' : '工作台' }}</template>
        </el-menu-item>

        <SidebarMenuItem
          v-for="item in menuTree"
          :key="item.id"
          :item="item"
          :locale="locale"
          @select="selectMenu"
        />
      </el-menu>
    </div>

    <button class="sidebar-collapse" type="button" @click="emit('toggle')">
      <el-icon><component :is="collapsed ? Expand : Fold" /></el-icon>
      <span v-if="!collapsed">{{ locale === 'ja-JP' ? 'メニューを折りたたむ' : locale === 'en-US' ? 'Collapse menu' : '收起菜单' }}</span>
    </button>
  </aside>
</template>
