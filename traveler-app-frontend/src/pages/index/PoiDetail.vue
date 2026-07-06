<template>
<div class="page">
  <div v-if="loading" class="loading">加载中...</div>
  <template v-else>
    <div class="hero">
      <img v-if="poi.photos&&poi.photos[0]" :src="poi.photos[0]" />
      <div v-else class="hero-place">🏞️</div>
      <div class="hero-info"><h1>{{poi.name}}</h1><p>{{poi.address}}</p></div>
    </div>

    <div class="body">
      <div class="tags">
        <span v-if="poi.rating">⭐ {{poi.rating}}分</span>
        <span v-if="poi.cost&&poi.cost!='0'">💰 人均{{poi.cost}}</span>
        <span v-if="poi.openTime">🕒 {{poi.openTime}}</span>
        <span v-if="poi.tel">📞 {{poi.tel}}</span>
      </div>

      <!-- 导航面板 -->
      <div class="nav-panel">
        <div class="nav-header">
          <h3>🧭 路线导航</h3>
          <div class="nav-tabs">
            <span :class="{on:navType===0}" @click="switchNav(0)">🚗驾车</span>
            <span :class="{on:navType===1}" @click="switchNav(1)">🚌公交</span>
            <span :class="{on:navType===2}" @click="switchNav(2)">🚶步行</span>
          </div>
        </div>
        <div v-if="routeResult.distance" class="route-summary">
          <div class="sum-row">
            <div class="sum-item"><span class="sum-label">距离</span><strong>{{ (routeResult.distance/1000).toFixed(1) }} km</strong></div>
            <div class="sum-item"><span class="sum-label">时间</span><strong>{{ Math.round(routeResult.duration/60) }} 分钟</strong></div>
          </div>
        </div>
        <div v-else-if="navLoading" class="nav-loading">⏳ 正在规划路线...</div>
        <div class="nav-actions">
          <button class="nav-btn primary" @click="navigateNow"><span>🧭</span>开始导航</button>
          <button class="nav-btn" @click="openAmapApp"><span>🗺️</span>高德打开</button>
        </div>
      </div>

      <!-- 附近分类 Tab -->
      <div class="nearby-wrap">
        <h3>📍 附近发现</h3>
        <div class="nearby-tabs">
          <span v-for="c in nearCats" :key="c.key" :class="{on:nearTab===c.key}" @click="switchNearTab(c)">
            {{c.icon}} {{c.label}}
          </span>
        </div>
        <div v-if="nearLoading" class="near-loading">⏳</div>
        <div v-else class="nearby-list">
          <div v-for="p in nearPois" :key="p.amapId" class="n-card" @click="goPoi(p)">
            <span class="n-type-icon">📍</span>
            <div class="n-body">
              <strong>{{p.name}}</strong>
              <small>{{p.address}}</small>
              <div class="n-meta">
                <span v-if="p.rating">⭐{{p.rating}}</span>
                <span v-if="p.distance">{{(p.distance/1000).toFixed(1)}}km</span>
                <span v-if="p.cost&&p.cost!='0'">¥{{p.cost}}</span>
              </div>
            </div>
          </div>
          <div v-if="nearPois.length===0" class="near-empty">附近暂无{{currentNearCat?.label||''}}</div>
        </div>
      </div>
    </div>
  </template>
</div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { searchPoiDetail, planRoute, getCurrentPosition, searchNearby } from '@/composables/useAmap'
import { useApi } from '@/composables/useApi'

const route = useRoute(); const router = useRouter(); const api = useApi()
const poi = ref({}); const loading = ref(true)
const navType = ref(0); const navLoading = ref(false)
const routeResult = ref({}); const routeSteps = ref([])
const nearTab = ref('food'); const nearPois = ref([]); const nearLoading = ref(false)

const nearCats = [
  { key:'food',  icon:'🍽️', label:'美食',  types:'050000,060000' },
  { key:'hotel', icon:'🏨', label:'酒店',  types:'100000' },
  { key:'shop',  icon:'🛍️', label:'购物',  types:'060100,060200,060300,060400' },
  { key:'fun',   icon:'🎢', label:'景点',  types:'110000,120000,140000,170000' },
]
let currentNearCat = null

onMounted(async () => {
  try {
    poi.value = await searchPoiDetail(route.params.amapId)
  } catch(e) { console.error(e) }
  finally { loading.value = false }
  nextTick(() => { fetchRoute(); switchNearTab(nearCats[0]) })
})

async function fetchRoute() {
  if (!poi.value.longitude || !poi.value.latitude) return
  navLoading.value = true
  try {
    const pos = await getCurrentPosition()
    routeResult.value = await planRoute(pos.lng, pos.lat, parseFloat(poi.value.longitude), parseFloat(poi.value.latitude), navType.value)
  } catch(e) { console.error(e) }
  finally { navLoading.value = false }
}

