<template>
  <div class="page">
    <div class="header"><h2>📝 意见反馈</h2></div>
    <div class="form">
      <select v-model="form.type">
        <option value="功能建议">功能建议</option>
        <option value="BUG反馈">BUG反馈</option>
        <option value="投诉">投诉</option>
        <option value="其他">其他</option>
      </select>
      <input v-model="form.title" placeholder="反馈标题" />
      <textarea v-model="form.content" placeholder="详细描述..." rows="4"></textarea>
      <button class="btn-primary" @click="submit">提交反馈</button>
    </div>
    <div class="list">
      <h3>我的反馈</h3>
      <div v-for="item in list" :key="item.id" class="card">
        <div class="card-top">
          <span class="type">{{ item.type }}</span>
          <span>{{ item.createdAt?.substring(0,10) }}</span>
        </div>
        <h4>{{ item.title }}</h4>
        <p>{{ item.content }}</p>
        <p v-if="item.replyContent" class="reply">📩 回复: {{ item.replyContent }}</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useApi } from '@/composables/useApi'

const api = useApi()
const list = ref([])
const form = ref({ type: '功能建议', title: '', content: '' })

async function fetch() {
  try {
    const res = await api.get('/feedback/my', { pageSize: 20 })
    list.value = res.data?.records || []
  } catch (e) { console.error(e) }
}

async function submit() {
  try {
    await api.post('/feedback', form.value)
    alert('反馈已提交')
    form.value = { type: '功能建议', title: '', content: '' }
    fetch()
  } catch (e) { alert(e.message) }
}

onMounted(fetch)
</script>

<style scoped>
.header { background: #fff; padding: 14px 16px; border-bottom: 1px solid var(--border); }
.header h2 { font-size: 18px; }
.form { padding: 16px; }
.form select, .form input, .form textarea { width: 100%; padding: 10px 12px; margin-bottom: 10px; border: 1px solid var(--border); border-radius: 8px; font-size: 14px; resize: none; }
.btn-primary { width: 100%; padding: 12px; border: none; border-radius: 8px; background: var(--primary); color: #fff; font-size: 15px; cursor: pointer; }
.list { padding: 16px; }
.list h3 { font-size: 15px; margin-bottom: 10px; }
.card { padding: 12px; margin-bottom: 10px; background: #fff; border-radius: 8px; }
.card-top { display: flex; justify-content: space-between; font-size: 12px; color: var(--text3); margin-bottom: 4px; }
.type { background: #e6f7ff; color: var(--primary); padding: 2px 8px; border-radius: 8px; }
.card h4 { font-size: 14px; margin-bottom: 4px; }
.card p { font-size: 13px; color: var(--text2); }
.reply { background: #f6ffed; padding: 8px; border-radius: 6px; margin-top: 8px; color: var(--success); }
</style>
