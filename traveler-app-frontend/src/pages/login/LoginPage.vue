<template>
<div class="page">
  <div class="top"><h1>🏔️ 旅行者</h1><p>开启你的智慧旅行</p></div>
  <div class="form">
    <div v-if="mode==='phone'" class="fm">
      <h2>手机号登录</h2>
      <input v-model="phone" placeholder="手机号" type="tel" />
      <input v-model="smsCode" placeholder="验证码（测试123456）" />
      <button class="btn" @click="loginPhone">登录</button>
      <p class="switch">没有账号？<a @click="mode='register'">立即注册</a> | <a @click="mode='qq'">QQ</a> | <a @click="mode='wx'">微信</a></p>
    </div>
    <div v-else-if="mode==='qq'" class="fm">
      <h2>QQ 登录</h2>
      <p class="info">点击下方按钮跳转QQ授权页面</p>
      <button class="btn qq" @click="loginQQ">🐧 QQ登录</button>
      <p class="switch"><a @click="mode='phone'">返回手机号登录</a></p>
    </div>
    <div v-else-if="mode==='register'" class="fm">
      <h2>注册账号</h2>
      <input v-model="regForm.username" placeholder="用户名" />
      <input v-model="regForm.phone" placeholder="手机号" type="tel" />
      <input v-model="regForm.password" placeholder="密码(6-20位)" type="password" />
      <button class="btn" @click="doRegister">注册</button>
      <p class="switch">已有账号？<a @click="mode='phone'">返回登录</a></p>
    </div>
    <div v-else class="fm">
      <h2>微信登录</h2>
      <p class="info">点击下方按钮跳转微信授权页面</p>
      <button class="btn wx" @click="loginWx">💚 微信登录</button>
      <p class="switch"><a @click="mode='phone'">返回手机号登录</a></p>
    </div>
  </div>
  <p class="tip">测试手机号: 13800138000 验证码: 123456</p>
</div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
const router=useRouter()
const store=useUserStore()
const mode=ref('phone');const phone=ref('');const smsCode=ref('123456')
const regForm=ref({phone:'',username:'',password:'',verifyCode:'123456'})

async function loginPhone(){
  if(!phone.value) return
  try{await store.login(phone.value,'123456');router.push('/my')}catch(e){alert('登录失败: '+e.message)}
}
async function doRegister(){
  try{
    await store.register({phone:regForm.value.phone,username:regForm.value.username,password:regForm.value.password,verifyCode:regForm.value.verifyCode})
    alert('注册成功，请登录');mode.value='phone'
  }catch(e){alert('注册失败: '+e.message)}
}
function loginQQ(){alert('QQ登录需要配置AppID');loginPhone()}
function loginWx(){alert('微信登录需要配置AppID');loginPhone()}
</script>

<style scoped>
.page{min-height:100vh;display:flex;flex-direction:column;align-items:center;background:#f5f6f8}
.top{text-align:center;padding:60px 20px 30px}.top h1{font-size:32px;color:var(--primary)}.top p{color:var(--text3);margin-top:8px}
.form{width:85%;max-width:340px;background:#fff;padding:24px;border-radius:12px;box-shadow:0 4px 12px rgba(0,0,0,.06)}
.fm h2{font-size:18px;margin-bottom:16px}.fm input{width:100%;padding:10px;margin-bottom:12px;border:1px solid #eee;border-radius:8px;font-size:14px}.info{font-size:13px;color:var(--text3);margin-bottom:12px}
.btn{width:100%;padding:12px;border:none;border-radius:8px;background:var(--primary);color:#fff;font-size:15px;cursor:pointer}.btn.qq{background:#12B7F5}.btn.wx{background:#07C160}
.switch{margin-top:12px;text-align:center;font-size:13px;color:var(--text3)}.switch a{color:var(--primary);cursor:pointer}
.tip{margin-top:20px;font-size:12px;color:var(--text3)}
</style>
