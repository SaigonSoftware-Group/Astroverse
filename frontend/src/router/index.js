import { createRouter, createWebHistory } from "vue-router";

import HomePage from "../views/contents/HomePage.vue";
import LoginPage from "../views/LoginPage.vue";
import ContentPageTemplate from "../views/ContentPageTemplate.vue";

const routes = [
    {
        path: "/",
        redirect: "/home",
    },
    {
        path: "/login",
        name: "login",
        component: LoginPage,
    },
    {
        path: "/",
        component: ContentPageTemplate,
        // notice how only the child route has a name
        children: [
            { path: "home", name: "home", component: HomePage },
            // { path: "profile", name: "profile", component: () => import("../components/user/Profile.vue") },
            { path: "reading", name: "reading", component: () => import("../views/contents/ReadingPage.vue") },
            { path: "profile", name: "profile", component: () => import("../components/user/UserProfile.vue") },
        ],
    },
];

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: routes,
});

export default router;
