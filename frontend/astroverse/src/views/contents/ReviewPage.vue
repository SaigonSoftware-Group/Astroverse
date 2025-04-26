<script>
import { getNovelById, getGenreById, getChapterById } from '../../services/contentService';


import PagePagination from "../../components/PagePagination.vue";
import PaymentModal from '../../components/PaymentModal.vue'
import { getLikedNovel, likeNovel, unlikeNovel } from '../../services/accountService';
import DateFormatMixin from '../../mixins/DateFormatMixin';
import ChapterMixin from '../../mixins/ChapterMixin';
import PaginationMixin from '../../mixins/PaginationMixin';
import NovelMixin from '../../mixins/NovelMixin';
import ScrollToTop from '../../mixins/Behavior/ScrollToTop';
import { mapGetters } from 'vuex';
import AccountMixin from '../../mixins/UserAccount/AccountMixin';
import PaymentMixin from '../../mixins/PaymentMixin';

export default {
    mixins: [PaymentMixin, DateFormatMixin, NovelMixin, ChapterMixin, AccountMixin, PaginationMixin, ScrollToTop],
    components: {
        PagePagination,
        PaymentModal,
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
            author: "",
            selectedFilter: "all",

            showFullDescription: false,

            isPaymentModalOpen: false,
            userBalance: 1000,
            chapterPrice: 20000,
            isPaying: false,
            toast: {
                type: '', // success | error
                message: ''
            },
            isLiked: false, // Track if novel is liked
            isLiking: false, // Track if like operation is in progress
            likedNovels: [], // Store user's liked novels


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

            topRecommend: [
                {
                    image: new URL("../../assets/images/ranking/top1.png", import.meta.url).href,
                },
                {
                    image: new URL("../../assets/images/ranking/top2.png", import.meta.url).href,
                },
                {
                    image: new URL("../../assets/images/ranking/top3s.png", import.meta.url).href,
                },
                {
                    image: new URL("../../assets/images/ranking/top4.png", import.meta.url).href,
                },
                {
                    image: new URL("../../assets/images/ranking/top5.png", import.meta.url).href,
                },
                {
                    image: new URL("../../assets/images/ranking/top6.png", import.meta.url).href,
                },
                {
                    image: new URL("../../assets/images/ranking/top7.png", import.meta.url).href,
                },
                {
                    image: new URL("../../assets/images/ranking/top8.png", import.meta.url).href,
                },
                {
                    image: new URL("../../assets/images/ranking/top9.png", import.meta.url).href,
                },
            ],

            // Payment var
            isPaymentModalOpen: false,

            objectToHandlePay: {
                fromAccountId: null,
                toAccountId: null,
                amount: null,

                isPaying: false,
                userBalance: 0,
                chapterPrice: 100,

                novelId: null,
                novelTitle: null,
                selectedChapter: null,
            }
        };
    },

    computed: {
        ...mapGetters(['isLoggedIn', 'user']), // Lấy getter từ Vuex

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
        async fetchUserLikedNovels() {
            console.log("Fetching user liked novels...");
            if (!this.isLoggedIn || !this.user || !this.user.accountId) {
                console.log("User not logged in, can't fetch liked novels");
                return;
            }
            try {
                const response = await getLikedNovel(this.user.accountId, 0, 999);
                console.log("User liked novels response:", response);
                if (response && response.payload && response.payload.content) {
                    this.likedNovels = response.payload.content;
                    
                    // Check if current novel is in liked novels
                    this.isLiked = this.likedNovels.some(item => item.novelId === this.novelId);
                    console.log(`Current novel ${this.novelId} is liked: ${this.isLiked}`);
                }
            } catch (error) {
                console.error("Error fetching liked novels:", error);
            }
        },
        async handleLikeNovel() {
    // Check if user is logged in
    if (!this.isLoggedIn) {
        this.showToast('Bạn cần đăng nhập để theo dõi truyện này.', 'error');
        return;
    }

    // Prevent multiple clicks
    if (this.isLiking) return;

    this.isLiking = true;

    try {
        const accountId = this.user.accountId;
        const novelId = this.novelId;
        let response;

        if (this.isLiked) {
            // If already liked, call unlikeNovel
            console.log(`Unliking novel ${novelId} for account ${accountId}`);
            response = await unlikeNovel(accountId, novelId);
            console.log('Unlike novel response:', response);
        } else {
            // If not liked, call likeNovel
            console.log(`Liking novel ${novelId} for account ${accountId}`);
            response = await likeNovel(accountId, novelId);
            console.log('Like novel response:', response);
        }
        console.log('Like/Unlike novel response:', response);
        if (response && response.status == 200) {
            // Toggle the like status
            this.isLiked = !this.isLiked;
            
            // Update UI with toast message
            const message = this.isLiked 
                ? 'Đã thêm truyện vào danh sách theo dõi!' 
                : 'Đã bỏ theo dõi truyện!';
            this.showToast(message, 'success');
        } else {
            this.showToast('Không thể thực hiện. Vui lòng thử lại.', 'error');
        }
    } catch (error) {
        console.error('Like/Unlike novel error:', error);
        const action = this.isLiked ? 'bỏ theo dõi' : 'theo dõi';
        this.showToast(`Không thể ${action} truyện lúc này.`, 'error');
    } finally {
        this.isLiking = false;
    }
},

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


        goToReviewPage(novelId) {
            // Điều hướng đến trang review của truyện
            this.$router.push({ name: "ReviewPage", params: { novelId } });
            this.scrollToTop();
        },

                goToChapter(chapterNumber, chapterId) {
            // Điều hướng đến trang đọc chương
            // const chapNumberOnly = chapNumber.replace(/\D/g, "");
            // const novelTitle = this.removeVietnameseTones(this.novel.title);
            const novelTitle = this.novel.title;
            // console.log("Novel Title: ", novelTitle);

            this.$store.dispatch("updateChapters", this.chapters);

            this.$router.push({ name: "ReadingPage", params: { novelTitle, chapterNumber, chapterId }, query: { authorName: this.author } });
        },

        fetchRecommendedNovels(isLoggedIn) {
            if (!isLoggedIn) {
                console.log("User is not logged in. Fetching recommended novels for guest.");
                this.fetchRecommendedNovelsWithLimit(9);
            }
            else {
                console.log("User is logged in. Fetching recommended novels for logged-in user.");
                console.log("User is: ", this.user)
                this.fetchRecommendedNovelsWithCondition(this.user.accountId, this.novel.title, 9);
            }
        },

        requirePayment(chapter) {
            this.isPaymentModalOpen = true;
            this.objectToHandlePay.selectedChapter = chapter;
        },

        getChapterById(chapterNumber) {
            return chapterId = this.chapters.find(chapter => chapter.chapterNumber === chapterNumber)?.chapterId
        },

        redirectToTopup() {
            this.isPaymentModalOpen = false
            this.showToast('Chuyển đến trang nạp tiền...', 'success')
            this.$router.push('/payment')
        },

        getAuthorName() {
            if (this.novel && this.novel.authorId) {
                this.fetchAccountById(this.novel.authorId)
                    .then((author) => {
                        console.log("Author name: ", author.alias);
                        this.author = author.alias;
                    })
                    .catch((error) => {
                        console.error("Error fetching author name:", error);
                    })
            }
            else {
                console.log("No author found")
            }
        },

        handleChapterClick(chapter) {
            const isPremiumChapter = chapter.premium
            const isUserPremium = this.user?.isPremium
            const isChapterBought = this.user?.boughtList?.includes(chapter.chapterId)

            if (!isPremiumChapter || isUserPremium || isChapterBought) {
                this.goToChapter(chapter.chapterNumber, chapter.chapterId)
            } else {
                this.requirePayment(chapter)
            }
        }
    },

    watch: {
        '$route.params.novelId': {
            immediate: true,
            async handler(newNovelId) {
                await this.fetchNovelById();
                this.fetchGenreById();
                this.getAuthorName();
                await this.fetchChapterById(this.novel.chapterList);
                this.applyFilter();

                if (this.isLoggedIn) {
                    this.fetchUserLikedNovels();
                }
            }
            
        }
    },

    async mounted() {
        await this.fetchNovelById();
        this.fetchGenreById();
        this.getAuthorName();
        await this.fetchChapterById(this.novel.chapterList);
        this.applyFilter();
        this.fetchRecommendedNovels(this.isLoggedIn);

        // Update Info User when mounted if logged in
        if (this.isLoggedIn) {
            const user = await this.fetchAccountById(this.user.accountId);
            this.$store.dispatch('updateUser', user);
            this.objectToHandlePay.userBalance = user?.balance || 0;
            this.objectToHandlePay.fromAccountId = user?.accountId || null;
            this.objectToHandlePay.toAccountId = this.novel?.authorId || null;
            this.objectToHandlePay.novelTitle = this.novel?.title || null;
            this.objectToHandlePay.novelId = this.novel?.novelId || null;
            this.$store.dispatch('updateObjectToHandlePay', this.objectToHandlePay);
        }
    },
};
</script>
<template>
    <div class="background-img text-gray-800 px-16 max-md:px-0 py-10 min-h-screen border-b-4">
        <!-- Header Section -->
        <div
            class="mt-16 flex flex-row max-md:flex-col w-full h-full items-start pt-4 p-8 max-md:p-2 bg-white rounded-lg shadow-lg">
            <div class="flex-1 mx-auto text-center md:hidden">
                <h1 class="text-3xl title-mobile-scale font-bold text-blue-600">{{ novel.title }}</h1>
                <h2 class="italic update-mobile-scale text-black">{{ "[Cập nhật lúc: 2025-02-22 20:00]" }}</h2>
            </div>

            <div class="flex-1 lg:flex flex-row pt-2">
                <div class="flex max-sm:flex-col flex-row">
                    <!-- novel Cover -->
                    <div class="avar-width-custom avar-mobile-scale mr-3 rounded-lg">
                        <img :src="novel.coverArt" alt="novel Cover"
                            class="rounded-xl shadow-md transition-transform hover:scale-105 fixed-size" />
                    </div>

                    <!-- novel Information -->
                    <div class="w-3/4 flex flex-col mx-auto">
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
                                <p class="my-2"><strong class="text-gray-800">Tác giả: </strong>{{ author }}</p>
                                <p class="my-2"><strong class="text-gray-800">Trạng thái: </strong>{{
                                    novel.status === 'ongoing' ? 'Đang phát hành' : 'Hoàn thành' }}
                                </p>
                            </div>
                        </div>

                        <div>
                            <p class="block mx-3 text-gray-600 leading-relaxed line-clamp-4">
                                {{ novel?.description }}
                            </p>

                            <button v-if="novel.description?.length > 0" @click="showFullDescription = true"
                                class="text-blue-500 hover:underline my-1 ml-3">
                                Xem thêm
                            </button>
                            <div v-if="showFullDescription"
                                class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
                                <div class="bg-white rounded-lg shadow-lg p-6 max-w-2xl w-full">
                                    <h2 class="text-xl font-bold mb-4">Mô tả</h2>
                                    <p class="text-gray-600 leading-relaxed">
                                        {{ novel.description }}
                                    </p>
                                    <div class="flex justify-end mt-4">
                                        <button @click="showFullDescription = false"
                                            class="px-4 py-2 bg-blue-500 text-white rounded-lg hover:bg-blue-600">
                                            Đóng
                                        </button>
                                    </div>
                                </div>
                            </div>
                        </div>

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
                <div class="max-w-96 min-w-80 max-lg:mt-4 flex flex-col items-center gap-4 max-lg:mx-auto lg:ml-auto">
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
                                <i class="fas fa-comment text-xl mb-1"></i>
                                <span class="mt-1 text-sm">{{ novel.totalComments }}</span>
                            </div>
                        </div>

                        <!-- Rating Section -->
                        <div class="flex items-center gap-2 justify-center mt-4">
                            <div class="flex">
                                <template v-for="n in 5">
                                    <i v-if="n <= Math.floor(novel.ratingAverage || 0)" :key="'full-' + n"
                                        class="fas fa-star text-yellow-400 text-xl"></i>

                                    <i v-else-if="n === Math.floor(novel.ratingAverage || 0) + 1 && novel.ratingAverage % 1 >= 0.5"
                                        :key="'half-' + n" class="fas fa-star-half-alt text-yellow-400 text-xl"></i>

                                    <i v-else :key="'empty-' + n" class="fas fa-star text-gray-400 text-xl"></i>
                                </template>
                            </div>
                            <span class="ml-2 text-sm">{{ novel.ratingAverage || "0.0" }}/5</span>
                        </div>


                        <!-- Action Buttons Container -->
                        <div class="flex flex-col gap-2 w-full mt-4">
                            <!-- Action Buttons -->
                            <div class="flex gap-2 w-full whitespace-nowrap">
                                <button class="flex-1 flex items-center justify-center gap-2 px-1 py-2"
                                    :class="[isLiked ? 'bg-red-600 hover:bg-red-700' : 'bg-heart hover:bg-heart']"
                                    :disabled="isLiking" @click="handleLikeNovel">
                                    <i class="fas" :class="[isLiked ? 'fa-heart-circle-check' : 'fa-heart']"
                                        className="text-white"></i>
                                    <span>{{ isLiked ? 'Đã Theo Dõi' : 'Theo Dõi' }}</span>
                                </button>
                                <button
                                    class="flex-1 flex items-center justify-center gap-2 px-1 py-2 bg-blue-500 text-white rounded-md hover:bg-blue-600 transition">
                                    <i class="fas fa-share-alt"></i>
                                    <span>Chia sẻ</span>
                                </button>
                            </div>

                            <!-- Main Action Buttons -->
                            <div class="flex gap-2 w-full my-2 whitespace-nowrap">
                                <button
                                    class="flex-1 flex items-center justify-center gap-2 px-1 py-2 bg-orange-500 hover:bg-orange-600 text-white rounded-lg transition"
                                    @click="goToChapter(1, chapters[0]?.chapterId)">
                                    <!-- <i class="fas fa-book-open"></i> -->
                                    <span>Đọc từ đầu</span>
                                </button>
                                <button
                                    class="flex-1 flex items-center justify-center gap-2 px-1 py-2 bg-yellow-500 hover:bg-yellow-600 text-white rounded-lg transition"
                                    @click="goToChapter(chapters?.length, chapters[chapters?.length - 1]?.chapterId)">
                                    <!-- <i class="fas fa-book-open"></i> -->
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
        <div class="flex flex-col lg:flex-row gap-4">
            <div class="lg:w-4/6 mt-5 px-5 py-4 bg-white rounded-xl border-2 border-slate-600">
                <div class="flex max-sm:flex-col sm:items-center justify-center ">
                    <h2 class="sm:w-1/2 text-2xl max-sm:text-xl font-bold text-blue-600 whitespace-nowrap">DANH SÁCH CÁC
                        CHƯƠNG
                    </h2>

                    <!-- Bộ lọc -->
                    <div class="sm:w-1/2 flex items-center sm:justify-between">
                        <label for="filter"
                            class="sm:ml-auto mr-2 text-lg max-sm:text-base font-medium text-gray-700">Lọc
                            theo:</label>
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

                <div v-if="paginatedList('chapterList')?.length !== 0" class="flex flex-col h-85c">
                    <!-- Danh sách chapter -->
                    <div class="md:grid grid-cols-1 lg:grid-cols-2 gap-4 h-fit flex-1 overflow-auto">
                        <div v-for="chapter in paginatedList('chapterList')" :key="chapter.chapterId"
                            @click="handleChapterClick(chapter)"
                            class="cursor-pointer p-4 h-fit max-md:mb-3 rounded-lg bg-gray-100 shadow hover:bg-blue-50 transition-colors">
                            <div class="flex flex-row items-center">
                                <div class="chap-text-color font-semibold sm:text-lg whitespace-nowrap">
                                    Chương {{ chapter.chapterNumber }}
                                </div>
                                <div
                                    class="text-black font-medium sm:text-lg overflow-hidden overflow-ellipsis whitespace-nowrap">
                                    : {{ chapter.title }}
                                </div>
                                <!-- Hiển thị giá nếu chương là premium và user không có premium -->
                                <!-- Nếu chưa mua chương premium -->
                                <span
                                    v-if="chapter.premium && !user?.isPremium && !user?.boughtList.includes(chapter.chapterId)"
                                    class="ml-auto flex items-center text-yellow-500 font-medium text-sm">
                                    <i class="fas fa-lock mr-1"></i>
                                    100
                                    <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4 ml-1" fill="none"
                                        viewBox="0 0 24 24" stroke="currentColor">
                                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                                            d="M12 17.27L18.18 21l-1.64-7.03L22 9.24l-7.19-.61L12 2 9.19 8.63 2 9.24l5.46 4.73L5.82 21z" />
                                    </svg>
                                </span>

                                <!-- Nếu đã mua chương premium -->
                                <span v-if="chapter.premium && user?.boughtList.includes(chapter.chapterId)"
                                    class="ml-auto flex items-center text-green-500 font-medium text-sm">
                                    <i class="fas fa-lock-open mr-1"></i>
                                </span>

                            </div>
                            <p class="text-sm text-gray-500">{{ formatedDate(chapter.updated) }}</p>
                        </div>
                    </div>

                    <div class="mt-auto pt-4">
                        <PagePagination :currentPage="this.pagination.chapterList.currentPage"
                            :totalPages="calculateTotalPages('chapterList')" @previousPage="previousPage('chapterList')"
                            @nextPage="nextPage('chapterList')" @goToPage="goToPage('chapterList', $event)" />
                    </div>
                </div>

                <!-- Modal thanh toán -->
                <PaymentModal v-model="isPaymentModalOpen" :balance="objectToHandlePay.userBalance"
                    @pay="handlePay(objectToHandlePay)" @topup="redirectToTopup" />

            </div>

            <!-- Toast -->
            <div v-if="toast.message" :class="toastClass"
                class="fixed bottom-4 right-4 px-4 py-2 rounded shadow-md z-[1050]">
                {{ toast.message }}
            </div>

            <!-- RecommendedStories -->
            <div class="lg:w-2/6 mt-5 px-5 py-4 bg-white rounded-xl border-2 border-slate-600">
                <h2 class="text-2xl font-bold text-blue-600 mb-4">Truyện bạn có thể thích</h2>

                <hr class="border-t-2 border-gray-300 my-4" />

                <div v-for="(novel, index) in recommendedNovels" :key="index" class="flex gap-3 py-2 border-b"
                    :class="{ 'mt-2': index === 0 }">
                    <img :src="topRecommend[index]?.image" :alt="novel.title" loading="lazy"
                        class="object-contain shrink-0 aspect-[1.09] w-[47px]" />
                    <div class="self-start mt-2 text-lg overflow-hidden overflow-ellipsis whitespace-nowrap cursor-pointer"
                        @click="goToReviewPage(novel.novelId)">
                        {{ novel.title }}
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

.line-clamp-4 {
    display: -webkit-box;
    -webkit-line-clamp: 4;
    /* Giới hạn 4 dòng */
    -webkit-box-orient: vertical;
    overflow: hidden;
    text-overflow: ellipsis;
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

.control-center {
    margin-left: auto;
    /* Đẩy sang bên phải */
}
</style>
