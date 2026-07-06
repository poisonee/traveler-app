<template>
<div class="page">
  <div class="header"><button @click="$router.back()">←</button><h2>📔 行程日记</h2><button @click="showAdd=true">+ 记一笔</button></div>

  <!-- 统计卡片 -->
  <div class="stats-card" v-if="stats">
    <div class="stat-row"><span>已花费</span><strong>¥{{stats.total_all||0}}</strong></div>
    <div class="stat-detail"><span>🚌交通 ¥{{stats.total_transport||0}}</span><span>🏨住宿 ¥{{stats.total_hotel||0}}</span></div>
    <div class="stat-detail"><span>🍽️餐饮 ¥{{stats.total_food||0}}</span><span>🎫门票 ¥{{stats.total_ticket||0}}</span></div>
    <div class="stat-detail"><span>🛍️购物 ¥{{stats.total_shopping||0}}</span><span>📋其他 ¥{{stats.total_other||0}}</span></div>
    <div class="stat-row" v-if="budgetRemaining !== null"><span>预算剩余</span><strong :class="budgetRemaining<0?'over':''">¥{{budgetRemaining}}</strong></div>
  </div>

  <!-- 日记列表 -->
  <div v-for="d in diaryList" :key="d.id" class="diary-card">
    <div class="diary-header">
      <h3>{{d.title}}</h3>
      <span class="badge" :class="d.is_public===1?'pub':'pri'">{{d.is_public===1?'🌐公开':'🔒私密'}}</span>
    </div>
    <p class="diary-content">{{d.content}}</p>
    <div v-if="d.location" class="diary-loc">📍 {{d.location}}</div>
    <!-- 开支明细 -->
    <div class="expense-box">
      <span v-if="d.expense_transport>0">🚌{{d.expense_transport}}</span>
      <span v-if="d.expense_hotel>0">🏨{{d.expense_hotel}}</span>
      <span v-if="d.expense_food>0">🍽️{{d.expense_food}}</span>
      <span v-if="d.expense_ticket>0">🎫{{d.expense_ticket}}</span>
      <span v-if="d.expense_shopping>0">🛍️{{d.expense_shopping}}</span>
      <span v-if="d.expense_other>0">📋{{d.expense_other}}</span>
      <strong v-if="totalExpense(d)>0">合计 ¥{{totalExpense(d)}}</strong>
    </div>
    <small class="time">{{d.created_at?.substr(0,16)}}</small>
  </div>
  <div v-if="!diaryList.length" class="empty">还没有行程日记，点击 + 记一笔开始记录</div>

  <!-- 添加/编辑弹窗 -->
  <div v-if="showAdd" class="mask" @click.self="showAdd=false">
    <div class="dialog">
      <h3>记一笔</h3>
      <input v-model="form.title" placeholder="标题如: Day1 故宫"/>
      <textarea v-model="form.content" placeholder="记录今天发生了什么..." rows="3"/>
      <input v-model="form.location" placeholder="当前位置（可选）"/>
      <div class="expense-grid">
        <label>🚌交通<input v-model.number="form.expenseTransport" type="number" step="0.01"/></label>
        <label>🏨住宿<input v-model.number="form.expenseHotel" type="number" step="0.01"/></label>
        <label>🍽️餐饮<input v-model.number="form.expenseFood" type="number" step="0.01"/></label>
        <label>🎫门票<input v-model.number="form.expenseTicket" type="number" step="0.01"/></label>
        <label>🛍️购物<input v-model.number="form.expenseShopping" type="number" step="0.01"/></label>
        <label>📋其他<input v-model.number="form.expenseOther" type="number" step="0.01"/></label>
      </div>
      <label>预算剩余<input v-model.number="form.budgetRemaining" type="number" step="0.01"/></label>
      <div class="toggle-row">
        <span>公开到社区</span>
        <input type="checkbox" v-model="form.isPublic" true-value="1" false-value="0"/>
      </div>
      <div class="btns"><button @click="showAdd=false">取消</button><button class="primary" @click="saveDiary">保存</button></div>
    </div>
  </div>
