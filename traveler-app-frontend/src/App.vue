<template>
  <div class="app">
    <div class="page-content"><router-view /></div>
    <TabBar v-if="showTab" />
  </div>
</template>
<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import TabBar from '@/components/TabBar.vue'
const route = useRoute()
const showTab = computed(() => route.meta.tab !== undefined)
</script>
<style>
.app{height:100vh;display:flex;flex-direction:column;background:#f5f6f8;--primary:#1890ff;--danger:#ff4d4f;--success:#52c41a;--warning:#faad14;--text:#333;--text2:#666;--text3:#999;--border:#eee;--bg:#f5f6f8;--white:#fff}
.page-content{flex:1;overflow-y:auto;overflow-x:hidden;-webkit-overflow-scrolling:touch}
</style>
