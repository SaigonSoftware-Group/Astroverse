import { createRouter, createWebHistory } from "vue-router";
import store from "../store";
import { nextTick } from 'vue';

import HomePage from "../views/contents/HomePage.vue";
import LoginPage from "../views/LoginPage.vue";
import RegisterPage from "../views/RegisterPage.vue";
import ResetPasswordPage from "../views/ResetPasswordPage.vue";
import ReadingPage from "../views/contents/ReadingPage.vue";
import ReviewPage from "../views/contents/ReviewPage.vue";
import HistoryPage from "../views/contents/HistoryPage.vue";
import ContentPageTemplate from "../views/ContentPageTemplate.vue";
import RatingPage from "../views/contents/RatingPage.vue";
import VerifyEmailState from "../components/authentication/VerifyEmailState.vue";
import AuthorPermissionRequired from "../components/common/AuthorPermissionRequired.vue";
import PremiumUpgradePage from "../views/contents/PremiumUpgradePage.vue";

import WritingPage from "../views/author/WritingPage.vue";
import ProfilePage from "../components/user/old/Profile.vue";
import AccountPage from "../components/user/AccountPage.vue";
import UserProfile from "../components/user/UserProfile.vue";
import AdminDashboard from "../views/admin/Dashboard.vue";
import StoriesManagement from "../views/admin/StoriesManagement.vue";
import addStory from "../views/admin/AddStory.vue";
import editStory from "../views/admin/EditStory.vue";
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

import OAuthCallback from "../components/authentication/OAuthCallback.vue";
import FollowPage from "../views/contents/FollowPage.vue";
import GenrePage from "../views/contents/GenrePage.vue";
import SearchPage from "../views/contents/SearchPage.vue";
import AllNovelPage from "../views/contents/AllNovelPage.vue";

// Author
import AppAuthor from "../AppAuthor.vue"; // Import AppAuthor.vue
import AuthorDashboard from "../views/author/Dashboard.vue";
import AuthorNovelManagement from "../views/author/NovelsManagement.vue";
import AuthorStatistics from "../views/author/Statistics.vue"
import AuthorRatings from "../views/author/Ratings.vue"
import AuthorLikes from "../views/author/Likes.vue"
import AuthorEarnings from "../views/author/Earnings.vue"
import AuthorVouchers from "../views/author/Vouchers.vue"
import AuthorMessages from "../views/author/Messages.vue"
import AuthorNotifications from "../views/author/Notifications.vue"
import AuthorTerms from "../views/author/Terms.vue"
import AuthorPrivacy from "../views/author/Privacy.vue"
import AuthorCopyright from "../views/author/Copyright.vue"
import AuthorHelp from "../views/author/Help.vue"
import AuthorSettings from "../views/author/Settings.vue"
import PublishingManagement from '../views/author/PublishingManagement.vue'
import StoryEditor from '../views/author/StoryEditor.vue'
import PaymentPage from "../components/common/PaymentPage.vue";
import { tabPaneProps } from "naive-ui";

