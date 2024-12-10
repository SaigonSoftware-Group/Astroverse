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
        children: [
            { path: "home", name: "home", component: HomePage },
            { path: "reading", name: "reading", component: () => import("../views/contents/ReadingPage.vue") },
            { path: "profile", name: "profile", component: () => import("../components/user/UserProfile.vue") },
            { path: "review/:bookID", name: "ReviewPage", component: ReviewPage, props: true },
            { path: "rating", name: "RatingPage", component: RatingPage, props: true },
        ],
    },
];

const router = createRouter({
    history: createWebHistory(),
    routes,
    scrollBehavior(to, from, savedPosition) {
        // Kiểm tra xem có savedPosition không (nghĩa là người dùng quay lại trang trước)
        if (savedPosition) {
            return savedPosition; // Quay lại vị trí cuộn trước đó
        }

        // Nếu không có savedPosition (trường hợp lần đầu tiên vào trang hoặc điều hướng mới)
        if (to.hash) {
            return { selector: to.hash };
        }

        // Cuộn lên đầu trang mượt mà khi không có hash
        return { top: 0, left: 0, behavior: "smooth" };
    },
});

export default router;
