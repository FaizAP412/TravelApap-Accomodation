import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'
import PropertyView from '../views/property/PropertyView.vue'
import DetailProperty from '@/views/property/DetailProperty.vue'
import CreateProperty from '@/views/property/CreateProperty.vue'
import UpdateProperty from '@/views/property/UpdateProperty.vue'
import AddRoomType from '@/views/property/AddRoomType.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'home',
      component: HomeView,
    },
    {
      path: '/property/',
      name: 'property',
      component: PropertyView,
    },
    {
      path: '/property/:id',
      name: 'property-detail',
      component: DetailProperty,
    },
    {
      path: '/property/create',
      name: 'property-create',
      component: CreateProperty,
    },
    {
      path: '/property/update/:id',
      name: 'property-update',
      component: UpdateProperty,
    },
    {
      path: '/property/updateroom/:id',
      name: 'property-update-room',
      component: AddRoomType,
    },
  ],
})

export default router
