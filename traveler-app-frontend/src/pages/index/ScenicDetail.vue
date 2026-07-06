<template>
  <div class="page">
    <div v-if="loading" class="loading">加载中...</div>
    <template v-else-if="data">
      <img :src="data.imageUrl || defaultImg" class="hero" />
      <div class="body">
        <h1>{{ data.name }}</h1>
        <p class="desc">{{ data.description }}</p>
        <div class="tags">
          <span v-if="data.ticketPrice > 0" class="tag red">🎫 ¥{{ data.ticketPrice }}</span>
          <span v-else class="tag green">🎫 免费</span>
          <span class="tag">🕒 {{ data.openTime || '全天' }}</span>
          <span class="tag">👥 {{ data.currentVisitors || 0 }}/{{ data.maxCapacity || '不限' }}</span>
        </div>
        <div class="info-row">
          <span>📍 {{ data.address }}</span>
          <span v-if="data.phone">📞 {{ data.phone }}</span>
        </div>
        <div class="actions">
          <button :class="{ liked }" @click="toggleFavorite">{{ liked ? '❤️ 已收藏' : '🤍 收藏' }}</button>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useApi } from '@/composables/useApi'

const route = useRoute()
const router = useRouter()
const api = useApi()
const data = ref(null)
const loading = ref(true)
const liked = ref(false)
const defaultImg = 'https://picsum.photos/400/300'

async function fetch() {
  try {
    const res = await api.get(`/scenic/${route.params.id}`)
    data.value = res.data
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

async function toggleFavorite() {
  try {
    if (liked.value) {
      await api.del(`/scenic/${route.params.id}/favorite`)
    } else {
      await api.post(`/scenic/${route.params.id}/favorite`)
    }
    liked.value = !liked.value
  } catch (e) {
    alert(e.message)
  }
}

onMounted(fetch)
</script>

<style scoped>
.page { min-height: 100vh; background: #fff; }
.hero { width: 100%; height: 220px; object-fit: cover; }
.body { padding: 16px; }
h1 { font-size: 22px; color: var(--text); margin-bottom: 10px; }
.desc { font-size: 14px; color: var(--text2); line-height: 1.6; margin-bottom: 14px; }
.tags { display: flex; flex-wrap: wrap; gap: 8px; margin-bottom: 14px; }
.tag {
  background: #f0f5ff;
  color: var(--primary);
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
}
.tag.red { background: #fff1f0; color: var(--danger); }
.tag.green { background: #f6ffed; color: var(--success); }
.info-row { display: flex; flex-direction: column; gap: 6px; font-size: 13px; color: var(--text2); margin-bottom: 16px; }
.actions button {
  width: 100%;
  padding: 12px;
  border: 1px solid var(--primary);
  border-radius: 8px;
  background: #fff;
  color: var(--primary);
  font-size: 15px;
  cursor: pointer;
}
.loading { text-align: center; padding: 80px 20px; color: var(--text3); }
</style>
