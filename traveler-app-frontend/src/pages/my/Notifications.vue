<template>
<div class="page">
  <div class="header"><button @click="$router.back()">←</button><h2>🔔 消息通知</h2></div>
  <div v-if="list.length===0" class="empty">暂无通知</div>
  <div v-for="n in list" :key="n.id" class="item" :class="{unread:n.is_read===0}" @click="go(n)">
    <div class="item-icon">{{iconFor(n.type)}}</div>
    <div class="item-body">
      <strong>{{n.title}}</strong>
      <p>{{n.content||''}}</p>
      <small>{{n.created_at?.substr(0,16)}}</small>
    </div>
    <span v-if="n.is_read===0" class="dot"></span>
  </div>
</div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useApi } from '@/composables/useApi'
const router=useRouter();const store=useUserStore();const api=useApi();const list=ref([])
onMounted(async()=>{
  try{const r=await api.get('/notification/list',{userId:store.userId,pageSize:50});list.value=r.data||[]}catch{}
})
function iconFor(t){return t==='like'?'❤️':t==='comment'?'💬':t==='follow'?'👤':'📢'}
async function go(n){
  try{if(n.is_read===0)await api.put('/notification/'+n.id+'/read');n.is_read=1}catch{}
  if(n.target_type==='post'&&n.target_id)router.push('/post/'+n.target_id)
}
</script>
<style scoped>
.page{background:#fff;min-height:100vh}.header{display:flex;align-items:center;gap:12px;padding:12px 16px;border-bottom:1px solid #eee}.header button{background:none;border:none;font-size:18px;cursor:pointer}
.item{display:flex;align-items:flex-start;gap:10px;padding:14px 16px;border-bottom:1px solid #f5f5f5;cursor:pointer}.item.unread{background:#f0f7ff}
.item-icon{font-size:22px;flex-shrink:0}.item-body{flex:1}.item-body strong{font-size:14px;display:block}.item-body p{font-size:12px;color:var(--text2);margin:4px 0}.item-body small{font-size:11px;color:var(--text3)}
.dot{width:8px;height:8px;border-radius:50%;background:var(--danger);flex-shrink:0;margin-top:6px}
.empty{text-align:center;padding:80px 20px;color:var(--text3)}
</style>
