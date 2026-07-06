<template>
<div class="page">
  <div class="header"><button @click="$router.back()">←</button><h2>编辑资料</h2><button class="save-btn" @click="save">保存</button></div>
  <div class="form">
    <div class="avatar-section" @click="triggerUpload">
      <input ref="fileInput" type="file" accept="image/*" style="display:none" @change="onFileChange" />
      <div class="avatar-preview" :style="{backgroundImage: previewUrl ? 'url('+previewUrl+')' : 'none'}">
        <span v-if="!previewUrl">{{(form.username||'?')[0]}}</span>
        <div v-if="uploading" class="upload-overlay">⏳</div>
      </div>
      <p class="hint">点击更换头像</p>
    </div>
    <label>用户名</label><input v-model="form.username" />
    <label>简介</label><textarea v-model="form.bio" rows="2" placeholder="介绍一下自己..."></textarea>
    <label>性别</label><select v-model="form.gender"><option :value="null">保密</option><option :value="1">男</option><option :value="0">女</option></select>
    <label>生日</label><input type="date" v-model="form.birthday" />
  </div>
</div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useApi } from '@/composables/useApi'
const router=useRouter();const store=useUserStore();const api=useApi()
const form=ref({username:'',avatar:'',bio:'',gender:null,birthday:''})
const previewUrl=ref('')
const uploading=ref(false)
const fileInput=ref(null)

onMounted(async()=>{
  if(store.user){
    Object.assign(form.value,{username:store.user.username||'',avatar:store.user.avatar||'',bio:store.user.bio||'',gender:store.user.gender||null,birthday:store.user.birthday||''})
    previewUrl.value = store.user.avatar || ''
  }
})

function triggerUpload(){ fileInput.value?.click() }

async function onFileChange(e){
  const file = e.target.files[0]
  if(!file) return
  if(file.size > 5*1024*1024){ alert('图片不能超过5MB'); return }
  uploading.value = true
  try {
    const reader = new FileReader()
    reader.onload = async (ev) => {
      const base64 = ev.target.result
      const res = await api.post('/upload/image', { userId: String(store.userId), data: base64, originalName: file.name })
      form.value.avatar = res.data.url
      previewUrl.value = res.data.url
      uploading.value = false
    }
    reader.readAsDataURL(file)
  } catch(e) { alert('上传失败'); uploading.value = false }
}

async function save(){
  try{
    await api.put('/user/'+store.userId+'/profile',{...form.value})
    await store.fetchProfile()
    router.back()
  }catch(e){alert(e.message)}
}
</script>
<style scoped>
.page{background:#fff;min-height:100vh}.header{display:flex;align-items:center;gap:12px;padding:12px 16px;border-bottom:1px solid #eee}.header button{background:none;border:none;font-size:18px;cursor:pointer}.save-btn{color:var(--primary);font-size:15px;margin-left:auto}
.form{padding:16px}
.avatar-section{text-align:center;padding:20px 0;cursor:pointer}.avatar-preview{width:80px;height:80px;border-radius:50%;background:var(--primary);color:#fff;display:flex;align-items:center;justify-content:center;font-size:32px;margin:0 auto;background-size:cover;background-position:center;position:relative}.upload-overlay{position:absolute;inset:0;border-radius:50%;background:rgba(0,0,0,.4);display:flex;align-items:center;justify-content:center;font-size:24px}.hint{font-size:12px;color:var(--primary);margin-top:8px}
label{display:block;font-size:13px;color:var(--text2);margin:12px 0 4px}.form input,.form textarea,.form select{width:100%;padding:10px;border:1px solid #eee;border-radius:8px;font-size:14px;resize:none}
</style>
