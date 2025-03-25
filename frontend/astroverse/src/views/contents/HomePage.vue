<script>
// import { ref } from "vue";
import Navbar from "../../components/Navbar.vue";
import Header from "../../components/Header.vue";
import Footer from "../../components/Footer.vue";
import PagePagination from "../../components/PagePagination.vue";
import YStoryCard from "../../components/storycard/YStoryCard.vue";
import XStoryCard from "../../components/storycard/XStoryCard.vue";
import { mapGetters, mapActions } from "vuex";

import { getNovels } from "../../services/contentService";

export default {
    components: {
        Navbar,
        Header,
        Footer,
        PagePagination,
        YStoryCard,
        XStoryCard,
    },
    data() {
        return {

            // Images for Carousel
            images: [
                "https://r4.wallpaperflare.com/wallpaper/1000/269/216/naruto-shippuuden-masashi-kishimoto-uzumaki-naruto-haruno-sakura-wallpaper-66cff36f670b3d59d36c1341853565ad.jpg",
                "https://r4.wallpaperflare.com/wallpaper/337/871/597/naruto-shippuuden-anime-uzumaki-naruto-uchiha-sasuke-wallpaper-db96bc1db3214f591524cb392d6c0c70.jpg",
                "https://r4.wallpaperflare.com/wallpaper/590/506/446/dragon-ball-son-goku-ultra-instict-multiple-display-wallpaper-e1b47abae09e9572a0f2c344deae50bd.jpg",
                // new URL("../assets/images/slide/demo1.jfif", import.meta.url).href,
                // new URL("../assets/images/slide/demo2.jfif", import.meta.url).href,
                // new URL("../assets/images/slide/demo3.jfif", import.meta.url).href,
            ],

            novels: [],
           

            ratingNovels: [
                { id: 1, title: "Mạt Thế: Sinh Hoá Nguy Cơ", author: "Hàn Nhược Tuyết", views: 28841 },
                { id: 2, title: "Thượng Thương Chi Hạ: Tuyển Cổ Đệ Nhất Tiên", author: "", views: 19759 },
                { id: 3, title: "Thịnh Thế Diên Ninh", author: "", views: 18948 },
                { id: 4, title: "Ma Chủng", author: "", views: 17304 },
                { id: 5, title: "Ngôi Sao Hi Vọng", author: "", views: 13940 },
                { id: 6, title: "Nghịch Trần", author: "", views: 12827 },
                { id: 7, title: "Mỹ Thực Gia Tại Tu Tiên Giới", author: "", views: 12792 },
                { id: 8, title: "Ma Thần Thiên Quân", author: "", views: 12646 },
                { id: 9, title: "Ghế Số 12: Ta Tu Luyện Thành Một Cái Cây...", author: "", views: 10805 },
                { id: 10, title: "Trở Lại 2009 Ta Làm Lại Cuộc Đời", author: "", views: 10639 },
            ],

            currentIndex: 0,

            curPageOfRecLst: 1, // Recent List
            rowsPerPageOfRecLst: 1,
            numberOfItemsInRecLst: 6,

            curPageOfRecomLst: 1, // Recommended List
            rowsPerPageOfRecomLst: 1,
            numberOfItemsInRecomLst: 4,
        };
    },

    computed: {

        ...mapGetters(["isLoggedIn"]),

        // Recent List Pagination
        totalPagesOfRecLst() {
            return this.calculateTotalPages(this.rowsPerPageOfRecLst, this.numberOfItemsInRecLst);
        },
        paginatedRecList() {
            return this.paginateList(this.curPageOfRecLst, this.rowsPerPageOfRecLst, this.numberOfItemsInRecLst);
        },

        // Recommended List Pagination
        totalPagesOfRecomLst() {
            return this.calculateTotalPages(this.rowsPerPageOfRecomLst, this.numberOfItemsInRecomLst);
        },
        paginatedRecomList() {
            return this.paginateList(this.curPageOfRecomLst, this.rowsPerPageOfRecomLst, this.numberOfItemsInRecomLst);
        },
    },

    methods: {

        async getNovels() {
            try {
                const response = await getNovels();
                console.log("Fetch all novels is successfully", response);
                this.novels = response.payload;
                console.log("novels:", this.novels);

            } catch (error) {
                console.error("Get list Novel failed:", error);
            }
        },

        updateNumberOfItemsInRecLst() {
            if(window.innerWidth >= 1024 && window.innerWidth < 1280) {
                this.numberOfItemsInRecLst = 8;
            } else {
                this.numberOfItemsInRecLst = 6;
            }
        },  


        storeNovel(novel) {
            this.$store.commit("setCurrentNovel", novel); // Lưu object novel vào Vuex
        },

        calculateTotalPages(rowsPerPage, numberOfItems) {
            return Math.ceil(this.novels.length / (rowsPerPage * numberOfItems));
        },

        paginatedList(currentPage, rowsPerPage, numberOfItems) {
            const start = (currentPage - 1) * rowsPerPage * numberOfItems;
            const end = start + rowsPerPage * numberOfItems;
            return this.novels.slice(start, end);
        },

        paginatedNovels(num, currentPage) {
            // console.log(num);
            const start = (currentPage - 1) * num; // Correct calculation
            const end = start + num;
            // console.log({ start, end, novels: this.novels });
            return this.novels.slice(start, end);
        },

        setCurrentIndex(index) {
            this.currentIndex = index;
        },
        nextSlide() {
            this.currentIndex = (this.currentIndex + 1) % this.images.length;
        },
        prevSlide() {
            this.currentIndex = (this.currentIndex - 1 + this.images.length) % this.images.length;
        },

        nextPage(listType) {
            if (listType === "recList") {
                // Handle Recent List Pagination
                if (this.curPageOfRecLst < this.totalPagesOfRecLst) {
                    this.curPageOfRecLst++;
                }
            } else if (listType === "recomList") {
                // Handle Recommended List Pagination
                if (this.curPageOfRecomLst < this.totalPagesOfRecomLst) {
                    this.curPageOfRecomLst++;
                }
            }
        },
        previousPage(listType) {
            if (listType === "recList") {
                // Handle Recent List Pagination
                if (this.curPageOfRecLst > 1) {
                    this.curPageOfRecLst--;
                }
            } else if (listType === "recomList") {
                // Handle Recommended List Pagination
                if (this.curPageOfRecomLst > 1) {
                    this.curPageOfRecomLst--;
                }
            }
        },
    },
    // Lifecycle hook
    mounted() {
        this.getNovels();
        this.updateNumberOfItemsInRecLst();
        window.addEventListener("resize", this.updateNumberOfItemsInRecLst);

        setInterval(() => {
            this.nextSlide();
            // this.getNovels();
        }, 5000);
    },
    beforeDestroy() {
        window.removeEventListener("resize", this.updateNumberOfItemsInRecLst);
    },
};
</script>

