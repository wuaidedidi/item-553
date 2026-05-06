import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

// Layout
import Layout from '../views/layout/Layout.vue'

// Views
const Login = () => import('../views/Login.vue')
const Register = () => import('../views/Register.vue')
const Dashboard = () => import('../views/Dashboard.vue')
const BookList = () => import('../views/book/BookList.vue')
const CategoryList = () => import('../views/category/CategoryList.vue')
const BorrowList = () => import('../views/borrow/BorrowList.vue')
const MyBorrows = () => import('../views/borrow/MyBorrows.vue')
const UserList = () => import('../views/user/UserList.vue')
const Profile = () => import('../views/user/Profile.vue')

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: Login,
    meta: { public: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: Register,
    meta: { public: true }
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: Dashboard,
        meta: { title: '仪表盘', icon: 'Odometer' }
      },
      {
        path: 'books',
        name: 'BookList',
        component: BookList,
        meta: { title: '图书管理', icon: 'Reading' }
      },
      {
        path: 'categories',
        name: 'CategoryList',
        component: CategoryList,
        meta: { title: '分类管理', icon: 'Folder', roles: [0, 1] }
      },
      {
        path: 'borrows',
        name: 'BorrowList',
        component: BorrowList,
        meta: { title: '借阅管理', icon: 'DocumentCopy', roles: [0, 1] }
      },
      {
        path: 'my-borrows',
        name: 'MyBorrows',
        component: MyBorrows,
        meta: { title: '我的借阅', icon: 'Tickets' }
      },
      {
        path: 'users',
        name: 'UserList',
        component: UserList,
        meta: { title: '用户管理', icon: 'User', roles: [0] }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: Profile,
        meta: { title: '个人中心', icon: 'UserFilled' }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/dashboard'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// Navigation guard
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  const isAuthenticated = userStore.isLoggedIn
  
  if (to.meta.public) {
    if (isAuthenticated && (to.name === 'Login' || to.name === 'Register')) {
      next('/dashboard')
    } else {
      next()
    }
  } else {
    if (!isAuthenticated) {
      next('/login')
    } else {
      // Check role-based access
      if (to.meta.roles && !to.meta.roles.includes(userStore.user?.role)) {
        next('/dashboard')
      } else {
        next()
      }
    }
  }
})

export default router
