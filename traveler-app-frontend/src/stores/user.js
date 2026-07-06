import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { useApi } from '@/composables/useApi'

export const useUserStore = defineStore('user', () => {
  const api = useApi()
  const user = ref(null)
  const token = ref(localStorage.getItem('token') || '')
  const userId = ref(parseInt(localStorage.getItem('userId')) || 0)
  const phone = ref(localStorage.getItem('phone') || '')
  const unreadCount = ref(0)

  const isLoggedIn = computed(() => !!token.value && !!user.value)

  async function login(loginPhone, password) {
    const res = await api.post('/user/login', { phone: loginPhone, password })
    token.value = res.data
    localStorage.setItem('token', res.data)
    phone.value = loginPhone
    localStorage.setItem('phone', loginPhone)
    await fetchProfile()
    return res
  }

  async function register(info) {
    return await api.post('/user/register', info)
  }

  async function fetchProfile() {
    try {
      if (!phone.value) phone.value = localStorage.getItem('phone') || ''
      if (!phone.value) return
      const res = await api.get('/user/phone/' + phone.value)
      user.value = res.data
      userId.value = res.data.id
      localStorage.setItem('userId', res.data.id)
    } catch { user.value = null }
  }

  async function fetchUnread() {
    try {
      if (!userId.value) return
      const res = await api.get('/notification/list', { userId: userId.value, pageSize: 99 })
      unreadCount.value = (res.data || []).filter(n => n.is_read === 0).length
    } catch { unreadCount.value = 0 }
  }

  async function logout() {
    token.value = ''; user.value = null; userId.value = 0; phone.value = ''
    localStorage.removeItem('token'); localStorage.removeItem('userId'); localStorage.removeItem('phone')
  }

  return { user, token, userId, phone, isLoggedIn, unreadCount, login, register, fetchProfile, fetchUnread, logout }
})