</div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useApi } from '@/composables/useApi'
const route=useRoute();const store=useUserStore();const api=useApi()
const routeId=ref(parseInt(route.params.routeId)||0)
const diaryList=ref([]);const stats=ref(null);const showAdd=ref(false)
const form=ref({title:'',content:'',location:'',isPublic:'0',expenseTransport:0,expenseHotel:0,expenseFood:0,expenseTicket:0,expenseShopping:0,expenseOther:0,budgetRemaining:null})
const budgetRemaining=ref(null)

function totalExpense(d){
  return (d.expense_transport||0)+(d.expense_hotel||0)+(d.expense_food||0)+(d.expense_ticket||0)+(d.expense_shopping||0)+(d.expense_other||0)
}

async function fetch(){
  try{
    const [d,s]=await Promise.all([
      api.get('/trip-diary/list',{userId:store.userId,routeId:routeId.value}),
      api.get('/trip-diary/stats',{routeId:routeId.value})
    ])
    diaryList.value=d.data||[];stats.value=s.data||{}
    if(diaryList.value.length>0){const last=diaryList.value[0];budgetRemaining.value=last.budget_remaining}
  }catch{}
}

async function saveDiary(){
  if(!form.value.title.trim())return alert('请输入标题')
  try{
    await api.post('/trip-diary',{...form.value,userId:store.userId,routeId:routeId.value})
    showAdd.value=false
    form.value={title:'',content:'',location:'',isPublic:'0',expenseTransport:0,expenseHotel:0,expenseFood:0,expenseTicket:0,expenseShopping:0,expenseOther:0,budgetRemaining:null}
    fetch()
  }catch(e){alert('保存失败: '+e.message)}
}

onMounted(fetch)
</script>

<style scoped>
.page{background:#f5f6f8;min-height:100vh;padding-bottom:80px}
.header{background:#fff;display:flex;align-items:center;gap:10px;padding:12px 16px;border-bottom:1px solid #eee}.header button{background:none;border:none;font-size:16px;cursor:pointer}.header h2{font-size:17px;flex:1}.header button:last-child{color:var(--primary);font-size:14px}
.stats-card{margin:12px 16px;padding:14px;background:linear-gradient(135deg,#1890ff,#36cfc9);color:#fff;border-radius:12px}.stat-row{display:flex;justify-content:space-between;font-size:14px;margin-bottom:6px}.stat-detail{display:flex;justify-content:space-between;font-size:11px;opacity:.9;margin:2px 0}.over{color:#ffeb3b}
.diary-card{margin:10px 16px;padding:14px;background:#fff;border-radius:10px}.diary-header{display:flex;justify-content:space-between;align-items:flex-start;margin-bottom:6px}.diary-header h3{font-size:15px}.badge{font-size:10px;padding:2px 6px;border-radius:6px}.badge.pub{background:#f6ffed;color:var(--success)}.badge.pri{background:#fff7e6;color:var(--warning)}
.diary-content{font-size:13px;color:var(--text2);line-height:1.5;margin-bottom:6px}.diary-loc{font-size:12px;color:var(--text3);margin-bottom:6px}
.expense-box{display:flex;flex-wrap:wrap;gap:6px;font-size:11px;color:var(--text2);margin-bottom:6px}.expense-box strong{color:var(--danger)}.time{font-size:11px;color:var(--text3)}
.empty{text-align:center;padding:60px;color:var(--text3);font-size:14px}
.mask{position:fixed;inset:0;background:rgba(0,0,0,.4);display:flex;align-items:center;justify-content:center;z-index:200}
.dialog{background:#fff;border-radius:12px;padding:16px;width:90%;max-width:380px;max-height:85vh;overflow-y:auto}.dialog h3{margin-bottom:10px;font-size:16px}
.dialog input,.dialog textarea{width:100%;padding:8px;margin-bottom:8px;border:1px solid #eee;border-radius:6px;font-size:13px;resize:none}
.expense-grid{display:grid;grid-template-columns:1fr 1fr;gap:6px;margin-bottom:8px}.expense-grid label{font-size:12px;display:flex;flex-direction:column;gap:2px}.expense-grid input{width:100%}
.toggle-row{display:flex;justify-content:space-between;align-items:center;padding:8px 0;font-size:13px}
.btns{display:flex;gap:10px}.btns button{flex:1;padding:10px;border:none;border-radius:8px;cursor:pointer;font-size:14px}.btns .primary{background:var(--primary);color:#fff}
</style>