async function switchNav(t) { navType.value = t; await fetchRoute() }

async function switchNearTab(c) {
  nearTab.value = c.key; currentNearCat = c; nearLoading.value = true
  try {
    const lng = parseFloat(poi.value.longitude) || 116.397
    const lat = parseFloat(poi.value.latitude) || 39.917
    nearPois.value = await searchNearby(lng, lat, 3000, c.types)
  } catch(e) { console.error(e); nearPois.value = [] }
  finally { nearLoading.value = false }
}

function goPoi(p) { router.push('/scenic/poi/'+p.amapId) }

const navModeMap = { 0: 'car', 1: 'bus', 2: 'walk' }
function openUrl(url) {
  const a = document.createElement('a'); a.href = url; a.target = '_blank'; a.rel = 'noopener'
  document.body.appendChild(a); a.click(); document.body.removeChild(a)
}
function navigateNow() {
  if (!poi.value.longitude) return
  const lng = parseFloat(poi.value.longitude); const lat = parseFloat(poi.value.latitude)
  const name = encodeURIComponent(poi.value.name || '')
  openUrl(`https://uri.amap.com/navigation?to=${lng},${lat},${name}&mode=${navModeMap[navType.value]||'car'}&callNative=1`)
  alert(`正在打开高德导航\n目的地: ${decodeURIComponent(name)}`)
}
function openAmapApp() {
  if (!poi.value.longitude) return
  const lng = parseFloat(poi.value.longitude); const lat = parseFloat(poi.value.latitude)
  openUrl(`https://uri.amap.com/navigation?to=${lng},${lat},${poi.value.name||''}&mode=${navModeMap[navType.value]||'car'}`)
}
</script>

<style scoped>
.page{background:#fff;min-height:100vh}.loading{text-align:center;padding:80px 20px;color:var(--text3)}
.hero{position:relative}.hero img{width:100%;height:220px;object-fit:cover}
.hero-place{width:100%;height:220px;background:linear-gradient(135deg,#1890ff,#36cfc9);display:flex;align-items:center;justify-content:center;font-size:60px;color:#fff}
.hero-info{position:absolute;bottom:0;left:0;right:0;padding:16px;background:linear-gradient(transparent,rgba(0,0,0,.7))}.hero-info h1{color:#fff;font-size:20px}.hero-info p{color:rgba(255,255,255,.8);font-size:13px}
.body{padding:16px}.tags{display:flex;flex-wrap:wrap;gap:8px;margin-bottom:14px}.tags span{background:#f0f5ff;color:var(--primary);padding:4px 12px;border-radius:12px;font-size:12px}
/* nav */
.nav-panel{background:#f8f9fb;border-radius:14px;padding:16px;margin-bottom:16px}
.nav-header{display:flex;justify-content:space-between;align-items:center;margin-bottom:10px}.nav-header h3{font-size:15px}
.nav-tabs{display:flex;gap:4px}.nav-tabs span{padding:4px 10px;border-radius:12px;font-size:12px;background:#e8e8e8;color:var(--text2);cursor:pointer}.nav-tabs span.on{background:var(--primary);color:#fff}
.route-summary{margin-bottom:10px}.sum-row{display:flex;justify-content:space-around;text-align:center}.sum-item{display:flex;flex-direction:column}.sum-label{font-size:11px;color:var(--text3)}.sum-item strong{font-size:16px;color:var(--text);margin-top:2px}
.nav-loading{text-align:center;padding:12px;color:var(--text3);font-size:13px}
.nav-actions{display:flex;gap:8px;margin-top:10px}.nav-btn{flex:1;padding:10px;border:1px solid var(--primary);border-radius:10px;background:#fff;color:var(--primary);font-size:14px;cursor:pointer;display:flex;align-items:center;justify-content:center;gap:4px}.nav-btn.primary{background:var(--primary);color:#fff}
/* nearby */
.nearby-wrap{margin-top:6px}.nearby-wrap h3{font-size:15px;margin-bottom:10px}
.nearby-tabs{display:flex;gap:6px;margin-bottom:12px}.nearby-tabs span{padding:5px 12px;border-radius:14px;font-size:12px;background:#f5f5f5;color:var(--text2);cursor:pointer}.nearby-tabs span.on{background:var(--primary);color:#fff}
.near-loading{text-align:center;padding:20px;color:var(--text3)}.near-empty{text-align:center;padding:30px;color:#bbb;font-size:13px}
.n-card{display:flex;gap:10px;padding:10px 0;border-bottom:1px solid #f5f5f5;cursor:pointer}.n-type-icon{font-size:22px;flex-shrink:0;margin-top:2px}
.n-body{flex:1}.n-body strong{font-size:14px;display:block}.n-body small{font-size:12px;color:var(--text3);display:block;margin:2px 0}.n-meta{display:flex;gap:8px;font-size:11px;color:var(--text2)}
</style>
