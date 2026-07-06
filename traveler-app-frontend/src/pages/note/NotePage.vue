<template>
<div class="page">
  <div class="header"><h2>📝 游记</h2><button @click="$router.push('/route/ai')">🤖 AI规划</button></div>
  <div class="tabs"><span :class="{on:tab===0}" @click="tab=0">我的路线</span><span :class="{on:tab===1}" @click="tab=1">游记广场</span><span :class="{on:tab===2}" @click="tab=2">公开日记</span></div>

  <div v-if="loading" class="state-msg">⏳ 加载中...</div>
  <div v-else-if="errMsg" class="state-msg err" @click="loadData">{{errMsg}} (点击重试)</div>

  <div v-else-if="tab===0">
    <div v-for="r in routes" :key="r.id" class="card" @click="$router.push('/route/detail/'+r.id)">
      <h3>{{r.name}}</h3><p>{{r.description}}</p>
      <div class="meta"><span>📅{{r.travelDate||'待定'}}</span><span>📆{{r.days}}天</span><span>💰¥{{r.budget||0}}</span><span class="st">{{['规划','进行中','已完成'][r.status||0]}}</span></div>
    </div>
    <div class="fab" @click="$router.push('/route/ai')">+ AI</div>
  </div>

  <div v-else-if="tab===1">
    <div v-for="n in notes" :key="n.id" class="note-card" @click="$router.push('/note/detail/'+n.id)">
      <img v-if="n.cover_url" :src="n.cover_url" class="cover"/><div v-else class="cover-place">🏞️</div>
      <div class="note-body"><div class="author"><span class="av">{{(n.username||'?')[0]}}</span>{{n.username}}</div><h4>{{n.title}}</h4><small>❤️{{n.like_count}} 💬{{n.comment_count}} 👁{{n.view_count}}</small></div>
    </div>
  </div>

  <div v-else>
    <div v-for="d in diaries" :key="d.id" class="diary-item" @click="$router.push('/route/diary/'+d.route_id)">
      <div class="diary-top"><span class="av">{{(d.username||'?')[0]}}</span><strong>{{d.username}}</strong><span class="pub-badge">🌐公开</span></div>
      <h4>{{d.title}}</h4><p>{{(d.content||'').substring(0,80)}}</p>
      <small>📍{{d.location||'未知'}} 🕒{{d.created_at?.substr(0,16)}}</small>
    </div>
    <div v-if="!diaries.length" class="empty">暂无公开日记</div>
  </div>
</div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useApi } from '@/composables/useApi'
const api=useApi();const tab=ref(0);const routes=ref([]);const notes=ref([]);const diaries=ref([])
const loading=ref(true);const errMsg=ref('')

async function loadData(){
  loading.value=true;errMsg.value=''
  // 三个接口独立加载，一个挂不影响其他
  api.get('/route/page',{pageSize:20}).then(r => { routes.value = r.data?.records || [] }).catch(console.warn)
  api.get('/travel-note/list',{pageSize:20}).then(r => { notes.value = r.data || [] }).catch(console.warn)
  api.get('/trip-diary/public',{pageSize:20}).then(r => { diaries.value = r.data || [] }).catch(console.warn)
  setTimeout(() => { loading.value = false }, 500)
}
onMounted(loadData)
</script>
<style scoped>
.page{padding-bottom:60px}.header{background:#fff;padding:14px 16px;display:flex;justify-content:space-between;align-items:center}.header h2{font-size:18px}.header button{padding:6px 14px;border-radius:16px;border:none;background:var(--primary);color:#fff;font-size:13px;cursor:pointer}
.tabs{display:flex;background:#fff;border-bottom:1px solid #eee}.tabs span{flex:1;text-align:center;padding:10px;font-size:14px;color:var(--text2);cursor:pointer;border-bottom:2px solid transparent}.tabs span.on{color:var(--primary);border-bottom-color:var(--primary)}
.card{margin:10px 16px;padding:14px;background:#fff;border-radius:10px;box-shadow:0 1px 4px rgba(0,0,0,.04);cursor:pointer}.card h3{font-size:15px;margin-bottom:4px}.card p{font-size:13px;color:var(--text2)}.meta{display:flex;gap:12px;font-size:12px;color:var(--text3);margin-top:8px}.st{background:#e6f7ff;color:var(--primary);padding:1px 8px;border-radius:8px}
.note-card{display:flex;margin:10px 16px;background:#fff;border-radius:10px;overflow:hidden;box-shadow:0 1px 4px rgba(0,0,0,.04);cursor:pointer}.cover{width:100px;height:80px;object-fit:cover}.cover-place{width:100px;height:80px;background:#f0f5ff;display:flex;align-items:center;justify-content:center;font-size:30px}.note-body{flex:1;padding:10px}.note-body h4{font-size:14px}.note-body small{font-size:11px;color:var(--text3)}.author{display:flex;align-items:center;gap:6px;font-size:12px;color:var(--text2);margin-bottom:4px}.av{width:20px;height:20px;border-radius:50%;background:var(--primary);color:#fff;display:flex;align-items:center;justify-content:center;font-size:10px}
.diary-item{margin:10px 16px;padding:14px;background:#fff;border-radius:10px;cursor:pointer}.diary-top{display:flex;align-items:center;gap:8px;margin-bottom:6px}.diary-top strong{font-size:13px}.pub-badge{font-size:10px;background:#f6ffed;color:var(--success);padding:2px 6px;border-radius:6px;margin-left:auto}.diary-item h4{font-size:14px;margin-bottom:4px}.diary-item p{font-size:12px;color:var(--text2);margin-bottom:4px}.diary-item small{font-size:11px;color:var(--text3)}
.fab{position:fixed;bottom:70px;right:20px;width:48px;height:48px;border-radius:50%;background:var(--primary);color:#fff;font-size:14px;display:flex;align-items:center;justify-content:center;box-shadow:0 4px 12px rgba(24,144,255,.4);cursor:pointer}.empty{text-align:center;padding:60px;color:var(--text3)}
.state-msg{text-align:center;padding:60px 20px;color:var(--text3);font-size:14px}.state-msg.err{color:var(--danger);cursor:pointer}
</style>
