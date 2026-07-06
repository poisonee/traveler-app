<template>
<div class="page">
  <div class="header"><button class="back" @click="$router.back()">←</button><h2>🤖 AI 智能规划路线</h2></div>

  <!-- ======== 结果展示 ======== -->
  <div class="result" v-if="result">
    <div class="overview-card">
      <h2>{{result.destination}} {{cleanDays}}日游</h2>
      <p class="overview-text">{{cleanOverview}}</p>
      <div class="meta-row"><span>📆 {{cleanDays}}天</span><span>💰 ¥{{cleanBudget}}</span><span>🎯 {{result.style||form.style}}</span></div>
    </div>

    <div class="budget-card" v-if="hasBudget">
      <h3>💸 预算分解</h3>
      <div class="budget-bars">
        <template v-for="(val,key) in result.budgetBreakdown" :key="key">
          <div v-if="val>0" class="bar-row">
            <span class="bar-label">{{key}}</span>
            <div class="bar-track"><div class="bar-fill" :style="{width:(val/totalBudget*100)+'%'}"></div></div>
            <span class="bar-val">¥{{val}}</span>
          </div>
        </template>
      </div>
    </div>

    <div class="tips-card" v-if="hasTips">
      <h3>💡 每日贴士</h3>
      <template v-for="(t,i) in result.dailyTips" :key="i">
        <div v-if="t" class="tip">📌 {{t}}</div>
      </template>
    </div>

    <div class="days-section" v-if="hasDays">
      <h3>🗓️ 每日行程</h3>
      <div v-for="d in result.days" :key="d.day" class="day-card">
        <div class="day-header"><span class="day-badge">Day {{d.day}}</span><h4>{{d.title}}</h4></div>
        <div class="timeline">
          <div v-for="(n,j) in d.nodes" :key="j" class="node">
            <div class="node-dot" :class="'dot-'+mapType(n.type)"></div>
            <div class="node-body">
              <div class="node-top"><strong>{{n.name}}</strong><span class="node-type-tag" :class="'tag-'+mapType(n.type)">{{{scenic:'景点',hotel:'住宿',restaurant:'餐饮',dining:'餐饮',accommodation:'住宿'}[n.type]||'景点'}}</span></div>
              <div class="node-time">🕒 {{n.arriveTime||'09:00'}} - {{n.leaveTime||'17:00'}}</div>
              <div v-if="n.tip" class="node-tip">{{n.tip}}</div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div v-if="!hasDays" class="fallback-msg">
      <p>AI规划遇到了一些问题，但请放心——</p>
      <p>你可以在游缘首页搜索目的地，我们会展示真实的景点、美食、酒店信息供你自由组合路线。</p>
      <button class="fallback-btn" @click="result=null; $router.push('/index')">🏠 去游缘搜索</button>
    </div>

    <div class="actions-bar" v-if="hasDays">
      <button class="act save" @click="saveRoute">💾 保存路线</button>
      <button class="act retry" @click="result=null">🔄 重新规划</button>
    </div>
    <div class="actions-bar" v-else>
      <button class="act retry" @click="result=null">🔄 返回重新规划</button>
    </div>
  </div>

  <!-- ======== 规划前：热门模板 + 表单 ======== -->
  <div v-else class="input-area">
    <div class="section">
      <h3>🔥 热门推荐</h3>
      <div class="hot-grid">
        <div v-for="t in hotTemplates" :key="t.label" class="hot-card" :style="{background:t.color}" @click="pickTemplate(t)">
          <span class="hot-icon">{{t.icon}}</span>
          <div class="hot-info"><strong>{{t.label}}</strong><small>{{t.desc}}</small></div>
          <span class="hot-arrow">→</span>
        </div>
      </div>
    </div>
    <div class="section">
      <h3>✏️ 自定义规划</h3>
      <div class="form-card">
        <div class="field"><span class="field-icon">📍</span><input v-model="form.destination" placeholder="你想去哪里？" /></div>
        <div class="field-row">
          <div class="field half"><span class="field-icon">📆</span><input v-model.number="form.days" type="number" min="1" max="15" placeholder="天数" /></div>
          <div class="field half"><span class="field-icon">💰</span><input v-model.number="form.budget" type="number" min="100" step="500" placeholder="预算" /></div>
        </div>
        <div class="field-label">🎯 旅行风格</div>
        <div class="style-tags"><span v-for="s in styles" :key="s" :class="{on:form.style===s}" @click="form.style=s">{{s}}</span></div>
        <button class="generate-btn" @click="generate" :disabled="loading"><span v-if="loading" class="spinner"></span>{{loading?'AI思考中...':'🤖 开始智能规划'}}</button>
      </div>
    </div>
  </div>
</div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { generateAiRoute } from '@/composables/useAmap'
import { useApi } from '@/composables/useApi'

const router = useRouter(); const api = useApi()
const styles = ['文化古迹','自然风光','美食之旅','亲子游','摄影','休闲度假','户外探险','综合']
const form = ref({ destination: '', days: 3, budget: 3000, style: '综合' })
const result = ref(null); const loading = ref(false)

