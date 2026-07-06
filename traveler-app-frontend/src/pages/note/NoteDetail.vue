<template>
<div class="page">
  <div v-if="loading" class="loading">加载中...</div>
  <template v-else-if="note">
    <img v-if="note.cover_url" :src="note.cover_url" class="cover"/>
    <div class="body">
      <div class="author" @click="$router.push('/user/'+note.user_id)"><span class="av">{{(note.username||'?')[0]}}</span>{{note.username}}<small>{{note.created_at?.substr(0,10)}}</small></div>
      <h1>{{note.title}}</h1>
      <div class="content" v-html="note.content"></div>
      <div class="stats">
        <span @click="toggleLike">{{liked?'❤️':'🤍'}} {{note.like_count||0}}</span>
        <span>💬 {{note.comment_count||0}}</span>
        <span>👁 {{note.view_count||0}}</span>
      </div>
    </div>
    <div class="comments-section">
      <h3>评论 ({{comments.length}})</h3>
      <div v-for="c in comments" :key="c.id" class="cmt">
        <strong>@{{c.username||'用户'+c.user_id}}</strong>
        <p>{{c.content}}</p>
        <small>{{c.created_at?.substr(0,16)}}</small>
      </div>
      <div class="add-cmt">
        <input v-model="cmtText" placeholder="写评论..." @keyup.enter="addComment"/>
        <button @click="addComment">发送</button>
      </div>
    </div>
  </template>
</div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useApi } from '@/composables/useApi'
const route=useRoute();const store=useUserStore();const api=useApi()
const note=ref(null);const comments=ref([]);const cmtText=ref('');const liked=ref(false);const loading=ref(true)

onMounted(async()=>{
  try{
    const [n,c,lk]=await Promise.all([
      api.get('/travel-note/'+route.params.id),
      api.get('/travel-note/'+route.params.id+'/comments'),
      api.get('/travel-note/'+route.params.id+'/liked',{userId:store.userId})
    ])
    note.value=n.data;comments.value=c.data||[];liked.value=lk.data?.liked||false
  }catch{}finally{loading.value=false}
})

async function toggleLike(){
  try{
    if(liked.value){await api.del('/travel-note/'+route.params.id+'/like?userId='+store.userId)}
    else{await api.post('/travel-note/'+route.params.id+'/like',{userId:store.userId})}
    liked.value=!liked.value;note.value.like_count+=liked.value?1:-1
  }catch{}
}

async function addComment(){
  if(!cmtText.value.trim())return
  try{
    await api.post('/travel-note/'+route.params.id+'/comment',{userId:store.userId,content:cmtText.value})
    cmtText.value='';const c=await api.get('/travel-note/'+route.params.id+'/comments');comments.value=c.data||[]
  }catch(e){alert(e.message)}
}
</script>

<style scoped>
.page{background:#fff;min-height:100vh}.cover{width:100%;height:200px;object-fit:cover}
.body{padding:16px}.author{display:flex;align-items:center;gap:8px;margin-bottom:12px;cursor:pointer}.av{width:32px;height:32px;border-radius:50%;background:var(--primary);color:#fff;display:flex;align-items:center;justify-content:center;font-size:14px}.author small{color:var(--text3);font-size:12px;margin-left:auto}
h1{font-size:20px;margin-bottom:12px}.content{font-size:14px;line-height:1.8;color:var(--text2)}
.stats{display:flex;gap:20px;margin:16px 0;font-size:14px}.stats span{cursor:pointer;user-select:none}
.comments-section{border-top:8px solid #f5f6f8;padding:16px}.comments-section h3{margin-bottom:12px;font-size:15px}.cmt{padding:8px 0;border-bottom:1px solid #f5f5f5}.cmt strong{font-size:13px;color:var(--text)}.cmt p{font-size:13px;color:var(--text2);margin:4px 0}.cmt small{font-size:11px;color:var(--text3)}
.add-cmt{display:flex;gap:8px;margin-top:12px}.add-cmt input{flex:1;padding:8px 12px;border:1px solid #eee;border-radius:16px;font-size:13px}.add-cmt button{padding:8px 16px;border:none;border-radius:16px;background:var(--primary);color:#fff;cursor:pointer}
.loading{text-align:center;padding:80px 20px;color:var(--text3)}
</style>
