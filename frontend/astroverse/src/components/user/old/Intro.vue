<<<<<<< HEAD:frontend/astroverse/src/components/user/old/Intro.vue
<script>
import AddDescriptionModal from "../../modal/AddDescriptionModal.vue";
import XStoryCard from "../../storycard/XStoryCard.vue";
export default {
    components: {
        AddDescriptionModal,
        XStoryCard,
    },
    data() {
        return {
            activeTab: "info", // Default to "info" tab
            experiencePercent: 10, // Experience score
            userData: null, // If null, left panel is shown; if userData exists, right panel is shown.
            showModal: false,
            publishedBooks: [
                {
                    id: 1,
                    avatar: new URL("../../../assets/images/bookImages/avatar1.jfif", import.meta.url).href,
                    title: "Kẻ Sống Sót Vua Kiếm",
                    views: "292,168",
                    votes: "1,733",
                    latestChapter: {
                        number: "122",
                        time: "39 phút trước",
                    },
                    secondLatestChapter: {
                        number: "121",
                        time: "3 giờ trước",
                    },
                    rating: "5",
                    description: "(Nano Machine) Tân binh mới trong làng truyện tranh Võ hiệp Hàn Quốc...",
                },
                {
                    id: 2,
                    avatar: new URL("../../../assets/images/bookImages/avatar2.jfif", import.meta.url).href,
                    title: "Đường Tới Vương Vị",
                    views: "100,200",
                    votes: "900",
                    latestChapter: {
                        number: "80",
                        time: "1 giờ trước",
                    },
                    secondLatestChapter: {
                        number: "79",
                        time: "5 giờ trước",
                    },
                    description: "(Nano Machine) Tân binh mới trong làng truyện tranh Võ hiệp Hàn Quốc...",
                    rating: "5",
                },

                {
                    id: 3,
                    avatar: new URL("../../../assets/images/bookImages/avatar3.jfif", import.meta.url).href,
                    title: "Thế Giới Ma Thuật",
                    views: "450,300",
                    votes: "2,250",
                    latestChapter: {
                        number: "150",
                        time: "30 phút trước",
                    },
                    secondLatestChapter: {
                        number: "149",
                        time: "2 giờ trước",
                    },
                    description: "(Nano Machine) Tân binh mới trong làng truyện tranh Võ hiệp Hàn Quốc...",
                    rating: "5",
                },
                {
                    id: 4,
                    avatar: new URL("../../../assets/images/bookImages/avatar4.jfif", import.meta.url).href,
                    title: "Lửa Thiêng Trời Cao",
                    views: "315,999",
                    votes: "1,500",
                    latestChapter: {
                        number: "200",
                        time: "10 phút trước",
                    },
                    secondLatestChapter: {
                        number: "199",
                        time: "1 giờ trước",
                    },
                    description: "(Nano Machine) Tân binh mới trong làng truyện tranh Võ hiệp Hàn Quốc...",
                    rating: "5",
                },
                {
                    id: 5,
                    avatar: new URL("../../../assets/images/bookImages/avatar5.jfif", import.meta.url).href,
                    title: "Thợ Săn Huyền Thoại",
                    views: "220,110",
                    votes: "1,030",
                    latestChapter: {
                        number: "98",
                        time: "50 phút trước",
                    },
                    secondLatestChapter: {
                        number: "97",
                        time: "4 giờ trước",
                    },
                    description: "(Nano Machine) Tân binh mới trong làng truyện tranh Võ hiệp Hàn Quốc...",
                    rating: "5",
                },
                {
                    id: 6,
                    avatar: new URL("../../../assets/images/bookImages/avatar6.jfif", import.meta.url).href,
                    title: "Người Hùng Bóng Tối",
                    views: "180,450",
                    votes: "870",
                    latestChapter: {
                        number: "75",
                        time: "15 phút trước",
                    },
                    secondLatestChapter: {
                        number: "74",
                        time: "3 giờ trước",
                    },
                    description: "(Nano Machine) Tân binh mới trong làng truyện tranh Võ hiệp Hàn Quốc...",
                    rating: "5",
                },
            ],
        };
    },
    methods: {
        closeModal() {
            this.showModal = false;
        },
        switchTab(tab) {
            this.activeTab = tab;
            console.log(this.userData);
        },
        copyLink() {
            // Copy the current page URL to the clipboard
            navigator.clipboard.writeText(window.location.href);
        },
    },
    created() {
        // Simulating data fetching or initialization
        this.userData = {
            name: "Lộc Lê",
            location: "Hồ Chí Minh, Việt Nam",
            joinDate: "Tháng 2 4, 2020",
            bio: "Mình là một người viết truyện, thích viết về tình yêu và cuộc sống.",
            social: {
                facebook: "https://facebook.com/locle",
                twitter: "https://twitter.com/locle",
                tumblr: "https://tumblr.com/locle",
                email: "mailto:locle@example.com",
            },
            achievements: ["Winner of National Writing Contest 2021", "Published 3 Novels", "100,000 Readers on Writing Platform"],
        };
    },
};
</script>

