<template>
  <div class="page">
    <div class="header">
      <h2>🤝 互助问答</h2>
      <button class="btn-create" @click="showCreate = true">+ 求助</button>
    </div>

    <div v-if="loading" class="loading">加载中...</div>
    <div v-else class="list">
      <div v-for="item in list" :key="item.id" class="card">
        <div class="card-top">
          <h3>{{ item.title }}</h3>
          <span :class="['status', item.status === 1 ? 'solved' : '']">
            {{ item.status === 1 ? '✅ 已解决' : '🕐 求助中' }}
          </span>
        </div>
        <p class="content">{{ item.content?.substring(0, 60) }}</p>
        <div class="card-foot">
          <span>👤 用户{{ item.userId }}</span>
          <button class="answer-btn" @click="openAnswer(item)">💡 回答</button>
        </div>
      </div>
      <div v-if="list.length === 0" class="empty">暂无求助</div>
    </div>

    <div v-if="showCreate" class="dialog-mask" @click.self="showCreate = false">
      <div class="dialog">
        <h3>发布求助</h3>
        <input v-model="helpForm.title" placeholder="标题" />
        <textarea v-model="helpForm.content" placeholder="描述你的问题..." rows="3"></textarea>
        <div class="dialog-btns">
          <button @click="showCreate = false">取消</button>
          <button class="primary" @click="createHelp">发布</button>
        </div>
      </div>
    </div>

    <div v-if="answerTarget" class="dialog-mask" @click.self="answerTarget = null">
      <div class="dialog">
        <h3>回答问题</h3>
        <p class="q-title">{{ answerTarget.title }}</p>
        <textarea v-model="answerText" placeholder="你的回答..." rows="3"></textarea>
        <div class="dialog-btns">
          <button @click="answerTarget = null">取消</button>
          <button class="primary" @click="submitAnswer">提交</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useApi } from '@/composables/useApi'

const api = useApi()
const list = ref([])
const loading = ref(true)
const showCreate = ref(false)
const helpForm = ref({ title: '', content: '', type: '路线', scenicId: null })
const answerTarget = ref(null)
const answerText = ref('')

async function fetch() {
  try {
    const res = await api.get('/help/page', { pageSize: 20 })
    list.value = res.data?.records || []
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

async function createHelp() {
  try {
    await api.post('/help', helpForm.value)
    showCreate.value = false
    fetch()
  } catch (e) { alert(e.message) }
}

function openAnswer(item) { answerTarget.value = item; answerText.value = '' }

async function submitAnswer() {
  try {
    await api.post('/help/answer', { helpId: answerTarget.value.id, content: answerText.value })
    answerTarget.value = null
    fetch()
  } catch (e) { alert(e.message) }
}

onMounted(fetch)
</script>

<style scoped>
.page { padding-bottom: 10px; }
.header { background: #fff; padding: 14px 16px; display: flex; justify-content: space-between; align-items: center; border-bottom: 1px solid var(--border); }
.header h2 { font-size: 18px; }
.btn-create { padding: 6px 14px; border-radius: 16px; border: none; background: var(--primary); color: #fff; font-size: 13px; cursor: pointer; }
.card { margin: 10px 16px; padding: 14px; background: #fff; border-radius: 10px; box-shadow: 0 1px 4px rgba(0,0,0,.04); }
.card-top { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 6px; }
.card-top h3 { font-size: 15px; flex: 1; }
.status { font-size: 11px; padding: 2px 8px; border-radius: 8px; background: #fff7e6; color: var(--warning); white-space: nowrap; margin-left: 8px; }
.status.solved { background: #f6ffed; color: var(--success); }
.content { font-size: 13px; color: var(--text2); margin-bottom: 8px; }
.card-foot { display: flex; justify-content: space-between; align-items: center; font-size: 12px; color: var(--text3); }
.answer-btn { padding: 4px 12px; border: 1px solid var(--primary); border-radius: 12px; background: #fff; color: var(--primary); font-size: 12px; cursor: pointer; }
.dialog-mask { position: fixed; inset: 0; background: rgba(0,0,0,.4); display: flex; align-items: center; justify-content: center; z-index: 100; }
.dialog { background: #fff; border-radius: 12px; padding: 20px; width: 85%; max-width: 360px; }
.dialog h3 { margin-bottom: 12px; }
.dialog .q-title { font-size: 13px; color: var(--text2); margin-bottom: 8px; }
.dialog input, .dialog textarea { width: 100%; padding: 8px 12px; margin-bottom: 8px; border: 1px solid var(--border); border-radius: 6px; font-size: 14px; resize: none; }
.dialog-btns { display: flex; gap: 10px; }
.dialog-btns button { flex: 1; padding: 10px; border-radius: 8px; border: none; font-size: 14px; cursor: pointer; }
.dialog-btns .primary { background: var(--primary); color: #fff; }
.loading, .empty { text-align: center; padding: 60px 20px; color: var(--text3); font-size: 14px; }
</style>
