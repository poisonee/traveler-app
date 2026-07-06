<template>
  <div class="page">
    <div v-if="loading" class="loading">加载中...</div>
    <template v-else-if="data">
      <div class="body">
        <h1>{{ data.name }}</h1>
        <p class="desc">{{ data.description }}</p>
        <div class="meta">
          <span>📅 {{ data.travelDate || '待定' }}</span>
          <span>📆 {{ data.days }}天</span>
          <span>💰 ¥{{ data.budget || 0 }}</span>
          <span class="status-tag">{{ ['规划中','进行中','已完成'][data.status||0] }}</span>
        </div>
        <div v-if="data.nodes?.length" class="nodes">
          <h3>行程节点</h3>
          <div v-for="(n, i) in data.nodes" :key="i" class="node">
            <div class="node-seq">{{ i+1 }}</div>
            <div class="node-info">
              <strong>{{ n.name }}</strong>
              <span>{{ n.arriveTime }} - {{ n.leaveTime }}</span>
              <span v-if="n.remark">{{ n.remark }}</span>
            </div>
          </div>
        </div>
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

async function fetch() {
  try {
    const res = await api.get(`/route/${route.params.id}`)
    data.value = res.data
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

onMounted(fetch)
</script>

<style scoped>
.page { background: #fff; min-height: 100vh; }
.body { padding: 16px; }
h1 { font-size: 22px; color: var(--text); margin-bottom: 10px; }
.desc { font-size: 14px; color: var(--text2); margin-bottom: 14px; }
.meta { display: flex; flex-wrap: wrap; gap: 10px; font-size: 13px; color: var(--text3); margin-bottom: 16px; }
.status-tag { background: #e6f7ff; color: var(--primary); padding: 2px 8px; border-radius: 8px; }
.nodes { margin-top: 16px; }
.nodes h3 { font-size: 16px; margin-bottom: 10px; }
.node { display: flex; gap: 10px; margin-bottom: 10px; padding: 10px; background: #f9f9f9; border-radius: 8px; }
.node-seq { width: 24px; height: 24px; background: var(--primary); color: #fff; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 12px; flex-shrink: 0; }
.node-info { display: flex; flex-direction: column; gap: 2px; font-size: 13px; color: var(--text2); }
.loading { text-align: center; padding: 80px 20px; color: var(--text3); }
</style>
