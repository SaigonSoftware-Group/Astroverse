

import { createRouter, createWebHistory } from 'vue-router'
import HomePage from '../views/home/HomePage.vue'
import LoginPage from "../views/LoginPage.vue"
import ContentPageTemplate from '../views/ContentPageTemplate.vue'

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: [
        {
            path: '/login',
            name: 'login',
            component: LoginPage
        },
        {
            path: '/',
            component: ContentPageTemplate,
            // notice how only the child route has a name
            children: [
                { path: '', name: 'home', component: HomePage },
                {path:'profile', name:'profile', component:()=>import('../components/user/Profile.vue')},
            ],
        },

    ]
})

export default router