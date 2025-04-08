<script>
import XStoryCard from "../../components/storycard/XStoryCard.vue";
import HistoryCard from "../../components/storycard/HistoryCard.vue";
import PagePagination from "../../components/PagePagination.vue";
export default {
    components: {
        XStoryCard,
        HistoryCard,
        PagePagination,
    },

    data() {
        return {
            books: [
                {
                    id: 1,
                    avatar: new URL(
                        "../../assets/images/bookImages/avatar1.jfif",
                        import.meta.url
                    ).href,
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
                    description:
                        "Nano Machine là một trong những webtoon đang làm mưa làm gió trong làng truyện tranh Hàn Quốc, đặc biệt là đối với fan của thể loại võ hiệp. Với cốt truyện độc đáo, pha trộn giữa công nghệ hiện đại và võ thuật cổ truyền, Nano Machine nhanh chóng thu hút lượng độc giả lớn ngay từ những chương đầu tiên.",
                },
                {
                    id: 2,
                    avatar: new URL(
                        "../../assets/images/bookImages/avatar2.jfif",
                        import.meta.url
                    ).href,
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
                    description:
                        "(Nano Machine) Tân binh mới trong làng truyện tranh Võ hiệp Hàn Quốc...",
                    rating: "5",
                    tags: ["Manhwa", "Học đường"],
                },

                {
                    id: 3,
                    avatar: new URL(
                        "../../assets/images/bookImages/avatar3.jfif",
                        import.meta.url
                    ).href,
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
                    description:
                        "(Nano Machine) Tân binh mới trong làng truyện tranh Võ hiệp Hàn Quốc...",
                    rating: "5",
                    tags: ["Hành động", "Hài hước"],
                },
                {
                    id: 4,
                    avatar: new URL(
                        "../../assets/images/bookImages/avatar4.jfif",
                        import.meta.url
                    ).href,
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
                    description:
                        "(Nano Machine) Tân binh mới trong làng truyện tranh Võ hiệp Hàn Quốc...",
                    rating: "5",
                    tags: ["Võ thuật", "Phiêu lưu"],
                },
                {
                    id: 5,
                    avatar: new URL(
                        "../../assets/images/bookImages/avatar5.jfif",
                        import.meta.url
                    ).href,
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
                    description:
                        "(Nano Machine) Tân binh mới trong làng truyện tranh Võ hiệp Hàn Quốc...",
                    rating: "5",
                    tags: ["Drama", "Huyền bí"],
                },
                {
                    id: 6,
                    avatar: new URL(
                        "../../assets/images/bookImages/avatar6.jfif",
                        import.meta.url
                    ).href,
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
                    description:
                        "(Nano Machine) Tân binh mới trong làng truyện tranh Võ hiệp Hàn Quốc...",
                    rating: "5",
                    tags: ["Tái sinh", "Vua chúa"],
                },
                {
                    id: 7,
                    avatar: new URL(
                        "../../assets/images/bookImages/avatar7.jfif",
                        import.meta.url
                    ).href,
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
                    description:
                        "Câu chuyện về người thợ săn tiêu diệt những sinh vật bóng tối...",
                    rating: "4.8",
                    tags: ["Hành động", "Giả tưởng"],
                },
                {
                    id: 8,
                    avatar: new URL(
                        "../../assets/images/bookImages/avatar8.jfif",
                        import.meta.url
                    ).href,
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
                    description:
                        "Câu chuyện lãng mạn xoay quanh hoàng tử và cuộc sống học đường...",
                    rating: "4.5",
                    tags: ["Lãng mạn", "Học đường"],
                },
                {
                    id: 9,
                    avatar: new URL(
                        "../../assets/images/bookImages/avatar9.jfif",
                        import.meta.url
                    ).href,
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
                    description:
                        "Truyện về một vị thần trở về báo thù sau khi bị phản bội...",
                    rating: "5",
                    tags: ["Huyền bí", "Báo thù"],
                },
                {
                    id: 10,
                    avatar: new URL(
                        "../../assets/images/bookImages/avatar10.jfif",
                        import.meta.url
                    ).href,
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
                    description:
                        "Nhân vật chính tái sinh vào một thế giới khác với ký ức về kiếp trước...",
                    rating: "4.7",
                    tags: ["Tái sinh", "Phiêu lưu"],
                },
                {
                    id: 11,
                    avatar: new URL(
                        "../../assets/images/bookImages/avatar11.jfif",
                        import.meta.url
                    ).href,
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
                    description:
                        "Một chiến binh cổ đại thức tỉnh để thống trị thế giới bóng tối...",
                    rating: "4.9",
                    tags: ["Kỳ ảo", "Thống trị"],
                },
                {
                    id: 12,
                    avatar: new URL(
                        "../../assets/images/bookImages/avatar12.jfif",
                        import.meta.url
                    ).href,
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
                    description:
                        "Nhân vật chính không thể chết và bị ám ảnh bởi những ký ức cũ...",
                    rating: "4.6",
                    tags: ["Siêu nhiên", "Ký ức"],
                },
            ],

            chapters: [
                { id: 1, number: "Chương 101", time: "13 phút trước" },
                { id: 2, number: "Chương 100", time: "13 phút trước" },
                { id: 3, number: "Chương 99", time: "13 phút trước" },
                { id: 4, number: "Chương 98", time: "14 phút trước" },
                { id: 5, number: "Chương 97", time: "14 phút trước" },
                { id: 6, number: "Chương 96", time: "14 phút trước" },
                { id: 7, number: "Chương 95", time: "14 phút trước" },
                { id: 8, number: "Chương 94", time: "14 phút trước" },
                { id: 9, number: "Chương 93", time: "14 phút trước" },
                { id: 10, number: "Chương 92", time: "14 phút trước" },
                { id: 11, number: "Chương 91", time: "14 phút trước" },
                { id: 12, number: "Chương 90", time: "14 phút trước" },
                // Add more chapter entries as needed
            ],

            stories: [
                {
                    title: "Thần Sấm Trở Lại",
                    image: new URL(
                        "../../assets/images/ranking/top1.png",
                        import.meta.url
                    ).href,
                    longTitle: false,
                },
                {
                    title: "Nơi Cuối Con Đường",
                    image: new URL(
                        "../../assets/images/ranking/top2.png",
                        import.meta.url
                    ).href,
                    longTitle: false,
                },
                {
                    title: "Cuộc Đời Kỳ Diệu của Cậu Bé Bé Bỏng",
                    image: new URL(
                        "../../assets/images/ranking/top3s.png",
                        import.meta.url
                    ).href,
                    longTitle: true,
                },
                {
                    title: "Hồi Sinh",
                    image: new URL(
                        "../../assets/images/ranking/top4.png",
                        import.meta.url
                    ).href,
                    longTitle: false,
                },
                {
                    title: "Bí Mật Thành Cổ",
                    image: new URL(
                        "../../assets/images/ranking/top5.png",
                        import.meta.url
                    ).href,
                    longTitle: false,
                },
                {
                    title: "Người Bạn Khác Giới",
                    image: new URL(
                        "../../assets/images/ranking/top6.png",
                        import.meta.url
                    ).href,
                    longTitle: false,
                },
                {
                    title: "Ký Ức Về Mùa Hè Năm Ấy",
                    image: new URL(
                        "../../assets/images/ranking/top7.png",
                        import.meta.url
                    ).href,
                    longTitle: false,
                },
                {
                    title: "Thành Phố Dưới Biển Sâu",
                    image: new URL(
                        "../../assets/images/ranking/top8.png",
                        import.meta.url
                    ).href,
                    longTitle: false,
                },
                {
                    title: "Hành Trình Của Người Hùng Nhỏ B",
                    image: new URL(
                        "../../assets/images/ranking/top9.png",
                        import.meta.url
                    ).href,
                    longTitle: true,
                },
            ],

            comments: [
                {
                    username: "Hàm Ngư",
                    avatar: "https://via.placeholder.com/50",
                    timestamp: "2 năm trước",
                    text: "sau khi tham khảo sách Tiền cổ *** và sách lịch sử vương quốc đàng ngoài và một số tài liệu khác trên mạng...",
                    likes: 113,
                    replies: 12,
                },
                {
                    username: "Nguyễn Văn A",
                    avatar: "https://via.placeholder.com/50",
                    timestamp: "1 năm trước",
                    text: "Theo lịch sử và những tài liệu cổ, tiền tệ thời đó được quy định rất khác so với bây giờ...",
                    likes: 45,
                    replies: 7,
                },
                {
                    username: "Trần Bảo",
                    avatar: "https://via.placeholder.com/50",
                    timestamp: "3 tháng trước",
                    text: "Những quy định về tiền tệ thời xưa luôn là chủ đề thú vị để nghiên cứu...",
                    likes: 67,
                    replies: 5,
                },
                {
                    username: "Lê Huy",
                    avatar: "https://via.placeholder.com/50",
                    timestamp: "6 tháng trước",
                    text: "Thời đó, việc đổi từ tiền đồng sang tiền bạc có nhiều biến động theo các triều đại...",
                    likes: 29,
                    replies: 3,
                },
            ],
            images: [
                "https://r4.wallpaperflare.com/wallpaper/1000/269/216/naruto-shippuuden-masashi-kishimoto-uzumaki-naruto-haruno-sakura-wallpaper-66cff36f670b3d59d36c1341853565ad.jpg",
                "https://r4.wallpaperflare.com/wallpaper/337/871/597/naruto-shippuuden-anime-uzumaki-naruto-uchiha-sasuke-wallpaper-db96bc1db3214f591524cb392d6c0c70.jpg",
                "https://r4.wallpaperflare.com/wallpaper/590/506/446/dragon-ball-son-goku-ultra-instict-multiple-display-wallpaper-e1b47abae09e9572a0f2c344deae50bd.jpg",
                // new URL("../assets/images/slide/demo1.jfif", import.meta.url).href,
                // new URL("../assets/images/slide/demo2.jfif", import.meta.url).href,
                // new URL("../assets/images/slide/demo3.jfif", import.meta.url).href,
            ],

            currentIndex: 0,

            selectedTop: "top-de-cu", // Default filter
        };
    },

    computed: {
        // filteredBooks() {
        //     return this.books.filter((book) => book.type === this.currentTop);
        // },

        selectedTopName() {
            switch (this.selectedTop) {
                case "top-de-cu":
                    return "ĐỀ CỬ";
                case "top-luot-doc":
                    return "LƯỢT ĐỌC";
                case "top-luot-yeu-thich":
                    return "YÊU THÍCH";
                case "top-theo-doi":
                    return "THEO DÕI";
                default:
                    return "ĐỀ CỬ";
            }
        },

        routeBasedTitle() {
            // Dựa trên URL để xác định tiêu đề phù hợp
            const path = this.$route.path;

            if (path.includes("/rating/luot-doc")) {
                return "LƯỢT ĐỌC";
            } else if (path.includes("/rating/yeu-thich")) {
                return "YÊU THÍCH";
            } else if (path.includes("/rating/de-cu")) {
                return "ĐỀ CỬ";
            } else if (path.includes("/rating/theo-doi")) {
                return "THEO DÕI";
            }
            return ""; // Mặc định nếu không khớp với route nào
        },
    },

    methods: {
        setCurrentIndex(index) {
            this.currentIndex = index;
        },
        nextSlide() {
            this.currentIndex = (this.currentIndex + 1) % this.images.length;
        },
        prevSlide() {
            this.currentIndex =
                (this.currentIndex - 1 + this.images.length) % this.images.length;
        },

        filterBooks(top) {
            this.selectedTop = top;
        },
    },
};
</script>

