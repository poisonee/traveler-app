<template>
<div class="page">
  <div class="header"><button @click="$router.back()">←</button><h2>我的收藏</h2></div>
  <div v-for="s in scenics" :key="s.id" class="card" @click="$router.push('/scenic/'+s.id)">
    <img v-if="s.imageUrl" :src="s.imageUrl" class="thumb" /><div v-else class="thumb-place">🏞️</div>
    <div><h4>{{s.name}}</h4><p>{{s.address}}</p></div>
  </div>
</div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { useApi } from '@/composables/useApi'
const api=useApi();const scenics=ref([])
onMounted(async()=>{try{const r=await api.get('/scenic/page',{pageSize:20});scenics.value=r.data?.records||[]}catch{}})
</script>
<style scoped>
.page{background:#fff;min-height:100vh}.header{display:flex;align-items:center;gap:12px;padding:12px 16px;border-bottom:1px solid #eee}.header button{background:none;border:none;font-size:18px;cursor:pointer}
.card{display:flex;gap:10px;padding:12px 16px;border-bottom:1px solid #f5f5f5;cursor:pointer}.thumb{width:60px;height:48px;border-radius:6px;object-fit:cover}.thumb-place{width:60px;height:48px;border-radius:6px;background:#f0f5ff;display:flex;align-items:center;justify-content:center;font-size:20px}.card h4{font-size:14px}.card p{font-size:12px;color:var(--text3)}
</style>
