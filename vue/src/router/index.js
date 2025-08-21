import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: [
        { path: "/", meta: { title: '博客论坛平台' }, component: () => import('@/views/Front.vue'), },
        {
            path: "/manager", meta: { title: '系统主页' }, component: () => import('@/views/Manager.vue'),
            children: [
                { path: 'home', meta: { title: '系统主页' }, component: () => import('@/views/Manager/Home.vue'), },
                { path: 'bcategories', meta: { title: '博客分类' }, component: () => import('@/views/Manager/BCategories.vue'), },
                { path: 'blog', meta: { title: '博客信息' }, component: () => import('@/views/Manager/Blog.vue'), },
                { path: 'comment', meta: { title: '评论信息' }, component: () => import('@/views/Manager/Comment.vue'), },
                { path: 'activity', meta: { title: '活动信息' }, component: () => import('@/views/Manager/Activity.vue'), },
                { path: 'sign', meta: { title: '报名信息' }, component: () => import('@/views/Manager/Sign.vue'), },
                { path: 'announcement', meta: { title: '公告信息' }, component: () => import('@/views/Manager/Announcement.vue'), },
                { path: 'admin', meta: { title: '管理员信息' }, component: () => import('@/views/Manager/Admin.vue'), },
                { path: 'user', meta: { title: '用户信息' }, component: () => import('@/views/Manager/User.vue'), },
            ]
        },
        {
            path: "/front", meta: { title: '博客论坛平台' }, component: () => import('@/views/Front.vue'),
            children: [
                { path: 'home', meta: { title: '博客论坛平台' }, component: () => import('@/views/Front/Home.vue'), },
                { path: 'search', meta: { title: '搜索结果' }, component: () => import('@/views/Front/Search.vue'), },
                { path: 'blogDetail', meta: { title: '博客信息' }, component: () => import('@/views/Front/BlogDetail.vue'), },
                // { path: 'activityDetail', meta: { title: '活动信息' }, component: () => import('@/views/Front/ActivityDetail.vue'), },
                { path:'person', meta:{title:'个人信息'},component:() => import('@/views/Front/Person.vue')},
                { path:'newBlog',meta:{title:'发布新博客'},component:() => import('@/views/Front/NewBlog.vue')}
            ]
        },
        { path: "/login", meta: { title: '登录' }, component: () => import('@/views/Login.vue'), },
        { path: '/register', meta: { title: '注册' }, component: () => import('@/views/Register.vue'), },
        { path: '/404', name: 'NoFound', meta: { title: '404NoFound' }, component: () => import('../views/404.vue'), },
        { path: '/:pathMatch(.*)', redirect: '/404', },
    ],
})

router.beforeEach((to, from, next) => {
    document.title = to.meta.title;
    next()
})
export default router