<template>
    <!-- Profile Description and Add Description Section -->
    <div class="flex justify-center mt-8 mb-8">
        <div class="w-4/5 grid grid-cols-1 md:grid-cols-2 gap-8">
            <!-- Left Panel for Adding Description (shown if user data is missing) -->
            <div v-if="!userData" class="bg-white p-4 w-5/6 h-1/2 mx-auto rounded-3xl shadow-2xl text-center">
                <div class="mt-8">
                    <p class="text-gray-600 mb-4">Giúp mọi người biết đến bạn</p>
                    <button @click="showModal = true" class="bg-blue-500 text-slate-50 px-4 py-2 rounded-full hover:bg-blue-700 text">Thêm Mô Tả</button>
                    <p class="text-gray-500 mt-4">Đã tham gia tháng 2 4, 2020</p>
                    <div class="mt-4 flex justify-center space-x-4">
                        <!-- Social Icons using Font Awesome -->
                        <a href="https://facebook.com" class="text-blue-600">
                            <i class="fab fa-facebook-f"></i>
                        </a>
                        <a href="https://twitter.com" class="text-blue-400">
                            <i class="fab fa-twitter"></i>
                        </a>
                        <a href="https://tumblr.com" class="text-pink-600">
                            <i class="fab fa-tumblr"></i>
                        </a>
                        <a href="mailto:your-email@example.com" class="text-red-500">
                            <i class="fas fa-envelope"></i>
                        </a>
                    </div>
                </div>
            </div>

            <!-- Left Panel with User Data (shown if user has data) -->
            <div v-else class="h-3/4">
                <!-- This is the tab switching div with icons -->
                <div class="flex justify-center">
                    <!-- Basic Info Tab -->
                    <div
                        @click="switchTab('info')"
                        :class="{
                            'text-blue-500': activeTab === 'info',
                            'bg-white': activeTab === 'info',
                            'text-gray-500': activeTab !== 'info',
                        }"
                        class="cursor-pointer flex flex-col items-center rounded-t-full p-2 transition-color duration-300 justify-center w-1/3"
                    >
                        <i class="fas fa-user text-2xl"></i>
                    </div>

                    <!-- Achievements Tab -->
                    <div
                        @click="switchTab('achievement')"
                        :class="{
                            'text-blue-500': activeTab === 'achievement',
                            'bg-white': activeTab === 'achievement',
                            'text-gray-500': activeTab !== 'achievement',
                        }"
                        class="cursor-pointer flex flex-col items-center rounded-t-full p-2 transition-color duration-300 justify-center w-1/3"
                    >
                        <i class="fas fa-trophy text-2xl"></i>
                    </div>

                    <!-- Experiences Tab -->
                    <div
                        @click="switchTab('experience')"
                        :class="{
                            'text-blue-500': activeTab === 'experience',
                            'bg-white': activeTab === 'experience',
                            'text-gray-500': activeTab !== 'experience',
                        }"
                        class="cursor-pointer flex flex-col items-center rounded-t-full p-2 transition-color duration-300 justify-center w-1/3"
                    >
                        <i class="fas fa-chart-line text-2xl"></i>
                    </div>
                </div>

                <transition name="fade" mode="out-in">
                    <!-- Info Tab Content -->
                    <div class="bg-white h-1/2 rounded-r-3xl rounded-b-3xl p-6 flex flex-col shadow-2xl" v-if="activeTab === 'info'" key="info">
                        <!-- Location -->
                        <p class="pb-2 text-gray-700">
                            <i class="fas fa-map-marker-alt text-3xl mr-3"></i>
                            {{ userData.location }}
                        </p>

                        <!-- Join Date -->
                        <p class="pb-2 text-gray-700">
                            <i class="fas fa-calendar-alt text-3xl mr-2"></i>
                            Đã tham gia {{ userData.joinDate }}
                        </p>

                        <!-- Bio -->
                        <p class="pb-4 text-gray-700">
                            <i class="fas fa-quote-left text-3xl mr-2"></i>
                            {{ userData.bio }}
                        </p>

                        <div class="flex items-center pt-2 w-full">
                            <hr class="flex-grow border-gray-300" />
                            <hr class="flex-grow border-gray-300" />
                        </div>

                        <!-- Social Links -->
                        <div class="mt-auto flex">
                            <div class="flex space-x-4 pt-4">
                                <a :href="userData.social.facebook" class="text-blue-600">
                                    <i class="fab fa-facebook-f text-3xl"></i>
                                </a>
                                <a :href="userData.social.twitter" class="text-blue-400">
                                    <i class="fab fa-twitter text-3xl"></i>
                                </a>
                                <a :href="userData.social.tumblr" class="text-pink-600">
                                    <i class="fab fa-tumblr text-3xl"></i>
                                </a>
                                <a :href="userData.social.email" class="text-red-500">
                                    <i class="fas fa-envelope text-3xl"></i>
                                </a>
                            </div>
                            <div class="ml-auto pt-3">
                                <!-- Copy icon with text -->
                                <button
                                    @click="copyLink"
                                    class="ml-auto flex items-center rounded-full bg-blue-100 px-4 p-2 text-gray-500 hover:bg-blue-500 hover:text-slate-100 transition-colors duration-300"
                                >
                                    <i class="fas fa-clipboard mr-2"></i>
                                    Copy Link
                                </button>
                            </div>
                        </div>
                    </div>

                    <!-- Achievement Tab Content -->
                    <div class="bg-white rounded-l-3xl rounded-b-3xl p-6 flex flex-col shadow-2xl" v-else-if="activeTab === 'achievement'" key="achievement">
                        <!-- No Achievements -->
                        <div v-if="!userData.achievements.length" class="text-center">
                            <p class="text-gray-500">Chưa có thành tích nào</p>
                        </div>

                        <!-- Has Achievements -->
                        <div v-else>
                            <!-- Highest Prize -->
                            <div class="bg-yellow-100 rounded-lg p-4 mb-4 shadow-lg flex items-center">
                                <i class="fas fa-trophy text-yellow-500 text-3xl mr-4"></i>
                                <p class="font-bold text-gray-700">{{ userData.achievements[0] }}</p>
                            </div>

                            <!-- Second and Third Prizes -->
                            <div class="grid grid-cols-2 gap-4">
                                <div v-if="userData.achievements.length > 1" class="bg-gray-100 rounded-lg p-4 shadow-md">
                                    <i class="fas fa-medal text-gray-500 text-2xl mr-2"></i>
                                    <p class="text-gray-700">{{ userData.achievements[1] }}</p>
                                </div>

                                <div v-if="userData.achievements.length > 2" class="bg-gray-100 rounded-lg p-4 shadow-md">
                                    <i class="fas fa-medal text-gray-500 text-2xl mr-2"></i>
                                    <p class="text-gray-700">{{ userData.achievements[2] }}</p>
                                </div>
                            </div>
                        </div>
                    </div>

                    <!-- Experiences Tab Content -->
                    <div class="bg-white rounded-l-3xl rounded-b-3xl p-6 flex flex-col shadow-2xl" v-else-if="activeTab === 'experience'" key="experience">
                        <!-- Experience Progress Bar -->
                        <h2 class="text-lg font-semibold mb-2">Experience Progress</h2>
                        <div class="flex items-center space-x-2 mb-4">
                            <!-- Level Start -->
                            <span class="text-sm font-bold text-gray-700">Level 1</span>

                            <!-- Experience Bar -->
                            <div class="relative flex-1 h-6 bg-gray-200 rounded-full overflow-hidden">
                                <div class="absolute left-0 top-0 h-full bg-blue-500 rounded-full" :style="{ width: experiencePercent + '%' }"></div>
                                <!-- Experience Score Text -->
                                <span class="absolute inset-0 flex justify-center items-center text-white font-bold"> {{ experienceScore }} XP </span>
                            </div>

                            <!-- Level End -->
                            <span class="text-sm font-bold text-gray-700">Level 2</span>
                        </div>

                        <!-- Additional Information -->
                        <p class="text-gray-600">You are {{ experiencePercent }}% of the way to the next level!</p>
                    </div>
                </transition>
            </div>

            <!-- Right Panel for Works -->
            <div class="flex flex-col bg-white p-4 rounded-lg shadow-md">
                <div class="flex items-center">
                    <h2 class="text-lg font-bold text-gray-700">Truyện nổi bật</h2>
                    <div class="ml-auto flex justify-end">
                        <button @click="redirectToAllBooks" class="bg-blue-500 text-slate-50 px-4 py-2 rounded-lg hover:bg-blue-700">Xem tất cả</button>
                    </div>
                </div>
                <div class="flex items-center pt-4 w-full">
                    <hr class="flex-grow border-gray-300" />
                    <hr class="flex-grow border-gray-300" />
                </div>
                <div class="mt-4 flex flex-col gap-4">
                    <XStoryCard v-for="(book, index) in publishedBooks.slice(0, 3)" :key="index" :book="book" />
                </div>
            </div>
        </div>

        <!-- Add Description Modal -->
        <transition name="modal" appear>
            <div v-if="showModal" @click="closeModal" class="fixed inset-0 z-50 flex items-center justify-center bg-black bg-opacity-50">
                <div class="bg-white rounded-lg shadow-lg transform" @click.stop>
                    <AddDescriptionModal @close="closeModal" />
                </div>
            </div>
        </transition>
    </div>
