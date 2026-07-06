<template>
<div class="index-page">
  <!-- 骨架屏 -->
  <div v-if="!mapReady" class="skeleton"><div class="sk-bar"></div><div class="sk-map"></div><div class="sk-panel"><div v-for="i in 4" :key="i" class="sk-row"></div></div></div>

  <template v-else>
    <!-- 全屏地图底层 -->
    <div ref="mapContainer" class="map-layer"></div>

    <!-- 顶部状态栏区域 -->
    <div class="header-safe">
      <div class="search-row">
        <div class="search-input" @click="showPanel='search'">
          <span class="si-icon">🔍</span>
          <span class="si-text">搜索目的地、景点、美食...</span>
        </div>
        <div class="locate-btn" @click="locateMe">🎯</div>
      </div>

      <!-- 横向滚动分类 -->
      <div class="cat-scroll">
        <div v-for="c in categories" :key="c.key" class="cat-chip" :class="{on: currentKey===c.key}" @click="searchCategory(c)">
          <span class="cc-emoji">{{c.icon}}</span>
          <span class="cc-label">{{c.label}}</span>
        </div>
      </div>
    </div>

    <!-- 底部探出面板 -->
    <div class="pull-panel" :class="{up: panelUp}">
      <div class="pp-handle" @click="panelUp=!panelUp">
        <div class="pp-handle-bar"></div>
        <div class="pp-title-row">
          <span class="pp-title">{{panelTitle}}</span>
          <span class="pp-count">{{pois.length}}个结果</span>
        </div>
      </div>
      <div class="pp-list" v-show="panelUp">
        <div v-for="p in pois" :key="p.amapId" class="pp-card" @click="goPoi(p)">
          <div class="pp-card-img-wrap">
            <img v-if="p.photos&&p.photos[0]" :src="p.photos[0]" class="pp-card-img" />
            <div v-else class="pp-card-ph">{{p.type?.includes('餐饮')?'🍽️':p.type?.includes('住宿')?'🏨':'🏞️'}}</div>
            <span class="pp-card-dist" v-if="p.distance">{{(p.distance/1000).toFixed(1)}}km</span>
          </div>
          <div class="pp-card-body">
            <div class="pp-card-name">{{p.name}}</div>
            <div class="pp-card-meta">
              <span v-if="p.rating" class="meta-star">⭐{{p.rating}}</span>
              <span v-if="p.cost&&p.cost!='0'" class="meta-price">¥{{p.cost}}/人</span>
              <span class="meta-type">{{(p.type||'').split(';')[0]?.replace('服务','')||'景点'}}</span>
            </div>
            <div class="pp-card-addr">📍 {{p.address}}</div>
          </div>
        </div>
        <div v-if="pois.length===0" class="pp-empty">
          <span class="empty-icon">🗺️</span>
          <p>附近暂无结果</p>
          <p class="empty-sub">拖动地图换个位置试试</p>
        </div>
      </div>
    </div>

    <SearchPanel v-if="showPanel==='search'" @close="showPanel=null" @select="goPoiId" />
  </template>
</div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { loadAmap, getCurrentPosition, searchNearby } from '@/composables/useAmap'
import SearchPanel from './SearchPanel.vue'

const router = useRouter()
const mapContainer = ref(null)
const pois = ref([])
const panelUp = ref(true)
const panelTitle = ref('🏞️ 附近热门')
const showPanel = ref(null)
const mapReady = ref(false)
const currentKey = ref('fun')
let map = null
let markerLayer = []
let currentCategory = null

const categories = [
  { key:'fun',   icon:'🏞️', label:'景点',  types:'风景名胜;公园广场;国家级景点;省级景点' },
  { key:'eat',   icon:'🍽️', label:'美食',  types:'餐饮服务;中餐厅;外国餐厅;快餐厅' },
  { key:'hotel', icon:'🏨', label:'酒店',  types:'住宿服务;宾馆酒店;旅馆招待所' },
  { key:'shop',  icon:'🛍️', label:'购物',  types:'购物服务;商场;超市;便利店' },
  { key:'life',  icon:'🎭', label:'休闲',  types:'体育休闲服务;娱乐场所;影剧院;KTV' },
  { key:'trans', icon:'🚇', label:'交通',  types:'交通设施服务;地铁站;公交站;停车场' },
  { key:'med',   icon:'🏥', label:'医疗',  types:'医疗保健服务;综合医院;诊所' },
  { key:'bank',  icon:'🏦', label:'金融',  types:'金融保险服务;银行;ATM' },
]

