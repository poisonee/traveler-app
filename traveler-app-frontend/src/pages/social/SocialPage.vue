<template>
<div class="page">
  <div class="header">
    <h2>💬 社区</h2>
    <div class="header-btns">
      <button @click="$router.push('/help')">🤝 互助</button>
      <button @click="showCreate=true">+ 发动态</button>
    </div>
  </div>
  <div class="tabs">
    <span :class="{on:tab===0}" @click="tab=0">推荐</span>
    <span :class="{on:tab===1}" @click="tab=1">关注</span>
    <span :class="{on:tab===2}" @click="tab=2">话题</span>
  </div>
  <div v-for="p in posts" :key="p.id" class="card" @click="$router.push('/post/'+p.id)">
    <div class="user-row" @click.stop="$router.push('/user/'+p.userId)"><span class="av">{{(p.username||'?')[0]}}</span><strong>{{p.username||'用户'+p.userId}}</strong><small>{{p.createdAt?.substr(0,10)}}</small></div>
    <h3>{{p.title}}</h3>
    <p class="content">{{p.content?.substr(0,100)}}</p>
    <div v-if="p.imageUrls" class="images"><img v-for="(url,i) in p.imageUrls.split(',').slice(0,3)" :key="i" :src="url" /></div>
    <div v-if="p.topics" class="topics"><span v-for="t in p.topics.split(',')" :key="t">#{{t}}</span></div>
    <div v-if="p.location" class="loc">📍 {{p.location}}</div>
    <div class="actions">
      <span @click.stop="like(p)">{{p.liked?'❤️':'🤍'}} {{p.likeCount||0}}</span>
      <span>💬 {{p.commentCount||0}}</span>
      <span @click.stop="collect(p)">{{p.collected?'⭐':'☆'}} 收藏</span>
    </div>
  </div>
  <div v-if="showCreate" class="mask" @click.self="showCreate=false">
    <div class="dialog">
      <h3>发布动态</h3>
      <input v-model="form.title" placeholder="标题" />
      <textarea v-model="form.content" placeholder="分享你的旅行..." rows="3"></textarea>
      <input v-model="form.topics" placeholder="话题标签,逗号分隔" />
      <input v-model="form.location" placeholder="所在地点" />
      <input v-model="imageInput" placeholder="图片URL,逗号分隔" />
      <div class="btns"><button @click="showCreate=false">取消</button><button class="primary" @click="createPost">发布</button></div>
    </div>
  </div>
</div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useApi } from '@/composables/useApi'
const router=useRouter();const api=useApi()
const posts=ref([]);const tab=ref(0);const showCreate=ref(false)
const likedIds=ref(new Set())  // 用Set追踪已经点赞的帖子ID
const form=ref({title:'',content:'',topics:'',location:''});const imageInput=ref('')

async function fetch(){try{const r=await api.get('/social/post/page',{pageSize:30});posts.value=(r.data?.records||[]).map(p=>({...p,liked:likedIds.value.has(p.id),collected:false}));console.log('SocialPage loaded:',posts.value.length,'posts')}catch(e){console.error('SocialPage fetch error:',e)}}
async function like(p){
  if(p.liked){
    try{await api.del('/social/post/'+p.id+'/like')}catch{}
    likedIds.value.delete(p.id);p.liked=false;p.likeCount=Math.max(0,(p.likeCount||1)-1)
  }else{
    try{await api.post('/social/post/'+p.id+'/like')}catch{}
    likedIds.value.add(p.id);p.liked=true;p.likeCount=(p.likeCount||0)+1
  }
}
async function collect(p){p.collected=!p.collected}
async function createPost(){try{await api.post('/social/post',{...form.value,imageUrls:imageInput.value,isPublic:1});showCreate.value=false;fetch()}catch(e){alert(e.message)}}
onMounted(fetch)
</script>

<style scoped>
.page{padding-bottom:10px}.header{background:#fff;padding:14px 16px;display:flex;justify-content:space-between;align-items:center}.header h2{font-size:18px}.header-btns{display:flex;gap:8px}.header-btns button{padding:6px 12px;border-radius:16px;border:1px solid var(--primary);background:#fff;color:var(--primary);font-size:12px;cursor:pointer}
.tabs{display:flex;background:#fff;border-bottom:1px solid #eee;padding:0 16px;gap:20px}.tabs span{padding:8px 0;font-size:14px;color:var(--text2);cursor:pointer;border-bottom:2px solid transparent}.tabs span.on{color:var(--primary);border-bottom-color:var(--primary)}
.card{margin:10px 16px;padding:14px;background:#fff;border-radius:10px;box-shadow:0 1px 4px rgba(0,0,0,.04);cursor:pointer}
.user-row{display:flex;align-items:center;gap:8px;margin-bottom:8px}.av{width:26px;height:26px;border-radius:50%;background:var(--primary);color:#fff;display:flex;align-items:center;justify-content:center;font-size:12px}.user-row strong{font-size:13px}.user-row small{color:var(--text3);font-size:11px;margin-left:auto}
.card h3{font-size:15px;margin-bottom:4px}.content{font-size:13px;color:var(--text2);margin-bottom:8px;line-height:1.4}
.images{display:flex;gap:4px;margin-bottom:8px}.images img{width:80px;height:80px;object-fit:cover;border-radius:6px;flex-shrink:0}
.topics{display:flex;flex-wrap:wrap;gap:6px;margin-bottom:6px}.topics span{font-size:11px;color:var(--primary);background:#f0f5ff;padding:2px 8px;border-radius:8px}
.loc{font-size:11px;color:var(--text3);margin-bottom:6px}
.actions{display:flex;gap:16px;font-size:13px;color:var(--text2)}.actions span{cursor:pointer}
.mask{position:fixed;inset:0;background:rgba(0,0,0,.4);display:flex;align-items:center;justify-content:center;z-index:200}
.dialog{background:#fff;border-radius:12px;padding:20px;width:90%;max-width:360px}.dialog h3{margin-bottom:12px}.dialog input,.dialog textarea{width:100%;padding:8px 12px;margin-bottom:8px;border:1px solid #eee;border-radius:6px;font-size:14px;resize:none}.btns{display:flex;gap:10px}.btns button{flex:1;padding:10px;border:none;border-radius:8px;cursor:pointer}.btns .primary{background:var(--primary);color:#fff}
</style>
