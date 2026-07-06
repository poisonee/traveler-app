<template>
<div class="mask" @click.self="$emit('close')">
  <div class="panel">
    <!-- 搜索框 -->
    <div class="search-top">
      <div class="search-input-wrap">
        <span class="s-icon">🔍</span>
        <input ref="input" v-model="kw" placeholder="搜索目的地、景点、美食、酒店..." @keyup.enter="doSearch" />
        <span v-if="kw" class="clear-btn" @click="kw='';results=[]">✕</span>
      </div>
      <button class="cancel-btn" @click="$emit('close')">取消</button>
    </div>

    <!-- 搜索结果 -->
    <template v-if="searched && allResults.length">
      <!-- 分类Tab -->
      <div class="cat-tabs">
        <span v-for="c in categories" :key="c.key"
              :class="{on:activeCat===c.key}"
              @click="switchCat(c.key)">
          {{c.icon}} {{c.label}}
          <small v-if="countFor(c.key)">{{countFor(c.key)}}</small>
        </span>
      </div>

      <!-- 结果列表 -->
      <div class="results">
        <div v-for="r in filteredResults" :key="r.amapId" class="card" @click="$emit('select', r.amapId)">
          <div class="card-img-wrap">
            <img v-if="r.photos&&r.photos[0]" :src="r.photos[0]" class="card-img" />
            <span v-else class="card-ph">{{iconFor(r.type)}}</span>
          </div>
          <div class="card-body">
            <div class="card-top">
              <strong>{{r.name}}</strong>
              <span v-if="r.rating" class="rating">⭐{{r.rating}}</span>
            </div>
            <small class="addr">{{r.address}}</small>
            <div class="card-foot">
              <span class="badge" :class="'badge-'+mapType(r.type)">{{typeLabel(r.type)}}</span>
              <span v-if="r.distance">{{(r.distance/1000).toFixed(1)}}km</span>
              <span v-if="r.cost&&r.cost!='0'" class="cost">¥{{r.cost}}/人</span>
            </div>
          </div>
        </div>
      </div>
    </template>

    <!-- 空状态 -->
    <div v-else-if="searched" class="empty">
      <span class="empty-icon">🔍</span>
      <p>没有找到"{{kw}}"相关结果</p>
      <p class="empty-sub">换个关键词试试</p>
    </div>

    <!-- 初始状态 -->
    <div v-else class="hint">
      <div class="hint-grid">
        <div v-for="h in hints" :key="h.label" class="hint-card" @click="kw=h.label;doSearch()">
          <span class="hint-icon">{{h.icon}}</span>
          <span class="hint-label">{{h.label}}</span>
        </div>
      </div>
      <p class="hint-title">搜索全国目的地</p>
    </div>
  </div>
</div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { searchByKeyword, searchNearby, getCurrentPosition } from '@/composables/useAmap'

defineEmits(['close', 'select'])

const kw = ref(''); const input = ref(null); const searched = ref(false)
const activeCat = ref('all')
const allResults = ref([])

const categories = [
  { key:'all', icon:'🏷️', label:'综合' },
  { key:'fun',  icon:'🏞️', label:'景点', types:'110000,120000' },
  { key:'eat',  icon:'🍽️', label:'美食', types:'050000,060000' },
  { key:'hotel',icon:'🏨', label:'酒店', types:'100000' },
  { key:'shop', icon:'🛍️', label:'购物', types:'060100,060200' },
]

const hints = [
  { icon:'🏯', label:'故宫' },{ icon:'🏔️', label:'黄山' },{ icon:'🌊', label:'西湖' },
  { icon:'🍽️', label:'烤鸭' },{ icon:'🏨', label:'五星酒店' },{ icon:'🛍️', label:'商场' },
  { icon:'🐼', label:'成都' },{ icon:'🏛️', label:'西安' },
]

function mapType(t) { if(!t) return 'other'; if(t.includes('餐饮')) return 'food'; if(t.includes('住宿')) return 'hotel'; if(t.includes('购物')) return 'shop'; return 'scenic' }
function typeLabel(t) { return {food:'美食',hotel:'酒店',shop:'购物',scenic:'景点',other:'其他'}[mapType(t)]||'其他' }
function iconFor(t) { return {food:'🍽️',hotel:'🏨',shop:'🛍️',scenic:'🏞️',other:'📍'}[mapType(t)]||'📍' }
function countFor(k) { return k==='all' ? allResults.value.length : filteredFor(k).length }
function filteredFor(k) { const c=categories.find(x=>x.key===k); return c?.types ? allResults.value.filter(r=>r.type&&c.types.split(',').some(t=>r.type.includes(t))) : allResults.value }