const hotTemplates = [
  { label:'北京3日', desc:'故宫·长城·胡同', icon:'🏯', color:'linear-gradient(135deg,#ff6b6b,#ee5a24)', dest:'北京', days:3, budget:2500, style:'文化古迹' },
  { label:'杭州2日', desc:'西湖·灵隐·龙井', icon:'🌊', color:'linear-gradient(135deg,#4facfe,#00f2fe)', dest:'杭州', days:2, budget:2000, style:'休闲度假' },
  { label:'成都3日', desc:'火锅·熊猫·都江堰', icon:'🐼', color:'linear-gradient(135deg,#43e97b,#38f9d7)', dest:'成都', days:3, budget:3000, style:'美食之旅' },
  { label:'云南7日', desc:'丽江·大理·香格里拉', icon:'🏔️', color:'linear-gradient(135deg,#a18cd1,#fbc2eb)', dest:'云南', days:7, budget:8000, style:'自然风光' },
  { label:'西安3日', desc:'兵马俑·城墙·回民街', icon:'🏛️', color:'linear-gradient(135deg,#fa709a,#fee140)', dest:'西安', days:3, budget:2000, style:'文化古迹' },
  { label:'上海2日', desc:'外滩·迪士尼·弄堂', icon:'🌃', color:'linear-gradient(135deg,#fccb90,#d57eeb)', dest:'上海', days:2, budget:2500, style:'美食之旅' },
]

function pickTemplate(t) { form.value = { destination: t.dest, days: t.days, budget: t.budget, style: t.style }; generate() }
function mapType(t){ return {dining:'restaurant',accommodation:'hotel'}[t] || t || 'scenic' }

// 清理 AI 返回数据，确保模板中不渲染原始JSON
const cleanDays = computed(() => {
  const d = result.value?.days
  if (!d) return 0
  if (Array.isArray(d)) return d.length
  if (typeof d === 'number') return d
  return form.value.days
})
const cleanBudget = computed(() => {
  const b = result.value?.budget
  if (typeof b === 'number') return b
  if (typeof b === 'string' && !isNaN(b)) return Number(b)
  return form.value.budget
})
const cleanOverview = computed(() => {
  const o = result.value?.overview
  if (!o || (typeof o === 'string' && o.length < 5)) return ''
  return typeof o === 'string' ? o.substring(0, 300) : ''
})

const totalBudget = computed(() => {
  if(!result.value?.budgetBreakdown) return cleanBudget.value
  let sum = 0; for(const v of Object.values(result.value.budgetBreakdown)) sum += Number(v)
  return sum || cleanBudget.value
})
const hasBudget = computed(() => result.value?.budgetBreakdown && Object.keys(result.value.budgetBreakdown).length > 0)
const hasTips = computed(() => result.value?.dailyTips && result.value.dailyTips.length > 0)
const hasDays = computed(() => {
  const d = result.value?.days
  if (!d) return false
  if (!Array.isArray(d)) return false
  if (d.length === 0) return false
  return d.some(day => day?.nodes && Array.isArray(day.nodes) && day.nodes.length > 0)
})

async function generate() {
  if(!form.value.destination) return
  loading.value=true; result.value=null
  try { result.value = await generateAiRoute({...form.value, scenics:[]}) }
  catch(e) { alert('AI规划失败: '+e.message) }
  finally { loading.value=false }
}

async function saveRoute() {
  try {
    const nodes = []
    result.value.days?.forEach(d => { d.nodes?.forEach(n => nodes.push({ sequence: nodes.length+1, name: n.name||'', scenicId: null, arriveTime: n.arriveTime||'09:00', leaveTime: n.leaveTime||'17:00', remark: n.tip||'' })) })
    await api.post('/route', { name: result.value.destination+'游', description: cleanOverview.value, days: cleanDays.value, budget: cleanBudget.value, isPublic: 1, nodes })
    alert('路线已保存！'); router.push('/note')
  } catch(e) { alert('保存失败: '+e.message) }
}
</script>

