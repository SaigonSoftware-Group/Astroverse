<<<<<<< HEAD:frontend/astroverse/src/components/user/old/Profile.vue
<script>
import Intro from "./Intro.vue";
import BookShelf from "./BookShelf.vue";
import Artifact from "./Artifact.vue";
import Account from "./Account.vue";
import Setting from "./Setting.vue";

export default {
    components: {
        Intro,
        BookShelf,
        Artifact,
        Account,
        Setting,
    },
    data() {
        return {
            activeTab: "introduce", // Default active tab
        };
    },
    methods: {
        setActiveTab(tab) {
            this.activeTab = tab;
            localStorage.setItem("activeTab", tab); // Save the active tab to localStorage
        },
    },
    mounted() {
        // On mount, check if there's a saved tab in localStorage
        const savedTab = localStorage.getItem("activeTab");
        if (savedTab) {
            this.activeTab = savedTab; // Restore the active tab from localStorage
        }
    },
};
</script>

<template>
    <div class="flex-grow flex items-center justify-center w-full mx-auto">
        <div class="w-full profile-page bg-white min-h-screen">
            <div>
                <!-- Header with Background and Profile Info -->
                <div class="bg-white flex justify-center py-8 border-b border-gray-300 mt-24">
                    <div class="flex w-3/5 items-center gap-8">
                        <!-- Profile Image -->
                        <div class="w-1/4 ml-8 flex justify-center">
                            <img class="rounded-full border-2 border-gray-300 w-40 h-40" src="../../../assets/images/logo.jpg" alt="Profile" />
                        </div>

                        <!-- Profile Info -->
                        <div class="w-3/4 flex flex-col justify-center gap-4">
                            <!-- Username, Verification, and Action Buttons -->
                            <div class="flex items-center space-x-4 gap-10">
                                <div class="">
                                    <h1 class="text-2xl">lộc lê</h1>
                                </div>

                                <div class="flex item-center ml-auto space-x-4">
                                    <button class="bg-gray-200 px-4 py-1 rounded text-sm">Theo dõi</button>
                                    <button class="bg-gray-200 px-4 py-1 rounded text-sm">Nhắn tin</button>
                                    <button class="bg-gray-200 px-4 py-1 rounded text-sm">...</button>
                                </div>
                            </div>

                            <!-- Stats Section -->
                            <div class="flex space-x-8">
                                <p><span class="font-bold">0</span> Tác phẩm</p>
                                <p><span class="font-bold">1</span> Danh sách đọc</p>
                                <p><span class="font-bold">0</span> Người theo dõi</p>
                            </div>
                            <div class="gap-2">
                                <!-- Username (handle) -->
                                <p class="text-m">Loc Phuoc</p>
                                <p class="text-sm text-gray-500">@lc1869</p>

                                <p class="text-m mt-2">My name is Le Nguyen Phuoc Loc</p>
                            </div>
                        </div>
                    </div>
                </div>

                <div>
                    <!-- Tabs for Profile Info -->
                    <div class="mt-2 justify-center">
                        <div class="text-center space-x-8 border-b-2">
                            <!-- Giới thiệu Tab -->
                            <button
                                class="px-4 py-2 focus:outline-none"
                                :class="activeTab === 'introduce' ? 'font-bold border-b-4 border-blue-500 text-blue-500' : 'text-gray-500 hover:text-black'"
                                @click="setActiveTab('introduce')"
                            >
                                Giới thiệu
                            </button>

                            <!-- Tủ Truyện Tab -->
                            <button
                                class="px-4 py-2 focus:outline-none"
                                :class="activeTab === 'bookshelf' ? 'font-bold border-b-4 border-blue-500 text-blue-500' : 'text-gray-500 hover:text-black'"
                                @click="setActiveTab('bookshelf')"
                            >
                                Tủ Truyện
                            </button>

                            <!-- Vật phẩm Tab -->
                            <button
                                class="px-4 py-2 focus:outline-none"
                                :class="activeTab === 'artifact' ? 'font-bold border-b-4 border-blue-500 text-blue-500' : 'text-gray-500 hover:text-black'"
                                @click="setActiveTab('artifact')"
                            >
                                Vật phẩm
                            </button>

                            <!-- Quản lí tài khoản Tab -->
                            <button
                                class="px-4 py-2 focus:outline-none"
                                :class="activeTab === 'account' ? 'font-bold border-b-4 border-blue-500 text-blue-500' : 'text-gray-500 hover:text-black'"
                                @click="setActiveTab('account')"
                            >
                                Quản lí tài khoản
                            </button>

                            <!-- Cài đặt Tab -->
                            <button
                                class="px-4 py-2 focus:outline-none"
                                :class="activeTab === 'setting' ? 'font-bold border-b-4 border-blue-500 text-blue-500' : 'text-gray-500 hover:text-black'"
                                @click="setActiveTab('setting')"
                            >
                                Cài đặt
                            </button>
                        </div>
                    </div>
                    <div class="min-h-[360px]">
                        <Intro v-if="activeTab === 'introduce'" />
                        <BookShelf v-else-if="activeTab === 'bookshelf'" />
                        <Artifact v-else-if="activeTab === 'artifact'" />
                        <Account v-else-if="activeTab === 'account'" />
                        <Setting v-else-if="activeTab === 'setting'" />
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>
<style scoped>
.profile-navbar {
    background-color: #ffffff;
}
.profile-page {
    background-color: #f5f6fa;
}
.fade-enter-active,
.fade-leave-active {
    transition: opacity 0.5s ease;
}

