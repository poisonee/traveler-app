<template>
<div class="page">
  <div class="header"><button @click="$router.back()">←</button><h2>设置</h2></div>
  <div class="list"><div class="item" @click="clearCache">🗑️ 清除缓存</div><div class="item" @click="showAbout=true">ℹ️ 关于我们</div></div>
  <div class="list"><div class="item danger" @click="logout">🚪 退出登录</div></div>
</div>
</template>
<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
const router=useRouter();const store=useUserStore();const showAbout=ref(false)
function clearCache(){localStorage.clear();alert('缓存已清除')}
function logout(){store.logout();router.push('/login')}
</script>
<style scoped>
.page{background:#f5f6f8;min-height:100vh}.header{background:#fff;display:flex;align-items:center;gap:12px;padding:12px 16px}.header button{background:none;border:none;font-size:18px;cursor:pointer}
.list{margin:12px 16px;background:#fff;border-radius:10px;overflow:hidden}.item{padding:14px 16px;border-bottom:1px solid #f5f5f5;font-size:15px;cursor:pointer}.danger{color:var(--danger)}
</style>