<style scoped>
.page{background:#f5f6f8;min-height:100vh;padding-bottom:80px}
.header{display:flex;align-items:center;gap:12px;padding:14px 16px;background:linear-gradient(135deg,#722ed1,#1890ff);color:#fff}.back{background:none;border:none;color:#fff;font-size:18px;cursor:pointer}.header h2{font-size:17px}
.input-area{padding-bottom:40px}.section{margin:12px 16px}.section h3{font-size:15px;margin-bottom:10px;color:#222}
.hot-grid{display:flex;flex-wrap:wrap;gap:10px}
.hot-card{flex:1 1 calc(50% - 5px);min-width:calc(50% - 5px);border-radius:14px;padding:14px;color:#fff;display:flex;align-items:center;gap:10px;cursor:pointer;box-shadow:0 4px 16px rgba(0,0,0,.1);transition:transform .15s}
.hot-card:active{transform:scale(.96)}.hot-icon{font-size:32px;flex-shrink:0}.hot-info{flex:1}.hot-info strong{display:block;font-size:14px}.hot-info small{font-size:11px;opacity:.8}.hot-arrow{font-size:18px;opacity:.7}
.form-card{background:#fff;border-radius:14px;padding:16px;box-shadow:0 2px 12px rgba(0,0,0,.04)}
.field{display:flex;align-items:center;gap:8px;margin-bottom:10px;background:#f8f9fb;border-radius:10px;padding:0 12px}.field input{flex:1;border:none;background:none;padding:12px 0;font-size:14px;outline:none}.field-icon{font-size:18px}.field.half{flex:1}
.field-row{display:flex;gap:10px;margin-bottom:10px}.field-label{font-size:13px;color:var(--text2);margin:12px 0 6px}
.style-tags{display:flex;flex-wrap:wrap;gap:8px}.style-tags span{padding:6px 14px;border-radius:16px;font-size:12px;background:#f0f0f0;cursor:pointer}.style-tags span.on{background:var(--primary);color:#fff}
.generate-btn{width:100%;padding:14px;background:linear-gradient(135deg,#722ed1,#1890ff);color:#fff;border:none;border-radius:12px;font-size:16px;margin-top:16px;cursor:pointer;display:flex;align-items:center;justify-content:center;gap:8px}
.generate-btn:disabled{opacity:.7}.spinner{width:18px;height:18px;border:2px solid rgba(255,255,255,.3);border-top-color:#fff;border-radius:50%;animation:spin .8s linear infinite}
@keyframes spin{to{transform:rotate(360deg)}}
.overview-card{background:linear-gradient(135deg,#722ed1,#1890ff);color:#fff;margin:12px 16px;padding:20px;border-radius:14px}.overview-card h2{font-size:20px;margin-bottom:8px}.overview-text{font-size:13px;opacity:.9;line-height:1.5}.meta-row{display:flex;gap:16px;margin-top:12px;font-size:13px}
.budget-card,.tips-card{background:#fff;margin:12px 16px;padding:16px;border-radius:12px}.budget-card h3,.tips-card h3{font-size:15px;margin-bottom:10px}
.bar-row{display:flex;align-items:center;gap:8px;margin-bottom:8px}.bar-label{font-size:12px;width:40px}.bar-track{flex:1;height:8px;background:#f0f0f0;border-radius:4px;overflow:hidden}.bar-fill{height:100%;background:linear-gradient(135deg,#722ed1,#1890ff);border-radius:4px;transition:width .5s}.bar-val{font-size:12px;color:var(--text2);width:40px;text-align:right}
.tip{padding:8px 12px;background:#f6ffed;border-radius:8px;font-size:12px;margin-bottom:6px;color:var(--success)}
.days-section{margin:12px 16px}.days-section h3{font-size:15px;margin-bottom:10px}
.day-card{background:#fff;border-radius:12px;padding:16px;margin-bottom:12px;box-shadow:0 1px 6px rgba(0,0,0,.03)}
.day-header{display:flex;align-items:center;gap:10px;margin-bottom:14px}.day-badge{background:linear-gradient(135deg,#722ed1,#1890ff);color:#fff;padding:3px 12px;border-radius:12px;font-size:12px}.day-header h4{font-size:15px}
.timeline{position:relative;padding-left:20px}.timeline::before{content:'';position:absolute;left:6px;top:0;bottom:0;width:2px;background:#e8e0f0}
.node{position:relative;margin-bottom:12px}.node-dot{position:absolute;left:-20px;top:4px;width:14px;height:14px;border-radius:50%;border:3px solid}
.dot-scenic{border-color:#1890ff;background:#e6f7ff}.dot-hotel{border-color:#52c41a;background:#f6ffed}.dot-restaurant{border-color:#fa8c16;background:#fff7e6}
.node-body{padding-bottom:4px}.node-top{display:flex;align-items:center;gap:6px}.node-type-tag{font-size:10px;padding:1px 8px;border-radius:8px}.tag-hotel{background:#f6ffed;color:var(--success)}.tag-restaurant{background:#fff7e6;color:var(--warning)}.tag-scenic{background:#e6f7ff;color:var(--primary)}
.node-time{font-size:12px;color:var(--text3);margin:2px 0}.node-tip{font-size:11px;color:var(--text2);background:#fafafa;padding:4px 8px;border-radius:6px;margin:4px 0}
.actions-bar{position:fixed;bottom:0;left:0;right:0;background:#fff;padding:12px 16px;display:flex;gap:10px;box-shadow:0 -4px 16px rgba(0,0,0,.06);z-index:50}
.act{flex:1;padding:14px;border:none;border-radius:10px;font-size:15px;cursor:pointer}.act.save{background:linear-gradient(135deg,#722ed1,#1890ff);color:#fff}.act.retry{background:#f5f5f5;color:var(--text)}
.fallback-msg{text-align:center;padding:40px 20px}.fallback-msg p{color:var(--text2);font-size:14px;margin-bottom:10px}.fallback-btn{width:80%;padding:14px;background:var(--primary);color:#fff;border:none;border-radius:10px;font-size:15px;cursor:pointer;margin-top:16px}
</style>
