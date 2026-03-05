import { createRouter, createWebHistory } from 'vue-router'


const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/', redirect: '/manager/home' },
    {
      path: '/manager', component: () => import('../views/Manager.vue'),
      children: [
        { path: 'home', meta: { name: '主页' }, component: () => import('../views/Home.vue') },
        { path: 'admin', meta: { name: '管理员信息' }, component: () => import('../views/Admin.vue') },
        { path: 'user', meta: { name: '用户信息' }, component: () => import('../views/User.vue') },
        { path: 'about', meta: { name: '关于' }, component: () => import('../views/About.vue') },
        { path: 'person', meta: { name: '个人信息' }, component: () => import('../views/Person.vue') },
        { path: 'updatePassword', meta: { name: '修改密码' }, component: () => import('../views/UpdatePassword.vue') },
        { path: 'notice', meta: { name: '系统公告' }, component: () => import('../views/Notice.vue') },
        { path: 'introduction', meta: { name: '游戏攻略' }, component: () => import('../views/Introduction.vue') },
        { path: 'category', meta: { name: '攻略分类' }, component: () => import('../views/Category.vue') },
        { path: 'apply', meta: { name: '订单申请' }, component: () => import('../views/Apply.vue') },
        { path: 'market', meta: { name: '神韵商城' }, component: () => import('../views/Market.vue') },
        { path: 'shopping', meta: { name: '购物车' }, component: () => import('../views/Shopping.vue') },
      ]
    },
    { path: '/front', component: () => import('../views/Front.vue'),
      children: [
        { path: 'home', meta: { name: '首页' }, component: () => import('../views/FrontHome.vue') },
        { path: 'guide', meta: { name: '游戏攻略' }, component: () => import('../views/Guide.vue') },
        { path: 'market', meta: { name: '神韵商店' }, component: () => import('../views/FontMarket.vue') },
        { path: 'introductionDetail', meta: { name: '详情' }, component: () => import('../views/introductionDetail.vue') },
        { path: 'eve-market', meta: { name: 'EVE市场查询' }, component: () => import('../views/EVEMarket.vue') },
      ]
    },
    { path: '/notFound', component: import('../views/404.vue') },
    { path: '/:pathMatch(.*)', redirect: '/notFound' },
    { path: '/login', component: import('../views/Login.vue') },
    { path: '/register', component: import('../views/Register.vue') }
  ],
})

export default router
