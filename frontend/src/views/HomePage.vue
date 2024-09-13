<script>
// import { ref } from "vue";
import Navbar from "../components/Navbar.vue";
import Header from "../components/Header.vue";
import Footer from "../components/Footer.vue";
import PagePagination from "../components/PagePagination.vue";

export default {
    components: {
        Navbar,
        Header,
        Footer,
        PagePagination,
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
                    avatar: new URL("../assets/images/bookImages/avatar1.jfif", import.meta.url).href,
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
                    avatar: new URL("../assets/images/bookImages/avatar2.jfif", import.meta.url).href,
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
                    avatar: new URL("../assets/images/bookImages/avatar3.jfif", import.meta.url).href,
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
                    avatar: new URL("../assets/images/bookImages/avatar4.jfif", import.meta.url).href,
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
                    avatar: new URL("../assets/images/bookImages/avatar5.jfif", import.meta.url).href,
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
                    avatar: new URL("../assets/images/bookImages/avatar6.jfif", import.meta.url).href,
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

            currentIndex: 0,
        };
    },
    methods: {
        setCurrentIndex(index) {
            this.currentIndex = index;
        },
        nextSlide() {
            this.currentIndex = (this.currentIndex + 1) % this.images.length;
        },
        prevSlide() {
            this.currentIndex = (this.currentIndex - 1 + this.images.length) % this.images.length;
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
    <div class="homepage min-h-screen flex flex-col relative">
        <!-- Navbar -->
        <Navbar />
        <!-- Header -->
        <Header />
        <!-- Card Body -->
        <div class="relative -mt-24 left-0 right-0 mx-5 transform bg-white bg-opacity-99 px-10 py-5 rounded-lg shadow-lg z-20 text-center">
            <!-- Carousel -->
            <div class="w-full max-w-6xl mx-auto py-1">
                <!-- Carousel text -->
                <div class="text-left mb-4">
                    <h2 class="text-xl font-bold">Hi, DUY NGUYEN! 🐺</h2>
                    <p class="text-gray-500">Sẵn sàng bước vào thế giới truyện chưa?</p>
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

            <!-- List các thẻ truyện -->
            <section class="main-content py-10">
                <div class="px-5 pb-2">
                    <h2 class="text-2xl mb-2 text-left font-semibold">Cập Nhật Gần Đây</h2>
                    <div class="flex items-center">
                        <span class="text-red-600 font-bold">TẤT CẢ</span>
                        <hr class="flex-grow border-t border-gray-600 ml-4" />
                    </div>
                </div>
                <div class="container mx-auto px-4">
                    <!-- Grid layout cho các thẻ truyện -->
                    <div class="grid grid-cols-1 md:grid-cols-6 gap-8">
                        <!-- BookCard -->
                        <div v-for="(book, index) in books" :key="index" class="bg-white p-2 rounded-lg shadow-2xl">
                            <!-- Avatar truyện -->
                            <img :src="book.avatar" alt="Book Avatar" class="w-full h-48 object-cover rounded-md mb-2" />

                            <!-- Thông tin mô tả truyện -->
                            <div class="text-left text-black text-sm font-semibold mb-2">{{ book.title }}</div>

                            <!-- Số lượt xem và số người bình chọn -->
                            <div class="flex items-center text-gray-400 text-sm mb-2">
                                <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 16 16" fill="currentColor" class="size-5 m-1">
                                    <path d="M8 9.5a1.5 1.5 0 1 0 0-3 1.5 1.5 0 0 0 0 3Z" />
                                    <path
                                        fill-rule="evenodd"
                                        d="M1.38 8.28a.87.87 0 0 1 0-.566 7.003 7.003 0 0 1 13.238.006.87.87 0 0 1 0 .566A7.003 7.003 0 0 1 1.379 8.28ZM11 8a3 3 0 1 1-6 0 3 3 0 0 1 6 0Z"
                                        clip-rule="evenodd"
                                    />
                                </svg>
                                <span class="mr-2">{{ book.views }}</span>

                                <span class="mx-2">|</span>

                                <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 16 16" fill="currentColor" class="size-5 m-1">
                                    <path
                                        d="M2 6.342a3.375 3.375 0 0 1 6-2.088 3.375 3.375 0 0 1 5.997 2.26c-.063 2.134-1.618 3.76-2.955 4.784a14.437 14.437 0 0 1-2.676 1.61c-.02.01-.038.017-.05.022l-.014.006-.004.002h-.002a.75.75 0 0 1-.592.001h-.002l-.004-.003-.015-.006a5.528 5.528 0 0 1-.232-.107 14.395 14.395 0 0 1-2.535-1.557C3.564 10.22 1.999 8.558 1.999 6.38L2 6.342Z"
                                    />
                                </svg>
                                <span>{{ book.votes }}</span>
                            </div>
                        </div>
                    </div>
                </div>

                <PagePagination />
            </section>

            <!--  -->
            <div class="">
                <!-- Header -->
                <div class="px-5 pb-2">
                    <h2 class="text-2xl mb-2 text-left font-semibold">Truyện Đề Xuất</h2>
                    <div class="flex items-center">
                        <span class="text-blue-700 font-bold">TẤT CẢ</span>
                        <hr class="flex-grow border-t border-gray-600 ml-4" />
                    </div>
                </div>

                <!-- List of Stories -->
                <div class="grid grid-cols-2 gap-4 px-4">
                    <div v-for="book in books" :key="book.id" class="border-1 rounded-lg flex shadow-xl">
                        <!-- Image -->
                        <img :src="book.avatar" alt="Book image" class="w-24 h-32 mr-4 rounded-l-lg" />

                        <!-- Info -->
                        <div class="flex-grow p-2">
                            <div class="flex">
                                <h3 class="text-left font-semibold text-lg">{{ book.title }}</h3>
                                <span class="ml-auto text-sm text-gray-400 flex items-center">
                                    <!-- Icon mắt và lượt xem -->
                                    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 16 16" fill="currentColor" class="w-5 h-5 m-1 pt-0.5">
                                        <path d="M8 9.5a1.5 1.5 0 1 0 0-3 1.5 1.5 0 0 0 0 3Z" />
                                        <path
                                            fill-rule="evenodd"
                                            d="M1.38 8.28a.87.87 0 0 1 0-.566 7.003 7.003 0 0 1 13.238.006.87.87 0 0 1 0 .566A7.003 7.003 0 0 1 1.379 8.28ZM11 8a3 3 0 1 1-6 0 3 3 0 0 1 6 0Z"
                                            clip-rule="evenodd"
                                        />
                                    </svg>
                                    <span class="mr-4">{{ book.views.toLocaleString() }}</span>

                                    <!-- Icon trái tim và bình chọn -->
                                    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 16 16" fill="currentColor" class="size-5 m-1">
                                        <path
                                            d="M2 6.342a3.375 3.375 0 0 1 6-2.088 3.375 3.375 0 0 1 5.997 2.26c-.063 2.134-1.618 3.76-2.955 4.784a14.437 14.437 0 0 1-2.676 1.61c-.02.01-.038.017-.05.022l-.014.006-.004.002h-.002a.75.75 0 0 1-.592.001h-.002l-.004-.003-.015-.006a5.528 5.528 0 0 1-.232-.107 14.395 14.395 0 0 1-2.535-1.557C3.564 10.22 1.999 8.558 1.999 6.38L2 6.342Z"
                                        />
                                    </svg>
                                    <span>{{ book.votes.toLocaleString() }}</span>
                                </span>
                            </div>
                            <div class="flex items-center mb-2">
                                <span class="text-sm">{{ book.latestChapter.number }} Chương</span>
                                <span class="text-sm ml-4 mr-1 my-0.5">{{ book.rating }}</span>
                                <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="currentColor" class="size-4 text-yellow-500 my-1 mr-auto">
                                    <path
                                        fill-rule="evenodd"
                                        d="M10.788 3.21c.448-1.077 1.976-1.077 2.424 0l2.082 5.006 5.404.434c1.164.093 1.636 1.545.749 2.305l-4.117 3.527 1.257 5.273c.271 1.136-.964 2.033-1.96 1.425L12 18.354 7.373 21.18c-.996.608-2.231-.29-1.96-1.425l1.257-5.273-4.117-3.527c-.887-.76-.415-2.212.749-2.305l5.404-.434 2.082-5.005Z"
                                        clip-rule="evenodd"
                                    />
                                </svg>
                            </div>

                            <div class="text-sm text-gray-400 mb-2 space-x-2">
                                <span v-for="tag in book.tags" :key="tag" class="px-2 py-1 bg-gray-700 rounded-full">{{ tag }}</span>
                            </div>
                            <p class="text-left text-sm text-gray-400">{{ book.description }}</p>
                            <a href="#" class="text-blue-600 mt-2 inline-block">ĐỌC TRUYỆN</a>
                        </div>
                    </div>
                </div>
                <PagePagination />
            </div>
        </div>

        <!-- Footer -->
        <Footer />
    </div>
</template>
<style scoped>
.homepage {
    background-color: #e7ebed;
}

.carousel-images img {
    max-height: 320px; /* Giới hạn chiều cao của ảnh trong carousel */
}
</style>
