import { createRouter, createWebHistory } from "vue-router";
import store from "../store";


import HomePage from "../views/contents/HomePage.vue";
import LoginPage from "../views/LoginPage.vue";
import ReadingPage from "../views/contents/ReadingPage.vue";
import ReviewPage from "../views/contents/ReviewPage.vue";
import HistoryPage from "../views/contents/HistoryPage.vue";
import ContentPageTemplate from "../views/ContentPageTemplate.vue";
import RatingPage from "../views/contents/RatingPage.vue";
import FollowPage from "../views/contents/FollowPage.vue";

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
            { path: "writing", name: "writing", component: () => import("../views/contents/WritingPage.vue") },
            { path: "accountold", name: "accountold", component: () => import("../components/user/old/Profile.vue") },
            { path: "account", name: "account", component: () => import("../components/user/AccountPage.vue") },
            { path: "home", name: "home", component: HomePage },
            { path: "profile", name: "profile", component: () => import("../components/user/UserProfile.vue") },
            { path: "history/:username", name: "history", component: HistoryPage },
            { path: "follow-novel/:username", name: "follow", component: FollowPage },
            { path: "reading/chapter/:chapterID", name: "chapter", component: ReadingPage },
            { path: "review/:novelID", name: "ReviewPage", component: ReviewPage, props: true },
            {
                path: "rating",
                component: RatingPage, // RatingPage đóng vai trò là template
                children: [
                    {
                        path: "luot-doc",
                        name: "RatingLuotDoc",
                        component: () => import("../components/rating/RatingLuotDoc.vue"),
                        props: { type: "top-luot-doc" },
                    },
                    {
                        path: "yeu-thich",
                        name: "RatingYeuThich",
                        component: () => import("../components/rating/RatingYeuThich.vue"),
                        props: { type: "top-yeu-thich" },
                    },
                    {
                        path: "de-cu",
                        name: "RatingDeCu",
                        component: () => import("../components/rating/RatingDeCu.vue"),
                        props: { type: "top-de-cu" },
                    },
                    {
                        path: "theo-doi",
                        name: "RatingTheoDoi",
                        component: () => import("../components/rating/RatingTheoDoi.vue"),
                        props: { type: "top-theo-doi" },
                    },
                ],
            },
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
        return { top: 0, left: 0 };
    },

});

export default router;
