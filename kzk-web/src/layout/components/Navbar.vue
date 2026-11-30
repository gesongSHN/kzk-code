<script setup lang="ts">
/**
 * 文件作用：顶部导航栏。
 * 提供侧栏折叠按钮、面包屑、语言切换、主题切换和退出入口。
 */
import { useI18n } from 'vue-i18n'
import { useRoute, useRouter } from 'vue-router'
import { computed } from 'vue'
import { Fold, Expand, Sunny, Moon, FullScreen, SwitchButton } from '@element-plus/icons-vue'

const props = defineProps<{ collapsed: boolean; dark: boolean }>()
const emit = defineEmits<{ toggle: []; 'toggle-theme': [] }>()
const { t, locale } = useI18n()
const route = useRoute()
const router = useRouter()

const pageTitle = computed(() => {
  const key = route.meta.title as string | undefined
  return key ? t(key) : t('dashboard')
})

function changeLocale(value: string) {
  locale.value = value
  localStorage.setItem('locale', value)
}

function toggleFullscreen() {
  if (!document.fullscreenElement) document.documentElement.requestFullscreen?.()
  else document.exitFullscreen?.()
}

function logout() {
  localStorage.removeItem('kzk_dev_token')
  router.replace('/dev-login')
}
</script>

<template>
  <header class="kzk-navbar">
    <div class="navbar-left">
      <el-button text circle @click="emit('toggle')">
        <el-icon size="19"><component :is="collapsed ? Expand : Fold" /></el-icon>
      </el-button>
      <el-breadcrumb separator="/">
        <el-breadcrumb-item>{{ t('app') }}</el-breadcrumb-item>
        <el-breadcrumb-item>{{ pageTitle }}</el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <div class="navbar-right">
      <el-select :model-value="locale" size="small" class="language-select" @change="changeLocale">
        <el-option label="简体中文" value="zh-CN" />
        <el-option label="日本語" value="ja-JP" />
        <el-option label="English" value="en-US" />
      </el-select>
      <el-tooltip :content="dark ? t('light') : t('dark')">
        <el-button text circle @click="emit('toggle-theme')">
          <el-icon><component :is="dark ? Sunny : Moon" /></el-icon>
        </el-button>
      </el-tooltip>
      <el-tooltip content="全屏">
        <el-button text circle @click="toggleFullscreen"><el-icon><FullScreen /></el-icon></el-button>
      </el-tooltip>
      <el-dropdown @command="logout">
        <span class="user-entry"><el-avatar :size="28">K</el-avatar><span>演示管理员</span></span>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="logout"><el-icon><SwitchButton /></el-icon>退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </header>
</template>
