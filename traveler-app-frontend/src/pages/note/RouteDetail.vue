<template>
<div class="page">
  <div v-if="loading" class="loading">加载中...</div>
  <template v-else-if="data">
    <div class="hero"><button class="back" @click="$router.back()">←</button><h1>{{data.name}}</h1><p>{{data.description}}</p></div>
    <div class="body">
      <div class="meta"><span>📅{{data.travelDate||'待定'}}</span><span>📆{{data.days}}天</span><span>💰¥{{data.budget||0}}</span><span class="st">{{['规划','进行中','已完成'][data.status||0]}}</span></div>
      <div v-if="data.nodes?.length" class="nodes">
        <h3>行程节点</h3>
        <div v-for="(n,i) in data.nodes" :key="i" class="node"><span class="seq">{{i+1}}</span><div><strong>{{n.name}}</strong><small>{{n.arriveTime}}-{{n.leaveTime}}</small></div></div>
      </div>
      <div class="actions">
        <button v-if="data.status===0" @click="setStatus(1)">▶️ 开始行程</button>
        <button v-if="data.status===1" @click="setStatus(2)">✅ 完成行程</button>
        <button @click="togglePublish">{{data.isPublic?'🔒 取消公开':'🌐 公开发布'}}</button>
        <button class="diary" @click="$router.push('/route/diary/'+data.id)">📔 行程日记</button>
        <button class="del" @click="del">🗑️ 删除</button>
      </div>
    </div>
  </template>
</div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useApi } from '@/composables/useApi'
const route=useRoute();const router=useRouter();const api=useApi()
const data=ref(null);const loading=ref(true)
onMounted(async()=>{try{const r=await api.get('/route/'+route.params.id);data.value=r.data}catch{}finally{loading.value=false}})
async function setStatus(s){const act=s===1?'start':'complete';await api.put('/route/'+route.params.id+'/'+act);data.value.status=s}
async function togglePublish(){if(data.value.isPublic)await api.put('/route/'+route.params.id+'/unpublish');else await api.put('/route/'+route.params.id+'/publish');data.value.isPublic=data.value.isPublic?0:1}
async function del(){if(confirm('确认删除？')){await api.del('/route/'+route.params.id);router.push('/note')}}
</script>
<style scoped>
.page{background:#fff;min-height:100vh}.hero{background:linear-gradient(135deg,#1890ff,#36cfc9);color:#fff;padding:12px 16px 30px}.back{background:none;border:none;color:#fff;font-size:18px;cursor:pointer;margin-bottom:8px}.hero h1{font-size:20px}.hero p{font-size:13px;opacity:.8;margin-top:6px}
.body{padding:16px}.meta{display:flex;gap:10px;font-size:13px;flex-wrap:wrap;margin-bottom:16px}.st{background:#e6f7ff;color:var(--primary);padding:2px 10px;border-radius:8px;font-size:11px}
.nodes h3{margin-bottom:10px}.node{display:flex;gap:10px;padding:10px;background:#f9f9f9;border-radius:8px;margin-bottom:8px}.seq{width:24px;height:24px;background:var(--primary);color:#fff;border-radius:50%;display:flex;align-items:center;justify-content:center;font-size:12px;flex-shrink:0}.node small{display:block;color:var(--text3);font-size:11px;margin-top:2px}
.actions{margin-top:20px;display:flex;flex-direction:column;gap:8px}.actions button{padding:12px;border:1px solid var(--primary);border-radius:8px;background:#fff;color:var(--primary);font-size:14px;cursor:pointer}.actions button.diary{background:#fff7e6;border-color:var(--warning);color:var(--warning)}.actions button.del{border-color:var(--danger);color:var(--danger)}
.loading{text-align:center;padding:80px 20px;color:var(--text3)}
</style>