<template>
    <div class="background-img text-gray-800 p-2 sm:p-8 min-h-screen">
        <!-- Carousel -->
        <div class="w-full max-w-7xl mx-auto py-1 mt-20">
            <!-- Carousel container -->
            <div id="carousel" class="relative w-full overflow-hidden rounded-lg shadow-lg">
                <!-- Carousel items -->
                <div class="carousel-images flex transition-transform duration-700"
                    :style="{ transform: `translateX(-${currentIndex * 100}%)` }">
                    <div v-for="(image, index) in images" :key="index" class="w-full flex-shrink-0">
                        <img :src="image" class="w-full object-cover h-64 md:h-80" alt="Carousel Image" />
                    </div>
                </div>

                <!-- Pagination dots -->
                <div class="absolute bottom-2 left-1/2 transform -translate-x-1/2 flex space-x-2">
                    <button v-for="(image, index) in images" :key="index" class="w-3 h-3 rounded-full bg-gray-300"
                        :class="{ 'bg-gray-600': currentIndex === index }" @click="setCurrentIndex(index)"></button>
                </div>

                <!-- Navigation controls -->
                <button class="absolute top-1/2 left-0 transform -translate-y-1/2 bg-gray-100 p-2 rounded-full"
                    @click="prevSlide">
                    <span class="sr-only">Previous</span>
                    <svg class="h-5 w-5 text-gray-800" fill="none" xmlns="http://www.w3.org/2000/svg"
                        viewBox="0 0 24 24" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7" />
                    </svg>
                </button>
                <button class="absolute top-1/2 right-0 transform -translate-y-1/2 bg-gray-100 p-2 rounded-full"
                    @click="nextSlide">
                    <span class="sr-only">Next</span>
                    <svg class="h-5 w-5 text-gray-800" fill="none" xmlns="http://www.w3.org/2000/svg"
                        viewBox="0 0 24 24" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7" />
                    </svg>
                </button>
            </div>
        </div>

        <!-- Header Section -->
        <div class="mt-2 flex flex-col lg:flex-row lg:mx-8 gap-4">
            <!-- History Section -->
            <div
                class="lg:w-9/12 h-full items-start px-2 sm:px-4 md:px-8 py-4 bg-white rounded-lg border-2 border-black">
                <div class="flex flex-col sm:flex-row items-center justify-between mb-4">
                    <div class="">
                        <h2 class="text-2xl font-bold red-custom">
                            TRUYỆN BẠN ĐÃ ĐỌC {{ routeBasedTitle }}
                        </h2>
                    </div>
                    <!-- Bộ lọc -->
                    <div class="flex gap-2 max-sm:mt-2">
                        <!-- <span class="max-sm:hidden mt-1 font-semibold">Sắp xếp:</span> -->
                        <button
                            class="bg-yellow-400 hover:bg-yellow-500 text-black py-1 px-4 rounded shadow border border-black">
                            Gần đây nhất
                        </button>
                        <button
                            class="bg-yellow-400 hover:bg-yellow-500 text-black py-1 px-4 rounded shadow border border-black">
                            Đọc lâu nhất
                        </button>
                    </div>
                </div>

                <div class="grid container max-sm:grid-cols-2 gap-2">
                    <HistoryCard v-for="(book, index) in books" :key="book.id" :book="book" :rank="index + 1" />
                </div>
                <!-- <router-view :books="books" /> -->

                <PagePagination :currentPage="1" :totalPages="10" @previousPage="previousPage('recList')"
                    @nextPage="nextPage('recList')" />
            </div>

            <div class="max-sm:hidden lg:w-3/12">
                <!-- RecommendedStories -->
                <div class="mb-4 p-4 bg-white rounded-lg border border-gray-700">
                    <h2 class="text-xl font-fbold text-blue-600">
                        Truyện bạn có thể thích
                    </h2>

                    <hr class="border-t-2 border-gray-300 my-2" />

                    <div v-for="(story, index) in stories" :key="index" class="flex gap-3 py-2 border-b">
                        <img :src="story.image" :alt="story.title" loading="lazy"
                            class="object-contain shrink-0 aspect-[1.09] w-[47px]" />
                        <div class="self-start mt-2 text-lg overflow-hidden overflow-ellipsis whitespace-nowrap" :class="{
                            'flex-auto': story.longTitle,
                            'basis-auto': !story.longTitle,
                        }">
                            {{ story.title }}
                        </div>
                    </div>
                </div>

                <!-- Top Selection -->
                <div class="h-min p-4 bg-white rounded-lg border border-gray-700">
                    <!-- Top đề cử -->
                    <router-link to="/rating/de-cu" class="flex items-center mb-4 cursor-pointer"
                        :class="{ 'red-custom': $route.path === '/rating/de-cu' }"
                        @click.native="filterBooks('top-de-cu')">
                        <!-- <div class="w-6 h-6 mr-3" :class="{ 'red-custom': $route.path === '/rating/de-cu', 'text-gray-500': $route.path !== '/rating/de-cu' }">
                        <i class="fas fa-thumbs-up"></i>
                    </div> -->

                        <img src="../../assets/images/ranking/recommend.png" alt="" class="w-8 h-8 mr-2" />

                        <span class="font-medium">Top đề cử</span>
                    </router-link>
                    <hr class="border-gray-300" />

                    <!-- Top lượt đọc -->
                    <router-link to="/rating/luot-doc" class="flex items-center my-4 cursor-pointer"
                        :class="{ 'red-custom': $route.path === '/rating/luot-doc' }"
                        @click.native="filterBooks('top-luot-doc')">
                        <!-- <div class="w-6 h-6 mr-3" :class="{ 'red-custom': $route.path === '/rating/luot-doc', 'text-gray-500': $route.path !== '/rating/luot-doc' }">
                        <i class="fas fa-eye"></i>
                    </div> -->
                        <img src="../../assets/images/ranking/top-view.png" alt="" class="w-8 h-8 mr-2" />

                        <span class="font-medium">Top lượt đọc</span>
                    </router-link>
                    <hr class="border-gray-300" />

                    <!-- Top lượt yêu thích -->
                    <router-link to="/rating/yeu-thich" class="flex items-center my-4 cursor-pointer"
                        :class="{ 'red-custom': $route.path === '/rating/yeu-thich' }"
                        @click.native="filterBooks('top-yeu-thich')">
                        <!-- <div class="w-6 h-6 mr-3" :class="{ 'red-custom': $route.path === '/rating/yeu-thich', 'text-gray-500': $route.path !== '/rating/yeu-thich' }">
                        <i class="fas fa-heart"></i>
                    </div> -->
                        <img src="../../assets/images/ranking/top-like.png" alt="" class="w-8 h-8 mr-2" />

                        <span class="font-medium">Top lượt yêu thích</span>
                    </router-link>
                    <hr class="border-gray-300" />

                    <!-- Top theo dõi -->
                    <router-link to="/rating/theo-doi" class="flex items-center mt-4 cursor-pointer"
                        :class="{ 'red-custom': $route.path === '/rating/theo-doi' }"
                        @click.native="filterBooks('top-theo-doi')">
                        <!-- <div class="w-6 h-6 mr-3" :class="{ 'red-custom': $route.path === '/rating/theo-doi', 'text-gray-500': $route.path !== '/rating/theo-doi' }">
                        <i class="fas fa-users"></i>
                    </div> -->
                        <img src="../../assets/images/ranking/top-follow.png" alt="" class="w-8 h-8 mr-2" />

                        <span class="font-medium">Top theo dõi</span>
                    </router-link>
                </div>
            </div>
        </div>
    </div>
</template>

<style scoped>
/* Custom styles for further customization if needed */
.color-custom {
    background-color: #f6b93b;
}

.color-custom:hover {
    background-color: rgb(238, 162, 54);
}

.red-custom {
    color: #c66264;
}

.background-img {
    background-image: url("../../assets/images/bg-1.png");
    background-size: cover;
    background-position: center;
}

@media screen and (min-width: 450px) and (max-width: 640px) {
    .container {
        display: grid;
        grid-template-columns: repeat(3, 1fr);
        gap: 1px;
    }
}
</style>
