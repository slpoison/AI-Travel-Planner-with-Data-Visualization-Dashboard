import Vue from 'vue'
import VueRouter from 'vue-router'
import AdminDashboard from '../views/AdminDashboard.vue'
import AdminLayout from '../views/AdminLayout.vue'
import Chat from '../views/Chat.vue'
import CreateItinerary from '../views/CreateItinerary.vue'
import Dashboard from '../views/Dashboard.vue'
import HomePage from '../views/HomePage.vue'
import ItineraryList from '../views/ItineraryList.vue'
import Login from '../views/Login.vue'
import PersonalStats from '../views/PersonalStats.vue'
import Profile from '../views/Profile.vue'
import RoleSelect from '../views/RoleSelect.vue'
import Settings from '../views/Settings.vue'
import UserLayout from '../views/UserLayout.vue'

Vue.use(VueRouter)

const routes = [
  {
    path: '/',
    name: 'HomePage',
    component: HomePage
  },
  {
    path: '/ai-assistant',
    name: 'AIAssistant',
    component: () => import('../views/AIAssistant.vue')
  },
  {
    path: '/news/:id',
    name: 'NewsDetail',
    component: () => import('../views/NewsDetail.vue')
  },
  {
    path: '/attraction/:id',
    name: 'AttractionDetail',
    component: () => import('../views/AttractionDetail.vue')
  },
  {
    path: '/trip-preview/:id',
    name: 'TripPreview',
    component: () => import('../views/TripPreview.vue')
  },
  {
    path: '/qa',
    name: 'QAHome',
    component: () => import('../views/QAHome.vue')
  },
  {
    path: '/qa/:id',
    name: 'QADetail',
    component: () => import('../views/QADetail.vue')
  },
  {
    path: '/hot-attractions',
    name: 'HotAttractions',
    component: () => import('../views/HotAttractions.vue')
  },
  {
    path: '/checklist',
    name: 'Checklist',
    component: () => import('../views/Checklist.vue')
  },
  {
    path: '/login',
    name: 'Login',
    component: Login
  },
  {
    path: '/role-select',
    name: 'RoleSelect',
    component: RoleSelect
  },
  {
    path: '/app',
    component: UserLayout,
    meta: { requiresAuth: true },
    children: [
      {
        path: '',
        redirect: '/chat'
      },
      {
        path: 'chat',
        name: 'Chat',
        component: Chat
      },
      {
        path: 'create-itinerary',
        name: 'CreateItinerary',
        component: CreateItinerary
      },
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: Dashboard
      },
      {
        path: 'itineraries',
        name: 'ItineraryList',
        component: ItineraryList
      },
      {
        path: 'itineraries/:id',
        name: 'ItineraryDetail',
        component: () => import('../views/ItineraryDetail.vue')
      },
      {
        path: 'profile',
        name: 'Profile',
        component: Profile
      },
      {
        path: 'settings',
        name: 'Settings',
        component: Settings
      },
      {
        path: 'personal-stats',
        name: 'PersonalStats',
        component: PersonalStats
      },
      {
        path: 'weather-attractions',
        name: 'WeatherAttractions',
        component: () => import('../views/WeatherAttractions.vue')
      }
    ]
  },
  {
    path: '/admin',
    component: AdminLayout,
    redirect: '/admin/dashboard',
    meta: { requiresAdmin: true },
    children: [
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: AdminDashboard
      },
      {
        path: 'users',
        name: 'AdminUsers',
        component: () => import('../views/AdminUsers.vue')
      },
      {
        path: 'attractions',
        name: 'AdminAttractions',
        component: () => import('../views/AdminAttractions.vue')
      },
      {
        path: 'itineraries',
        name: 'AdminItineraries',
        component: () => import('../views/AdminItineraries.vue')
      },
      {
        path: 'feedbacks',
        name: 'AdminFeedbacks',
        component: () => import('../views/AdminFeedbacks.vue')
      },
      {
        path: 'risk-areas',
        name: 'AdminRiskAreas',
        component: () => import('../views/AdminRiskAreas.vue')
      },
      {
        path: 'hot-cities',
        name: 'AdminHotCities',
        component: () => import('../views/AdminHotCities.vue')
      },
      {
        path: 'news',
        name: 'AdminNews',
        component: () => import('../views/AdminNews.vue')
      },
      {
        path: 'qa',
        name: 'AdminQA',
        component: () => import('../views/AdminQA.vue')
      },
      {
        path: 'logs',
        name: 'AdminLogs',
        component: () => import('../views/AdminLogs.vue')
      },
      {
        path: 'ai-assistant',
        name: 'AdminAIAssistant',
        component: () => import('../views/AIAssistant.vue')
      },
      {
        path: 'settings',
        name: 'AdminSettings',
        component: () => import('../views/AdminSettings.vue')
      }
    ]
  }
]

const router = new VueRouter({
  mode: 'history',
  base: process.env.BASE_URL,
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const user = JSON.parse(localStorage.getItem('user') || 'null')
  const apiConfigured = localStorage.getItem('apiConfigured') === 'true'

  if (to.path === '/') {
    next()
  } else if (to.path.startsWith('/trip-preview')) {
    next()
  } else if (to.path === '/login' || to.path === '/role-select') {
    if (token) {
      if (user && user.role === 'ADMIN') {
        next('/admin/dashboard')
      } else if (!apiConfigured && user && user.role === 'USER') {
        next('/app/profile')
      } else {
        next('/app/chat')
      }
    } else {
      next()
    }
  } else if (to.path.startsWith('/admin')) {
    if (!token) {
      next('/login')
    } else if (!user || user.role !== 'ADMIN') {
      next('/app/chat')
    } else {
      next()
    }
  } else if (to.path.startsWith('/app')) {
    if (!token) {
      next('/login')
    } else if (user && user.role === 'ADMIN') {
      next('/admin/dashboard')
    } else {
      next()
    }
  } else if (!token) {
    if (to.path === '/ai-assistant' || to.path === '/hot-attractions' || to.path === '/checklist' || to.path.startsWith('/qa')) {
      next()
    } else {
      next('/login')
    }
  } else {
    next()
  }
})

export default router
