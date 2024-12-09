<script>
import PagePagination from "../../components/PagePagination.vue";

export default {
    components: {
        PagePagination,
    },
    data() {
        return {
            chapters: [
                { id: 1, number: "Chương 101", time: "13 phút trước", name: "Chinh Phục Vương Triều Kiếm" },
                { id: 2, number: "Chương 100", time: "13 phút trước", name: "Sức Mạnh Của Kẻ Sống Sót" },
                { id: 3, number: "Chương 99", time: "13 phút trước", name: "Kiếm Sĩ Đơn Độc" },
                { id: 4, number: "Chương 98", time: "14 phút trước", name: "Kẻ Sống Sót: Đường Tới Vương Quốc Kiếm" },
                { id: 5, number: "Chương 97", time: "14 phút trước", name: "Đoạt Vương Quyền, Cầm Kiếm" },
                { id: 6, number: "Chương 96", time: "14 phút trước", name: "Kiếm Và Máu: Đế Chế Hồi Sinh" },
                { id: 7, number: "Chương 95", time: "15 phút trước", name: "Hành Trình Của Kẻ Sống Sót" },
                { id: 8, number: "Chương 94", time: "15 phút trước", name: "Vương Quyền Kiếm Sĩ" },
                { id: 9, number: "Chương 93", time: "16 phút trước", name: "Lãnh Địa Của Kẻ Sống Sót" },
                { id: 10, number: "Chương 92", time: "17 phút trước", name: "Kiếm Thần: Sự Trở Lại Của Kẻ Sống Sót" },
                { id: 11, number: "Chương 91", time: "17 phút trước", name: "Hồi Sinh Của Vị Vua Kiếm" },
                { id: 12, number: "Chương 90", time: "17 phút trước", name: "Trận chiến không hồi kết" },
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

            tags: ["Action", "Adventure", "Comedy", "Drama"],

            stories: [
                {
                    title: "Thần Sấm Trở Lại",
                    image: "https://cdn.builder.io/api/v1/image/assets/05477b1cdeec425aa2978d291c0d13fd/ae8944e78a44581c688071cdd0825f7066bfae602baca028ddbd9e4aeb822fd0?apiKey=05477b1cdeec425aa2978d291c0d13fd&",
                    longTitle: false,
                },
                {
                    title: "Nơi Cuối Con Đường",
                    image: "https://cdn.builder.io/api/v1/image/assets/05477b1cdeec425aa2978d291c0d13fd/8fc6ddc97ba0499c5ae564e545b7a4fbdf606c515aadd362e27cc15bfaf700bc?apiKey=05477b1cdeec425aa2978d291c0d13fd&",
                    longTitle: false,
                },
                {
                    title: "Cuộc Đời Kỳ Diệu của Cậu Bé Bé Bỏng",
                    image: "https://cdn.builder.io/api/v1/image/assets/05477b1cdeec425aa2978d291c0d13fd/fc44ced4b963deef5a558e2aaaa0854b14d8b543865c276d8630630e3efbd9ca?apiKey=05477b1cdeec425aa2978d291c0d13fd&",
                    longTitle: true,
                },
                {
                    title: "Hồi Sinh",
                    image: "https://cdn.builder.io/api/v1/image/assets/05477b1cdeec425aa2978d291c0d13fd/0d210be9f7097446bc348c8ec55bd6e6ed1479c60911e02f9a05a36a7ae53f61?apiKey=05477b1cdeec425aa2978d291c0d13fd&",
                    longTitle: false,
                },
                {
                    title: "Bí Mật Thành Cổ",
                    image: "https://cdn.builder.io/api/v1/image/assets/05477b1cdeec425aa2978d291c0d13fd/3bacde928e992fa3529e29826513e4e650253ea1b9ca41d0d206e46365ae6c45?apiKey=05477b1cdeec425aa2978d291c0d13fd&",
                    longTitle: false,
                },
                {
                    title: "Người Bạn Khác Giới",
                    image: "https://cdn.builder.io/api/v1/image/assets/05477b1cdeec425aa2978d291c0d13fd/ea7d562fb603347ac85a31b51facfaa3631bc01291ac7484efbc12e4a1dc9609?apiKey=05477b1cdeec425aa2978d291c0d13fd&",
                    longTitle: false,
                },
                {
                    title: "Ký Ức Về Mùa Hè Năm Ấy",
                    image: "https://cdn.builder.io/api/v1/image/assets/05477b1cdeec425aa2978d291c0d13fd/058d1211db18eb38740996324539d8d7de7114005210382e2cec02101255c273?apiKey=05477b1cdeec425aa2978d291c0d13fd&",
                    longTitle: false,
                },
                {
                    title: "Thành Phố Dưới Biển Sâu",
                    image: "https://cdn.builder.io/api/v1/image/assets/05477b1cdeec425aa2978d291c0d13fd/46211256be4c478559531ca166228722db0c9e67977912dd47b116f219ed03d5?apiKey=05477b1cdeec425aa2978d291c0d13fd&",
                    longTitle: false,
                },
                {
                    title: "Hành Trình Của Người Hùng Nhỏ B",
                    image: "https://cdn.builder.io/api/v1/image/assets/05477b1cdeec425aa2978d291c0d13fd/888a52577d02f487b3be57a9192271b630153585d66a230b98eb2651190e7612?apiKey=05477b1cdeec425aa2978d291c0d13fd&",
                    longTitle: true,
                },
            ],
        };
    },

    computed: {
        bookID() {
            return this.$route.params.bookID; // Truyền tham số 'book' từ route.params
        },
    },
};
</script>

<template>
    <div class="background-img text-gray-800 px-20 py-10 min-h-screen">
        <!-- Header Section -->
        <div class="mt-16 flex h-full items-start p-8 bg-white rounded-lg shadow-lg">
            <!-- Book Cover -->
            <div class="w-1/4">
                <img src="../../assets/images/bookImages/avatar1.jfif" alt="Book Cover" class="w-full rounded-xl shadow-md transition-transform hover:scale-105" />
            </div>
            <!-- Book Information -->
            <div class="ml-8 w-2/4">
                <h1 class="text-3xl font-bold text-blue-600">Kẻ sống sót vua kiếm</h1>

                <!-- Tags -->
                <div class="text-sm my-3 flex">
                    <span v-for="tag in tags" :key="tag" class="px-2 py-1 bg-gray-200 rounded-full mr-1">
                        <i class="fas fa-tag pr-1"></i>
                        <span>{{ tag }}</span>
                    </span>
                </div>
                <p class="mt-6 text-gray-600 leading-relaxed">
                    "Nano Machine là một trong những webtoon đang làm mưa làm gió trong làng truyện tranh Hàn Quốc, đặc biệt là đối với fan của thể loại võ hiệp. Với cốt truyện độc đáo, pha trộn giữa
                    công nghệ hiện đại và võ thuật cổ truyền, Nano Machine nhanh chóng thu hút lượng độc giả lớn ngay từ những chương đầu tiên.",
                </p>
                <div class="mt-6">
                    <h2 class="text-lg font-semibold text-blue-600">Thông Tin</h2>
                    <p class="mt-2"><strong class="text-gray-800">Tên khác:</strong> Be The Actor</p>
                    <p><strong class="text-gray-800">Tác giả:</strong> Gogwang, Kim Haema</p>
                    <p><strong class="text-gray-800">Trạng thái:</strong> Đang Thực Hiện</p>
                </div>
            </div>

            <!-- Control Center -->
            <div class="w-1/4 flex flex-col items-center gap-4 ml-auto">
                <!-- Main Content Container -->
                <div class="w-5/6 gap-4 bg-gray-50 py-6 px-3 rounded-lg shadow-md text-black max-w-md">
                    <!-- Stats Section -->
                    <div class="flex gap-4 justify-center">
                        <!-- Stat Item -->
                        <div class="w-14 flex flex-col h-16 shadow-inner items-center justify-center p-4 stat-bg rounded-md">
                            <i class="fas fa-star text-xl"></i>
                            <span class="mt-1 text-sm">31</span>
                        </div>
                        <!-- Stat Item -->
                        <div class="flex flex-col w-40 h-16 shadow-inner items-center justify-center p-4 stat-bg rounded-md">
                            <i class="fas fa-eye text-xl"></i>
                            <span class="mt-1 text-sm">431,767</span>
                        </div>
                        <!-- Stat Item -->
                        <div class="w-14 flex flex-col h-16 shadow-inner items-center justify-center p-4 stat-bg rounded-md">
                            <i class="fas fa-user text-xl"></i>
                            <span class="mt-1 text-sm">2,081</span>
                        </div>
                    </div>

                    <!-- Rating Section -->
                    <div class="flex items-center gap-2 justify-center mt-4">
                        <div class="flex">
                            <i class="fas fa-star text-yellow-400 text-xl"></i>
                            <i class="fas fa-star text-yellow-400 text-xl"></i>
                            <i class="fas fa-star text-yellow-400 text-xl"></i>
                            <i class="fas fa-star text-yellow-400 text-xl"></i>
                            <i class="fas fa-star text-gray-400 text-xl"></i>
                        </div>
                        <span class="ml-2 text-sm">5/5</span>
                    </div>

                    <!-- Action Buttons Container -->
                    <div class="flex flex-col gap-2 w-full mt-4">
                        <!-- Action Buttons -->
                        <div class="flex gap-2 w-full">
                            <button class="flex-1 flex items-center justify-center gap-2 px-1 py-2 bg-heart text-white rounded-md transition">
                                <i class="fas fa-heart text-white"></i>
                                <span>Theo Dõi</span>
                            </button>
                            <button class="flex-1 flex items-center justify-center gap-2 px-1 py-2 bg-blue-500 text-white rounded-md hover:bg-blue-600 transition">
                                <i class="fas fa-bell text-white"></i>
                                <span>Thông Báo</span>
                            </button>
                        </div>

                        <!-- Main Action Buttons -->
                        <div class="flex gap-2 w-full my-2">
                            <button class="flex-1 flex items-center justify-center gap-2 px-1 py-2 bg-orange-cus text-white rounded-md hover:bg-red-700 transition">
                                <span>Đọc từ đầu</span>
                            </button>
                            <button class="flex-1 flex items-center justify-center gap-2 px-1 py-2 bg-orange-cus text-white rounded-md hover:bg-blue-600 transition">
                                <span>Đọc mới nhất</span>
                            </button>
                        </div>

                        <!-- Comment button -->
                        <button class="flex-1 flex items-center justify-center gap-2 px-1 py-2 bg-green-600 text-white rounded-md hover:bg-green-700 transition">
                            <i class="fas fa-comment text-white"></i>
                            <span>Bình Luận</span>
                        </button>
                    </div>
                </div>

                <!-- Report Section -->
                <div class="mt-1 flex items-center gap-4 bg-gray-50 p-4 rounded-lg shadow-md text-black w-5/6 max-w-md">
                    <i class="fas fa-flag text-red-500"></i>
                    <!-- Report Icon -->
                    <p class="">Báo cáo truyện này</p>
                    <i class="fa-solid fa-arrow-right ml-auto"></i>
                </div>
            </div>
        </div>

        <!-- Chapter List -->
        <div class="flex flex-row gap-4">
            <div class="w-4/6 mt-5 px-8 py-4 bg-white rounded-xl border-2 border-slate-600">
                <h2 class="text-2xl font-bold text-blue-600 mb-4">DANH SÁCH CÁC CHƯƠNG</h2>

                <hr class="border-t-2 border-gray-300 my-4" />

                <div class="grid grid-cols-2 gap-4">
                    <div v-for="chapter in chapters" :key="chapter.id" class="bg-gray-100 p-4 rounded-lg shadow hover:bg-blue-50 transition-colors cursor-pointer">
                        <div class="flex flex-row">
                            <div class="w-max chap-text-color font-semibold text-lg whitespace-nowrap">{{ chapter.number }}</div>
                            <div class="text-black font-medium text-lg overflow-hidden overflow-ellipsis whitespace-nowrap">: {{ chapter.name }}</div>
                        </div>

                        <!-- <span class="chap-text-color font-semibold text-lg">{{ chapter.number }}: </span>
                        <span class="text-black font-medium text-lg overflow-hidden overflow-ellipsis">
                            {{ chapter.name }}
                        </span> -->

                        <p class="text-sm text-gray-500">{{ chapter.time }}</p>
                    </div>
                </div>

                <PagePagination :currentPage="1" :totalPages="20" @previousPage="previousPage('recomList')" @nextPage="nextPage('recomList')" />
            </div>

            <!-- RecommendedStories -->
            <div class="w-2/6 mt-5 px-8 py-4 bg-white rounded-xl border-2 border-slate-600">
                <h2 class="text-2xl font-bold text-blue-600 mb-4">Truyện bạn có thể thích</h2>

                <hr class="border-t-2 border-gray-300 my-4" />

                <div v-for="(story, index) in stories" :key="index" class="flex gap-3 py-2 border-b" :class="{ 'mt-6': index === 0 }">
                    <img :src="story.image" :alt="story.title" loading="lazy" class="object-contain shrink-0 aspect-[1.09] w-[47px]" />
                    <div class="self-start mt-2 text-xl overflow-hidden overflow-ellipsis whitespace-nowrap" :class="{ 'flex-auto': story.longTitle, 'basis-auto': !story.longTitle }">
                        {{ story.title }}
                    </div>
                </div>
            </div>
        </div>

        <!-- Comment -->
        <div class="mt-6 p-8 justify-center items-center bg-white rounded-lg border-2 border-black">
            <!-- Centered Div -->
            <h2 class="text-2xl font-bold text-blue-600 mb-6">Bình luận</h2>

            <div class="mb-6 flex items-center border border-gray-300 rounded-lg bg-gray-50 focus-within:ring-2 focus-within:ring-blue-500">
                <input type="text" placeholder="Hãy bình luận ý kiến của bạn..." class="flex-1 p-4 text-gray-900 bg-transparent border-none focus:outline-none" />
                <button class="w-16 p-3 m-4 text-white bg-blue-500 rounded-lg hover:bg-blue-600 focus:outline-none">Gửi</button>
            </div>

            <div class="space-y-6">
                <!-- Comment Section using v-for -->
                <div v-for="(comment, index) in comments" :key="index" class="flex items-start space-x-4 p-4 bg-gray-50 rounded-lg border border-gray-200">
                    <img :src="comment.avatar" alt="User Avatar" class="w-12 h-12 rounded-full" />
                    <div class="flex-1">
                        <div class="flex items-center justify-between">
                            <span class="font-semibold text-gray-800">{{ comment.username }}</span>
                            <span class="text-gray-500 text-sm">{{ comment.timestamp }}</span>
                        </div>
                        <p class="text-gray-700 mt-2">
                            {{ comment.text }}
                        </p>
                        <div class="flex items-center space-x-4 mt-4">
                            <button class="flex items-center text-gray-600 hover:text-blue-500">
                                <svg class="w-5 h-5 mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                                    <path
                                        stroke-linecap="round"
                                        stroke-linejoin="round"
                                        stroke-width="2"
                                        d="M14 9l-3 3m0 0l-3-3m3 3V4m0 16l3-3m-3 3l-3-3m0 0H4m16-7a9 9 0 11-18 0 9 9 0 0118 0z"
                                    ></path>
                                </svg>
                                {{ comment.likes }} Thích
                            </button>
                            <button class="flex items-center text-gray-600 hover:text-blue-500">
                                <svg class="w-5 h-5 mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 12h14M12 5l7 7-7 7"></path>
                                </svg>
                                {{ comment.replies }} Trả lời
                            </button>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<style scoped>
/* Custom styles for further customization if needed */
.bg-orange-cus {
    background-color: #f6b93b;
}

.bg-orange-cus:hover {
    background-color: rgb(238, 162, 54);
}

.background-img {
    background-image: url("../../assets/images/home-background.png");
    background-size: cover;
    background-position: center;
}

.stat-bg {
    background-color: #ececec;
}

.bg-heart {
    background-color: #e04f5f;
}

.bg-heart:hover {
    background-color: #d73d4f;
}

.chap-text-color {
    color: #f97316;
}
</style>
