<template><div class="tab-bar">
  <div v-for="(t,i) in tabs" :key="i" class="tab-item" :class="{active:i===active}" @click="$router.push(t.path)">
    <span class="tab-icon">{{ t.icon }}</span><span class="tab-label">{{ t.label }}</span>
  </div>
</div></template>
<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
const route = useRoute()
const tabs = [
  { icon: '🏠', label: '游缘', path: '/index' },
  { icon: '📝', label: '游记', path: '/note' },
  { icon: '💬', label: '社区', path: '/social' },
  { icon: '👤', label: '我的', path: '/my' },
]
const active = computed(() => tabs.findIndex(t => route.path.startsWith(t.path.split('?')[0])))
</script>
<style scoped>
.tab-bar{height:50px;display:flex;background:#fff;border-top:1px solid #eee;padding-bottom:env(safe-area-inset-bottom)}.tab-item{flex:1;display:flex;flex-direction:column;align-items:center;justify-content:center;font-size:10px;color:#999;cursor:pointer}.tab-item.active{color:var(--primary)}.tab-icon{font-size:22px;line-height:1;margin-bottom:2px}.tab-label{font-size:10px}
</style>
