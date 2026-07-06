<template>
<div class="page">
  <div v-if="loading" class="loading">加载中...</div>
  <template v-else-if="post">
    <div class="header"><button @click="$router.back()">←</button><span>动态详情</span></div>
    <div class="body">
      <div class="user" @click="$router.push('/user/'+post.userId)"><span class="av">{{(post.username||'?')[0]}}</span><strong>{{post.username}}</strong></div>
      <h1>{{post.title}}</h1>
      <p>{{post.content}}</p>
      <div v-if="post.imageUrls" class="imgs"><img v-for="(url,i) in post.imageUrls.split(',')" :key="i" :src="url" /></div>
      <div class="stats">❤️{{post.likeCount}} 💬{{post.commentCount}} 📍{{post.location||'未知'}}</div>
      <button class="like-btn" @click="toggleLike">{{liked?'❤️已赞':'🤍点赞'}}</button>
    </div>
    <div class="comments">
      <h3>评论</h3>
      <div v-for="c in comments" :key="c.id" class="cmt"><strong>用户{{c.userId}}</strong><p>{{c.content}}</p><small>{{c.createdAt?.substr(0,16)}}</small></div>
      <div class="add-cmt"><input v-model="cmtText" placeholder="写评论..." @keyup.enter="addComment" /><button @click="addComment">发送</button></div>
    </div>
  </template>
</div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useApi } from '@/composables/useApi'
const route=useRoute();const api=useApi()
const post=ref(null);const comments=ref([]);const cmtText=ref('');const liked=ref(false);const loading=ref(true)
onMounted(async()=>{
  try{const [p,c]=await Promise.all([api.get('/social/post/'+route.params.id),api.get('/social/comment/post/'+route.params.id)]);post.value=p.data;comments.value=c.data?.records||[]}catch{}finally{loading.value=false}
})
async function toggleLike(){
  if(liked.value){
    try{await api.del('/social/post/'+route.params.id+'/like')}catch{}
    liked.value=false;post.value.likeCount=Math.max(0,(post.value.likeCount||1)-1)
  }else{
    try{await api.post('/social/post/'+route.params.id+'/like')}catch{}
    liked.value=true;post.value.likeCount=(post.value.likeCount||0)+1
  }
}
async function addComment(){if(!cmtText.value.trim())return;try{await api.post('/social/comment',{postId:Number(route.params.id),content:cmtText.value});cmtText.value='';const c=await api.get('/social/comment/post/'+route.params.id);comments.value=c.data?.records||[]}catch(e){alert(e.message)}}
</script>

<style scoped>
.page{background:#fff;min-height:100vh}.header{display:flex;align-items:center;gap:12px;padding:12px 16px;border-bottom:1px solid #eee}.header button{background:none;border:none;font-size:18px;cursor:pointer}.header span{font-size:15px}
.body{padding:16px}.user{display:flex;align-items:center;gap:8px;margin-bottom:12px;cursor:pointer}.av{width:32px;height:32px;border-radius:50%;background:var(--primary);color:#fff;display:flex;align-items:center;justify-content:center;font-size:14px}
h1{font-size:18px;margin-bottom:8px}.body p{font-size:14px;color:var(--text2);line-height:1.6}
.imgs{display:flex;flex-wrap:wrap;gap:8px;margin:12px 0}.imgs img{width:calc(33% - 6px);border-radius:8px;object-fit:cover}
.stats{display:flex;gap:16px;font-size:13px;color:var(--text3);margin:10px 0}
.like-btn{padding:10px 20px;border:1px solid var(--danger);border-radius:20px;background:#fff;color:var(--danger);cursor:pointer}
.comments{padding:16px}h3{font-size:15px;margin-bottom:10px}.cmt{padding:8px 0;border-bottom:1px solid #f5f5f5}.cmt strong{font-size:13px}.cmt p{font-size:13px;color:var(--text2);margin:4px 0}.cmt small{font-size:11px;color:var(--text3)}
.add-cmt{display:flex;gap:8px;margin-top:12px}.add-cmt input{flex:1;padding:8px 12px;border:1px solid #eee;border-radius:16px;font-size:13px}.add-cmt button{padding:8px 16px;border:none;border-radius:16px;background:var(--primary);color:#fff;cursor:pointer}
.loading{text-align:center;padding:80px 20px;color:var(--text3)}
</style>
