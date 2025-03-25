import { createRouter, createWebHistory } from "vue-router";

import HomePage from "../views/contents/HomePage.vue";
import LoginPage from "../views/LoginPage.vue";
import ReadingPage from "../views/contents/ReadingPage.vue";
import ReviewPage from "../views/contents/ReviewPage.vue";
import HistoryPage from "../views/contents/HistoryPage.vue";
import ContentPageTemplate from "../views/ContentPageTemplate.vue";
import RatingPage from "../views/contents/RatingPage.vue";
import WritingPage from "../views/contents/WritingPage.vue";
import ProfilePage from "../components/user/old/Profile.vue";
import AccountPage from "../components/user/AccountPage.vue";
import UserProfile from "../components/user/UserProfile.vue";
import AdminDashboard from "../views/admin/Dashboard.vue";
import StoriesManagement from "../views/admin/StoriesManagement.vue";
import StoryDetail from "../views/admin/StoryDetail.vue";
import AppAdmin from "../AppAdmin.vue"; // Import AppAdmin.vue
import UserManagement from "../views/admin/UserManagement.vue";
import UserDetail from "../views/admin/UserDetail.vue";
import EditUser from "../views/admin/EditUser.vue";
import StoriesMod from "../views/admin/StoriesMod.vue";
import StoryModDetail from "../views/admin/StoryModDetail.vue";
import StoryChapterView from "../views/admin/StoryChapterView.vue";
import TransactionManagement from "../views/admin/TransactionManagement.vue";
import ReportsManagement from "../views/admin/ReportsManagement.vue";
import VoucherManagement from "../views/admin/VoucherManagement.vue";
import AddVoucher from "../views/admin/AddVoucher.vue";
import EditVoucher from "../views/admin/EditVoucher.vue";
import NotificationManagement from "../views/admin/NotificationManagement.vue";
import SystemSettings from "../views/admin/SystemSettings.vue";
import NotFound from "../views/admin/NotFound.vue";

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
            { path: "writing", name: "writing", component: WritingPage },
            { path: "accountold", name: "accountold", component: ProfilePage },
            { path: "account", name: "account", component: AccountPage },
            { path: "home", name: "home", component: HomePage },
            { path: "profile", name: "profile", component: UserProfile},
            { path: "history", name: "history", component: HistoryPage },
            { path: "reading/chapter/:chapterID", name: "chapter", component: ReadingPage },
            { path: "review/:bookID", name: "ReviewPage", component: ReviewPage, props: true },
            {
                path: "rating",
                component: RatingPage,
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
            // Remove admin routes from here
        ],
    },
    // Add new admin route group
    {
        path: "/admin",
        component: AppAdmin, // Use AppAdmin.vue as the parent component
        children: [
            { path: "Dashboard", name: "adminDashboard", component: AdminDashboard },
            // { path: "reports", name: "adminReports", component: ReportsManagement },
            { path: "StoriesManagement", name: "adminStories", component: StoriesManagement },
            { path: "StoriesManagement/:id", name: "adminStoryDetail", component: StoryDetail, props: true },
            { path: "UserManagement", name: "adminUsers", component: UserManagement },
            { path: "UserManagement/:id", name: "adminUserDetail", component: UserDetail, props: true },
            { path: "UserManagement/edit/:id", name: "adminEditUser", component: EditUser, props: true },
            { path: "StoriesMod", name: "adminStoriesMod", component: StoriesMod },
            { path: "StoriesMod/:id", name: "adminStoryModDetail", component: StoryModDetail, props: true },
            { path: "StoriesMod/:id/:chapterId", name: "adminStoryChapterView", component: StoryChapterView, props: true },
            { path: "TransactionManagement", name: "adminTransactions", component: TransactionManagement },
            { path: "ReportsManagement", name: "adminReports", component: ReportsManagement },
            { path: "VoucherManagement", name: "adminVouchers", component: VoucherManagement },
            { path: "VoucherManagement/add", name: "adminAddVoucher", component: AddVoucher },
            { path: "VoucherManagement/edit/:id", name: "adminEditVoucher", component: EditVoucher, props: true },
            { path: "NotificationManagement", name: "adminNotifications", component: NotificationManagement },
            { path: "SystemSettings", name: "adminSettings", component: SystemSettings },
            { path: "/:pathMatch(.*)*", name: "adminNotFound", component: NotFound },
            // Add other admin routes here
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