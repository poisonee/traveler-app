<template>
  <div class="page">
    <div v-if="loading" class="loading">加载中...</div>
    <template v-else-if="data">
      <div class="body">
        <h1>{{ data.name }}</h1>
        <p class="desc">{{ data.description }}</p>
        <div class="row">📍 {{ data.address }}</div>
        <div class="row">📞 {{ data.phone || '暂无' }}</div>
        <div class="row">📅 {{ data.createdAt?.substring(0,10) }}</div>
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
const data = ref(null)
const loading = ref(true)

onMounted(async () => {
  try {
    const res = await api.get(`/merchant/${route.params.id}`)
    data.value = res.data
  } catch (e) { console.error(e) }
  finally { loading.value = false }
})
</script>

<style scoped>
.page { background: #fff; min-height: 100vh; }
.body { padding: 16px; }
h1 { font-size: 20px; margin-bottom: 10px; }
.desc { font-size: 14px; color: var(--text2); margin-bottom: 14px; }
.row { padding: 10px 0; border-bottom: 1px solid var(--border); font-size: 14px; color: var(--text2); }
.loading { text-align: center; padding: 80px 20px; color: var(--text3); }
</style>
