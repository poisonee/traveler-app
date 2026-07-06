const BASE = '/api/v1'

function getToken() {
  const t = localStorage.getItem('token') || ''
  // 只有看起来像真 JWT (三段 base64) 的才返回，demo-token 这种忽略
  if (t && t.split('.').length === 3 && t.length > 20) return t
  return ''
}

async function request(url, method, body) {
  const opts = {
    headers: {},
    method: method || 'GET'
  }
  if (getToken()) opts.headers['Authorization'] = 'Bearer ' + getToken()
  if (body) {
    opts.headers['Content-Type'] = 'application/json'
    opts.body = JSON.stringify(body)
  }
  const res = await fetch(`${BASE}${url}`, opts)
  const text = await res.text()
  if (!text || text.trim() === '') throw new Error('服务器返回空响应')
  try {
    const data = JSON.parse(text)
    if (data.code !== 200) throw new Error(data.message || '请求失败')
    return data
  } catch (e) {
    if (e.message.includes('JSON')) throw new Error('JSON解析失败: ' + text.substring(0, 50))
    throw e
  }
}

export function useApi() {
  return {
    get: (url, params = {}) => {
      const qs = new URLSearchParams(params).toString()
      return request(`${url}${qs ? '?' + qs : ''}`, 'GET')
    },
    post: (url, body) => request(url, 'POST', body),
    put: (url, body) => request(url, 'PUT', body),
    del: (url) => request(url, 'DELETE')
  }
}