const filteredResults = computed(() => activeCat.value==='all' ? allResults.value : filteredFor(activeCat.value))
function switchCat(k) { activeCat.value = k }

async function doSearch() {
  if (!kw.value.trim() || kw.value.trim().length < 2) return
  const pos = await getCurrentPosition()
  // 用高德文本搜索一网打尽
  allResults.value = await searchByKeyword(pos.lng, pos.lat, kw.value.trim(), 50000)
  searched.value = true; activeCat.value = 'all'
}

onMounted(() => input.value?.focus())
</script>

<style scoped>
.mask{position:fixed;inset:0;background:#fff;z-index:200;display:flex;flex-direction:column}
.panel{height:100%;display:flex;flex-direction:column;overflow:hidden}

/* search bar */
.search-top{display:flex;gap:10px;padding:12px 16px;align-items:center}
.search-input-wrap{flex:1;display:flex;align-items:center;gap:8px;background:#f5f6f8;border-radius:20px;padding:0 14px;height:38px}
.search-input-wrap input{flex:1;border:none;outline:none;background:transparent;font-size:15px;color:#333}
.s-icon{font-size:16px;flex-shrink:0}.clear-btn{font-size:14px;color:#bbb;cursor:pointer;padding:2px 4px}
.cancel-btn{border:none;background:none;color:var(--primary);font-size:15px;white-space:nowrap;cursor:pointer;flex-shrink:0}

/* category tabs */
.cat-tabs{display:flex;gap:4px;padding:8px 16px 10px;overflow-x:auto;border-bottom:1px solid #f0f0f0;flex-shrink:0;-webkit-overflow-scrolling:touch;scrollbar-width:none}
.cat-tabs::-webkit-scrollbar{display:none}
.cat-tabs span{display:flex;align-items:center;gap:3px;padding:6px 14px;border-radius:16px;font-size:13px;white-space:nowrap;background:#f5f5f5;color:var(--text2);cursor:pointer;transition:all .2s}
.cat-tabs span.on{background:var(--primary);color:#fff}.cat-tabs span small{font-size:10px;opacity:.7}

/* results */
.results{flex:1;overflow-y:auto;padding:0 16px}
.card{display:flex;gap:12px;padding:14px 0;border-bottom:1px solid #f8f8f8;cursor:pointer;transition:background .15s}.card:active{background:#fafafa}
.card-img-wrap{flex-shrink:0}.card-img{width:72px;height:58px;border-radius:8px;object-fit:cover}.card-ph{width:72px;height:58px;border-radius:8px;background:linear-gradient(135deg,#f0f5ff,#e6f0ff);display:flex;align-items:center;justify-content:center;font-size:26px}
.card-body{flex:1;min-width:0;display:flex;flex-direction:column;justify-content:center}
.card-top{display:flex;align-items:center;gap:6px;margin-bottom:2px}.card-top strong{font-size:14px;color:#222}.rating{font-size:11px;color:#fa8c16;background:#fff7e6;padding:1px 6px;border-radius:8px;white-space:nowrap}
.addr{font-size:12px;color:#999;display:block;margin-bottom:4px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis}
.card-foot{display:flex;align-items:center;gap:8px;font-size:11px;color:var(--text2)}
.badge{padding:1px 8px;border-radius:8px;font-size:10px;font-weight:500}
.badge-scenic{background:#e6f7ff;color:var(--primary)}
.badge-food{background:#fff7e6;color:#fa8c16}
.badge-hotel{background:#f6ffed;color:var(--success)}
.badge-shop{background:#fff1f0;color:var(--danger)}
.badge-other{background:#f5f5f5;color:var(--text3)}
.cost{color:var(--danger)}

/* empty/hint */
.empty{text-align:center;padding:80px 20px}.empty-icon{font-size:48px;display:block;margin-bottom:12px}.empty p{font-size:15px;color:var(--text2)}.empty-sub{font-size:12px!important;color:#bbb!important;margin-top:4px}
.hint{flex:1;display:flex;flex-direction:column;justify-content:center;padding:20px}
.hint-grid{display:flex;flex-wrap:wrap;gap:10px;justify-content:center}
.hint-card{display:flex;flex-direction:column;align-items:center;gap:6px;padding:14px 16px;background:#f8f9fb;border-radius:12px;cursor:pointer;min-width:70px;transition:background .15s}.hint-card:active{background:#e6f0ff}
.hint-icon{font-size:26px}.hint-label{font-size:12px;color:var(--text2)}
.hint-title{text-align:center;color:var(--text3);font-size:13px;margin-top:24px}
</style>
