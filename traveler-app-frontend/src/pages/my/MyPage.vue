<template>
<div class="page">
  <div class="header" @click="goEdit">
    <div class="user-row">
      <div class="avatar" :style="{backgroundImage:user?.avatar?'url('+user.avatar+')':'none'}">{{(user?.username||'?')[0]}}</div>
      <div>
        <h2>{{user?.username||'点击登录'}}</h2>
        <p>{{user?.bio||'这个人很懒，什么都没写'}}</p>
      </div>
      <span class="arrow">›</span>
    </div>
    <div class="stats">
      <span @click.stop="$router.push('/user/'+userId)">{{user?.followers||0}} 粉丝</span>
      <span @click.stop="$router.push('/user/'+userId)">{{user?.following||0}} 关注</span>
      <span>{{user?.postCount||0}} 动态</span>
    </div>
  </div>
  <div class="menu-grid">
    <div class="menu-item" @click="$router.push('/note')"><span>🗺️</span><span>我的路线</span></div>
    <div class="menu-item" @click="$router.push('/my/collection')"><span>❤️</span><span>我的收藏</span></div>
    <div class="menu-item" @click="$router.push('/my/history')"><span>🕐</span><span>浏览历史</span></div>
    <div class="menu-item" @click="$router.push('/my/notifications')"><span>🔔</span><span>消息<span v-if="store.unreadCount" class="badge">{{store.unreadCount}}</span></span></div>
    <div class="menu-item" @click="$router.push('/help')"><span>🤝</span><span>互助问答</span></div>
    <div class="menu-item" @click="$router.push('/my/settings')"><span>⚙️</span><span>设置</span></div>
  </div>
  <div class="section"><h3>🏆 旅行成就</h3><div class="badges"><span v-for="a in achievements" :key="a.label" :title="a.label">{{a.icon}} {{a.count}}</span></div></div>
  <div class="section" style="text-align:center"><button v-if="!isLoggedIn" class="login-btn" @click="$router.push('/login')">登录 / 注册</button></div>
</div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useApi } from '@/composables/useApi'

const router=useRouter();const store=useUserStore();const api=useApi()
const user=computed(()=>store.user)
const userId=computed(()=>store.userId||1)
const isLoggedIn=computed(()=>store.isLoggedIn)
const achievements=ref([
  {icon:'🏞️',label:'打卡景区',count:0},{icon:'📝',label:'写游记',count:0},{icon:'🗺️',label:'创建路线',count:0}
])

onMounted(async()=>{
  if(store.isLoggedIn){
    try{const r=await api.get('/user/'+store.userId+'/profile');store.user=r.data;achievements.value[0].count=r.data.scenicCount||0;achievements.value[2].count=r.data.routeCount||0}catch{}
    try{const r=await api.get('/travel-note/list',{pageSize:1});achievements.value[1].count=r.data?.length||0}catch{}
    store.fetchUnread()
  }
})
function goEdit(){router.push('/my/edit')}
</script>

<style scoped>
.page{background:var(--bg);min-height:100vh;padding-bottom:60px}
.header{background:linear-gradient(135deg,#1890ff,#36cfc9);color:#fff;padding:20px 16px 24px}
.user-row{display:flex;align-items:center;gap:12px;cursor:pointer}.avatar{width:52px;height:52px;border-radius:50%;background:rgba(255,255,255,.3);display:flex;align-items:center;justify-content:center;font-size:22px;background-size:cover}.user-row h2{font-size:18px}.user-row p{font-size:12px;opacity:.8;margin-top:2px}.arrow{font-size:24px;margin-left:auto}
.stats{display:flex;justify-content:space-around;margin-top:16px;font-size:14px}.stats span{cursor:pointer}
.menu-grid{display:flex;flex-wrap:wrap;padding:16px;gap:12px}.menu-item{width:calc(20% - 10px);text-align:center;padding:12px 0;background:#fff;border-radius:10px;cursor:pointer;display:flex;flex-direction:column;gap:4px;font-size:12px;color:var(--text)}.menu-item span:first-child{font-size:24px}
.section{margin:0 16px 12px;background:#fff;border-radius:10px;padding:16px}.section h3{font-size:14px;margin-bottom:10px}.badges{display:flex;justify-content:space-around}.badges span{text-align:center;font-size:13px}
.badge{position:absolute;top:-4px;right:-10px;background:var(--danger);color:#fff;font-size:10px;min-width:16px;height:16px;border-radius:8px;display:flex;align-items:center;justify-content:center;padding:0 4px}.menu-item{position:relative}
.login-btn{width:100%;padding:12px;background:var(--primary);color:#fff;border:none;border-radius:8px;font-size:15px;cursor:pointer}
</style>
