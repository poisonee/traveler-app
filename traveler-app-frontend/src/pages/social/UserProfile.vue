<template>
<div class="page">
  <div v-if="loading" class="loading">加载中...</div>
  <template v-else>
    <div class="header">
      <button @click="$router.back()">←</button>
      <div class="info" v-if="user">
        <div class="av" :style="{background:user.cover_url?'url('+user.cover_url+')':''}">{{(user.username||'?')[0]}}</div>
        <h2>{{user.username}}</h2>
        <p v-if="user.bio">{{user.bio}}</p>
        <div class="counts"><span>{{user.followers||0}} 粉丝</span><span>{{user.following||0}} 关注</span><span>{{user.postCount||0}} 动态</span></div>
        <button v-if="userId!=='1'" @click="toggleFollow">{{following?'已关注':'+ 关注'}}</button>
      </div>
    </div>
    <div class="tabs"><span :class="{on:utab===0}" @click="utab=0">动态</span><span :class="{on:utab===1}" @click="utab=1">收藏</span><span :class="{on:utab===2}" @click="utab=2">路线</span></div>
    <div v-for="p in userPosts" :key="p.id" class="post" @click="$router.push('/post/'+p.id)">
      <h4>{{p.title}}</h4><p>{{p.content?.substr(0,60)}}</p><small>❤️{{p.likeCount}} 💬{{p.commentCount}} {{p.createdAt?.substr(0,10)}}</small>
    </div>
  </template>
</div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useApi } from '@/composables/useApi'
const route=useRoute();const api=useApi();const userId=route.params.id
const user=ref(null);const userPosts=ref([]);const utab=ref(0);const following=ref(false);const loading=ref(true)
onMounted(async()=>{
  try{const r=await api.get('/user/'+userId+'/profile');user.value=r.data}catch{}
  try{const r=await api.get('/user/'+userId+'/posts');userPosts.value=r.data||[]}catch{}
  loading.value=false
})
function toggleFollow(){following.value=!following.value}
</script>

<style scoped>
.page{background:#fff;min-height:100vh}.header{background:linear-gradient(135deg,#1890ff,#36cfc9);color:#fff;padding:16px}.header button{background:none;border:none;color:#fff;font-size:18px;cursor:pointer;margin-bottom:12px}
.info{text-align:center}.av{width:64px;height:64px;border-radius:50%;background:rgba(255,255,255,.3);display:flex;align-items:center;justify-content:center;font-size:26px;margin:0 auto 8px;background-size:cover}.info h2{font-size:20px}.info p{font-size:13px;opacity:.8;margin:4px 0}
.counts{display:flex;justify-content:center;gap:20px;margin:10px 0;font-size:13px}.info button{padding:6px 24px;border:1px solid #fff;border-radius:16px;background:transparent;color:#fff;margin-top:6px;cursor:pointer}
.tabs{display:flex;padding:0 16px;gap:20px;border-bottom:1px solid #eee}.tabs span{padding:10px 0;font-size:14px;cursor:pointer;border-bottom:2px solid transparent}.tabs span.on{color:var(--primary);border-bottom-color:var(--primary)}
.post{margin:10px 16px;padding:12px;background:#f9f9f9;border-radius:8px;cursor:pointer}.post h4{font-size:14px}.post p{font-size:12px;color:var(--text2)}.post small{font-size:11px;color:var(--text3)}
.loading{text-align:center;padding:80px 20px;color:var(--text3)}
</style>
