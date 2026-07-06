<template>
<div class="page">
  <div class="header"><button @click="$router.back()">←</button><h2>浏览历史</h2></div>
  <div v-for="h in history" :key="h.target_id+h.target_type" class="item" @click="go(h)"><span>🕐</span>{{h.target_type}} #{{h.target_id}}<small>{{h.created_at?.substr(0,16)}}</small></div>
  <div v-if="!history.length" class="empty">暂无浏览记录</div>
</div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useApi } from '@/composables/useApi'
const router=useRouter();const store=useUserStore();const api=useApi();const history=ref([])
onMounted(async()=>{try{const r=await api.get('/user/history',{userId:store.userId});history.value=r.data||[]}catch{}})
function go(h){if(h.target_type==='scenic') router.push('/scenic/'+h.target_id)}
</script>
<style scoped>
.page{background:#fff;min-height:100vh}.header{display:flex;align-items:center;gap:12px;padding:12px 16px;border-bottom:1px solid #eee}.header button{background:none;border:none;font-size:18px;cursor:pointer}
.item{padding:14px 16px;border-bottom:1px solid #f5f5f5;font-size:14px;cursor:pointer;display:flex;align-items:center;gap:8px}.item small{margin-left:auto;color:var(--text3);font-size:11px}.empty{text-align:center;padding:60px;color:var(--text3)}
</style>
