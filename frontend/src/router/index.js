import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Layout from '../components/Layout.vue'
import Students from '../views/Students.vue'
import Classes from '../views/Classes.vue'

const router = createRouter({
    history: createWebHistory(),
    routes: [
        {
            path: '/login',
            name: 'Login',
            component: Login
        },
        {
            path: '/',
            component: Layout,
            redirect: '/students',
            children: [
                {
                    path: '/students',
                    name: 'Students',
                    component: Students
                },
                {
                    path: '/classes',
                    name: 'Classes',
                    component: Classes
                }
            ]
        }
    ]
})

// 路由守卫
router.beforeEach((to, from, next) => {
    const token = localStorage.getItem('token')

    if (to.path === '/login') {
        next()
    } else {
        if (token) {
            next()
        } else {
            next('/login')
        }
    }
})

export default router