<template>
    <div class="bg-slate-100">
        <!-- Header -->
        <Header />

        <!-- Content Page -->
        <div class="relative -mt-24 left-0 right-0 sm:mx-16 transform bg-white bg-opacity-99 px-2 sm:px-10 py-5 rounded-lg shadow-lg z-20 text-center">
            <!-- Carousel -->
            <div class="w-full max-w-6xl sm:mx-auto py-1">
                <!-- Carousel text -->
                <div v-if="isLoggedIn" class="text-left mb-4 max-sm:ml-2">
                    <h2  class="text-xl font-bold">Hi, DUY NGUYEN! 🐺</h2>
                    <p class="text-gray-500">Sẵn sàng bước vào thế giới truyện chưa?</p>
                </div>

                <div v-else class="text-left mb-4 max-sm:ml-2">
                    <h2 class="text-xl font-bold">Chào mừng bạn!</h2>
                    <p class="text-gray-500">Đăng nhập để có thế giới truyện của riêng bạn!</p>
                </div>

                <!-- Carousel container -->
                <div id="carousel" class="relative w-full overflow-hidden rounded-lg shadow-lg">
                    <!-- Carousel items -->
                    <div class="carousel-images flex transition-transform duration-700" :style="{ transform: `translateX(-${currentIndex * 100}%)` }">
                        <div v-for="(image, index) in images" :key="index" class="w-full flex-shrink-0">
                            <img :src="image" class="w-full object-cover h-64 md:h-80" alt="Carousel Image" />
                        </div>
                    </div>

                    <!-- Pagination dots -->
                    <div class="absolute bottom-2 left-1/2 transform -translate-x-1/2 flex space-x-2">
                        <button
                            v-for="(image, index) in images"
                            :key="index"
                            class="w-3 h-3 rounded-full bg-gray-300"
                            :class="{ 'bg-gray-600': currentIndex === index }"
                            @click="setCurrentIndex(index)"
                        ></button>
                    </div>

                    <!-- Navigation controls -->
                    <button class="absolute top-1/2 left-0 transform -translate-y-1/2 bg-gray-100 p-2 rounded-full" @click="prevSlide">
                        <span class="sr-only">Previous</span>
                        <svg class="h-5 w-5 text-gray-800" fill="none" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" stroke="currentColor">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7" />
                        </svg>
                    </button>
                    <button class="absolute top-1/2 right-0 transform -translate-y-1/2 bg-gray-100 p-2 rounded-full" @click="nextSlide">
                        <span class="sr-only">Next</span>
                        <svg class="h-5 w-5 text-gray-800" fill="none" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" stroke="currentColor">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7" />
                        </svg>
                    </button>
                </div>
            </div>

            <!-- Cập nhật gần đây -->
            <section class="main-content py-10">
                <div class="px-5 pb-2">
                    <h2 class="text-2xl mb-2 text-left font-semibold">Cập Nhật Gần Đây</h2>
                    <div class="flex items-center">
                        <span class="text-red-600 font-bold">TẤT CẢ</span>
                        <hr class="flex-grow border-t border-gray-600 ml-4" />
                    </div>
                </div>
                <!-- Card -->
                <div class="container mx-auto px-2">
                    <!-- Grid layout cho các thẻ truyện -->
                    <div class="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 xl:grid-cols-6 gap-4">
                        <!-- novelCard -->
                        <router-link
                            v-for="novel in paginatedNovels(this.numberOfItemsInRecLst, this.curPageOfRecLst)"
                            :key="novel.novelId"
                            :to="{ name: 'ReviewPage', params: { novelID: novel.id } }"
                            @click.native="storeNovel(novel)"
                            class="block"
                        >
                            <YStoryCard :novel="novel" />
                        </router-link>
                    </div>
                </div>

                <PagePagination :currentPage="this.curPageOfRecLst" :totalPages="this.totalPagesOfRecLst" @previousPage="previousPage('recList')" @nextPage="nextPage('recList')" />
            </section>

            <!-- Truyện đề xuất section -->
            <div class="w-full max-sm:hidden">
                <div class="px-5 pb-2">
                    <h2 class="text-2xl mb-2 text-left font-semibold">Truyện Đề Xuất</h2>
                    <div class="flex items-center">
                        <span class="text-blue-700 font-bold">TẤT CẢ</span>
                        <hr class="flex-grow border-t border-gray-600 ml-4" />
                    </div>
                </div>

                
                <div class="grid grid-cols-1 grid-cols-2-custom gap-6 px-4">
                    <XStoryCard v-for="novel in paginatedNovels(this.numberOfItemsInRecomLst, this.curPageOfRecomLst)" :key="novel.id" :novel="novel" />
                </div>
                <PagePagination :currentPage="this.curPageOfRecomLst" :totalPages="this.totalPagesOfRecomLst" @previousPage="previousPage('recomList')" @nextPage="nextPage('recomList')" />
            </div>

            <!-- Top lượt đọc -->
            <h2 class="text-2xl ml-4 text-left font-semibold">Xếp Hạng</h2>
            <div class="grid grid-cols-1 lg:grid-cols-2 gap-8 p-4 mx-auto">
                <!-- Left column -->
                <div>
                    <div class="px-0 pb-2">
                        <div class="flex items-center">
                            <span class="text-red-700 font-bold">TOP LƯỢT ĐỌC</span>
                            <hr class="flex-grow border-t border-gray-600 ml-4" />
                            <a href="/rating/luot-doc">
                                <i class="fas fa-angle-double-right text-red-700 ml-2"></i>
                            </a>
                        </div>
                    </div>

                    <ul>
                        <li v-for="(novel, index) in ratingNovels.slice(0, 9)" :key="index" class="flex flex-row justify-start items-center py-2 border-b border-gray-200">
                            <!-- Số thứ tự -->
                            <div class="pl-2 text-lg font-bold text-orange-500">{{ index + 1 }}</div>

                            <!-- Bọc router-link trong một div flex-grow -->
                            <div class="mx-2 flex overflow-hidden">
                                <router-link
                                    :to="{ name: 'ReviewPage', params: { novelID: novel.id } }"
                                    @click.native="storeNovel(novel)"
                                    class="block overflow-hidden overflow-ellipsis whitespace-nowrap"
                                >
                                    <h3 class="font-semibold text-gray-600">{{ novel.title }}</h3>
                                </router-link>
                            </div>

                            <!-- Số lượt xem -->
                            <div class="text-gray-600 ml-auto">{{ novel.views }}</div>
                        </li>
                    </ul>
                </div>

                <!-- Right column -->
                <div>
                    <div class="px-0 pb-2">
                        <div class="flex items-center">
                            <span class="text-red-700 font-bold">TOP LƯỢT YÊU THÍCH</span>
                            <hr class="flex-grow border-t border-gray-600 ml-4" />
                            <a href="/rating/yeu-thich">
                                <i class="fas fa-angle-double-right text-red-700 ml-2"></i>
                            </a>
                        </div>
                    </div>

                    <ul>
                        <li v-for="(novel, index) in ratingNovels.slice(0, 9)" :key="index" class="flex items-center py-2 border-b border-gray-200">
                            <div class="pl-2 text-lg font-bold text-orange-500">{{ index + 1 }}</div>

                            <div class="mx-2 flex overflow-hidden overflow-ellipsis cursor-pointer">
                                <router-link
                                    class="block whitespace-nowrap"
                                    :to="{ name: 'ReviewPage', params: { novelID: novel.id } }"
                                    @click.native="storeNovel(novel)"
                                >
                                    <h3 class="ml-4 font-semibold text-gray-600">{{ novel.title }}</h3>
                                </router-link>
                            </div>

                            <div class="text-gray-600 ml-auto">{{ novel.views }}</div>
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
