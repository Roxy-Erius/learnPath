// src/router/index.js
import { createRouter, createWebHistory } from 'vue-router';
import { useUserStore } from '@/stores/user';

// Auth Views
const LoginView = () => import('@/views/auth/LoginView.vue');
const RegisterView = () => import('@/views/auth/RegisterView.vue');
const ResetPassWordView = () => import('@/views/auth/ResetPassWordView.vue');
const ForgetPassWordView = () => import('@/views/auth/ForgetPassWordView.vue');

// Editor Views
const EditorView = () => import('@/views/editor/EditorView.vue');
const PersonalEditListView = () => import('@/views/editor/PersonalEditListView.vue');
const PersonalEditEditorView = () => import('@/views/editor/PersonalEditEditorView.vue');
const ConEditorListView = () => import('@/views/editor/ConEditorListView.vue');
const ConEditorView = () => import('@/views/editor/ConEditorView.vue');
const NotificationCenterView = () => import('@/views/editor/NotificationCenterView.vue');
const fileDownLoad  = () => import('@/views/file/filedownload.vue')

const routes = [
  { path: '/', redirect: '/login' }, // 👈 默认跳转登录页
  { path: '/test', component: fileDownLoad ,meta: { requiresAuth: false }},
  { path: '/login', component: LoginView, meta: { requiresAuth: false } },
  { path: '/register', component: RegisterView, meta: { requiresAuth: false } },
  { path: '/forget-password', component: ForgetPassWordView, meta: { requiresAuth: false } },
  { path: '/reset-password', component: ResetPassWordView, meta: { requiresAuth: false } },
  {
    path: '/editor',
    component: EditorView,
    meta: { requiresAuth: true },
    children: [
      { path: 'personal-edit', component: PersonalEditListView, meta: { requiresAuth: true } },
      { path: 'personal-edit/:documentId', component: PersonalEditEditorView, meta: { requiresAuth: true } },
      { path: 'con-editor', component: ConEditorListView, meta: { requiresAuth: true } },
      { path: 'con-editor/:documentId', component: ConEditorView, meta: { requiresAuth: true } },
      { path: 'notification', component: NotificationCenterView, meta: { requiresAuth: true } },
    ]
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

// ✅ 全局路由守卫（唯一跳转逻辑）
router.beforeEach((to, from, next) => {
  const userStore = useUserStore();
  const isLogin = !!userStore.token;

  if (to.meta.requiresAuth) {
    if (isLogin) {
      next(); // 已登录，允许访问
    } else {
      next('/login'); // 未登录，跳转登录页
    }
  } else {
    if (isLogin && to.path === '/login') {
      next('/editor'); // 已登录用户访问登录页，跳转主页
    } else {
      next(); // 允许访问非认证页面
    }
  }
});

export default router;