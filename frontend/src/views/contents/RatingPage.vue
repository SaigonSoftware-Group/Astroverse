<script>
import XStoryCard from "../../components/storycard/XStoryCard.vue";

export default {
    components: {
        XStoryCard,
    },

    data() {
        return {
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
                    description:
                        "Nano Machine là một trong những webtoon đang làm mưa làm gió trong làng truyện tranh Hàn Quốc, đặc biệt là đối với fan của thể loại võ hiệp. Với cốt truyện độc đáo, pha trộn giữa công nghệ hiện đại và võ thuật cổ truyền, Nano Machine nhanh chóng thu hút lượng độc giả lớn ngay từ những chương đầu tiên.",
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
                    description: "(Nano Machine) Tân binh mới trong làng truyện tranh Võ hiệp Hàn Quốc...",
                    rating: "5",
                    tags: ["Manhwa", "Học đường"],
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
                    description: "(Nano Machine) Tân binh mới trong làng truyện tranh Võ hiệp Hàn Quốc...",
                    rating: "5",
                    tags: ["Hành động", "Hài hước"],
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
                    description: "(Nano Machine) Tân binh mới trong làng truyện tranh Võ hiệp Hàn Quốc...",
                    rating: "5",
                    tags: ["Võ thuật", "Phiêu lưu"],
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
                    description: "(Nano Machine) Tân binh mới trong làng truyện tranh Võ hiệp Hàn Quốc...",
                    rating: "5",
                    tags: ["Drama", "Huyền bí"],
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
                    description: "(Nano Machine) Tân binh mới trong làng truyện tranh Võ hiệp Hàn Quốc...",
                    rating: "5",
                    tags: ["Tái sinh", "Vua chúa"],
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
                    description: "Câu chuyện về người thợ săn tiêu diệt những sinh vật bóng tối...",
                    rating: "4.8",
                    tags: ["Hành động", "Giả tưởng"],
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
                    description: "Câu chuyện lãng mạn xoay quanh hoàng tử và cuộc sống học đường...",
                    rating: "4.5",
                    tags: ["Lãng mạn", "Học đường"],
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
                    description: "Truyện về một vị thần trở về báo thù sau khi bị phản bội...",
                    rating: "5",
                    tags: ["Huyền bí", "Báo thù"],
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
                    description: "Nhân vật chính tái sinh vào một thế giới khác với ký ức về kiếp trước...",
                    rating: "4.7",
                    tags: ["Tái sinh", "Phiêu lưu"],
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
                    description: "Một chiến binh cổ đại thức tỉnh để thống trị thế giới bóng tối...",
                    rating: "4.9",
                    tags: ["Kỳ ảo", "Thống trị"],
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
                    description: "Nhân vật chính không thể chết và bị ám ảnh bởi những ký ức cũ...",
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
        <div class="mt-20 mx-12 flex flex-row gap-2">
            <div class="w-9/12 h-full items-start p-8 bg-white rounded-lg shadow-lg">
                <XStoryCard v-for="book in books" :key="book.id" :book="book" class="shadow-none border-b-2 pb-7 " />
            </div>

            <div class="w-3/12 h-96 bg-white rounded-lg shadow-lg">
                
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
