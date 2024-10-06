import { createRouter, createWebHistory } from "vue-router";

import HomePage from "../views/contents/HomePage.vue";
import LoginPage from "../views/LoginPage.vue";
import ReadingPage from "../views/contents/ReadingPage.vue";
import ReviewPage from "../views/contents/ReviewPage.vue";
import ContentPageTemplate from "../views/ContentPageTemplate.vue";
import RatingPage from "../views/contents/RatingPage.vue";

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
            { path: "profile", name: "profile", component: () => import("../components/user/Profile.vue") },
            { path: "review/:id", name: "ReviewPage", component: ReviewPage, props: true },
            { path: "rating", name: "RatingPage", component: RatingPage, props: true },
        ],
    },
];

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: routes,
});

export default router;
