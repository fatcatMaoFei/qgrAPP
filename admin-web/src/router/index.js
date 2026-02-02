import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Layout from '../layout/Layout.vue'
import Users from '../views/Users.vue'
import Courses from '../views/Courses.vue'
import Notes from '../views/Notes.vue'
import Media from '../views/Media.vue'
import { getToken } from '../utils/auth'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', component: Login },
    {
      path: '/',
      component: Layout,
      redirect: '/users',
      children: [
        { path: 'users', component: Users },
        { path: 'courses', component: Courses },
        { path: 'notes', component: Notes },
        { path: 'media', component: Media }
      ]
    }
  ]
})

router.beforeEach((to) => {
  if (to.path === '/login') return true
  if (!getToken()) return '/login'
  return true
})

export default router

