<script>
import { getNovelById, getGenreById } from '../../services/contentService';
import PagePagination from "../../components/PagePagination.vue";

import DateFormatMixin from '../../mixins/DateFormatMixin';
import ChapterMixin from '../../mixins/ChapterMixin';
import PaginationMixin from '../../mixins/PaginationMixin';


export default {
    mixins: [DateFormatMixin, ChapterMixin, PaginationMixin],
    components: {
        PagePagination,
    },
    props: {
        novelId: {
            type: String,
            required: true
        }
    },

    data() {
        return {
            novel: {},
            genres: [],

            selectedFilter: "all",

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

            stories: [
                {
                    title: "Thần Sấm Trở Lại",
                    image: new URL("../../assets/images/ranking/top1.png", import.meta.url).href,
                    longTitle: false,
                },
                {
                    title: "Nơi Cuối Con Đường",
                    image: new URL("../../assets/images/ranking/top2.png", import.meta.url).href,
                    longTitle: false,
                },
                {
                    title: "Cuộc Đời Kỳ Diệu của Cậu Bé Bé Bỏng",
                    image: new URL("../../assets/images/ranking/top3s.png", import.meta.url).href,
                    longTitle: true,
                },
                {
                    title: "Hồi Sinh",
                    image: new URL("../../assets/images/ranking/top4.png", import.meta.url).href,
                    longTitle: false,
                },
                {
                    title: "Bí Mật Thành Cổ",
                    image: new URL("../../assets/images/ranking/top5.png", import.meta.url).href,
                    longTitle: false,
                },
                {
                    title: "Người Bạn Khác Giới",
                    image: new URL("../../assets/images/ranking/top6.png", import.meta.url).href,
                    longTitle: false,
                },
                {
                    title: "Ký Ức Về Mùa Hè Năm Ấy",
                    image: new URL("../../assets/images/ranking/top7.png", import.meta.url).href,
                    longTitle: false,
                },
                {
                    title: "Thành Phố Dưới Biển Sâu",
                    image: new URL("../../assets/images/ranking/top8.png", import.meta.url).href,
                    longTitle: false,
                },
                {
                    title: "Hành Trình Của Người Hùng Nhỏ B",
                    image: new URL("../../assets/images/ranking/top9.png", import.meta.url).href,
                    longTitle: true,
                },
            ],
        };
    },

    computed: {
        filteredChapters() {
            // Áp dụng bộ lọc
            switch (this.selectedFilter) {
                case "newest":
                    return this.chapters.sort((a, b) => new Date(b.updated) - new Date(a.updated));
                case "oldest":
                    return this.chapters.sort((a, b) => new Date(a.updated) - new Date(b.updated));
                case "most-viewed":
                    return this.chapters.sort((a, b) => b.views - a.views);
                case "all":
                    console.log("Tất cả các chương");
                    return this.chapters.sort((a, b) => a.chapterNumber - b.chapterNumber);
            }
        },


    },

    methods: {
        applyFilter() {
            console.log(`Đã chọn bộ lọc: ${this.selectedFilter}`);
            this.filteredChapters;
        },

        removeVietnameseTones(str) {
            return str
                .normalize("NFD") // Tách các ký tự có dấu thành ký tự cơ bản và dấu
                .replace(/[\u0300-\u036f]/g, "") // Loại bỏ các dấu
                .replace(/đ/g, "d") // Thay thế chữ "đ" thường thành "d"
                .replace(/Đ/g, "D") // Thay thế chữ "Đ" hoa thành "D"
                .replace(/[^a-zA-Z0-9\s-]/g, "") // Loại bỏ các ký tự đặc biệt
                .replace(/\s+/g, "-") // Thay khoảng trắng bằng dấu gạch ngang
                .toLowerCase(); // Chuyển tất cả thành chữ thường
        },


        goToChapter(chapterNumber, chapterID) {
            // Điều hướng đến trang đọc chương
            // const chapNumberOnly = chapNumber.replace(/\D/g, "");
            // const novelTitle = this.removeVietnameseTones(this.novel.title);
            const novelTitle = this.novel.title;
            // console.log("Novel Title: ", novelTitle);

            this.$store.dispatch("updateChapters", this.chapters);

            this.$router.push({ name: "ReadingPage", params: { novelTitle, chapterNumber, chapterID } });
        },

        scrollToComment() {
            const commentSection = this.$refs.commentSection;
            const commentInput = this.$refs.commentInput;

            if (commentSection) {
                commentSection.scrollIntoView({ behavior: "smooth" });
            }

            if (commentInput) {
                commentInput.focus();
            }
        },


        async fetchGenreById() {
            try {

                if (!this.novel || !this.novel.genreId || this.novel.genreList.length === 0) {
                    console.log("No genre found")
                }

                const promises = this.novel.genreList.map(id => getGenreById(id));
                const responses = await Promise.all(promises);

                this.genres = responses.map(response => response.payload.name);

                // console.log("Fetch all genres by ID: ", response.payload);

            } catch (error) {
                console.log("Get genre failed: ", error);
            }
        },

        async fetchNovelById() {
            try {
                if (!this.novelId) {
                    console.log("No novel found")
                }

                console.log("Fetch novel by ID: ", this.novelId);
                const res = await getNovelById(this.novelId);
                console.log("Fetch novel by ID: ", res.payload);
                this.novel = res.payload;


            } catch (error) {
                console.log("Get novel failed: ", error);
            }
        },

        async fetchAuthorOfNovel() {
            try {
                if (!this.novel || !this.novel.authorId) {
                    console.log("No author found")
                }

                const res = await getAuthorById(this.novel.authorId);
                this.author = res.payload.name;

            } catch (error) {
                console.log("Get author failed: ", error);
            }
        },



    },

    async mounted() {

        console.log("Novel ID: ", this.novelId);

        await this.fetchNovelById();
        this.fetchGenreById();
        await this.fetchChapterById(this.novel.chapterList);
        this.applyFilter();
    },
};
</script>
<template>
    <div class="background-img text-gray-800 px-16 max-md:px-0 py-10 min-h-screen border-b-4">
        <!-- Header Section -->
        <div class="mt-16 flex max-md:flex-col h-full items-start pt-4 p-8 max-md:p-2 bg-white rounded-lg shadow-lg">
            <div class="mx-auto text-center md:hidden">
                <h1 class="text-3xl title-mobile-scale font-bold text-blue-600">{{ novel.title }}</h1>
                <h2 class="italic update-mobile-scale text-black">{{ "[Cập nhật lúc: 2025-02-22 20:00]" }}</h2>
            </div>

            <div class="lg:flex pt-2">
                <div class="flex max-sm:flex-col flex-row">
                    <!-- novel Cover -->
                    <div class="avar-width-custom avar-mobile-scale mr-3 rounded-lg">
                        <img :src="novel.coverArt" alt="novel Cover"
                            class="rounded-xl shadow-md transition-transform hover:scale-105 fixed-size" />
                    </div>

                    <!-- novel Information -->
                    <div class="w-3/4 flex flex-col">
                        <div class="ml-3 max-md:hidden">
                            <h1 class="text-3xl title-mobile-scale font-bold text-blue-600">{{ novel.title }}</h1>
                            <h2 class="italic update-mobile-scale text-black">[Cập nhật lúc: {{
                                formatedDate(this.novel.updated) }}]
                            </h2>
                        </div>
                        <div class="w-full ml-3">
                            <div class="">
                                <h2 class="text-lg font-semibold text-blue-600">Thông Tin</h2>
                                <p class="my-2"><strong class="text-gray-800">Tên khác: </strong>{{ novel.altTitle }}
                                </p>
                                <p class="my-2"><strong class="text-gray-800">Tác giả: </strong>{{ }}</p>
                                <p class="my-2"><strong class="text-gray-800">Trạng thái: </strong>{{ novel.status }}
                                </p>
                            </div>
                        </div>
                        <p class="block mx-3 text-gray-600 leading-relaxed">{{ novel.description }}</p>

                        <!-- Tags -->
                        <div class="flex flex-wrap text-sm mx-2 my-2">
                            <span v-for="genre in genres" :key="genre"
                                class="px-2 py-1 bg-gray-200 rounded-full mr-1 mb-1">
                                <i class="fas fa-tag pr-1"></i>
                                <span>{{ genre }}</span>
                            </span>
                        </div>
                    </div>
                </div>

                <!-- Control Center -->
                <div class="w-full min-w-80 lg:w-2/6 max-lg:mt-4 flex flex-col items-center gap-4 sm:ml-auto mx-auto">
                    <!-- Main Content Container -->
                    <div class="w-4/5 gap-4 bg-gray-50 py-4 px-3 rounded-lg shadow-md text-black sm:max-w-md">
                        <!-- Stats Section -->
                        <div class="flex gap-4 justify-center">
                            <!-- Stat Item -->
                            <div
                                class="w-14 flex flex-col h-16 shadow-inner items-center justify-center p-4 stat-bg rounded-md">
                                <i class="fas fa-star text-xl"></i>
                                <span class="mt-1 text-sm">{{ novel.totalRating }} </span>
                            </div>
                            <!-- Stat Item -->
                            <div
                                class="flex flex-col w-40 h-16 shadow-inner items-center justify-center p-4 stat-bg rounded-md">
                                <i class="fas fa-eye text-xl"></i>
                                <span class="mt-1 text-sm">{{ novel.totalViews }}</span>
                            </div>
                            <!-- Stat Item -->
                            <div
                                class="w-14 flex flex-col h-16 shadow-inner items-center justify-center p-4 stat-bg rounded-md">
                                <i class="fas fa-user text-xl"></i>
                                <span class="mt-1 text-sm">{{ novel.totalComments }}</span>
                            </div>
                        </div>

                        <!-- Rating Section -->
                        <div class="flex items-center gap-2 justify-center mt-4">
                            <div class="flex">
                                <!-- Hiển thị sao đầy -->
                                <i v-for="n in Math.floor(novel.ratingAverage || 0)" :key="'full-' + n"
                                    class="fas fa-star text-yellow-400 text-xl"></i>

                                <!-- Hiển thị sao nửa nếu cần -->
                                <i v-if="Math.ceil(novel.ratingAverage) - Math.floor(novel.ratingAverage) === 0.5"
                                    class="fas fa-star-half-alt text-yellow-400 text-xl"></i>

                                <!-- Hiển thị sao rỗng -->
                                <i v-for="n in 5 - Math.ceil(novel.ratingAverage || 0)" :key="'empty-' + n"
                                    class="fas fa-star text-gray-400 text-xl"></i>
                            </div>
                            <span class="ml-2 text-sm">{{ novel.ratingAverage || 0 }}/5</span>
                        </div>

                        <!-- Action Buttons Container -->
                        <div class="flex flex-col gap-2 w-full mt-4">
                            <!-- Action Buttons -->
                            <div class="flex gap-2 w-full whitespace-nowrap">
                                <button
                                    class=" flex-1 flex items-center justify-center gap-2 px-1 py-2 bg-heart text-white rounded-md transition">
                                    <i class="fas fa-heart text-white"></i>
                                    <span>Theo Dõi</span>
                                </button>
                                <button
                                    class="flex-1 flex items-center justify-center gap-2 px-1 py-2 bg-blue-500 text-white rounded-md hover:bg-blue-600 transition">
                                    <i class="fas fa-bell text-white"></i>
                                    <span>Thông Báo</span>
                                </button>
                            </div>

                            <!-- Main Action Buttons -->
                            <div class="flex gap-2 w-full my-2 whitespace-nowrap">
                                <button
                                    class="flex-1 flex items-center justify-center gap-2 px-1 py-2 bg-orange-cus text-white rounded-md hover:bg-red-700 transition"
                                    @click="goToChapter(1, chapters[0]?.id)">
                                    <span>Đọc từ đầu</span>
                                </button>
                                <button
                                    class="flex-1 flex items-center justify-center gap-2 px-1 py-2 bg-orange-cus text-white rounded-md hover:bg-blue-600 transition"
                                    @click="goToChapter(chapters[chapters.length - 1]?.chapterNumber, chapters[chapters.length - 1]?.id)">
                                    <span>Đọc mới nhất</span>
                                </button>
                            </div>

                            <!-- Comment button -->
                            <button
                                class="flex-1 flex items-center justify-center gap-2 px-1 py-2 bg-green-600 text-white rounded-md hover:bg-green-700 transition"
                                @click="scrollToComment">
                                <i class="fas fa-comment text-white"></i>
                                <span>Bình Luận</span>
                            </button>
                        </div>
                    </div>

                    <!-- Report Section -->
                    <div
                        class="w-4/5 flex items-center whitespace-nowrap gap-4 bg-gray-50 px-4 py-3 rounded-lg shadow-md text-black max-w-md">
                        <i class="fas fa-flag text-red-500"></i>
                        <!-- Report Icon -->
                        <p class="">Báo cáo truyện này</p>
                        <i class="fa-solid fa-arrow-right ml-auto"></i>
                    </div>
                </div>
            </div>
        </div>

        <!-- Chapter List -->
        <div class="flex flex-col sm:flex-row gap-4">
            <div class="sm:w-4/6 mt-5 px-8 py-4 bg-white rounded-xl border-2 border-slate-600">
                <div class="flex max-sm:flex-col sm:items-center justify-center">
                    <h2 class="sm:w-1/2 text-2xl max-sm:text-xl font-bold text-blue-600 mb-4">DANH SÁCH CÁC CHƯƠNG</h2>

                    <!-- Bộ lọc -->
                    <div class="sm:w-1/2 flex items-center sm:justify-between">
                        <label for="filter"
                            class="sm:ml-auto mr-2 text-lg max-sm:text-base font-medium text-gray-700">Lọc theo:</label>
                        <select id="filter"
                            class="block w-2/5 px-3 py-2 text-gray-700 bg-white border border-gray-300 rounded-lg shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                            v-model="selectedFilter" @change="applyFilter">
                            <option value="all">Tất cả</option>
                            <option value="newest">Mới nhất</option>
                            <option value="oldest">Cũ nhất</option>
                            <option value="most-viewed">Xem nhiều nhất</option>
                        </select>
                    </div>
                </div>

                <hr class="border-t-2 border-gray-300 my-4" />

                <div class="flex flex-col h-85c">
                    <!-- Danh sách chapter -->
                    <div class="md:grid md:grid-cols-2 gap-4 h-fit">
                        <div v-for="chapter in paginatedList('chapterList')" :key="chapter.id"
                            @click="goToChapter(chapter.chapterNumber, chapter.id)"
                            class="bg-gray-100 p-4 max-md:mb-3 rounded-lg shadow hover:bg-blue-50 transition-colors cursor-pointer">
                            <div class="flex flex-row">
                                <div class="chap-text-color font-semibold sm:text-lg whitespace-nowrap">
                                    Chương {{ chapter.chapterNumber }}
                                </div>
                                <div
                                    class="text-black font-medium sm:text-lg overflow-hidden overflow-ellipsis whitespace-nowrap">
                                    : {{ chapter.title }}
                                </div>
                            </div>
                            <p class="text-sm text-gray-500">{{ formatedDate(chapter.updated) }}</p>
                        </div>
                    </div>

                    <!-- Pagination -->
                    <div class="mt-auto">
                        <PagePagination :currentPage="this.pagination.chapterList.currentPage"
                            :totalPages="calculateTotalPages('chapterList')" @previousPage="previousPage('chapterList')"
                            @nextPage="nextPage('chapterList')" />
                    </div>
                </div>
            </div>

            <!-- RecommendedStories -->
            <div class="sm:w-2/6 mt-5 px-8 py-4 bg-white rounded-xl border-2 border-slate-600">
                <h2 class="text-2xl font-bold text-blue-600 mb-4">Truyện bạn có thể thích</h2>

                <hr class="border-t-2 border-gray-300 my-4" />

                <div v-for="(story, index) in stories" :key="index" class="flex gap-3 py-2 border-b"
                    :class="{ 'mt-6': index === 0 }">
                    <img :src="story.image" :alt="story.title" loading="lazy"
                        class="object-contain shrink-0 aspect-[1.09] w-[47px]" />
                    <div class="self-start mt-2 text-lg overflow-hidden overflow-ellipsis whitespace-nowrap"
                        :class="{ 'flex-auto': story.longTitle, 'basis-auto': !story.longTitle }">
                        {{ story.title }}
                    </div>
                </div>
            </div>
        </div>

        <!-- Comment section -->
        <div ref="commentSection"
            class="mt-6 p-8 justify-center items-center bg-white rounded-lg border-2 border-black">
            <!-- Centered Div -->
            <h2 class="text-2xl font-bold text-blue-600 mb-6">Bình luận</h2>

            <div
                class="mb-6 flex items-center border border-gray-300 rounded-lg bg-gray-50 focus-within:ring-2 focus-within:ring-blue-500">
                <input ref="commentInput" type="text" placeholder="Hãy bình luận ý kiến của bạn..."
                    class="flex-1 p-4 text-gray-900 bg-transparent border-none focus:outline-none" />
                <button
                    class="w-16 p-3 m-4 text-white bg-blue-500 rounded-lg hover:bg-blue-600 focus:outline-none">Gửi</button>
            </div>

            <div class="space-y-6">
                <!-- Comment Section using v-for -->
                <div v-for="(comment, index) in comments" :key="index"
                    class="flex items-start space-x-4 p-4 bg-gray-50 rounded-lg border border-gray-200">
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
                                <i class="w-5 h-5 mr-1 mt-1 fa-regular fa-thumbs-up"></i>
                                {{ comment.likes }}
                            </button>
                            <button class="flex items-center text-gray-600 hover:text-blue-500">
                                <i class="w-5 h-5 mr-1 mt-1 fa-regular fa-comment"></i>
                                {{ comment.replies }}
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
    background-image: url("../../assets/images/bg-1.png");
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

.avar-width-custom {
    width: 300px;
    height: 400px;
}

.fixed-size {
    width: 300px;
    height: 400px;
    object-fit: cover;
}

.h-85c {
    height: 86%;
}


@media screen and (max-width: 768px) {
    .custom-size {
        width: 250px;
        padding: 3px;
    }
}

@media screen and (max-width: 640px) {
    .title-mobile-scale {
        font-size: 1.5rem;
        text-transform: uppercase;
    }

    .update-mobile-scale {
        font-size: 0.9rem;
    }

    .avar-mobile-scale {
        width: 70%;
        margin: 1rem auto 1rem auto;
        display: block;
    }
}
</style>
