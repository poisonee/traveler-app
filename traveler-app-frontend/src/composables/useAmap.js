const AMAP_KEY = '6e0e2389e36b86d73f38e12dc18f2a5e'
const API_BASE = '/api/v1'

let loadPromise = null

export function loadAmap() {
  if (loadPromise) return loadPromise
  loadPromise = new Promise((resolve, reject) => {
    if (window.AMap) return resolve(window.AMap)
    const script = document.createElement('script')
    script.src = `https://webapi.amap.com/maps?v=2.0&key=${AMAP_KEY}&plugin=AMap.Geolocation,AMap.PlaceSearch,AMap.AutoComplete`
    script.onload = () => {
      window.AMap.plugin('AMap.Geolocation', () => resolve(window.AMap))
    }
    script.onerror = () => reject(new Error('高德地图加载失败'))
    document.head.appendChild(script)
  })
  return loadPromise
}

export async function getCurrentPosition() {
  return new Promise((resolve) => {
    if (!navigator.geolocation) {
      resolve({ lng: 116.397428, lat: 39.90923 }) // fallback: 北京
      return
    }
    navigator.geolocation.getCurrentPosition(
      (pos) => resolve({ lng: pos.coords.longitude, lat: pos.coords.latitude }),
      () => resolve({ lng: 116.397428, lat: 39.90923 })
    )
  })
}

export async function searchNearby(lng, lat, radius = 3000, types = '') {
  let url = `${API_BASE}/scenic-ext/nearby?lng=${lng}&lat=${lat}&radius=${radius}`
  if (types) url += `&types=${encodeURIComponent(types)}`
  const res = await fetch(url)
  const d = await res.json()
  return d.data || []
}

export async function searchByKeyword(lng, lat, keyword, radius = 50000, types = '') {
  let url = `${API_BASE}/scenic-ext/search?lng=${lng}&lat=${lat}&keyword=${encodeURIComponent(keyword)}&radius=${radius}`
  if (types) url += '&types=' + encodeURIComponent(types)
  const res = await fetch(url)
  const d = await res.json()
  return d.data || []
}

export async function searchPoiDetail(amapId) {
  const res = await fetch(`${API_BASE}/scenic-ext/poi/${amapId}`)
  const d = await res.json()
  return d.data || {}
}

export async function planRoute(fromLng, fromLat, toLng, toLat, type = 0) {
  const res = await fetch(`${API_BASE}/route-ext/navigate?fromLng=${fromLng}&fromLat=${fromLat}&toLng=${toLng}&toLat=${toLat}&type=${type}`)
  const d = await res.json()
  return d.data || {}
}

export async function generateAiRoute(params) {
  const res = await fetch(`${API_BASE}/route-ext/ai/generate`, {
    method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(params)
  })
  const d = await res.json()
  return d.data || {}
}
