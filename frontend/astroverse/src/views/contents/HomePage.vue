<script>
// import { ref } from "vue";
import { mapGetters } from "vuex";

// Components
import Navbar from "../../components/Navbar.vue";
import Header from "../../components/Header.vue";
import Footer from "../../components/Footer.vue";
import PagePagination from "../../components/PagePagination.vue";
import YStoryCard from "../../components/storycard/YStoryCard.vue";
import XStoryCard from "../../components/storycard/XStoryCard.vue";

// Mixins
import PaginationBeMixin from "../../mixins/PaginationBeMixin";
import NovelMixin from "../../mixins/NovelMixin";
import Carousel from "../../components/Carousel.vue";
import AccountMixin from "../../mixins/UserAccount/AccountMixin";

export default {
    metaInfo: {
    title: 'AstroVerse - Home',
    meta: [
            { 
                name: 'description', 
                content: 'Discover the latest anime and manga updates on AstroVerse. Explore our curated collection of stories from multiple universes.'
            }
        ]
    },
    mixins: [PaginationBeMixin, NovelMixin, AccountMixin],
    components: {
        Carousel,
        Navbar,
        Header,
        Footer,
        PagePagination,
        YStoryCard,
        XStoryCard,
    },
    data() {
        return {
            windowWidth: window.innerWidth,

            openPremiumModal: false,

            isFullPageLoad: false,
        };
    },

    computed: {
        ...mapGetters(["isLoggedIn", "user"]),
    },
    methods: {

        loadFullPageData() {
            console.log("Loading full page data...");
            this.fetchRecentList();
            this.fetchRecommendList();
            this.fetchTop();
        },


        loadPartialData() {
            console.log("Loading partial data using mixins...");
            this.pagination.recentList = this.$store.getters.recentList;
            this.pagination.recommendList = this.$store.getters.recommendList;
            this.rankingNovels.topViews = this.$store.getters.getRanking("topViews");
            this.rankingNovels.topLikes = this.$store.getters.getRanking('topLikes');
        },

        // Fetch recentList novels with pagination
        fetchRecentList() {
            this.fetchNovelsPaginated('recentList');
        },


        // Fetch recommendList novels with pagination
        fetchRecommendList() {
            this.fetchNovelsPaginated('recommendList');
        },

        // Fetch topViews and topLikes novels with pagination
        fetchTop() {
            this.fetchNovelsByTop('topViews', 9);
            this.fetchNovelsByTop('topLikes', 9);

        },

        // When winndow is resized, update the number of items in recentList
        updateRecentList() {
            const isSameWidth = this.windowWidth === window.innerWidth;
            if (isSameWidth) return; // Do not update if the width is the same

            // console.log("updateRecentList called", window.innerWidth);
            if (window.innerWidth >= 1024 && window.innerWidth < 1280) {
                this.pagination.recentList.numberOfItems = 8;
            } else if (window.innerWidth < 1024) {
                this.pagination.recentList.numberOfItems = 6;
            }
            else {
                this.pagination.recentList.numberOfItems = 5;
            }
            this.windowWidth = window.innerWidth; // Update the window width
            this.fetchNovelsPaginated('recentList');
        },

        togglePremiumModal() {
            this.openPremiumModal = !this.openPremiumModal;
        },

        closePremiumModal() {
            this.isPremiumModalOpen = false;
        },

        handlePlanSelection(months) {
            console.log(`User selected ${months} months Premium plan`);
            // Navigate to payment page or handle the upgrade logic
            this.closePremiumModal();
        },
    },

    beforeRouteEnter(to, from, next) {
        next((vm) => {
            if (!from.name) {
                // Nếu `from` là null, tức là load toàn bộ trang
                vm.isFullPageLoad = true;
                vm.loadFullPageData(); // Gọi hàm load toàn bộ dữ liệu
            } else {
                // Nếu `from` không phải null, tức là điều hướng từ trang khác
                vm.isFullPageLoad = false;
                vm.loadPartialData(); // Gọi hàm load dữ liệu khi trở về
            }
        });
    },
    beforeRouteUpdate(to, from, next) {
        if (from.name) {
            // Nếu điều hướng từ trang khác
            this.isFullPageLoad = false;
            this.loadPartialData(); // Gọi hàm load dữ liệu khi trở về
        }
        next();
    },

    // Lifecycle hook
    mounted() {

        // update items per page based on screen size
        this.updateRecentList();
        window.addEventListener("resize", this.updateRecentList);

        this.fetchRecentList();
        this.fetchRecommendList();
        this.fetchTop();



    },
    beforeDestroy() {
        window.removeEventListener("resize", this.updateRecentList);
    },
};
</script>