const routes = [
    { path: "/", redirect: "/home" },
    { path: "/login", name: "login", component: LoginPage },
    { path: "/register", name: "register", component: RegisterPage },
    { path: "/reset-password", name: "ResetPasswordPage", component: ResetPasswordPage },
    { path: "/verify-email", name: "verify-email", component: VerifyEmailState, props: (route) => ({ state: route.query.state }) },
    { path: "/oauth-callback", name: "oauth-callback", component: OAuthCallback },
    { path: "/payment", name: "payment", component: PaymentPage },
    {
        path: "/",
        component: ContentPageTemplate,
        children: [
            { path: "accountold", name: "accountold", component: ProfilePage },
            { path: "accountProfile", name: "accountProfile", component: AccountPage },
            { path: "home", name: "home", component: HomePage },
            { path: "profile", name: "profile", component: UserProfile },
            { path: "follows/:username", name: "follows", component: FollowPage, props: true },
            { path: "historys/:username", name: "historys", component: HistoryPage, props: true },
            { path: "review/:novelId", name: "ReviewPage", component: ReviewPage, props: true },
            {
                path: ":novelTitle/chapter-:chapterNumber/:chapterId", name: "ReadingPage", component: ReadingPage, props: route => ({
                    ...route.params,
                    authorName: route.query.authorName
                })
            },
            { path: "ranking/:rankingType", name: "RatingPage", component: RatingPage, props: true },
            { path: "/genre/:genreSlug", name: "GenrePage", component: GenrePage, props: true },
            { path: "/all/:type", name: "AllNovelPage", component: AllNovelPage, props: true },
            { path: "/search/:keyword", name: "SearchPage", component: SearchPage, props: true },
            { path: '/author-permission-required', name: 'AuthorPermissionRequired', component: AuthorPermissionRequired },
            { path: '/premium-upgrade', name: 'PremiumUpgradePage', component: PremiumUpgradePage },
        ],
    },
    {
        path: "/admin",
        component: AppAdmin, // Use AppAdmin.vue as the parent component
        children: [
            { path: "Dashboard", name: "adminDashboard", component: AdminDashboard },
            // { path: "reports", name: "adminReports", component: ReportsManagement },
            { path: "StoriesManagement", name: "adminStories", component: StoriesManagement },
            { path: "StoriesManagement/add", name: "adminAddStory", component: addStory },
            { path: "StoriesManagement/:novelId", name: "adminStoryDetail", component: StoryDetail, props: true },
            { path: "StoriesManagement/:novelId/edit", name: "adminEditStory", component: editStory, props: true },

            { path: "UserManagement", name: "adminUsers", component: UserManagement },
            { path: "UserManagement/:accountId", name: "adminUserDetail", component: UserDetail, props: true },
            { path: "UserManagement/edit/:accountId", name: "adminEditUser", component: EditUser, props: true },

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
        ],
    },
    {
        path: "/author",
        component: AppAuthor,
        children: [
            { path: "writing", name: "writing", component: WritingPage },
            { path: "Dashboard", name: "authorDashboard", component: AuthorDashboard },
            { path: "NovelsManagement", name: "authorNovelsManagement", component: AuthorNovelManagement },
            { path: "Statistics", name: "authorStatistics", component: AuthorStatistics },
            { path: "Ratings", name: "authorRatings", component: AuthorRatings },
            { path: "Likes", name: "authorLikes", component: AuthorLikes },
            { path: "Earnings", name: "authorEarnings", component: AuthorEarnings },
            { path: "Vouchers", name: "authorVouchers", component: AuthorVouchers },
            { path: "Messages", name: "authorMessages", component: AuthorMessages },
            { path: "Notifications", name: "authorNotifications", component: AuthorNotifications },
            { path: "Terms", name: "authorTerms", component: AuthorTerms },
            { path: "Privacy", name: "authorPrivacy", component: AuthorPrivacy },
            { path: "Copyright", name: "authorCopyright", component: AuthorCopyright },
            { path: "Help", name: "authorHelp", component: AuthorHelp },
            { path: "Settings", name: "authorSettings", component: AuthorSettings },
            {
                path: 'stories',
                name: 'PublishingManagement',
                component: PublishingManagement
            },
            { // Add route for StoryEditor
                path: 'stories/edit/:id', // Route with ID parameter
                // name: 'StoryEditor',
                // component: StoryEditor,
                name: 'WritingPageEdit',
                component: WritingPage,
                props: true // Pass route params as props
            },
            { // Optional: Route for creating a new story
                path: 'stories/new',
                // name: 'NewStoryEditor',
                // component: StoryEditor,
                name: 'WritingPageNew',
                component: WritingPage,
                props: { isNew: true } // Pass isNew prop
            }
        ]
    }
];

const router = createRouter({
    history: createWebHistory(),
    routes,
    scrollBehavior(to, from, savedPosition) {

        // console.log("to", to);
        // console.log("from", from);
        // console.log("savedPosition", savedPosition);

        if (savedPosition) {
            return savedPosition;
        }
        if (to.name !== from.name) {
            nextTick(() => {
                window.scrollTo(0, 0);
            });
            return { left: 0, top: 0 };
        }
        if (from.name) {
            sessionStorage.setItem(
                `scrollPosition-${from.name}`,
                JSON.stringify({ x: window.scrollX, y: window.scrollY })
            );
        }
        const savedScrollPosition = sessionStorage.getItem(`scrollPosition-${to.name}`);
        if (savedScrollPosition) {
            const { x, y } = JSON.parse(savedScrollPosition);
            return { left: x, top: y };
        }
        return { left: 0, top: 0 };
    },

});

// Navigation guard
router.beforeEach((to, from, next) => {
    const isLoggedIn = store.getters.isLoggedIn;
    const isAdmin = store.getters.isAdmin;
    const isAuthor = store.getters.isAuthor;

    // console.log("isLoggedIn", isLoggedIn);
    // console.log("isAdmin", isAdmin);
    // console.log("isAuthor", isAuthor);


    if (to.path.startsWith('/admin')) {
        if (!isLoggedIn) {
            next('/home');
        } else if (!isAdmin) {
            alert("You do not have permission to access this page.");
            next('/home');
        } else {
            next();
        }
    } else if (to.path.startsWith('/author')) {
        if (!isLoggedIn) {
            next('/home');
        } else if (!isAuthor) {
            if (to.path !== '/author-permission-required') {
                next('/author-permission-required');
            }
            else {
                next();
            }
        } else {
            next();
        }
    } else {
        next();
    }
});

export default router;