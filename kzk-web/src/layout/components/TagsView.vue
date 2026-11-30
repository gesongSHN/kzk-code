<script setup lang="ts">
/**
 * 文件作用：若依式多标签页。
 * 每次进入有 title 的路由时添加标签；工作台标签固定不可关闭。
 * 点击标签切换路由，关闭标签时自动跳转相邻标签。
 */
import { computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Close } from '@element-plus/icons-vue'

interface PageTag { path: string; title: string; closable: boolean }
const props = defineProps<{ tags: PageTag[] }>()
const emit = defineEmits<{ close: [path: string] }>()
const route = useRoute()
const router = useRouter()

const activePath = computed(() => route.path)

watch(() => route.fullPath, () => {
  const title = route.meta.title as string | undefined
  if (!title) return
  if (!props.tags.some(tag => tag.path === route.path)) {
    // 父组件维护标签状态，避免组件内部出现两份状态。
    emit('close', `__add__:${route.path}|${title}`)
  }
}, { immediate: true })

function closeTag(tag: PageTag) {
  if (!tag.closable) return
  const index = props.tags.findIndex(item => item.path === tag.path)
  const next = props.tags[index + 1] || props.tags[index - 1]
  emit('close', tag.path)
  if (activePath.value === tag.path && next) router.push(next.path)
}
</script>

<template>
  <div class="kzk-tags-view">
    <div
      v-for="tag in tags"
      :key="tag.path"
      class="tag-item"
      :class="{ active: activePath === tag.path }"
      @click="router.push(tag.path)"
    >
      <span>{{ tag.title }}</span>
      <el-icon v-if="tag.closable" class="tag-close" @click.stop="closeTag(tag)"><Close /></el-icon>
    </div>
  </div>
</template>
