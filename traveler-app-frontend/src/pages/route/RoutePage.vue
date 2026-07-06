<template>
  <div class="page">
    <div class="header">
      <h2>🗺️ 旅游路线</h2>
      <div class="tabs">
        <span :class="{ active: tab === 0 }" @click="tab = 0">公开路线</span>
        <span :class="{ active: tab === 1 }" @click="tab = 1">全部路线</span>
      </div>
    </div>

    <div v-if="loading" class="loading">加载中...</div>
    <div v-else class="list">
      <div v-for="item in list" :key="item.id" class="card" @click="goDetail(item.id)">
        <div class="card-top">
          <h3>{{ item.name }}</h3>
          <span class="status">{{ statusMap[item.status] || '规划中' }}</span>
        </div>
        <p class="desc">{{ item.description?.substring(0, 50) || '暂无描述' }}</p>
        <div class="meta">
          <span>📅 {{ item.travelDate || '待定' }}</span>
          <span>📆 {{ item.days }}天</span>
          <span>💰 ¥{{ item.budget || 0 }}</span>
        </div>
      </div>
      <div v-if="list.length === 0" class="empty">暂无路线</div>
    </div>

    <button class="fab" @click="createDialog = true">+</button>

    <div v-if="createDialog" class="dialog-mask" @click.self="createDialog = false">
      <div class="dialog">
        <h3>创建路线</h3>
        <input v-model="form.name" placeholder="路线名称" />
        <input v-model="form.description" placeholder="描述（可选）" />
        <input v-model.number="form.days" type="number" placeholder="天数" />
        <input v-model="form.travelDate" type="date" />
        <input v-model.number="form.budget" type="number" placeholder="预算" step="0.01" />
        <div class="dialog-btns">
          <button @click="createDialog = false">取消</button>
          <button class="primary" @click="createRoute">创建</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useApi } from '@/composables/useApi'

const router = useRouter()
const api = useApi()
const list = ref([])
const loading = ref(true)
const tab = ref(0)
const createDialog = ref(false)
const form = ref({ name: '', description: '', days: 1, travelDate: '', budget: 0 })
const statusMap = { 0: '规划中', 1: '进行中', 2: '已完成' }

async function fetch() {
  loading.value = true
  try {
    const url = tab.value === 0 ? '/route/public' : '/route/page'
    const res = await api.get(url, { pageSize: 20 })
    list.value = res.data?.records || []
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

async function createRoute() {
  try {
    await api.post('/route', {
      ...form.value,
      isPublic: 1,
      nodes: [{ sequence: 1, name: form.value.name, scenicId: null }]
    })
    createDialog.value = false
    fetch()
  } catch (e) { alert(e.message) }
}

function goDetail(id) { router.push(`/route/${id}`) }

onMounted(fetch)
</script>

<style scoped>
.page { padding-bottom: 70px; }
.header { background: #fff; padding: 14px 16px; border-bottom: 1px solid var(--border); }
.header h2 { font-size: 18px; margin-bottom: 10px; }
.tabs { display: flex; gap: 16px; }
.tabs span { padding: 4px 12px; border-radius: 14px; font-size: 13px; color: var(--text2); cursor: pointer; }
.tabs span.active { background: var(--primary); color: #fff; }
.card { margin: 10px 16px; padding: 14px; background: #fff; border-radius: 10px; box-shadow: 0 1px 4px rgba(0,0,0,.04); cursor: pointer; }
.card-top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 6px; }
.card-top h3 { font-size: 15px; color: var(--text); }
.status { font-size: 11px; background: #e6f7ff; color: var(--primary); padding: 2px 8px; border-radius: 8px; }
.desc { font-size: 13px; color: var(--text2); margin-bottom: 8px; }
.meta { display: flex; gap: 14px; font-size: 12px; color: var(--text3); }
.fab {
  position: fixed; bottom: 70px; right: 20px;
  width: 48px; height: 48px; border-radius: 50%;
  background: var(--primary); color: #fff; font-size: 26px;
  border: none; box-shadow: 0 4px 12px rgba(24,144,255,.4); cursor: pointer;
  display: flex; align-items: center; justify-content: center;
}
.dialog-mask { position: fixed; inset: 0; background: rgba(0,0,0,.4); display: flex; align-items: center; justify-content: center; z-index: 100; }
.dialog { background: #fff; border-radius: 12px; padding: 20px; width: 85%; max-width: 360px; }
.dialog h3 { font-size: 16px; margin-bottom: 12px; }
.dialog input { width: 100%; padding: 8px 12px; margin-bottom: 8px; border: 1px solid var(--border); border-radius: 6px; font-size: 14px; }
.dialog-btns { display: flex; gap: 10px; margin-top: 10px; }
.dialog-btns button { flex: 1; padding: 10px; border-radius: 8px; border: none; font-size: 14px; cursor: pointer; }
.dialog-btns .primary { background: var(--primary); color: #fff; }
.loading, .empty { text-align: center; padding: 60px 20px; color: var(--text3); font-size: 14px; }
</style>
