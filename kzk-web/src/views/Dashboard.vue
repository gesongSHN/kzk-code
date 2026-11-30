<script setup lang="ts">import {onMounted, ref} from 'vue';
import {useI18n} from 'vue-i18n';
import {api} from '../api/common';

const {t} = useI18n();
const data = ref<any>({});
onMounted(async () => {
  data.value = (await api.dashboard() as any).data
})</script>
<template><h2 class="page-title">{{ t('welcome') }}</h2>
  <p class="muted">{{ t('dashboardHint') }}</p>
  <div style="display:grid;grid-template-columns:repeat(3,minmax(0,1fr));gap:16px">
    <div class="panel"><span class="muted">{{ t('mappedUsers') }}</span>
      <div class="stat">{{ data.users ?? 0 }}</div>
    </div>
    <div class="panel"><span class="muted">{{ t('roleCount') }}</span>
      <div class="stat">{{ data.roles ?? 0 }}</div>
    </div>
    <div class="panel"><span class="muted">{{ t('menuCount') }}</span>
      <div class="stat">{{ data.menus ?? 0 }}</div>
    </div>
  </div>
  <div class="panel"><b>{{ t('overview') }}</b>
    <p class="muted">本地开发环境 · RBAC 基础框架 · SSO 尚未接入</p></div>
</template>
