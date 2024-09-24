<script>
export default {
    data() {
        return {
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
        };
    },
};
</script>

<template>
    <div class="bg-slate-100 text-gray-800 p-8 min-h-screen">
        <!-- Header Section -->
        <div class="mt-20 flex h-full items-start p-8 bg-white rounded-lg shadow-lg">
            <!-- Book Cover -->
            <div class="w-1/4">
                <img src="../../assets/images/bookImages/avatar1.jfif" alt="Book Cover" class="w-full rounded-xl shadow-md transition-transform hover:scale-105" />
            </div>
            <!-- Book Information -->
            <div class="ml-8 w-2/4">
                <h1 class="text-3xl font-bold text-blue-600">Sống Như Một Diễn Viên</h1>
                <div class="flex items-center mt-4 space-x-2 ">
                    <span class="bg-blue-100 text-blue-700 text-sm px-3 py-1 rounded-full">Drama</span>
                    <span class="bg-blue-100 text-blue-700 text-sm px-3 py-1 rounded-full">Hành Động</span>
                    <span class="bg-blue-100 text-blue-700 text-sm px-3 py-1 rounded-full">Huyền Bí</span>
                    <span class="bg-blue-100 text-blue-700 text-sm px-3 py-1 rounded-full">Manhwa</span>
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

            <!-- Action button -->
            <div class="w-1/4 flex flex-col items-center gap-4 ml-auto">
                <!-- Main Content Container -->
                <div class="w-5/6 gap-4 bg-gray-50 p-6 rounded-lg shadow-md text-black max-w-md">
                    <!-- Stats Section -->
                    <div class="flex gap-4 justify-center">
                        <!-- Stat Item -->
                        <div class="w-14 flex flex-col items-center justify-center p-4 bg-slate-200 rounded-md">
                            <i class="fas fa-star text-xl"></i>
                            <span class="mt-1 text-sm">31</span>
                        </div>
                        <!-- Stat Item -->
                        <div class="flex flex-col items-center justify-center p-4 bg-slate-200 rounded-md">
                            <i class="fas fa-eye text-xl"></i>
                            <span class="mt-1 text-sm">431,767</span>
                        </div>
                        <!-- Stat Item -->
                        <div class="w-14 flex flex-col items-center justify-center p-4 bg-slate-200 rounded-md">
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
                            <button class="flex-1 flex items-center justify-center gap-2 px-1 py-2 bg-red-500 text-white rounded-md hover:bg-red-700 transition">
                                <i class="fas fa-heart text-white"></i>
                                <span>Theo Dõi</span>
                            </button>
                            <button class="flex-1 flex items-center justify-center gap-2 px-1 py-2 bg-blue-500 text-white rounded-md hover:bg-blue-600 transition">
                                <i class="fas fa-bell text-white"></i>
                                <span>Thông Báo</span>
                            </button>
                        </div>

                        <!-- Main Action Buttons -->
                        <button class="mt-4 px-4 py-2 color-custom text-white rounded-md transition">Đọc mới nhất</button>
                        <button class="w-full px-4 py-2 color-custom text-white rounded-md transition">Đọc từ đầu</button>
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
        <div class="flex flex-row gap-2">
            <div class="w-4/6 mt-5 p-8 bg-white rounded-lg shadow-lg">
                <h2 class="text-2xl font-bold text-blue-600 mb-6">Danh Sách</h2>
                <div class="grid grid-cols-4 gap-4">
                    <div v-for="chapter in chapters" :key="chapter.id" class="bg-gray-100 p-4 rounded-lg shadow hover:bg-blue-50 transition-colors cursor-pointer">
                        <span class="text-blue-500 font-semibold text-lg">{{ chapter.number }}</span>
                        <span class="block text-gray-500 text-sm mt-1">{{ chapter.time }}</span>
                    </div>
                </div>
            </div>

            <div class="w-2/6 mt-5 p-8 bg-white rounded-lg shadow-lg">
                <h2 class="text-2xl font-bold text-blue-600 mb-6">Truyện bạn có thể thích</h2>
            </div>
        </div>

        <!-- Parent Container -->
        <div id="app" class="flex justify-center items-center min-h-screen bg-gray-100">
            <!-- Centered Div -->
            <div class="w-4/6 mt-5 p-8 bg-white rounded-lg shadow-lg">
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
</style>
