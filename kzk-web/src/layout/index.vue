<script setup lang="ts">
/**
 * 文件作用：KZK 后台管理主布局（若依式）。
 * 组合左侧动态菜单、顶部导航、面包屑、多标签页和页面内容区。
 * 不负责认证协议；本地演示登录仍由 DevLogin.vue 处理，未来 SSO 单独接入。
 */
import { computed, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import Sidebar from './components/Sidebar.vue'
import Navbar from './components/Navbar.vue'
import TagsView from './components/TagsView.vue'

interface PageTag { path: string; title: string; closable: boolean }
const route = useRoute()
const { t } = useI18n()
const collapsed = ref(false)
const dark = ref(localStorage.getItem('kzk_theme') === 'dark')
const tags = ref<PageTag[]>([
  { path: '/dashboard', title: 'dashboard', closable: false }
])

function addOrActivateTag(path: string, title: string) {
  if (!tags.value.some(tag => tag.path === path)) {
    tags.value.push({ path, title, closable: path !== '/dashboard' })
  }
}

watch(() => route.path, path => {
  const title = route.meta.title as string | undefined
  if (title) addOrActivateTag(path, title)
}, { immediate: true })

function handleTagEvent(value: string) {
  // TagsView 用特殊事件通知新增标签，普通事件表示关闭标签。
  if (value.startsWith('__add__:')) {
    const [path, title] = value.replace('__add__:', '').split('|')
    if (path && title) addOrActivateTag(path, title)
    return
  }
  tags.value = tags.value.filter(tag => tag.path !== value)
}

function toggleTheme() {
  dark.value = !dark.value
  localStorage.setItem('kzk_theme', dark.value ? 'dark' : 'light')
  document.documentElement.classList.toggle('kzk-dark', dark.value)
}

if (dark.value) document.documentElement.classList.add('kzk-dark')
</script>

<template>
  <div class="kzk-admin" :class="{ 'sidebar-collapsed': collapsed, 'theme-dark': dark }">
    <Sidebar :collapsed="collapsed" @toggle="collapsed = !collapsed" />
    <div class="kzk-main">
      <Navbar :collapsed="collapsed" :dark="dark" @toggle="collapsed = !collapsed" @toggle-theme="toggleTheme" />
      <TagsView :tags="tags" @close="handleTagEvent" />
      <main class="kzk-page-container">
        <router-view v-slot="{ Component, route: viewRoute }">
          <transition name="fade-transform" mode="out-in">
            <component :is="Component" :key="viewRoute.path" />
          </transition>
        </router-view>
      </main>
      <footer class="kzk-footer">KZK Management System</footer>
    </div>
  </div>
</template>
