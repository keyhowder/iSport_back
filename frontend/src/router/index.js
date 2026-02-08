import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/HomeView.vue'),
    meta: { title: '首页' }
  },
  {
    path: '/config/metadata',
    name: 'ConfigMetadata',
    component: () => import('../views/config/ConfigMetadataView.vue'),
    meta: { title: '配置元数据管理' }
  },
  {
    path: '/config/instance',
    name: 'ConfigInstance',
    component: () => import('../views/config/ConfigInstanceView.vue'),
    meta: { title: '配置实例管理' }
  },
  {
    path: '/coupon',
    name: 'Coupon',
    component: () => import('../views/CouponView.vue'),
    meta: { title: '优惠券管理' }
  },
  {
    path: '/about',
    name: 'About',
    component: () => import('../views/AboutView.vue'),
    meta: { title: '关于' }
  },
  // 404页面
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('../views/NotFoundView.vue'),
    meta: { title: '页面不存在' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫，设置页面标题
router.beforeEach((to, from, next) => {
  document.title = to.meta.title || '配置管理后台'
  next()
})

export default router