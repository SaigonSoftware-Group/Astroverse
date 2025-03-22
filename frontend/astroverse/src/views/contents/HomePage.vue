<script>
// import { ref } from "vue";
import Navbar from "../../components/Navbar.vue";
import Header from "../../components/Header.vue";
import Footer from "../../components/Footer.vue";
import PagePagination from "../../components/PagePagination.vue";
import YStoryCard from "../../components/storycard/YStoryCard.vue";
import XStoryCard from "../../components/storycard/XStoryCard.vue";
import { mapGetters, mapActions } from "vuex";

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
            images: [
                "https://r4.wallpaperflare.com/wallpaper/1000/269/216/naruto-shippuuden-masashi-kishimoto-uzumaki-naruto-haruno-sakura-wallpaper-66cff36f670b3d59d36c1341853565ad.jpg",
                "https://r4.wallpaperflare.com/wallpaper/337/871/597/naruto-shippuuden-anime-uzumaki-naruto-uchiha-sasuke-wallpaper-db96bc1db3214f591524cb392d6c0c70.jpg",
                "https://r4.wallpaperflare.com/wallpaper/590/506/446/dragon-ball-son-goku-ultra-instict-multiple-display-wallpaper-e1b47abae09e9572a0f2c344deae50bd.jpg",
                // new URL("../assets/images/slide/demo1.jfif", import.meta.url).href,
                // new URL("../assets/images/slide/demo2.jfif", import.meta.url).href,
                // new URL("../assets/images/slide/demo3.jfif", import.meta.url).href,
            ],

            books: [
                {
                    id: 1,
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
                    tags: ["Trinh thám", "Phiêu lưu"],
                    description: "Hành trình sinh tồn của một chiến binh kiên cường trong thế giới kiếm hiệp, nơi những âm mưu và hiểm họa luôn rình rập.",
                },
                {
                    id: 2,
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
                    rating: "5",
                    tags: ["Manhwa", "Học đường"],
                    description: "Câu chuyện về một người trẻ tuổi đầy tham vọng chinh phục ngai vàng trong thế giới chính trị phức tạp.",
                },
                {
                    id: 3,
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
                    rating: "5",
                    tags: ["Hành động", "Hài hước"],
                    description: "Một hành trình đầy kỳ thú trong thế giới ma thuật, nơi nhân vật chính khám phá sức mạnh phi thường của mình.",
                },
                {
                    id: 4,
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
                    rating: "5",
                    tags: ["Võ thuật", "Phiêu lưu"],
                    description: "Ngọn lửa thiêng sẽ dẫn dắt nhân vật chính vượt qua mọi thử thách và khám phá những bí mật cổ xưa.",
                },
                {
                    id: 5,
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
                    rating: "5",
                    tags: ["Drama", "Huyền bí"],
                    description: "Câu chuyện về một thợ săn tài ba đi tìm kiếm những sinh vật huyền thoại trong truyền thuyết.",
                },
                {
                    id: 6,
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
                    rating: "5",
                    tags: ["Tái sinh", "Vua chúa"],
                    description: "Một người hùng bí ẩn đứng lên từ bóng tối để bảo vệ thế giới khỏi những thế lực ác quỷ.",
                },
                {
                    id: 7,
                    avatar: new URL("../../assets/images/bookImages/avatar7.jfif", import.meta.url).href,
                    title: "Thợ Săn Tử Thần",
                    views: "200,500",
                    votes: "920",
                    latestChapter: {
                        number: "102",
                        time: "10 phút trước",
                    },
                    secondLatestChapter: {
                        number: "101",
                        time: "1 giờ trước",
                    },
                    rating: "4.8",
                    tags: ["Hành động", "Giả tưởng"],
                    description: "Hành trình của một thợ săn đối đầu với những sinh vật tử thần trong thế giới bóng tối.",
                },
                {
                    id: 8,
                    avatar: new URL("../../assets/images/bookImages/avatar8.jfif", import.meta.url).href,
                    title: "Hoàng Tử Học Đường",
                    views: "150,320",
                    votes: "790",
                    latestChapter: {
                        number: "55",
                        time: "20 phút trước",
                    },
                    secondLatestChapter: {
                        number: "54",
                        time: "2 giờ trước",
                    },
                    rating: "4.5",
                    tags: ["Lãng mạn", "Học đường"],
                    description: "Một câu chuyện lãng mạn, nơi hoàng tử học đường tìm kiếm ý nghĩa của tình yêu và cuộc sống.",
                },
                {
                    id: 9,
                    avatar: new URL("../../assets/images/bookImages/avatar9.jfif", import.meta.url).href,
                    title: "Vị Thần Báo Thù",
                    views: "300,750",
                    votes: "1,120",
                    latestChapter: {
                        number: "88",
                        time: "30 phút trước",
                    },
                    secondLatestChapter: {
                        number: "87",
                        time: "4 giờ trước",
                    },
                    rating: "5",
                    tags: ["Huyền bí", "Báo thù"],
                    description: "Câu chuyện về một vị thần trở lại để trả thù những kẻ đã phản bội mình.",
                },
                {
                    id: 10,
                    avatar: new URL("../../assets/images/bookImages/avatar10.jfif", import.meta.url).href,
                    title: "Cuộc Sống Tái Sinh",
                    views: "275,300",
                    votes: "950",
                    latestChapter: {
                        number: "43",
                        time: "1 giờ trước",
                    },
                    secondLatestChapter: {
                        number: "42",
                        time: "6 giờ trước",
                    },
                    rating: "4.7",
                    tags: ["Tái sinh", "Phiêu lưu"],
                    description: "Một nhân vật tái sinh vào thế giới mới và phải tìm cách thích nghi với cuộc sống mới đầy nguy hiểm.",
                },
                {
                    id: 11,
                    avatar: new URL("../../assets/images/bookImages/avatar11.jfif", import.meta.url).href,
                    title: "Kẻ Thống Trị Bóng Đêm",
                    views: "220,800",
                    votes: "880",
                    latestChapter: {
                        number: "60",
                        time: "50 phút trước",
                    },
                    secondLatestChapter: {
                        number: "59",
                        time: "3 giờ trước",
                    },
                    rating: "4.9",
                    tags: ["Kỳ ảo", "Thống trị"],
                    description: "Một chiến binh cổ đại thức tỉnh để thống trị thế giới bóng tối và bảo vệ bí mật của mình.",
                },
                {
                    id: 12,
                    avatar: new URL("../../assets/images/bookImages/avatar12.jfif", import.meta.url).href,
                    title: "Ký Ức Bất Tử",
                    views: "198,600",
                    votes: "870",
                    latestChapter: {
                        number: "74",
                        time: "1 giờ trước",
                    },
                    secondLatestChapter: {
                        number: "73",
                        time: "5 giờ trước",
                    },
                    rating: "4.6",
                    tags: ["Siêu nhiên", "Ký ức"],
                    description: "Nhân vật chính bị ám ảnh bởi những ký ức bất tử và không thể thoát khỏi vòng xoáy của số phận.",
                },
            ],

            ratingBooks: [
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
        storeBook(book) {
            this.$store.commit("setCurrentBook", book); // Lưu object book vào Vuex
        },

        calculateTotalPages(rowsPerPage, numberOfItems) {
            return Math.ceil(this.books.length / (rowsPerPage * numberOfItems));
        },

        paginatedList(currentPage, rowsPerPage, numberOfItems) {
            const start = (currentPage - 1) * rowsPerPage * numberOfItems;
            const end = start + rowsPerPage * numberOfItems;
            return this.books.slice(start, end);
        },

        paginatedBooks(num, currentPage) {
            // console.log(num);
            const start = (currentPage - 1) * num; // Correct calculation
            const end = start + num;
            // console.log({ start, end, books: this.books });
            return this.books.slice(start, end);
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
    mounted() {
        setInterval(() => {
            this.nextSlide();
        }, 5000);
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

            <!-- Recent Update Story Card -->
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
                        <!-- BookCard -->
                        <router-link
                            v-for="book in paginatedBooks(this.numberOfItemsInRecLst, this.curPageOfRecLst)"
                            :key="book.id"
                            :to="{ name: 'ReviewPage', params: { bookID: book.id } }"
                            @click.native="storeBook(book)"
                            class="block"
                        >
                            <YStoryCard :book="book" />
                        </router-link>
                    </div>
                </div>

                <PagePagination :currentPage="this.curPageOfRecLst" :totalPages="this.totalPagesOfRecLst" @previousPage="previousPage('recList')" @nextPage="nextPage('recList')" />
            </section>

            <!-- Recommend Story Card -->
            <div class="max-sm:hidden">
                <div class="px-5 pb-2">
                    <h2 class="text-2xl mb-2 text-left font-semibold">Truyện Đề Xuất</h2>
                    <div class="flex items-center">
                        <span class="text-blue-700 font-bold">TẤT CẢ</span>
                        <hr class="flex-grow border-t border-gray-600 ml-4" />
                    </div>
                </div>

                <!-- List of Stories -->
                <div class="grid grid-cols-1 xl:grid-cols-2 gap-6 px-4">
                    <XStoryCard v-for="book in paginatedBooks(this.numberOfItemsInRecomLst, this.curPageOfRecomLst)" :key="book.id" :book="book" />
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
                        <li v-for="(book, index) in ratingBooks.slice(0, 9)" :key="index" class="flex flex-row justify-start items-center py-2 border-b border-gray-200">
                            <!-- Số thứ tự -->
                            <div class="pl-2 text-lg font-bold text-orange-500">{{ index + 1 }}</div>

                            <!-- Bọc router-link trong một div flex-grow -->
                            <div class="mx-2 flex overflow-hidden">
                                <router-link
                                    :to="{ name: 'ReviewPage', params: { bookID: book.id } }"
                                    @click.native="storeBook(book)"
                                    class="block overflow-hidden overflow-ellipsis whitespace-nowrap"
                                >
                                    <h3 class="font-semibold text-gray-600">{{ book.title }}</h3>
                                </router-link>
                            </div>

                            <!-- Số lượt xem -->
                            <div class="text-gray-600 ml-auto">{{ book.views }}</div>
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
                        <li v-for="(book, index) in ratingBooks.slice(0, 9)" :key="index" class="flex items-center py-2 border-b border-gray-200">
                            <div class="pl-2 text-lg font-bold text-orange-500">{{ index + 1 }}</div>

                            <div class="mx-2 flex overflow-hidden overflow-ellipsis cursor-pointer">
                                <router-link
                                    class="block whitespace-nowrap"
                                    :to="{ name: 'ReviewPage', params: { bookID: book.id } }"
                                    @click.native="storeBook(book)"
                                >
                                    <h3 class="ml-4 font-semibold text-gray-600">{{ book.title }}</h3>
                                </router-link>
                            </div>

                            <div class="text-gray-600 ml-auto">{{ book.views }}</div>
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
</style>