.fade-enter-from,
.fade-leave-to {
    opacity: 0;
}
/* Custom styles can go here */
</style>
=======
<template>
    <div class="flex-grow flex items-center justify-center w-full mx-auto">
        <div class="w-full profile-page bg-white min-h-screen">
            <div>
                <!-- Header with Background and Profile Info -->
                <div class="bg-white flex justify-center py-8 border-b border-gray-300 mt-24">
                    <div class="flex w-3/5 items-center gap-8">
                        <!-- Profile Image -->
                        <div class="w-1/4 ml-8 flex justify-center">
                            <img class="rounded-full border-2 border-gray-300 w-40 h-40" src="../../assets/images/logo.jpg" alt="Profile" />
                        </div>

                        <!-- Profile Info -->
                        <div class="w-3/4 flex flex-col justify-center gap-4">
                            <!-- Username, Verification, and Action Buttons -->
                            <div class="flex items-center space-x-4 gap-10">
                                <div class="">
                                    <h1 class="text-2xl">lộc lê</h1>
                                </div>

                                <div class="flex item-center ml-auto space-x-4">
                                    <button class="bg-gray-200 px-4 py-1 rounded text-sm">Theo dõi</button>
                                    <button class="bg-gray-200 px-4 py-1 rounded text-sm">Nhắn tin</button>
                                    <button class="bg-gray-200 px-4 py-1 rounded text-sm">...</button>
                                </div>
                            </div>

                            <!-- Stats Section -->
                            <div class="flex space-x-8">
                                <p><span class="font-bold">0</span> Tác phẩm</p>
                                <p><span class="font-bold">1</span> Danh sách đọc</p>
                                <p><span class="font-bold">0</span> Người theo dõi</p>
                            </div>
                            <div class="gap-2">
                                <!-- Username (handle) -->
                                <p class="text-m">Loc Phuoc</p>
                                <p class="text-sm text-gray-500">@lc1869</p>

                                <p class="text-m mt-2">My name is Le Nguyen Phuoc Loc</p>
                            </div>
                        </div>
                    </div>
                </div>

                <div>
                    <!-- Tabs for Profile Info -->
                    <div class="mt-2 justify-center">
                        <div class="text-center space-x-8 border-b-2">
                            <!-- Giới thiệu Tab -->
                            <button
                                class="px-4 py-2 focus:outline-none"
                                :class="activeTab === 'introduce' ? 'font-bold border-b-4 border-blue-500 text-blue-500' : 'text-gray-500 hover:text-black'"
                                @click="setActiveTab('introduce')"
                            >
                                Giới thiệu
                            </button>

                            <!-- Tủ Truyện Tab -->
                            <button
                                class="px-4 py-2 focus:outline-none"
                                :class="activeTab === 'bookshelf' ? 'font-bold border-b-4 border-blue-500 text-blue-500' : 'text-gray-500 hover:text-black'"
                                @click="setActiveTab('bookshelf')"
                            >
                                Tủ Truyện
                            </button>

                            <!-- Vật phẩm Tab -->
                            <button
                                class="px-4 py-2 focus:outline-none"
                                :class="activeTab === 'artifact' ? 'font-bold border-b-4 border-blue-500 text-blue-500' : 'text-gray-500 hover:text-black'"
                                @click="setActiveTab('artifact')"
                            >
                                Vật phẩm
                            </button>

                            <!-- Quản lí tài khoản Tab -->
                            <button
                                class="px-4 py-2 focus:outline-none"
                                :class="activeTab === 'account' ? 'font-bold border-b-4 border-blue-500 text-blue-500' : 'text-gray-500 hover:text-black'"
                                @click="setActiveTab('account')"
                            >
                                Quản lí tài khoản
                            </button>

                            <!-- Cài đặt Tab -->
                            <button
                                class="px-4 py-2 focus:outline-none"
                                :class="activeTab === 'setting' ? 'font-bold border-b-4 border-blue-500 text-blue-500' : 'text-gray-500 hover:text-black'"
                                @click="setActiveTab('setting')"
                            >
                                Cài đặt
                            </button>
                        </div>
                    </div>
                    <div class="min-h-[360px]">
                        <Intro v-if="activeTab === 'introduce'" />
                        <BookShelf v-else-if="activeTab === 'bookshelf'" />
                        <Artifact v-else-if="activeTab === 'artifact'" />
                        <Account v-else-if="activeTab === 'account'" />
                        <Setting v-else-if="activeTab === 'setting'" />
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<script>
import Intro from "./Intro.vue";
import BookShelf from "./BookShelf.vue";
import Artifact from "./Artifact.vue";
import Account from "./Account.vue";
import Setting from "./Setting.vue";

export default {
    components: {
        Intro,
        BookShelf,
        Artifact,
        Account,
        Setting,
    },
    data() {
        return {
            activeTab: "introduce", // Default active tab
        };
    },
    methods: {
        setActiveTab(tab) {
            this.activeTab = tab;
            localStorage.setItem("activeTab", tab); // Save the active tab to localStorage
        },
    },
    mounted() {
        // On mount, check if there's a saved tab in localStorage
        const savedTab = localStorage.getItem("activeTab");
        if (savedTab) {
            this.activeTab = savedTab; // Restore the active tab from localStorage
        }
    },
};
</script>

<style scoped>
.profile-navbar {
    background-color: #ffffff;
}
.profile-page {
    background-color: #f5f6fa;
}
.fade-enter-active,
.fade-leave-active {
    transition: opacity 0.5s ease;
}

.fade-enter-from,
.fade-leave-to {
    opacity: 0;
}
/* Custom styles can go here */
</style>
>>>>>>> 710e538 ((add): add artifact function in profile page):frontend/src/components/user/Profile.vue
