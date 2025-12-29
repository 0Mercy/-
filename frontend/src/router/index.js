import { createRouter, createWebHistory } from 'vue-router'
import Cookies from 'js-cookie'

const routes = [
    {
        path: '/login',
        name: 'Login',
        component: () => import('@/views/Login/index.vue'),
        meta: { title: '登录' }
    },
    {
        path: '/register',
        name: 'Register',
        component: () => import('@/views/Login/Register.vue'),
        meta: { title: '注册' }
    },
    {
        path: '/',
        name: 'Layout',
        component: () => import('@/components/Layout/index.vue'),
        redirect: '/home',
        children: [
            {
                path: 'home',
                name: 'Home',
                component: () => import('@/views/Home/index.vue'),
                meta: { title: '首页' }
            },
            {
                path: 'activities',
                name: 'ActivityList',
                component: () => import('@/views/Activity/List.vue'),
                meta: { title: '活动列表' }
            },
            {
                path: 'activities/:id',
                name: 'ActivityDetail',
                component: () => import('@/views/Activity/Detail.vue'),
                meta: { title: '活动详情' }
            },
            {
                path: 'apply-activity',
                name: 'ApplyActivity',
                component: () => import('@/views/Admin/Activities/Form.vue'),
                meta: { title: '申请创建活动', requiresAuth: true }
            },
            {
                path: 'announcements',
                name: 'AnnouncementList',
                component: () => import('@/views/Announcement/List.vue'),
                meta: { title: '社区公告' }
            },
            {
                path: 'announcements/:id',
                name: 'AnnouncementDetail',
                component: () => import('@/views/Announcement/Detail.vue'),
                meta: { title: '公告详情' }
            },
            {
                path: 'ranking',
                name: 'Ranking',
                component: () => import('@/views/Ranking.vue'),
                meta: { title: '积分排行榜' }
            }
        ]
    },
    {
        path: '/user',
        component: () => import('@/components/Layout/UserCenterLayout.vue'),
        meta: { requiresAuth: true },
        children: [
            {
                path: 'center',
                name: 'UserCenter',
                component: () => import('@/views/User/Center.vue'),
                meta: { title: '个人中心' }
            },
            {
                path: 'registrations',
                name: 'UserRegistrations',
                component: () => import('@/views/User/Registrations.vue'),
                meta: { title: '我的报名' }
            },
            {
                path: 'my-activities',
                name: 'MyActivities',
                component: () => import('@/views/User/MyActivities.vue'),
                meta: { title: '我的活动' }
            },
            {
                path: 'settings',
                name: 'UserSettings',
                component: () => import('@/views/User/Settings.vue'),
                meta: { title: '个人设置' }
            },
            {
                path: 'my-reviews',
                name: 'MyReviews',
                component: () => import('@/views/User/MyReviews.vue'),
                meta: { title: '我的评价' }
            },
            {
                path: 'points',
                name: 'MyPoints',
                component: () => import('@/views/User/Points.vue'),
                meta: { title: '我的积分' }
            }
        ]
    },
    {
        path: '/admin',
        component: () => import('@/components/Layout/AdminLayout.vue'),
        meta: { requiresAuth: true },
        redirect: '/admin/dashboard',
        children: [
            {
                path: 'dashboard',
                name: 'AdminDashboard',
                component: () => import('@/views/Admin/index.vue'),
                meta: { title: '数据统计' }
            },
            {
                path: 'activities',
                name: 'AdminActivities',
                component: () => import('@/views/Admin/Activities/List.vue'),
                meta: { title: '活动管理' }
            },
            {
                path: 'activities/create',
                name: 'CreateActivity',
                component: () => import('@/views/Admin/Activities/Form.vue'),
                meta: { title: '创建活动(管理员)', requiresAdmin: true }
            },
            {
                path: 'activities/edit/:id',
                name: 'EditActivity',
                component: () => import('@/views/Admin/Activities/Form.vue'),
                meta: { title: '编辑活动' }
            },
            {
                path: 'activity-approvals',
                name: 'ActivityApprovals',
                component: () => import('@/views/Admin/Activities/Audit.vue'),
                meta: { title: '活动审核' }
            },
            {
                path: 'registrations',
                name: 'AdminRegistrations',
                component: () => import('@/views/Admin/Registrations/List.vue'),
                meta: { title: '报名管理' }
            },
            {
                path: 'users',
                name: 'AdminUsers',
                component: () => import('@/views/Admin/Users/List.vue'),
                meta: { title: '用户管理' }
            },
            {
                path: 'announcements',
                name: 'AdminAnnouncements',
                component: () => import('@/views/Admin/Announcements/List.vue'),
                meta: { title: '公告管理' }
            },
            {
                path: 'settings',
                name: 'AdminSettings',
                component: () => import('@/views/Admin/index.vue'),
                meta: { title: '系统设置' }
            }
        ]
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

// 导入ElMessage和useUserStore (需要在router后面导入，避免循环依赖)
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'

// 路由守卫
router.beforeEach((to, from, next) => {
    // 设置页面标题
    document.title = to.meta.title ? `${to.meta.title} - 万隆社区` : '万隆社区文化活动管理系统'

    const userStore = useUserStore()
    const isLogin = userStore.isLogin

    // 管理员页面权限检查（/admin开头的所有路由）
    if (to.path.startsWith('/admin')) {
        // 检查是否登录
        if (!isLogin) {
            ElMessage.warning('请先登录')
            next('/login')
            return
        }

        // 检查是否是管理员或组织者（roleId !== 3表示不是普通用户）
        const isAdmin = userStore.userInfo.roleId && userStore.userInfo.roleId !== 3
        if (!isAdmin) {
            ElMessage.error('您没有管理员权限')
            next('/home')
            return
        }
    }

    // 其他需要登录的页面
    if (to.meta.requiresAuth && !isLogin) {
        ElMessage.warning('请先登录')
        next('/login')
        return
    }

    next()
})

export default router
