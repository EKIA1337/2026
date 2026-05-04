import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'Home', component: () => import('../views/Home.vue') },
    { path: '/login', name: 'Login', component: () => import('../views/Login.vue') },
    { path: '/register', name: 'Register', component: () => import('../views/Register.vue') },
    { path: '/product/:id', name: 'ProductDetail', component: () => import('../views/ProductDetail.vue') },
    { path: '/category/:id', name: 'Category', component: () => import('../views/CategoryView.vue') },
    { path: '/cart', name: 'Cart', component: () => import('../views/Cart.vue'), meta: { auth: true } },
    { path: '/checkout', name: 'Checkout', component: () => import('../views/Checkout.vue'), meta: { auth: true } },
    { path: '/orders', name: 'Orders', component: () => import('../views/Orders.vue'), meta: { auth: true } },
    { path: '/favorites', name: 'Favorites', component: () => import('../views/Favorites.vue'), meta: { auth: true } },
    { path: '/addresses', name: 'Addresses', component: () => import('../views/Addresses.vue'), meta: { auth: true } },
    { path: '/user', name: 'User', component: () => import('../views/UserCenter.vue'), meta: { auth: true } },
  ],
})

router.beforeEach((to) => {
  if (to.meta.auth && !localStorage.getItem('token')) {
    return { name: 'Login', query: { redirect: to.fullPath } }
  }
})

export default router
