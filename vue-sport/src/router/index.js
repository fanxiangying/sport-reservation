//引入Vue
import Vue from 'vue'
//引入路由
import VueRouter from 'vue-router'


/*route:单个路由信息
routes:多个路由信息(路由数组)
router:路由器
*/

//注册(使用)
Vue.use(VueRouter)

//配置路由数组
const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: "/login",
    component: () => import("@/views/Login.vue")
  }, {
    path: "/enroll",
    component: () => import("@/views/Enroll.vue")
  }, {
    path: "/main", component: () => import("@/views/Main.vue"),
    children: [
      { path: "home", component: () => import("@/views/Home.vue") },
      { path: "book", component: () => import("@/views/Book.vue") },
      { path: "my-reservation", component: () => import("@/views/MyReservation.vue") },
      { path: "profile", component: () => import("@/views/Profile.vue") },
      { path: "review", component: () => import("@/views/VenueReview.vue") }
    ]
  },
  {
    path: "/admin", component: () => import("@/views/Admin.vue"),
    children: [
      { path: "user", component: () => import("@/views/admin/User.vue") },
      { path: "venue", component: () => import("@/views/admin/Venue.vue") },
      { path: "court", component: () => import("@/views/admin/Court.vue") },
      { path: "reservation", component: () => import("@/views/admin/ReservationManage.vue") },
      { path: "reviews", component: () => import("@/views/admin/Reviews.vue") },
      { path: "stat", component: () => import("@/views/admin/Stat.vue") }
    ]
  },
  {
    path: "/alipay", component: () => import("@/views/AlipayView.vue")
  }
]

//创建路由器
const router = new VueRouter({
  routes
})

//路由守卫
router.beforeEach((to, from, next) => {
  const admin = JSON.parse(localStorage.getItem('admin') || 'null')
  const user = JSON.parse(localStorage.getItem('user') || 'null')
  const whiteList = ['/login', '/enroll']
  if (whiteList.includes(to.path)) {
    next()
    return
  }
  if (to.path.startsWith('/admin')) {
    if (admin) {
      next()
    } else {
      Vue.prototype.$message({ message: '请先以管理员身份登录', type: 'warning', duration: 1000 })
      next('/login')
    }
    return
  }
  if (to.path.startsWith('/user')) {
    if (user || admin) {
      next()
    } else {
      Vue.prototype.$message({ message: '请先登录', type: 'warning', duration: 1000 })
      next('/login')
    }
    return
  }
  if (user || admin) {
    next()
    return
  }
  Vue.prototype.$message({ message: '请先登录', type: 'warning', duration: 1000 })
  next('/login')
})

//暴露
export default router