async function initMap() {
  await loadAmap()
  const pos = await getCurrentPosition()
  mapReady.value = true
  await nextTick()

  map = new AMap.Map(mapContainer.value, {
    zoom: 15, center: [pos.lng, pos.lat],
    mapStyle: 'amap://styles/light',
    resizeEnable: true
  })
  // 我的位置蓝点
  new AMap.Marker({
    position: [pos.lng, pos.lat],
    icon: new AMap.Icon({ image:'https://webapi.amap.com/theme/v1.3/markers/n/mark_b.png', size:[28,42] }),
    title:'我的位置', zIndex:100, offset: new AMap.Pixel(-14,-42)
  }).addTo(map)
  map.on('moveend', refresh)
  await refresh()
}

async function refresh() {
  if(!map) return
  const c = map.getCenter()
  // 传给后端实际的 AMap POI types 码
  const amapTypes = currentCategory ? categoryToAmapTypes(currentCategory) : ''
  let data = await searchNearby(c.lng, c.lat, amapTypes ? 2000 : 5000, amapTypes)
  pois.value = data.slice(0, 30)
  markerLayer.forEach(m=>m.setMap(null)); markerLayer=[]
  data.slice(0, 15).forEach(p => {
    const m = new AMap.Marker({
      position:[parseFloat(p.longitude), parseFloat(p.latitude)],
      title:p.name,
      label:{content:p.name.substring(0,5), offset:[0,-14], direction:'top'}
    })
    m.on('click', ()=>goPoi(p))
    markerLayer.push(m); map.add(m)
  })
}

// 前端分类label映射为高德POI类型编码
function categoryToAmapTypes(c) {
  const map = {
    'fun':   '110000,120000,140000,170000',
    'eat':   '050000,060000',
    'hotel': '100000',
    'shop':  '060100,060200,060300,060400',
    'life':  '080000,080600,080700,080800',
    'trans': '150000,150100,150200',
    'med':   '090000,090100',
    'bank':  '160000,160100',
  }
  return map[c.key] || ''
}

function searchCategory(c) {
  currentCategory = c; currentKey.value = c.key
  panelTitle.value = c.icon+' '+c.label; panelUp.value = true
  if(map) map.setZoom(16); refresh()
}
function goPoi(p) { router.push('/scenic/poi/'+p.amapId) }
function goPoiId(id) { showPanel.value=null; router.push('/scenic/poi/'+id) }
function locateMe() {
  navigator.geolocation?.getCurrentPosition(p=>{
    map.setCenter([p.coords.longitude, p.coords.latitude]); refresh()
  })
}
onMounted(() => initMap())
onUnmounted(() => { if(map) map.destroy() })
</script>

<style scoped>
.index-page{position:relative;height:100%;display:flex;flex-direction:column;overflow:hidden}
.map-layer{position:absolute;inset:0;z-index:0}

