import { createRouter, createWebHistory } from 'vue-router';
import { useAuthStore } from '../stores/auth';

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', name: 'login', component: () => import('../views/LoginView.vue') },
    { path: '/', name: 'dashboard', component: () => import('../views/DashboardView.vue'), meta: { requiresAuth: true } },
    { path: '/exercise-records', name: 'exercise-records', component: () => import('../views/ExerciseRecordsView.vue'), meta: { requiresAuth: true } },
    { path: '/body-metrics', name: 'body-metrics', component: () => import('../views/BodyMetricsView.vue'), meta: { requiresAuth: true } },
    { path: '/alerts', name: 'alerts', component: () => import('../views/AlertsView.vue'), meta: { requiresAuth: true } },
    { path: '/profile', name: 'profile', component: () => import('../views/ProfileView.vue'), meta: { requiresAuth: true } },
    { path: '/plans', name: 'plans', component: () => import('../views/PlansView.vue'), meta: { requiresAuth: true } },
    { path: '/admin', name: 'admin', component: () => import('../views/AdminView.vue'), meta: { requiresAuth: true, requiresAdmin: true } }
  ]
});

router.beforeEach((to) => {
  const auth = useAuthStore();
  if (to.meta.requiresAuth && !auth.user) {
    return '/login';
  }
  if (to.meta.requiresAdmin && auth.user?.role !== 'ADMIN') {
    return '/';
  }
  if (to.path === '/login' && auth.user) {
    return '/';
  }
  return true;
});

export default router;