</template>

<style scoped>
/* Tailwind-based faster animation for the modal */
.modal-enter-active,
.modal-leave-active {
    @apply transition-opacity duration-150 ease-out transform;
}

.modal-enter-from,
.modal-leave-to {
    @apply opacity-0 scale-100;
}
.fade-enter-active,
.fade-leave-active {
    transition: opacity 0.1s;
}
.fade-enter, .fade-leave-to /* .fade-leave-active in <2.1.8 */ {
    opacity: 0;
}
</style>
=======
<template>
    <!-- Profile Description and Add Description Section -->
    <div class="flex justify-center mt-8 mb-8">
        <div class="w-4/5 grid grid-cols-1 md:grid-cols-2 gap-8">
            <!-- Left Panel for Adding Description (shown if user data is missing) -->
            <div v-if="!userData" class="bg-white p-4 w-5/6 h-1/2 mx-auto rounded-3xl shadow-2xl text-center">
                <div class="mt-8">
                    <p class="text-gray-600 mb-4">Giúp mọi người biết đến bạn</p>
                    <button @click="showModal = true" class="bg-blue-500 text-slate-50 px-4 py-2 rounded-full hover:bg-blue-700 text">Thêm Mô Tả</button>
                    <p class="text-gray-500 mt-4">Đã tham gia tháng 2 4, 2020</p>
                    <div class="mt-4 flex justify-center space-x-4">
                        <!-- Social Icons using Font Awesome -->
                        <a href="https://facebook.com" class="text-blue-600">
                            <i class="fab fa-facebook-f"></i>
                        </a>
                        <a href="https://twitter.com" class="text-blue-400">
                            <i class="fab fa-twitter"></i>
                        </a>
                        <a href="https://tumblr.com" class="text-pink-600">
                            <i class="fab fa-tumblr"></i>
                        </a>
                        <a href="mailto:your-email@example.com" class="text-red-500">
                            <i class="fas fa-envelope"></i>
                        </a>
                    </div>
                </div>
            </div>

            <!-- Left Panel with User Data (shown if user has data) -->
            <div v-else class="h-3/4">
                <!-- This is the tab switching div with icons -->
                <div class="flex justify-center">
                    <!-- Basic Info Tab -->
                    <div
                        @click="switchTab('info')"
                        :class="{ 'text-blue-500': activeTab === 'info', 'bg-white': activeTab === 'info', 'text-gray-500': activeTab !== 'info' }"
                        class="cursor-pointer flex flex-col items-center rounded-t-full p-2 transition-color duration-300 justify-center w-1/2"
                    >
                        <i class="fas fa-user text-2xl"></i>
                    </div>

                    <!-- Achievements Tab -->
                    <div
                        @click="switchTab('achievement')"
                        :class="{ 'text-blue-500': activeTab === 'achievement', 'bg-white': activeTab === 'achievement', 'text-gray-500': activeTab !== 'achievement' }"
                        class="cursor-pointer flex flex-col items-center rounded-t-full p-2 transition-color duration-300 justify-center w-1/2"
                    >
                        <i class="fas fa-trophy text-2xl"></i>
                    </div>
                </div>

                <!-- This is the content of each tab with animation -->
                <transition name="fade" mode="out-in">
                    <!-- Info Tab Content -->
                    <div class="bg-white h-1/2 rounded-r-3xl rounded-b-3xl p-6 flex flex-col shadow-2xl" v-if="activeTab === 'info'" key="info">
                        <!-- Location -->
                        <p class="pb-2 text-gray-700">
                            <i class="fas fa-map-marker-alt text-3xl mr-3"></i>
                            {{ userData.location }}
                        </p>

                        <!-- Join Date -->
                        <p class="pb-2 text-gray-700">
                            <i class="fas fa-calendar-alt text-3xl mr-2"></i>
                            Đã tham gia {{ userData.joinDate }}
                        </p>

                        <!-- Bio -->
                        <p class="pb-4 text-gray-700">
                            <i class="fas fa-quote-left text-3xl mr-2"></i>
                            {{ userData.bio }}
                        </p>

                        <div class="flex items-center pt-2 w-full">
                            <hr class="flex-grow border-gray-300" />
                            <hr class="flex-grow border-gray-300" />
                        </div>

                        <!-- Social Links -->
                        <div class="mt-auto flex">
                            <div class="flex space-x-4 pt-4">
                                <a :href="userData.social.facebook" class="text-blue-600">
                                    <i class="fab fa-facebook-f text-3xl"></i>
                                </a>
                                <a :href="userData.social.twitter" class="text-blue-400">
                                    <i class="fab fa-twitter text-3xl"></i>
                                </a>
                                <a :href="userData.social.tumblr" class="text-pink-600">
                                    <i class="fab fa-tumblr text-3xl"></i>
                                </a>
                                <a :href="userData.social.email" class="text-red-500">
                                    <i class="fas fa-envelope text-3xl"></i>
                                </a>
                            </div>
                            <div class="ml-auto pt-3">
                                <!-- Copy icon with text -->
                                <button @click="copyLink" class="ml-auto flex items-center rounded-full bg-blue-100 px-4 p-2 text-gray-500 hover:bg-blue-500 hover:text-slate-100 transition-colors duration-300">
                                    <i class="fas fa-clipboard mr-2"></i>
                                    <!-- Clipboard icon -->
                                    Copy Link
                                </button>
                            </div>
                        </div>
                    </div>

                    <!-- Achievement Tab Content -->
                    <div class="bg-white rounded-l-3xl rounded-b-3xl p-6 flex flex-col shadow-2xl" v-else-if="activeTab === 'achievement'" key="achievement">
                        <!-- No Achievements -->
                        <div v-if="!userData.achievements.length" class="text-center">
                            <p class="text-gray-500">Chưa có thành tích nào</p>
                        </div>

                        <!-- Has Achievements -->
                        <div v-else>
                            <!-- Highest Prize -->
                            <div class="bg-yellow-100 rounded-lg p-4 mb-4 shadow-lg flex items-center">
                                <i class="fas fa-trophy text-yellow-500 text-3xl mr-4"></i>
                                <p class="font-bold text-gray-700">{{ userData.achievements[0] }}</p>
                            </div>

                            <!-- Second and Third Prizes -->
                            <div class="grid grid-cols-2 gap-4">
                                <div v-if="userData.achievements.length > 1" class="bg-gray-100 rounded-lg p-4 shadow-md">
                                    <i class="fas fa-medal text-gray-500 text-2xl mr-2"></i>
                                    <p class="text-gray-700">{{ userData.achievements[1] }}</p>
                                </div>

                                <div v-if="userData.achievements.length > 2" class="bg-gray-100 rounded-lg p-4 shadow-md">
                                    <i class="fas fa-medal text-gray-500 text-2xl mr-2"></i>
                                    <p class="text-gray-700">{{ userData.achievements[2] }}</p>
                                </div>
                            </div>
                        </div>
                    </div>
                </transition>
            </div>

            <!-- Right Panel for Works -->
            <div class="flex flex-col bg-white p-4 rounded-lg shadow-md">
                <div class="flex items-center">
                    <h2 class="text-lg font-bold text-gray-700">Truyện nổi bật</h2>
                    <div class="ml-auto flex justify-end">
                        <button @click="redirectToAllBooks" class="bg-blue-500 text-slate-50 px-4 py-2 rounded-lg hover:bg-blue-700">Xem tất cả</button>
                    </div>
                </div>
                <div class="flex items-center pt-4 w-full">
                    <hr class="flex-grow border-gray-300" />
                    <hr class="flex-grow border-gray-300" />
                </div>
                <div class="mt-4 flex flex-col gap-4">
                    <XStoryCard v-for="(book, index) in publishedBooks.slice(0, 3)" :key="index" :book="book" />
                </div>
            </div>
        </div>

        <!-- Add Description Modal -->
        <transition name="modal" appear>
            <div v-if="showModal" @click="closeModal" class="fixed inset-0 z-50 flex items-center justify-center bg-black bg-opacity-50">
                <div class="bg-white rounded-lg shadow-lg transform" @click.stop>
                    <AddDescriptionModal @close="closeModal" />
                </div>
            </div>
        </transition>
    </div>
