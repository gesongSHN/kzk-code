<script setup lang="ts">
/**
 * 文件作用：本地开发专用的模拟登录入口。
 *
 * 真实公司 SSO 登录页面不属于本项目；去公司后会把这里的演示入口替换为
 * SSO Callback 完成后的本地认证初始化流程。当前页面仅用于在家开发 UI/RBAC。
 */
import {ref} from 'vue'
import {useRouter} from 'vue-router'
import request from '../api/request'

const router = useRouter()
const loading = ref(false)
const errorMessage = ref('')

async function enter() {
  loading.value = true
  errorMessage.value = ''
  try {
    // request 拦截器返回 ApiResult 完整对象，后端数据位于 result.data。
    const result = await request.post('/dev/login') as {
      code: number
      message: string
      data: { token: string; externalUserId: string }
    }

    if (result.code !== 0 || !result.data?.token) {
      throw new Error(result.message || '后端未返回有效的开发凭证')
    }

    // 仅本地 dev 环境使用。正式 SSO 方案确定后替换此存储方式。
    localStorage.setItem('kzk_dev_token', result.data.token)
    await router.replace('/dashboard')
  } catch (error: any) {
    console.error('本地开发登录失败：', error)
    errorMessage.value =
        error.response?.data?.message ||
        error.message ||
        '登录失败，请检查后端是否启动并启用 dev Profile'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div style="min-height:100vh;display:grid;place-items:center;background:#eef3f8;padding:24px">
    <div class="panel" style="width:380px;max-width:100%;text-align:center">
      <h2>KZK Management</h2>
      <p class="muted">本地开发模拟入口；正式环境由公司 SSO 认证</p>
      <el-alert v-if="errorMessage" :title="errorMessage" type="error" :closable="false" show-icon
                style="margin-bottom:16px"/>
      <el-button type="primary" style="width:100%" :loading="loading" @click="enter">
        本地开发进入（演示管理员）
      </el-button>
    </div>
  </div>
</template>