/* skeleton */
.skeleton{height:100%;display:flex;flex-direction:column;padding:12px;gap:12px}
.sk-bar{height:36px;background:#eee;border-radius:18px;animation:pulse 1.5s infinite}
.sk-map{flex:1;background:#f0f0f0;border-radius:12px;animation:pulse 1.5s infinite}
.sk-panel{display:flex;flex-direction:column;gap:10px}.sk-row{height:64px;background:#eee;border-radius:10px;animation:pulse 1.5s infinite}
@keyframes pulse{0%,100%{opacity:.5}50%{opacity:1}}

/* header */
.header-safe{position:absolute;top:0;left:0;right:0;z-index:10;padding:12px 12px 0;
  background:linear-gradient(rgba(255,255,255,.98) 60%, rgba(255,255,255,0) 100%)}
.search-row{display:flex;gap:8px;align-items:center;margin-bottom:10px}
.search-input{flex:1;display:flex;align-items:center;gap:8px;height:40px;background:#f5f5f7;border-radius:20px;padding:0 16px;cursor:pointer}
.si-icon{font-size:16px}.si-text{color:#aaa;font-size:14px}
.locate-btn{width:40px;height:40px;background:#fff;border-radius:50%;display:flex;align-items:center;justify-content:center;font-size:18px;box-shadow:0 2px 8px rgba(0,0,0,.1);cursor:pointer;flex-shrink:0}

/* cat scroll */
.cat-scroll{display:flex;gap:8px;overflow-x:auto;padding:4px 0 8px;-webkit-overflow-scrolling:touch;scrollbar-width:none}
.cat-scroll::-webkit-scrollbar{display:none}
.cat-chip{display:flex;align-items:center;gap:4px;padding:6px 14px;border-radius:16px;background:#fff;font-size:13px;white-space:nowrap;cursor:pointer;box-shadow:0 1px 4px rgba(0,0,0,.06);transition:all .2s;flex-shrink:0}
.cat-chip.on{background:var(--primary);color:#fff;box-shadow:0 4px 12px rgba(24,144,255,.3)}.cat-chip.on .cc-label{color:#fff}
.cc-emoji{font-size:16px}.cc-label{color:var(--text2);font-weight:500}

/* bottom panel */
.pull-panel{position:absolute;bottom:0;left:0;right:0;z-index:10;background:#fff;border-radius:20px 20px 0 0;box-shadow:0 -8px 30px rgba(0,0,0,.08);max-height:55vh;display:flex;flex-direction:column;transition:max-height .35s ease}
.pull-panel:not(.up){max-height:60px}
.pp-handle{padding:10px 16px 8px;cursor:pointer;flex-shrink:0}.pp-handle-bar{width:36px;height:4px;background:#ddd;border-radius:2px;margin:0 auto 8px}
.pp-title-row{display:flex;justify-content:space-between;align-items:center}.pp-title{font-size:16px;font-weight:700;color:#111}.pp-count{font-size:12px;color:var(--primary);background:#f0f7ff;padding:2px 10px;border-radius:10px}
.pp-list{flex:1;overflow-y:auto;padding:0 16px 16px;-webkit-overflow-scrolling:touch}

.pp-card{display:flex;gap:12px;padding:14px 0;border-bottom:1px solid #f5f5f5;cursor:pointer;transition:background .15s}.pp-card:active{background:#fafafa}
.pp-card-img-wrap{position:relative;flex-shrink:0}.pp-card-img{width:90px;height:72px;border-radius:10px;object-fit:cover}.pp-card-ph{width:90px;height:72px;border-radius:10px;background:linear-gradient(135deg,#f0f5ff,#e6f0ff);display:flex;align-items:center;justify-content:center;font-size:30px}
.pp-card-dist{position:absolute;bottom:4px;left:4px;background:rgba(0,0,0,.6);color:#fff;font-size:10px;padding:1px 6px;border-radius:6px}
.pp-card-body{flex:1;min-width:0;display:flex;flex-direction:column;justify-content:center}
.pp-card-name{font-size:15px;font-weight:600;color:#111;margin-bottom:4px;line-height:1.3}
.pp-card-meta{display:flex;gap:8px;align-items:center;margin-bottom:4px;font-size:12px}
.meta-star{color:#fa8c16}.meta-price{color:var(--danger)}.meta-type{color:var(--text3);font-size:11px}
.pp-card-addr{font-size:12px;color:#999;white-space:nowrap;overflow:hidden;text-overflow:ellipsis}

.pp-empty{text-align:center;padding:40px 20px}.empty-icon{font-size:48px}.pp-empty p{font-size:15px;color:var(--text2);margin-top:8px}.empty-sub{font-size:12px!important;color:#bbb!important}
</style>
