<template>
  <div class="page">
    <div v-if="loading" class="loading">加载中...</div>
    <template v-else-if="user">
      <div class="header">
        <div class="avatar">👤</div>
        <h2>{{ user.username }}</h2>
        <p>{{ user.phone }}</p>
        <span class="role">{{ user.role === 'ADMIN' ? '管理员' : '普通用户' }}</span>
      </div>
      <div class="info">
        <div class="row"><span>ID</span><span>{{ user.id }}</span></div>
        <div class="row"><span>状态</span><span>{{ user.status === 0 ? '正常' : '已禁用' }}</span></div>
        <div class="row"><span>注册时间</span><span>{{ user.createdAt?.substring(0,10) }}</span></div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useApi } from '@/composables/useApi'

const route = useRoute()
const api = useApi()
const user = ref(null)
const loading = ref(true)

onMounted(async () => {
  try {
    const res = await api.get(`/user/${route.params.id}`)
    user.value = res.data
  } catch (e) { console.error(e) }
  finally { loading.value = false }
})
</script>

<style scoped>
.header { text-align: center; padding: 30px 20px; background: linear-gradient(135deg, #1890ff, #36cfc9); color: #fff; }
.avatar { width: 56px; height: 56px; border-radius: 50%; background: rgba(255,255,255,.3); display: flex; align-items: center; justify-content: center; font-size: 28px; margin: 0 auto 10px; }
.header h2 { font-size: 20px; margin-bottom: 4px; }
.header p { font-size: 14px; opacity: .8; }
.role { display: inline-block; padding: 2px 12px; border-radius: 10px; background: rgba(255,255,255,.3); font-size: 12px; margin-top: 8px; }
.info { margin: 12px 16px; background: #fff; border-radius: 10px; overflow: hidden; }
.row { display: flex; justify-content: space-between; padding: 12px 16px; border-bottom: 1px solid var(--border); font-size: 14px; }
.row:last-child { border-bottom: none; }
.loading { text-align: center; padding: 80px 20px; color: var(--text3); }
</style>