<template>
    <div class="bg-slate-100">
        <!-- Header -->
        <Header />

        <!-- Content Page -->
        <div
            class="relative -mt-24 left-0 right-0 sm:mx-16 transform bg-white bg-opacity-99 px-2 sm:px-10 py-5 rounded-lg shadow-lg z-20 text-center">
            <div class="w-full max-w-6xl sm:mx-auto py-1">

                <div v-if="isLoggedIn" class="text-left mb-4 max-sm:ml-2">
                    <h2 class="text-xl font-bold">Hi, {{ user?.alias?.toUpperCase() || 'username' }}</h2>
                    <p class="text-gray-500">Sẵn sàng bước vào thế giới truyện chưa?</p>
                </div>

                <div v-else class="text-left mb-4 max-sm:ml-2">
                    <h2 class="text-xl font-bold">Chào mừng bạn!</h2>
                    <p class="text-gray-500">
                        Đăng nhập để có thế giới truyện của riêng bạn!
                    </p>
                </div>

                <div v-if="!isLoggedIn || !user?.isPremium"
                    class="bg-yellow-50 border border-yellow-300 rounded-lg p-4 text-center shadow-md mb-4">
                    <div class="flex items-center justify-center gap-2 mb-2">
                        <i class="fas fa-gem text-yellow-500 text-xl"></i>
                        <p class="text-yellow-700 font-bold text-lg">Nâng cấp Premium ngay</p>
                    </div>
                    <p class="text-gray-600 text-sm mt-1">Trải nghiệm các tính năng độc quyền dành cho thành viên
                        Premium!</p>
                    <button @click="$router.push('/premium-upgrade')"
                        class="mt-3 px-6 py-2 font-semibold rounded-lg transition text-white bg-yellow-500 hover:bg-yellow-600'">
                        Nâng cấp ngay
                    </button>
                </div>

                <!-- Carousel -->
                <Carousel />
            </div>

            <!-- Cập nhật gần đây -->
            <section class="main-content py-10">
                <div class="px-5 pb-2">
                    <h2 class="text-2xl mb-2 text-left font-semibold">
                        Cập Nhật Gần Đây
                    </h2>
                    <div class="flex items-center">
                        <span class="text-red-600 font-bold">TẤT CẢ</span>
                        <hr class="flex-grow border-t border-gray-600 ml-4" />

                        <router-link :to="{ name: 'AllNovelPage', params: { type: 'recentAllList' } }"
                                    class="text-red-600 hover:text-red-800 transition flex items-center">
                            <span class="sr-only">Xem tất cả truyện cập nhật gần đây</span>
                            <i class="fas fa-angle-double-right" aria-hidden="true"></i>
                        </router-link>
                    </div>
                </div>
                <!-- Card -->
                <div class="container mx-auto px-2 mb-4">
                    <!-- Grid layout cho các thẻ truyện -->
                    <div class="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 xl:grid-cols-5 gap-4">
                        <!-- novelCard -->
                        <router-link v-for="novel in pagination.recentList.items"
                            :to="{ name: 'ReviewPage', params: { novelId: novel.novelId } }" class="block">
                            <YStoryCard :novel="novel" />
                        </router-link>
                    </div>
                </div>

                <PagePagination :currentPage="pagination['recentList'].currentPage"
                    :totalPages="pagination['recentList'].totalPages" @previousPage="previousPage('recentList')"
                    @nextPage="nextPage('recentList')" @goToPage="goToPage('recentList', $event)" />
            </section>

            <!-- Truyện đề xuất section -->
            <div class="w-full max-sm:hidden">
                <div class="px-5 pb-2">
                    <h2 class="text-2xl mb-2 text-left font-semibold">Truyện Đề Xuất</h2>
                    <div class="flex items-center">
                        <span class="text-blue-700 font-bold">TẤT CẢ</span>
                        <hr class="flex-grow border-t border-gray-600 ml-4" />

                        <router-link :to="{ name: 'AllNovelPage', params: { type: 'recommendAllList' } }"
                            class="text-blue-700 hover:text-blue-800 transition">
                            <span class="sr-only">Xem tất cả truyện gợi ý</span>
                            <i class="fas fa-angle-double-right"></i>
                        </router-link>
                    </div>
                </div>

                <div class="grid grid-cols-1 grid-cols-2-custom gap-6 px-4 mb-4">
                    <XStoryCard v-for="novel in pagination.recommendList.items" :key="novel.id" :novel="novel" />
                </div>
                <PagePagination :currentPage="pagination['recommendList'].currentPage"
                    :totalPages="pagination['recommendList'].totalPages" @previousPage="previousPage('recommendList')"
                    @nextPage="nextPage('recommendList')" @goToPage="goToPage('recommendList', $event)" />
            </div>

            <!-- Top lượt đọc -->
            <h2 class="text-2xl ml-4 text-left font-semibold">Xếp Hạng</h2>

            <div class="grid grid-cols-1 lg:grid-cols-2 gap-8 p-4 mx-auto">

                <!-- Column: TOP LƯỢT ĐỌC -->
                <div>
                    <!-- Header -->
                    <div class="flex items-center mb-3">
                        <span class="text-red-600 font-semibold text-base">TOP LƯỢT ĐỌC</span>
                        <hr class="flex-grow border-t border-gray-300 mx-4" />
                            <!-- For Top Views section -->
                            <router-link :to="{ name: 'RatingPage', params: { rankingType: 'topViews' } }"
                                        class="text-red-600 hover:text-red-800 transition flex items-center">
                                <span class="sr-only">Xem tất cả truyện xếp hạng theo lượt đọc</span>
                                <i class="fas fa-angle-double-right" aria-hidden="true"></i>
                            </router-link>
                    </div>

                    <!-- List -->
                    <ul class="space-y-2">
                        <li v-for="(novel, index) in rankingNovels.topViews" :key="index"
                            class="flex items-center px-3 py-2 rounded-md hover:bg-gray-100 transition border border-gray-100 shadow-sm">
                            <!-- Rank -->
                            <div class="text-lg font-bold text-orange-500 w-6">{{ index + 1 }}</div>

                            <!-- Title -->
                            <div class="flex-grow ml-4 truncate">
                                <router-link :to="{ name: 'ReviewPage', params: { novelId: novel.novelId } }"
                                    class="text-gray-800 font-medium hover:underline text-left w-full block">
                                    {{ novel.title }}
                                </router-link>
                            </div>

                            <div class="flex items-center justify-end text-sm text-gray-500 gap-1">
                                <i class="fa-regular fa-eye"></i>
                                <span>{{ novel.totalViews }}</span>
                            </div>
                        </li>
                    </ul>
                </div>

                <!-- Column: TOP LƯỢT YÊU THÍCH -->
                <div>
                    <!-- Header -->
                    <div class="flex items-center mb-3">
                        <span class="text-red-600 font-semibold text-base">TOP LƯỢT YÊU THÍCH</span>
                        <hr class="flex-grow border-t border-gray-300 mx-4" />
                            <!-- For Top Likes section -->
                            <router-link :to="{ name: 'RatingPage', params: { rankingType: 'topLikes' } }"
                                        class="text-red-600 hover:text-red-800 transition flex items-center">
                                <span class="sr-only">Xem tất cả truyện xếp hạng theo lượt yêu thích</span>
                                <i class="fas fa-angle-double-right" aria-hidden="true"></i>
                            </router-link>
                    </div>

                    <!-- List -->
                    <ul class="space-y-2">
                        <li v-for="(novel, index) in rankingNovels.topLikes" :key="index"
                            class="flex items-center px-3 py-2 rounded-md hover:bg-gray-100 transition border border-gray-100 shadow-sm">
                            <!-- Rank -->
                            <div class="text-lg font-bold text-orange-500 w-6">{{ index + 1 }}</div>

                            <!-- Title -->
                            <div class="flex-grow ml-4 truncate">
                                <router-link :to="{ name: 'ReviewPage', params: { novelId: novel.novelId } }"
                                    class="text-gray-800 text-left w-full block font-medium hover:underline">
                                    {{ novel.title }}
                                </router-link>
                            </div>

                            <!-- Like Count -->
                            <div class="text-sm text-gray-500 ml-auto whitespace-nowrap">
                                <i class="fa-regular fa-heart mr-1"></i>{{ novel.totalLikes }}
                            </div>
                        </li>
                    </ul>
                </div>
            </div>
        </div>
    </div>
</template>
<style scoped>
.carousel-images img {
    max-height: 320px;
    /* Giới hạn chiều cao của ảnh trong carousel */
}

@media screen and (min-width: 1170px) {
    .grid-cols-2-custom {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }
}
</style>
