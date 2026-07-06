import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', redirect: '/index' },
  { path: '/index', name: 'Index', component: () => import('@/pages/index/IndexPage.vue'), meta: { tab: 0 } },
  { path: '/note', name: 'Note', component: () => import('@/pages/note/NotePage.vue'), meta: { tab: 1 } },
  { path: '/social', name: 'Social', component: () => import('@/pages/social/SocialPage.vue'), meta: { tab: 2 } },
  { path: '/my', name: 'My', component: () => import('@/pages/my/MyPage.vue'), meta: { tab: 3 } },
  { path: '/login', name: 'Login', component: () => import('@/pages/login/LoginPage.vue') },
  { path: '/scenic/:id', name: 'ScenicDetail', component: () => import('@/pages/index/ScenicDetail.vue') },
  { path: '/scenic/poi/:amapId', name: 'PoiDetail', component: () => import('@/pages/index/PoiDetail.vue') },
  { path: '/route/detail/:id', name: 'RouteDetail', component: () => import('@/pages/note/RouteDetail.vue') },
  { path: '/route/ai', name: 'AiRoute', component: () => import('@/pages/note/AiRoute.vue') },
  { path: '/post/:id', name: 'PostDetail', component: () => import('@/pages/social/PostDetail.vue') },
  { path: '/user/:id', name: 'UserProfile', component: () => import('@/pages/social/UserProfile.vue') },
  { path: '/note/detail/:id', name: 'NoteDetail', component: () => import('@/pages/note/NoteDetail.vue') },
  { path: '/route/diary/:routeId', name: 'TripDiary', component: () => import('@/pages/note/TripDiary.vue') },
  { path: '/my/edit', name: 'EditProfile', component: () => import('@/pages/my/EditProfile.vue') },
  { path: '/my/settings', name: 'Settings', component: () => import('@/pages/my/Settings.vue') },
  { path: '/my/collection', name: 'MyCollection', component: () => import('@/pages/my/MyCollection.vue') },
  { path: '/my/history', name: 'History', component: () => import('@/pages/my/History.vue') },
  { path: '/help', name: 'Help', component: () => import('@/pages/social/HelpTab.vue') },
  { path: '/my/notifications', name: 'Notifications', component: () => import('@/pages/my/Notifications.vue') }
]

export default createRouter({ history: createWebHistory(), routes })
