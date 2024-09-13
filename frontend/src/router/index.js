import { createRouter, createWebHistory } from "vue-router";

import HomePage from "../views/HomePage.vue";
import LoginPage from "../views/LoginPage.vue";
import ReadingPage from "../views/ReadingPage.vue";
import ReviewPage from "../views/ReviewPage.vue";

const routes = [
    {
        path: "/",
        redirect: "/home",
    },
    {
        path: "/home",
        name: "home",
        component: HomePage,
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
    },
    {
        path: "/reading",
        name: "ReadingPage",
        component: ReadingPage,
    },
];

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: routes,
});

export default router;
