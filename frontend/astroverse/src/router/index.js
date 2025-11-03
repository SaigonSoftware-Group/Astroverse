import { createRouter, createWebHistory } from "vue-router";
import store from "../store";
import { nextTick } from 'vue';

// Only import the tabPaneProps needed for one route
import { tabPaneProps } from "naive-ui";

const routes = [
    { path: "/", redirect: "/home" },
    {
        path: "/login",
        name: "login",
        component: () => import("../views/LoginPage.vue")
    },
    {
        path: "/register",
        name: "register",
        component: () => import("../views/RegisterPage.vue")
    },
    {
        path: "/reset-password",
        name: "ResetPasswordPage",
        component: () => import("../views/ResetPasswordPage.vue")
    },
    {
        path: "/verify-email",
        name: "verify-email",
        component: () => import("../components/authentication/VerifyEmailState.vue"),
        props: (route) => ({ state: route.query.state })
    },
    {
        path: "/oauth-callback",
        name: "oauth-callback",
        component: () => import("../components/authentication/OAuthCallback.vue")
    },
    {
        path: "/payment",
        name: "payment",
        component: () => import("../components/common/PaymentPage.vue")
    },
    {
        path: "/",
        component: () => import("../views/ContentPageTemplate.vue"),
        children: [
            {
                path: "accountProfile",
                name: "accountProfile",
                component: () => import("../components/user/AccountPage.vue")
            },
            {
                path: "home",
                name: "home",
                component: () => import("../views/contents/HomePage.vue")
            },
            {
                path: "profile",
                name: "profile",
                component: () => import("../components/user/UserProfile.vue")
            },
            {
                path: "follows/:username",
                name: "follows",
                component: () => import("../views/contents/FollowPage.vue"),
                props: true
            },
            {
                path: "historys/:username",
                name: "historys",
                component: () => import("../views/contents/HistoryPage.vue"),
                props: true
            },
            {
                path: "review/:novelId",
                name: "ReviewPage",
                component: () => import("../views/contents/ReviewPage.vue"),
                props: true
            },
            {
                path: ":novelTitle/chapter-:chapterNumber/:chapterId",
                name: "ReadingPage",
                component: () => import("../views/contents/ReadingPage.vue"),
                props: route => ({
                    ...route.params,
                    authorName: route.query.authorName
                })
            },
            {
                path: "ranking/:rankingType",
                name: "RatingPage",
                component: () => import("../views/contents/RatingPage.vue"),
                props: true
            },
            {
                path: "/genre/:genreSlug",
                name: "GenrePage",
                component: () => import("../views/contents/GenrePage.vue"),
                props: true
            },
            {
                path: "/all/:type",
                name: "AllNovelPage",
                component: () => import("../views/contents/AllNovelPage.vue"),
                props: true
            },
            {
                path: "/search/:keyword",
                name: "SearchPage",
                component: () => import("../views/contents/SearchPage.vue"),
                props: true
            },
            {
                path: '/author-permission-required',
                name: 'AuthorPermissionRequired',
                component: () => import("../components/common/AuthorPermissionRequired.vue")
            },
            {
                path: '/premium-upgrade',
                name: 'PremiumUpgradePage',
                component: () => import("../views/contents/PremiumUpgradePage.vue")
            },
        ],
    },
    {
        path: "/admin",
        component: () => import("../AppAdmin.vue"),
        children: [
            {
                path: "Dashboard",
                name: "adminDashboard",
                component: () => import("../views/admin/Dashboard.vue")
            },
            {
                path: "StoriesManagement",
                name: "adminStories",
                component: () => import("../views/admin/StoriesManagement.vue")
            },
            {
                path: "StoriesManagement/add",
                name: "adminAddStory",
                component: () => import("../views/admin/AddStory.vue")
            },
            {
                path: "StoriesManagement/:novelId",
                name: "adminStoryDetail",
                component: () => import("../views/admin/StoryDetail.vue"),
                props: true
            },
            {
                path: "StoriesManagement/:novelId/edit",
                name: "adminEditStory",
                component: () => import("../views/admin/EditStory.vue"),
                props: true
            },
            {
                path: "UserManagement",
                name: "adminUsers",
                component: () => import("../views/admin/UserManagement.vue")
            },
            {
                path: "UserManagement/:accountId",
                name: "adminUserDetail",
                component: () => import("../views/admin/UserDetail.vue"),
                props: true
            },
            {
                path: "UserManagement/edit/:accountId",
                name: "adminEditUser",
                component: () => import("../views/admin/EditUser.vue"),
                props: true
            },
            {
                path: "StoriesMod",
                name: "adminStoriesMod",
                component: () => import("../views/admin/StoriesMod.vue")
            },
            {
                path: "StoriesMod/:id",
                name: "adminStoryModDetail",
                component: () => import("../views/admin/StoryModDetail.vue"),
                props: true
            },
            {
                path: "StoriesMod/:id/:chapterId",
                name: "adminStoryChapterView",
                component: () => import("../views/admin/StoryChapterView.vue"),
                props: true
            },
            {
                path: "TransactionManagement",
                name: "adminTransactions",
                component: () => import("../views/admin/TransactionManagement.vue")
            },
            {
                path: "ReportsManagement",
                name: "adminReports",
                component: () => import("../views/admin/ReportsManagement.vue")
            },
            {
                path: "VoucherManagement",
                name: "adminVouchers",
                component: () => import("../views/admin/VoucherManagement.vue")
            },
            {
                path: "VoucherManagement/add",
                name: "adminAddVoucher",
                component: () => import("../views/admin/AddVoucher.vue")
            },
            {
                path: "VoucherManagement/edit/:id",
                name: "adminEditVoucher",
                component: () => import("../views/admin/EditVoucher.vue"),
                props: true
            },
            {
                path: "NotificationManagement",
                name: "adminNotifications",
                component: () => import("../views/admin/NotificationManagement.vue")
            },
            {
                path: "SystemSettings",
                name: "adminSettings",
                component: () => import("../views/admin/SystemSettings.vue")
            },
            {
                path: "/:pathMatch(.*)*",
                name: "adminNotFound",
                component: () => import("../views/admin/NotFound.vue")
            },
        ],
    },
    {
        path: "/author",
        component: () => import("../AppAuthor.vue"),
        children: [
            {
                path: "writing",
                name: "writing",
                component: () => import("../views/author/WritingPage.vue")
            },
            {
                path: "Dashboard",
                name: "authorDashboard",
                component: () => import("../views/author/Dashboard.vue")
            },
            {
                path: "NovelsManagement",
                name: "authorNovelsManagement",
                component: () => import("../views/author/NovelsManagement.vue")
            },
            {
                path: "Statistics",
                name: "authorStatistics",
                component: () => import("../views/author/Statistics.vue")
            },
            {
                path: "Ratings",
                name: "authorRatings",
                component: () => import("../views/author/Ratings.vue")
            },
            {
                path: "Likes",
                name: "authorLikes",
                component: () => import("../views/author/Likes.vue")
            },
            {
                path: "Earnings",
                name: "authorEarnings",
                component: () => import("../views/author/Earnings.vue")
            },
            {
                path: "Vouchers",
                name: "authorVouchers",
                component: () => import("../views/author/Vouchers.vue")
            },
            {
                path: "Messages",
                name: "authorMessages",
                component: () => import("../views/author/Messages.vue")
            },
            {
                path: "Notifications",
                name: "authorNotifications",
                component: () => import("../views/author/Notifications.vue")
            },
            {
                path: "Terms",
                name: "authorTerms",
                component: () => import("../views/author/Terms.vue")
            },
            {
                path: "Privacy",
                name: "authorPrivacy",
                component: () => import("../views/author/Privacy.vue")
            },
            {
                path: "Copyright",
                name: "authorCopyright",
                component: () => import("../views/author/Copyright.vue")
            },
            {
                path: "Help",
                name: "authorHelp",
                component: () => import("../views/author/Help.vue")
            },
            {
                path: "Settings",
                name: "authorSettings",
                component: () => import("../views/author/Settings.vue")
            },
            {
                path: 'stories',
                name: 'PublishingManagement',
                component: () => import('../views/author/PublishingManagement.vue')
            },
            {
                path: 'stories/edit/:id',
                name: 'WritingPageEdit',
                component: () => import("../views/author/WritingPage.vue"),
                props: true
            },
            {
                path: 'stories/new',
                name: 'WritingPageNew',
                component: () => import("../views/author/WritingPage.vue"),
                props: { isNew: true }
            }
        ]
    }
];

const router = createRouter({
    history: createWebHistory(),
    routes,
    scrollBehavior(to, from, savedPosition) {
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