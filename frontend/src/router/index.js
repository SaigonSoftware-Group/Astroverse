import { createRouter, createWebHistory } from "vue-router";

import HomePage from "../views/contents/HomePage.vue";
import LoginPage from "../views/LoginPage.vue";
import ReadingPage from "../views/ReadingPage.vue";
import ReviewPage from "../views/ReviewPage.vue";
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
        path: "/review",
        name: "ReviewPage",
        component: ReviewPage,
        props: true,
    },
    {
        path: "/reading",
        name: "ReadingPage",
        component: ReadingPage,
    },
    {
        path: "/",
        component: ContentPageTemplate,
        // notice how only the child route has a name
        children: [
            { path: "home", name: "home", component: HomePage },
            { path: "profile", name: "profile", component: () => import("../components/user/Profile.vue") },
        ],
    },
];

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: routes,
});

export default router;
