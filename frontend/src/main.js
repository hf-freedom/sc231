import { createApp } from 'vue'
import { createRouter, createWebHistory } from 'vue-router'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import App from './App.vue'
import CourseList from './views/CourseList.vue'
import MyCourses from './views/MyCourses.vue'
import Statistics from './views/Statistics.vue'

const routes = [
  { path: '/', component: CourseList },
  { path: '/my-courses', component: MyCourses },
  { path: '/statistics', component: Statistics }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

const app = createApp(App)
app.use(router)
app.use(ElementPlus)
app.mount('#app')