</template>

<script>
import AddDescriptionModal from "../modal/AddDescriptionModal.vue";
import XStoryCard from "../storycard/XStoryCard.vue";
export default {
    components: {
        AddDescriptionModal,
        XStoryCard,
    },
    data() {
        return {
            activeTab: "info", // Default to "info" tab

            userData: null, // If null, left panel is shown; if userData exists, right panel is shown.
            showModal: false,
            publishedBooks: [
                {
                    avatar: new URL("../../assets/images/bookImages/avatar1.jfif", import.meta.url).href,
                    title: "Kẻ Sống Sót Vua Kiếm",
                    views: "292,168",
                    votes: "1,733",
                    latestChapter: {
                        number: "122",
                        time: "39 phút trước",
                    },
                    secondLatestChapter: {
                        number: "121",
                        time: "3 giờ trước",
                    },
                    rating: "5",
                    description: "(Nano Machine) Tân binh mới trong làng truyện tranh Võ hiệp Hàn Quốc...",
                },
                {
                    avatar: new URL("../../assets/images/bookImages/avatar2.jfif", import.meta.url).href,
                    title: "Đường Tới Vương Vị",
                    views: "100,200",
                    votes: "900",
                    latestChapter: {
                        number: "80",
                        time: "1 giờ trước",
                    },
                    secondLatestChapter: {
                        number: "79",
                        time: "5 giờ trước",
                    },
                    description: "(Nano Machine) Tân binh mới trong làng truyện tranh Võ hiệp Hàn Quốc...",
                    rating: "5",
                },

                {
                    avatar: new URL("../../assets/images/bookImages/avatar3.jfif", import.meta.url).href,
                    title: "Thế Giới Ma Thuật",
                    views: "450,300",
                    votes: "2,250",
                    latestChapter: {
                        number: "150",
                        time: "30 phút trước",
                    },
                    secondLatestChapter: {
                        number: "149",
                        time: "2 giờ trước",
                    },
                    description: "(Nano Machine) Tân binh mới trong làng truyện tranh Võ hiệp Hàn Quốc...",
                    rating: "5",
                },
                {
                    avatar: new URL("../../assets/images/bookImages/avatar4.jfif", import.meta.url).href,
                    title: "Lửa Thiêng Trời Cao",
                    views: "315,999",
                    votes: "1,500",
                    latestChapter: {
                        number: "200",
                        time: "10 phút trước",
                    },
                    secondLatestChapter: {
                        number: "199",
                        time: "1 giờ trước",
                    },
                    description: "(Nano Machine) Tân binh mới trong làng truyện tranh Võ hiệp Hàn Quốc...",
                    rating: "5",
                },
                {
                    avatar: new URL("../../assets/images/bookImages/avatar5.jfif", import.meta.url).href,
                    title: "Thợ Săn Huyền Thoại",
                    views: "220,110",
                    votes: "1,030",
                    latestChapter: {
                        number: "98",
                        time: "50 phút trước",
                    },
                    secondLatestChapter: {
                        number: "97",
                        time: "4 giờ trước",
                    },
                    description: "(Nano Machine) Tân binh mới trong làng truyện tranh Võ hiệp Hàn Quốc...",
                    rating: "5",
                },
                {
                    avatar: new URL("../../assets/images/bookImages/avatar6.jfif", import.meta.url).href,
                    title: "Người Hùng Bóng Tối",
                    views: "180,450",
                    votes: "870",
                    latestChapter: {
                        number: "75",
                        time: "15 phút trước",
                    },
                    secondLatestChapter: {
                        number: "74",
                        time: "3 giờ trước",
                    },
                    description: "(Nano Machine) Tân binh mới trong làng truyện tranh Võ hiệp Hàn Quốc...",
                    rating: "5",
                },
            ],
        };
    },
    methods: {
        closeModal() {
            this.showModal = false;
        },
        switchTab(tab) {
            this.activeTab = tab;
            console.log(this.userData);
        },
        copyLink() {
            // Copy the current page URL to the clipboard
            navigator.clipboard.writeText(window.location.href);
        },
    },
    created() {
        // Simulating data fetching or initialization
        this.userData = {
            name: "Lộc Lê",
            location: "Hồ Chí Minh, Việt Nam",
            joinDate: "Tháng 2 4, 2020",
            bio: "Mình là một người viết truyện, thích viết về tình yêu và cuộc sống.",
            social: {
                facebook: "https://facebook.com/locle",
                twitter: "https://twitter.com/locle",
                tumblr: "https://tumblr.com/locle",
                email: "mailto:locle@example.com",
            },
            achievements: ["Winner of National Writing Contest 2021", "Published 3 Novels", "100,000 Readers on Writing Platform"],
        };
    },
};
</script>

<style scoped>
/* Tailwind-based faster animation for the modal */
.modal-enter-active,
.modal-leave-active {
    @apply transition-opacity duration-150 ease-out transform;
}

.modal-enter-from,
.modal-leave-to {
    @apply opacity-0 scale-100;
}
.fade-enter-active,
.fade-leave-active {
    transition: opacity 0.1s;
}
.fade-enter, .fade-leave-to /* .fade-leave-active in <2.1.8 */ {
    opacity: 0;
}
</style>
>>>>>>> 710e538 ((add): add artifact function in profile page):frontend/src/components/user/Intro.vue
