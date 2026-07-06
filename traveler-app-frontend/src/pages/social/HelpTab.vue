<template>
<div class="page">
  <div class="header"><button @click="$router.back()">←</button><h2>🤝 互助问答</h2><button @click="showAsk=true">+ 求助</button></div>
  <div v-for="h in helps" :key="h.id" class="card">
    <div class="top"><h3>{{h.title}}</h3><span :class="h.status===1?'solved':''">{{h.status===1?'✅已解决':'🕐求助中'}}</span></div>
    <p>{{h.content?.substr(0,80)}}</p>
    <div class="foot"><small>👤用户{{h.userId}}</small><button @click="openAnswer(h)">💡回答</button></div>
    <div v-if="answerTarget===h.id" class="answer-box">
      <textarea v-model="answerText" placeholder="输入你的回答..." rows="2"></textarea>
      <button @click="submitAnswer(h.id)">提交</button>
    </div>
  </div>
  <div v-if="showAsk" class="mask" @click.self="showAsk=false">
    <div class="dialog"><h3>发布求助</h3><input v-model="askForm.title" placeholder="标题" /><textarea v-model="askForm.content" placeholder="描述你的问题..." rows="3"></textarea><div class="btns"><button @click="showAsk=false">取消</button><button class="p" @click="createHelp">发布</button></div></div>
  </div>
</div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useApi } from '@/composables/useApi'
const api=useApi();const helps=ref([]);const showAsk=ref(false);const askForm=ref({title:'',content:''});const answerTarget=ref(null);const answerText=ref('')
onMounted(async()=>{try{const r=await api.get('/help/page',{pageSize:30});helps.value=r.data?.records||[]}catch{}})
async function createHelp(){try{await api.post('/help',{...askForm.value,type:'路线',scenicId:null});showAsk.value=false;const r=await api.get('/help/page',{pageSize:30});helps.value=r.data?.records||[]}catch(e){alert(e.message)}}
function openAnswer(h){answerTarget.value=answerTarget.value===h.id?null:h.id;answerText.value=''}
async function submitAnswer(hid){try{await api.post('/help/answer',{helpId:hid,content:answerText.value});answerTarget.value=null;const r=await api.get('/help/page',{pageSize:30});helps.value=r.data?.records||[]}catch(e){alert(e.message)}}
</script>

<style scoped>
.page{background:#f5f6f8;min-height:100vh;padding-bottom:20px}.header{background:#fff;padding:12px 16px;display:flex;align-items:center;gap:10px;border-bottom:1px solid #eee}.header button{background:none;border:none;font-size:15px;cursor:pointer}.header h2{font-size:17px;flex:1}.header button:last-child{color:var(--primary)}
.card{margin:10px 16px;padding:14px;background:#fff;border-radius:10px}.top{display:flex;justify-content:space-between;align-items:flex-start;margin-bottom:6px}.top h3{font-size:15px}.top span{font-size:11px;background:#fff7e6;color:var(--warning);padding:2px 8px;border-radius:8px;white-space:nowrap;margin-left:8px}.top span.solved{background:#f6ffed;color:var(--success)}
.card p{font-size:13px;color:var(--text2)}.foot{display:flex;justify-content:space-between;align-items:center;margin-top:10px}.foot small{color:var(--text3)}.foot button{padding:4px 12px;border:1px solid var(--primary);border-radius:12px;background:#fff;color:var(--primary);font-size:12px;cursor:pointer}
.answer-box{margin-top:10px}.answer-box textarea{width:100%;padding:8px;border:1px solid #eee;border-radius:8px;resize:none;font-size:13px}.answer-box button{margin-top:6px;padding:6px 16px;border:none;border-radius:8px;background:var(--primary);color:#fff;cursor:pointer}
.mask{position:fixed;inset:0;background:rgba(0,0,0,.4);display:flex;align-items:center;justify-content:center;z-index:200}
.dialog{background:#fff;border-radius:12px;padding:20px;width:90%;max-width:360px}.dialog h3{margin-bottom:12px}.dialog input,.dialog textarea{width:100%;padding:8px 12px;margin-bottom:8px;border:1px solid #eee;border-radius:6px;font-size:14px;resize:none}.btns{display:flex;gap:10px}.btns button{flex:1;padding:10px;border:none;border-radius:8px;cursor:pointer}.btns .p{background:var(--primary);color:#fff}
</style>
