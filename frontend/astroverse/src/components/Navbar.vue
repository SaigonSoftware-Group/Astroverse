<script>
// Components
import CreatePinCodeModal from "./authentication/CreatePinCodeModal.vue";
import MenuDropDown from "./MenuDropDown.vue";
import {
    Disclosure,
    DisclosureButton,
    DisclosurePanel,
    Menu,
    MenuButton,
    MenuItem,
    MenuItems,
} from "@headlessui/vue";
import { Bars3Icon, BellIcon, XMarkIcon } from "@heroicons/vue/24/outline";
import { mapGetters, mapActions } from "vuex";


// Mixins
import RoleMixin from "../mixins/UserAccount/RoleMixin";
import GenreMixin from "../mixins/GenreMixin";
import PaginationBeMixin from "../mixins/PaginationBeMixin";
import ImageFallbackMixin from "../mixins/ImageFallbackMixin";
import AccountMixin from "../mixins/UserAccount/AccountMixin";

export default {
    emits: ["open"],
    mixins: [RoleMixin, GenreMixin, PaginationBeMixin, ImageFallbackMixin, AccountMixin],
    components: {
        CreatePinCodeModal,
        MenuDropDown,
        Disclosure,
        DisclosureButton,
        DisclosurePanel,
        Menu,
        MenuButton,
        MenuItem,
        MenuItems,
        Bars3Icon,
        BellIcon,
        XMarkIcon,
    },
    data() {
        return {

            searchKeyword: "",
            suggestions: [],
            showSearchInput: false,
            windowWidth: window.innerWidth,

            showMenu: null,

            lassScrollY: 0,
            isVisible: true,

            openCreatePinCodeModal: false,

            avatarDefault:
                "https://i.pinimg.com/736x/64/86/4a/64864aa02c87b309d484171413a5b3bd.jpg",

            navigation: [
                { name: "THEO DÕI", action: "follows", current: false },
                { name: "LỊCH SỬ", action: "historys", current: false },
            ],
            ranking: [
                { name: "Top đề cử", icon: "fa-solid fa-thumbs-up mt-1", type: "topUpVotes" },
                { name: "Top lượt đọc", icon: "fa-solid fa-eye mt-1", type: "topViews" },
                { name: "Top lượt yêu thích", icon: "fa-solid fa-heart mt-1", type: "topLikes" },
                {
                    name: "Top lượt theo dõi",
                    icon: "fa-solid fa-users mt-1",
                    type: "topFollows",
                },
            ],

            notifications: [
                {
                    title: "Thông Báo: Cập Nhật Quyền Lợi Thành Viên VIP",
                    content:
                        "Quý độc giả thân yêu, giờ đây bạn có thể đọc truyện mà không cần phải bỏ qua các...",
                    read: false,
                },
                {
                    title: "Thông Báo: Truyện 'Chàng Trai Mới Lớn' Sắp Có Phần 2",
                    content:
                        "Đúng như lời hứa, phần 2 của 'Chàng Trai Mới Lớn' sẽ chính thức ra mắt vào ngày...",
                    read: false,
                },
                {
                    title: "Tạm Dừng Cập Nhật Truyện 'Ma Quái Đại Não'",
                    content:
                        "Chúng tôi xin thông báo, vì lý do nhân vật chính đang trong kỳ nghỉ dài để tinh...",
                    read: true,
                },
                {
                    title: "Thông Báo: Tính Năng Mới 'Dự Đoán Kết Thúc Truyện'",
                    content:
                        "Bạn có bao giờ tự hỏi kết thúc của truyện sẽ như thế nào? Hãy thử tính năng...",
                    read: true,
                },
            ],
            profileMenus: [
                { menu: "Thông tin tài khoản", icon: "fa-solid fa-user", action: "/accountProfile" },
                { menu: "Quản trị viên", icon: "fa-solid fa-user-tie", action: "/admin/dashboard" },
                { menu: "Thông tin tác giả", icon: "fa-solid fa-feather-pointed", action: "/author/dashboard" },
                { menu: "Đăng truyện", icon: "fa-solid fa-upload", action: "/author/stories" },
                // { menu: "Lịch sử giao dịch", icon: "fa-solid fa-receipt", action: "/account" },
                { menu: "Hỗ trợ", icon: "fa-solid fa-headset", action: "/account" },
                { menu: "Đăng xuất", icon: "fa-solid fa-sign-out-alt", action: "logout" },
            ],
        };
    },

    computed: {
        ...mapGetters(["isLoggedIn", "user"]),
    },

    methods: {
        ...mapActions(["logout"]),

        showLogin() {
            this.$emit("open", "login");
        },

        toggleMenu(name) {
            console.log("Toggling:", name);
            this.showMenu = this.showMenu === name ? null : name;
            console.log(this.showMenu);
        },

        handleLogout() {
            this.logout();
            window.location.reload();
            console.log("User has logged out.");
        },

        navigateTo(path) {
            console.log("Navigating to:", path);
            this.$router.push({ path }); // use absolute path
        },

        navigateToGenre(slug) {
            this.$router.push(`/genre/${slug}`);
        },

        navigateToRanking(rankingType) {
            this.$router.push({ name: "RatingPage", params: { rankingType } });
        },

        navigateToHistory(event) {
            if (this.isLoggedIn) {
                console.log("Navigating to history page...");
                const username = this.user.username;
                this.$router.push(`/historys/${username}`);
            } else {
                event.preventDefault();
                this.showLogin();
            }
        },

        navigateToFollow(event) {
            if (this.isLoggedIn) {
                console.log("Navigating to follow page...");
                const username = this.user.username;
                this.$router.push(`/follows/${username}`);
            } else {
                event.preventDefault();
                this.showLogin();
            }
        },

        handleScroll() {
            const currentScrollY = window.scrollY;
            if (currentScrollY > this.lastScrollY && currentScrollY > 200) {
                this.isVisible = false;
            } else {
                this.isVisible = true;
            }
            this.lastScrollY = currentScrollY;
        },

        toggleSearchInput() {
            if (this.windowWidth < 1120) {
                this.showSearchInput = !this.showSearchInput;
            }
        },
        updateWindowWidth() {
            this.windowWidth = window.innerWidth;
        },

        handleSearchInput() {
            console.log("Handle Search input:", this.searchKeyword);
            this.$router.push({
                name: "SearchPage",
                params: { keyword: this.searchKeyword },
            });
            this.searchKeyword = ""; // Clear the search input after navigating
        },

        checkFetchAllGenres() {
            if (this.$store.getters.genreList.length === 0) {
                this.fetchAllGenres(); // Fetch genres if not already fetched
            }
        },

        async fetchSuggestions() {
            if (this.searchKeyword.trim() === "") {
                this.suggestions = []; // Clear suggestions if input is empty
                return;
            }
            try {
                await this.fetchNovelsByKeyWord(this.searchKeyword);
                this.suggestions = this.pagination.searchNovels.items;
            } catch (error) {
                console.error("Error fetching suggestions:", error);
            }
        },

        selectSuggestion(suggestion) {
            // Handle the selection of a suggestion
            console.log("Selected suggestion:", suggestion);
            this.searchKeyword = suggestion.title; // Update the search bar with the selected suggestion
            this.$router.push({
                name: "ReviewPage",
                params: { novelId: suggestion.novelId }
            });

            this.searchKeyword = ""; // Clear the search input after navigating
        },

        handleDeposit() {

            // Check if the user has a pincode
            if (this.user.pinCodeEnable) {
                this.navigateTo('/payment')
            }
            else {
                this.openCreatePinCodeModal = true;
            }
        },
    },

    watch: {
        user: {
            immediate: true, // Run the handler immediately when the component is mounted
            handler(newUser) {
                if (this.isLoggedIn && newUser?.roleIdList) {
                    // Fetch roles based on the user's roleIdList
                    this.fetchRoleListById(newUser.roleIdList).then(() => {
                        console.log("User roles:", this.roles); // Log roles for debugging

                        // Check if the user has the ADMIN role
                        const isAdmin = this.roles.some((role) => role.roleName === "ADMIN");
                        console.log("Is user admin?", isAdmin); // Log admin status
                        const isAuthor = this.roles.some((role) => role.roleName === "AUTHOR");
                        console.log("Is user author?", isAuthor); // Log author status

                        // Update profileMenus based on admin status
                        if (!isAdmin) {
                            this.profileMenus = this.profileMenus.filter(
                                (item) => item.action !== "/admin/dashboard"
                            );
                        }
                        if (!isAuthor) {
                            this.profileMenus = this.profileMenus.filter(
                                (item) => item.action !== "accountold"
                            );
                        }
                    });
                }
            },
        },

        '$route.params.genreSlug': {
            immediate: true,
            handler(newSlug) {
                if (this.$route.name === 'GenrePage') {
                    // Chỉ thực thi khi đang ở GenrePage
                    this.fetchGenreBySlug(newSlug);
                    // this.fetchNovelsByGenre(this.genre.genreId);
                }
            }
        },

        searchKeyword(newKeyword) {
            console.log("Search keyword changed:", newKeyword);
            this.fetchSuggestions(newKeyword);
        }
    },

    async mounted() {
        window.addEventListener("scroll", this.handleScroll);
        window.addEventListener("resize", this.updateWindowWidth);
        this.checkFetchAllGenres(); // Fetch genres when the component is mounted

        if (this.isLoggedIn) {
            const user = await this.fetchAccountById(this.user.accountId);
            this.$store.dispatch('updateUser', user);
        }
    },
    beforeUnmount() {
        window.removeEventListener("scroll", this.handleScroll);
        window.removeEventListener("resize", this.updateWindowWidth);
    },
};
</script>
<template>
    <Disclosure as="nav" :class="{ '-translate-y-full': !isVisible, 'translate-y-0 sm:mt-5': isVisible }"
        class="fixed max-sm:w-full sm:mx-20 sm:top-0 sm:left-0 sm:right-0 z-30 shadow-lg sm:rounded-lg backdrop-blur-xl backdrop-brightness-150 bg-white/45"
        v-slot="{ open }">
        <div class="mx-auto max-w-7xl px-4">
            <div class="flex h-16 items-center justify-between sm:max-lg:gap-1">
                <!--  -->
                <div class="flex items-center justify-start ml-1">
                    <div class="flex flex-shrink-0 sm:max-md:mx-4 md:mx-3">
                        <a href="/home">
                            <img class="h-8 w-auto" src="../assets/images/hcmut.png" alt="Your Company" />
                        </a>
                    </div>
                    <div class="sm:block">
                        <div class="flex">
                            <Menu as="div" class="relative">
                                <MenuButton
                                    class="whitespace-nowrap max-sm:mx-4 inline-flex items-center xl:px-4 xl:mx-1 px-3 py-2 text-sm font-semibold text-gray-700 rounded-md hover:bg-blue-500 hover:text-white transition duration-200">
                                    <i class="fa-solid fa-layer-group mr-2"></i> THỂ LOẠI
                                    <i class="fa-solid fa-chevron-down ml-2 text-xs"></i>
                                </MenuButton>

                                <transition enter-active-class="transition ease-out duration-100"
                                    enter-from-class="transform opacity-0 scale-95"
                                    enter-to-class="transform opacity-100 scale-100"
                                    leave-active-class="transition ease-in duration-75"
                                    leave-from-class="transform opacity-100 scale-100"
                                    leave-to-class="transform opacity-0 scale-95">
                                    <MenuItems
                                        class="grid grid-cols-2 whitespace-nowrap sm:grid-cols-3 gap-1 absolute left-0 z-30 mt-2 w-72 sm:w-[35rem] origin-top-left rounded-xl bg-white py-3 px-4 shadow-lg ring-1 ring-black ring-opacity-5 focus:outline-none">
                                        <MenuItem v-for="(genre, index) in allGenres" :key="index"
                                            v-slot="{ active, close }">
                                        <a @click="navigateToGenre(genre.slug), close()" :class="[
                                            active
                                                ? 'bg-blue-100 text-blue-700'
                                                : 'text-gray-700 hover:bg-gray-100',
                                            'cursor-pointer group flex items-center gap-2 rounded-md px-3 xl:mx-1 py-2 text-sm font-medium transition duration-200',
                                        ]">
                                            {{ genre.name }}
                                        </a>
                                        </MenuItem>
                                    </MenuItems>
                                </transition>
                            </Menu>

                            <Menu as="div" class="relative hidden-ranking">
                                <!-- Dropdown Button -->
                                <MenuButton
                                    class="whitespace-nowrap inline-flex items-center xl:px-4 xl:mx-1 px-3 py-2 text-sm font-semibold text-gray-700 rounded-md hover:bg-blue-500 hover:text-white transition duration-200">
                                    <i class="fa-solid fa-ranking-star mr-2"></i> XẾP HẠNG
                                    <i class="fa-solid fa-chevron-down ml-2 text-xs"></i>
                                </MenuButton>

                                <!-- Dropdown List -->
                                <transition enter-active-class="transition ease-out duration-100"
                                    enter-from-class="transform opacity-0 scale-95"
                                    enter-to-class="transform opacity-100 scale-100"
                                    leave-active-class="transition ease-in duration-75"
                                    leave-from-class="transform opacity-100 scale-100"
                                    leave-to-class="transform opacity-0 scale-95">
                                    <MenuItems
                                        class="absolute left-0 z-30 mt-2 w-56 origin-top-left rounded-xl bg-white py-2 px-2 shadow-lg ring-1 ring-black ring-opacity-5 focus:outline-none">
                                        <!-- Each Ranking Option -->
                                        <MenuItem v-for="(item, index) in ranking" :key="index"
                                            v-slot="{ active, close }">
                                        <a @click="navigateToRanking(item.type), close" :class="[
                                            active
                                                ? 'bg-blue-100 text-blue-700'
                                                : 'text-gray-700 hover:bg-gray-100',
                                            'cursor-pointer group flex items-center gap-3 rounded-md px-3 py-2 text-sm font-medium transition',
                                        ]">
                                            <i :class="[item.icon, 'text-blue-400 group-hover:text-blue-600']"></i>
                                            {{ item.name }}
                                        </a>
                                        </MenuItem>
                                    </MenuItems>
                                </transition>
                            </Menu>

                            <!-- Các mục khác của navbar -->
                            <a v-for="item in navigation" :key="item.name" class="whitespace-nowrap" :class="[
                                item.current
                                    ? 'bg-gray-900 text-white whitespace-nowrap'
                                    : 'text-gray-700 hover:bg-blue-500 hover:text-white',
                                'cursor-pointer rounded-md xl:px-4 xl:mx-1 px-3 hidden-folow-history py-2 text-sm font-medium ',
                            ]" @click="
                                item.action === 'historys'
                                    ? navigateToHistory($event)
                                    : navigateToFollow($event)
                                ">
                                {{ item.name }}
                            </a>

                            <!-- MenuDropDown -->
                            <MenuDropDown v-if="showMenu === 'THỂ LOẠI'" :menuItems="categories"
                                @close="showMenu = null" />
                        </div>
                    </div>
                </div>

                <!-- Search Box -->
                <div class="mx-2 sm:ml-auto min-w-0 relative">
                    <form class="flex items-center justify-end" @submit.prevent>
                        <label for="simple-search" class="sr-only">Search</label>

                        <!-- Floating Input -->
                        <div :class="[
                            'transition-all duration-300 ease-in-out absolute right-0 z-40',
                            windowWidth < 1120 && showSearchInput ? 'opacity-100 top-[2.75rem] w-[200px]' : windowWidth > 1120 ? 'w-[190px] xl:w-[250px] mx-[50px]' : 'opacity-0 top-0 w-0 pointer-events-none'
                        ]">
                            <div class="relative w-full">
                                <svg class="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400 w-5 h-5"
                                    xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24"
                                    stroke="currentColor">
                                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                                        d="m19 19-4-4m0-7A7 7 0 1 1 1 8a7 7 0 0 1 14 0Z" />
                                </svg>

                                <input type="text" id="simple-search" v-model="searchKeyword"
                                    @keyup.enter="handleSearchInput"
                                    class="w-full ps-10 p-2.5 text-sm bg-gray-50 border border-gray-300 text-gray-900 rounded-lg focus:ring-blue-500 focus:border-blue-500 transition"
                                    placeholder="Tìm kiếm truyện..." />

                                <ul v-if="suggestions.length"
                                    class="suggestions-dropdown bg-white border border-gray-200 rounded-lg shadow-lg mt-2 overflow-hidden">
                                    <li v-for="(suggestion, index) in suggestions" :key="index"
                                        @click="selectSuggestion(suggestion)"
                                        class="suggestion-item flex items-center gap-3 px-4 py-3 hover:bg-gray-100 cursor-pointer transition">
                                        <img v-if="suggestion.coverArt" @error="handleImageError"
                                            :src="suggestion.coverArt" alt="Suggestion Image"
                                            class="w-12 h-12 object-cover rounded-md flex-shrink-0" />
                                        <div class="flex flex-col">
                                            <p class="title font-semibold text-gray-800 truncate">{{ suggestion.title }}
                                            </p>
                                            <p class="subtitle text-sm text-gray-500 truncate">{{ suggestion.subtitle }}
                                            </p>
                                        </div>
                                    </li>
                                </ul>

                            </div>
                        </div>

                        <!-- Search Button -->
                        <button type="button" @click="toggleSearchInput"
                            :class="['ml-[50px] p-2.5 ms-2 text-sm font-medium text-white bg-blue-700 rounded-lg border border-blue-700 hover:bg-blue-800 focus:ring-4 focus:outline-none focus:ring-blue-300 relative z-50']">
                            <svg class="w-4 h-4" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 20 20">
                                <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round"
                                    stroke-width="2" d="m19 19-4-4m0-7A7 7 0 1 1 1 8a7 7 0 0 1 14 0Z" />
                            </svg>
                            <span class="sr-only">Search</span>
                        </button>
                    </form>
                </div>


                <!-- Notification and User Menu -->
                <div class="flex items-center space-x-2">
                    <Menu as="div" class="mx-3 relative hidden-notification">
                        <div class="">
                            <MenuButton
                                class="relative rounded-full bg-gray-100 p-1 text-gray-700 hover:text-black focus:outline-none focus:ring-2 focus:ring-white focus:ring-offset-2 focus:ring-offset-gray-800">
                                <span class="sr-only">View notifications</span>
                                <BellIcon class="h-6 w-6" aria-hidden="true" />

                                <span
                                    class="absolute top-0 right-0 inline-block w-2.5 h-2.5 bg-red-500 rounded-full ring-2 ring-white"></span>
                            </MenuButton>
                        </div>

                        <transition enter-active-class="transition ease-out duration-100"
                            enter-from-class="transform opacity-0 scale-95"
                            enter-to-class="transform opacity-100 scale-100"
                            leave-active-class="transition ease-in duration-75"
                            leave-from-class="transform opacity-100 scale-100"
                            leave-to-class="transform opacity-0 scale-95">
                            <MenuItems
                                class="absolute right-0 z-10 mt-2 max-sm:w-64 lg:w-max w-nofi-custom origin-top-right rounded-md bg-white py-1 shadow-lg ring-1 ring-black ring-opacity-5 focus:outline-none">
                                <div class="mx-4 my-3 flex items-center">
                                    <h1 class="font-bold max-sm:text-lg text-2xl">Thông báo</h1>
                                    <button class="ml-auto text-xs text-blue-500 hover:underline self-end mt-2">
                                        Đánh dấu đã đọc tất cả
                                    </button>
                                </div>

                                <hr class="mx-4 my-2 border-gray-300" />

                                <MenuItem v-for="(item, index) in notifications" :key="index" v-slot="{ active }">
                                <a href="#" :class="[
                                    active ? 'bg-gray-100' : '',
                                    'flex flex-col gap-1 px-4 py-2 text-sm text-gray-700 hover:text-gray-900 transition',
                                ]">
                                    <div class="flex gap-2 items-center">
                                        <i v-if="!item.read" class="fa-solid fa-paper-plane" style="font-size: 20px">
                                        </i>
                                        <i v-else class="fa-solid fa-check text-green-500" style="font-size: 20px">
                                        </i>

                                        <div>
                                            <span class="font-bold">{{ item.title }}</span>
                                            <p class="text-gray-500 text-sm mt-1">{{ item.content }}</p>
                                        </div>
                                    </div>

                                    <button v-if="!item.read"
                                        class="text-xs text-blue-500 hover:underline self-end mt-2">
                                        Đánh dấu đã đọc
                                    </button>
                                </a>
                                </MenuItem>

                                <div class="flex justify-center items-center my-2 mx-5">
                                    <button
                                        class="w-full rounded-lg text-center text-sm font-semibold text-blue-500 hover:underline p-2 border bg-slate-200">
                                        Xem tất cả thông báo
                                    </button>
                                </div>
                            </MenuItems>
                        </transition>
                    </Menu>

                    <!-- User -->
                    <div v-if="isLoggedIn">
                        <!-- Profile dropdown -->
                        <Menu as="div" class="relative">
                            <div>
                                <MenuButton
                                    class="flex flex-shrink-0 rounded-full bg-gray-800 text-sm focus:outline-none focus:ring-2 focus:ring-white focus:ring-offset-2 focus:ring-offset-gray-800">
                                    <span class="sr-only">Open user menu</span>
                                    <img class=" h-10 w-10 rounded-full"
                                        :src="user?.avatarPath ? user.avatarPath : avatarDefault" alt="User Avatar" />
                                </MenuButton>
                            </div>
                            <transition enter-active-class="transition ease-out duration-100"
                                enter-from-class="transform opacity-0 scale-95"
                                enter-to-class="transform opacity-100 scale-100"
                                leave-active-class="transition ease-in duration-75"
                                leave-from-class="transform opacity-100 scale-100"
                                leave-to-class="transform opacity-0 scale-95">
                                <MenuItems
                                    class="absolute right-0 z-10 mt-2 w-56 origin-top-right rounded-md bg-white py-1 shadow-lg ring-1 ring-black ring-opacity-5 focus:outline-none">
                                    <!-- Profile Section -->
                                    <div class="flex items-center gap-1 mb-2 p-3">
                                        <i v-if="user?.isPremium"
                                            class="fa-solid fa-crown fa-2x m-3 text-yellow-500"></i>
                                        <i v-else class="fa-solid fa-circle-user fa-2x m-3 text-gray-500"></i>

                                        <div>
                                            <h2 @click="navigateTo('/profile')" class="font-bold text-lg">
                                                {{ user?.alias ? user.alias.toUpperCase() : null }}
                                            </h2>
                                            <div class="flex items-center gap-1 font-semibold"
                                                :class="user?.isPremium ? 'text-yellow-600' : 'text-cyan-500'">
                                                {{ user?.isPremium ? "Premium" : "Standard" }}
                                            </div>
                                            <p class="text-sm text-gray-500 my-1">
                                                Level: {{ user?.level || null }}
                                            </p>
                                            <p class="text-sm">
                                                Số dư: {{ user?.balance || 0 }}
                                                <i class="fas fa-star text-yellow-400"></i>
                                                <i class="ml-3 fas fa-square-plus cursor-pointer text-blue-500 hover:text-blue-700 transition"
                                                    @click="handleDeposit"></i>
                                            </p>
                                        </div>
                                    </div>

                                    <hr class="border-gray-200" />

                                    <!-- Profile Menu Item -->
                                    <MenuItem v-for="(item, index) in profileMenus" v-slot="{ active }">
                                    <a @click="
                                        item.action === 'logout'
                                            ? handleLogout()
                                            : navigateTo(`${item.action}`)
                                        " :class="[
                                            active ? 'bg-gray-100' : '',
                                            'flex items-center gap-2 px-4 py-2 text-sm text-gray-700 hover:text-gray-900 transition cursor-pointer',
                                        ]">
                                        <i :class="item.icon"></i>
                                        <!-- User Icon -->
                                        {{ item.menu }}
                                    </a>
                                    </MenuItem>
                                </MenuItems>
                            </transition>
                        </Menu>
                    </div>
                    <div v-else class="mt-2 flex items-center">
                        <!-- Nút "Log in" -->
                        <button @click="$router.push('/login')"
                            class="relative inline-flex items-center rounded-lg justify-center p-0.5 mb-2 overflow-hidden text-sm font-medium text-gray-900 group bg-gradient-to-br from-cyan-500 to-blue-500 group-hover:from-cyan-500 group-hover:to-blue-500 hover:text-white dark:text-white focus:ring-4 focus:outline-none focus:ring-cyan-200 dark:focus:ring-cyan-800">
                            <span
                                class="whitespace-nowrap relative px-3 py-1.5 transition-all ease-in duration-75 bg-white dark:bg-gray-900 rounded-md group-hover:bg-opacity-0">Đăng
                                nhập</span>
                        </button>

                        <!-- Nút "Sign up" -->
                        <!-- <button
                            @click="$emit('open', 'signup')"
                            class="relative inline-flex items-center justify-center p-0.5 mb-2 ms-0 overflow-hidden text-sm font-medium text-gray-900 rounded-r-lg group bg-gradient-to-br from-cyan-500 to-blue-500 group-hover:from-cyan-500 group-hover:to-blue-500 hover:text-white dark:text-white focus:ring-4 focus:outline-none focus:ring-cyan-200 dark:focus:ring-cyan-800"
                            style="border-top-left-radius: 0; border-bottom-left-radius: 0"
                        >
                            <span class="relative px-5 py-1.5 transition-all ease-in duration-75 bg-white dark:bg-gray-900 rounded-r-md group-hover:bg-opacity-0">Đăng ký</span>
                        </button> -->
                    </div>
                </div>
            </div>
        </div>

        <DisclosurePanel class="sm:hidden">
            <div class="space-y-1 px-2 pb-3 pt-2">
                <DisclosureButton v-for="item in navigation" :key="item.name" as="a" :href="item.href" :class="[
                    item.current
                        ? 'bg-gray-900 text-white'
                        : 'text-gray-300 hover:bg-gray-700 hover:text-white',
                    'block rounded-md px-3 py-2 text-base font-medium',
                ]" :aria-current="item.current ? 'page' : undefined">
                    {{ item.name }}
                </DisclosureButton>
            </div>
        </DisclosurePanel>
    </Disclosure>


    <CreatePinCodeModal :isOpen="openCreatePinCodeModal" :accountId="user?.accountId" @close="openCreatePinCodeModal = false" />
</template>
<style scoped>
/* Add any specific styles here */
.w-category-custom {
    width: 650px;
}

@media screen and (min-width: 640px) and (max-width: 1023px) {
    .w-category-custom {
        width: 450px;
    }

    .w-nofi-custom {
        width: 400px;
    }
}

@media screen and (max-width: 980px) {
    .hidden-custom {
        display: none;
    }
}

@media screen and (max-width: 910px) {
    .hidden-folow-history {
        display: none;
    }
}

@media screen and (max-width: 489px) {
    .hidden-ranking {
        display: none;
    }
}

@media screen and (max-width: 400px) {
    .hidden-notification {
        display: none;
    }
}

.fade-enter-active,
.fade-leave-active {
    transition: opacity 0.3s ease, transform 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
    opacity: 0;
    transform: scale(0.95);
}


.suggestions-dropdown {
    width: 190%;
    max-height: 300px;
    overflow-y: auto;
    z-index: 50;
    position: absolute;
}

.suggestion-item {
    transition: background 0.2s;
}

.suggestion-item:hover {
    background-color: #f1f5f9;
}
</style>
