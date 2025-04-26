<script>
import YStoryCard from "../../components/storycard/YStoryCard.vue";
import PagePagination from "../../components/PagePagination.vue";
import Navigation from "../../components/Navigation.vue";

import { mapGetters } from "vuex";
import { getChapterById } from "../../services/contentService";
import { watchNovel } from "../../services/accountService";
import NovelMixin from "../../mixins/NovelMixin";

import PaymentModal from '../../components/PaymentModal.vue'
import PaymentMixin from "../../mixins/PaymentMixin";

export default {
    mixins: [NovelMixin, PaymentMixin],
    components: {
        YStoryCard,
        PagePagination,
        Navigation,
        PaymentModal,
    },
    props: {
        novelTitle: {
            type: String,
            required: true,
        },
        chapterId: {
            type: String,
            required: true,
        },
        authorName: {
            type: String,
            required: false,
            default: "duynguyen38"
        }
    },
    data() {
        return {
            chapterData: {},
            chapterNumber: 0,

            comments: [
                { id: 1, user: "Người dùng 1", text: "Hay quá!" },
                { id: 2, user: "Người dùng 2", text: "Mong chương tiếp theo!" },
            ],
            newComment: "",


            isPaymentModalOpen: false,

            accountId: this.$store.state.user.accountId,

        };
    },
    computed: {
        ...mapGetters(["chapters", "user", "objectToHandlePay"]),


        currentChapterIndex() {
            // console.log("Chapter ID:", this.chapterID);
            // console.log("Chapters:", this.chapters);
            return this.chapters.findIndex(
                (chapter) => chapter.chapterId === this.chapterId
            );
        },

        previousChapterId() {
            return this.currentChapterIndex > 0
                ? this.chapters[this.currentChapterIndex - 1].chapterId
                : null;
        },

        nextChapterId() {
            return this.currentChapterIndex < this.chapters.length - 1
                ? this.chapters[this.currentChapterIndex + 1].chapterId
                : null;
        },        
        isLoggedIn() {
            // Check if user is logged in
            return this.$store.state.user.accountId;
        },
        
        novelId() {
            // Extract novel ID from chapter data
            return this.chapterData?.novelId;
        }
    },

    methods: {
        async fetchChapterById(chapterId) {
            try {
                const response = await getChapterById(chapterId);

                this.chapterData = response.payload;
                this.chapterNumber = response.payload.chapterNumber;
            } catch (error) {
                console.error("Error fetching chapter data:", error);
            }
        },
        startReadingTimer() {
            // Clear any existing timer
            if (this.readingTimer) {
                clearTimeout(this.readingTimer);
            }
            
            this.hasRecordedRead = false;
            // Set a timer to mark the chapter as read after 30 seconds
            this.readingTimer = setTimeout(() => {
                this.recordChapterRead();
            }, 5000); // 30 seconds
        },
        
        async recordChapterRead() {
            console.log(this.$store.state.user);
            
            // Only proceed if user is logged in, has novel/chapter IDs, and hasn't recorded yet
            if (this.accountId && this.novelId && this.chapterId && !this.hasRecordedRead) {
                try {                    
                    await watchNovel(this.accountId, this.novelId, this.chapterId);
                    this.hasRecordedRead = true;
                    console.log("Successfully recorded chapter read");
                } catch (error) {
                    console.error("Failed to record chapter read:", error);
                }
            }
        },

        addComment() {
            if (this.newComment.trim()) {
                this.comments.push({
                    id: this.comments.length + 1,
                    user: "Bạn",
                    text: this.newComment,
                });
                this.newComment = "";
            }
        },

        redirectToTopup() {
            this.isPaymentModalOpen = false
            this.showToast('Chuyển đến trang nạp tiền...', 'success')
            this.$router.push('/payment')
        },

        checkPremium() {
            console.log("Checking premium status...");
            console.log("Chapter Data:", this.chapterData);

            const isPremiumChapter = this.chapterData.premium;
            const isUserPremium = this.user?.isPremium;
            const isChapterBought = this.user?.boughtList?.includes(
                this.chapterData.chapterId
            );

            this.objectToHandlePay.selectedChapter = this.chapterData;

            if (isPremiumChapter && !isUserPremium && !isChapterBought) {
                console.log("Required payment for premium chapter.");
                this.isPaymentModalOpen = true;
            }
        },

        redirectToPreviousPage() {
            this.$router.go(-1);
            this.isPaymentModalOpen = false;
        },

        navigateToReview() {
            this.$router.push({
                name: "ReviewPage",
                params: { novelId: this.objectToHandlePay.novelId },
            });
        },

        handlePayRequest() {
            console.log("Handling payment request...");
            this.isPaymentModalOpen = false;
            this.handlePay(this.objectToHandlePay);
        }
    },
    watch: {
        "$route.params.chapterId": {
            immediate: true,
            async handler(newChapterId) {
                await this.fetchChapterById(newChapterId);
                this.checkPremium();
            },
        },
    },
    async mounted() {
        // Fetch chapter data based on chapterID prop
        await this.fetchChapterById(this.chapterId);
        
        // Check Premium state
        this.checkPremium();
        // this.fetchNovels();
        // this.fetchBookData(this.bookID);
    },
    beforeUnmount() {
        // Clear the timer when component is destroyed
        if (this.readingTimer) {
            clearTimeout(this.readingTimer);
        }
        
        // If the user hasn't stayed long enough but is leaving, still record the read
        if (!this.hasRecordedRead && this.isLoggedIn && this.novelId && this.chapterId) {
            this.recordChapterRead();
        }
    },
};
</script>

<template>
    <div class="reading-page pb-20">
        <!-- Header -->

        <img src="../../assets/images/bg-chapter6.jpg" alt="" class="w-full h-64 object-cover" />

        <div class="flex justify-center header mt-4 py-4 px-6 whitespace-nowrap">
            <div class="text-center rounded-lg border-2 border-black p-5">
                <h2 class="text-gray-500 text-xl font-semibold">
                    Tác giả: {{ authorName }}
                </h2>
                <h1 class="text-3xl font-bold cursor-pointer" @click="navigateToReview">{{ novelTitle }}</h1>
                <p class="text-gray-700 text-xl mt-1">
                    Chương {{ chapterData.chapterNumber }}: {{ chapterData.title }}
                </p>
                <div class="flex gap-4 mt-3 whitespace-nowrap">
                    <button class="w-1/3 flex items-center border-2 border-black px-4 py-1 rounded">
                        <i class="fas fa-cog mr-2"></i> CÀI ĐẶT
                    </button>
                    <button class="w-1/3 flex items-center border-2 border-black px-4 py-1 rounded">
                        <i class="fas fa-list mr-2"></i> MỤC LỤC
                    </button>
                    <button class="w-1/3 flex items-center border-2 border-black px-4 py-1 rounded">
                        <i class="fa-regular fa-bookmark mr-2"></i> LƯU
                    </button>
                </div>
            </div>
        </div>

        <!-- Modal thanh toán -->
        <PaymentModal v-model="isPaymentModalOpen" :balance="objectToHandlePay.userBalance" :preventClose="true"
            @pay="handlePayRequest()" @topup="redirectToTopup">
            <template #footer>
                <div class="text-center mt-4">
                    <button @click="redirectToPreviousPage"
                        class="px-4 py-2 bg-gray-200 text-gray-700 rounded hover:bg-gray-300 transition">
                        Quay lại
                    </button>
                </div>
            </template>
        </PaymentModal>

        <!-- Toast -->
        <div v-if="toast.message" :class="toastClass"
            class="fixed bottom-4 right-4 px-4 py-2 rounded shadow-md z-[1050]">
            {{ toast.message }}
        </div>

        <!-- Điều hướng chương -->
        <Navigation :novelTitle="novelTitle" :chapterNumber="chapterNumber" :chaptersLength="chapters.length"
            :previousChapterId="previousChapterId" :nextChapterId="nextChapterId" :authorName="authorName" />

        <!-- Nội dung chương -->
        <div class="content p-6 md:mx-20 lg:mx-40 border-t-2">
            <p class="text-gray-800 leading-relaxed whitespace-pre-line text-xl text-justify">
                {{ chapterData.content }}
            </p>
        </div>


        <!-- Điều hướng chương -->
        <Navigation :novelTitle="novelTitle" :chapterNumber="chapterNumber" :chaptersLength="chapters.length"
            :previousChapterId="previousChapterId" :nextChapterId="nextChapterId" />


        <!-- Recent Update Story Card -->
        <section class="main-content p-10">
            <div class="px-5 pb-2">
                <h2 class="text-2xl mb-2 text-left font-semibold">
                    Có thể bạn sẽ thích
                </h2>
                <div class="flex items-center">
                    <span class="text-red-600 font-bold">TẤT CẢ</span>
                    <hr class="flex-grow border-t border-gray-600 ml-4" />
                </div>
            </div>
            <!-- Card -->
            <div class="container mx-auto px-2">
                <!-- Grid layout cho các thẻ truyện -->
                <div class="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 xl:grid-cols-6 gap-4">
                    <!-- BookCard -->
                    <router-link v-for="novel in novels.slice(0, 6)"
                        :to="{ name: 'ReviewPage', params: { novelId: novel.novelId } }" class="block">
                        <YStoryCard :novel="novel" />
                    </router-link>
                </div>
            </div>

            <PagePagination :currentPage="1" :totalPages="2" />
        </section>

        <!-- Bình luận -->
        <div class="mx-2 lg:mx-40 mb">
            <!-- Khung nhập bình luận -->
            <hr class="mb-6" />

            <div class="relative flex items-center mb-6">
                <!-- Input -->
                <input type="text" placeholder="Hãy nêu ý kiến của bạn về truyện đi nào..."
                    class="flex-grow border border-gray-300 rounded-lg py-4 px-4 pr-12 focus:outline-none h-20" />
                <!-- Icon -->
                <button class="absolute right-4 text-blue-500 hover:text-blue-600">
                    <i class="fas fa-paper-plane text-2xl"></i>
                </button>
            </div>

            <!-- Bộ lọc -->
            <div class="flex justify-end mb-4">
                <select
                    class="border border-gray-300 rounded-md py-2 px-3 focus:outline-none focus:ring focus:ring-blue-200">
                    <option>Mới nhất</option>
                    <option>Cũ nhất</option>
                </select>
            </div>

            <!-- Danh sách bình luận -->
            <div class="space-y-4">
                <!-- Một bình luận -->
                <div class="">
                    <div class="bg-white border border-black rounded-lg p-4">
                        <div class="flex items-start">
                            <!-- Avatar -->
                            <img src="https://via.placeholder.com/50" alt="Avatar" class="w-12 h-12 rounded-full" />
                            <!-- Nội dung bình luận -->
                            <div class="ml-4 flex-grow">
                                <div class="flex justify-between items-center">
                                    <h3 class="font-semibold text-lg">Hoá Cảnh Đại Năng</h3>
                                    <button class="text-gray-500 hover:text-gray-700">
                                        <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" fill="none"
                                            viewBox="0 0 24 24" stroke="currentColor">
                                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                                                d="M6 12h12M6 6h12M6 18h12" />
                                        </svg>
                                    </button>
                                </div>
                                <p class="text-gray-600 mt-1">
                                    Truyện dở lắm đừng bấm vào phí cả thời gian.
                                </p>
                                <p class="text-gray-400 text-sm mt-2">
                                    Chương 1: Kẻ mà ai cũng biết là ai
                                </p>
                                <!-- Hành động -->
                                <div class="flex items-center mt-3 text-gray-500 space-x-4">
                                    <div class="flex items-center space-x-1">
                                        <i class="fa-sharp fa-regular fa-thumbs-up"></i>
                                        <span>20</span>
                                    </div>
                                    <div class="flex items-center space-x-1">
                                        <i class="fa-duotone fa-regular fa-comments"></i>
                                        <span>10</span>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>

                    <div class="relative flex items-center ml-6 mt-3 mb-6">
                        <!-- Input -->
                        <input type="text" placeholder="Trả lời bình luận..."
                            class="flex-grow border border-gray-300 rounded-lg p-4 focus:outline h-15" />
                        <!-- Icon -->
                        <button class="absolute right-4 text-blue-500 hover:text-blue-600">
                            <i class="fas fa-paper-plane text-2xl"></i>
                        </button>
                    </div>
                </div>

                <!-- Lặp lại bình luận -->
                <!-- Một bình luận -->
                <div class="">
                    <div class="bg-white border border-black rounded-lg p-4">
                        <div class="flex items-start">
                            <!-- Avatar -->
                            <img src="https://via.placeholder.com/50" alt="Avatar" class="w-12 h-12 rounded-full" />
                            <!-- Nội dung bình luận -->
                            <div class="ml-4 flex-grow">
                                <div class="flex justify-between items-center">
                                    <h3 class="font-semibold text-lg">Hoá Cảnh Đại Năng</h3>
                                    <button class="text-gray-500 hover:text-gray-700">
                                        <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" fill="none"
                                            viewBox="0 0 24 24" stroke="currentColor">
                                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                                                d="M6 12h12M6 6h12M6 18h12" />
                                        </svg>
                                    </button>
                                </div>
                                <p class="text-gray-600 mt-1">
                                    Truyện dở lắm đừng bấm vào phí cả thời gian.
                                </p>
                                <p class="text-gray-400 text-sm mt-2">
                                    Chương 1: Kẻ mà ai cũng biết là ai
                                </p>
                                <!-- Hành động -->
                                <div class="flex items-center mt-3 text-gray-500 space-x-4">
                                    <div class="flex items-center space-x-1">
                                        <i class="fa-sharp fa-regular fa-thumbs-up"></i>
                                        <span>20</span>
                                    </div>
                                    <div class="flex items-center space-x-1">
                                        <i class="fa-duotone fa-regular fa-comments"></i>
                                        <span>10</span>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>

                    <div class="bg-white border border-black rounded-lg p-4 mt-3 ml-6">
                        <div class="flex items-start">
                            <!-- Avatar -->
                            <img src="https://via.placeholder.com/50" alt="Avatar" class="w-12 h-12 rounded-full" />
                            <!-- Nội dung bình luận -->
                            <div class="ml-4 flex-grow">
                                <div class="flex justify-between items-center">
                                    <h3 class="font-semibold text-lg">Hoá Cảnh Đại Năng</h3>
                                    <button class="text-gray-500 hover:text-gray-700">
                                        <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" fill="none"
                                            viewBox="0 0 24 24" stroke="currentColor">
                                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                                                d="M6 12h12M6 6h12M6 18h12" />
                                        </svg>
                                    </button>
                                </div>
                                <p class="text-gray-600 mt-1">
                                    Truyện dở lắm đừng bấm vào phí cả thời gian.
                                </p>
                                <p class="text-gray-400 text-sm mt-2">
                                    Chương 1: Kẻ mà ai cũng biết là ai
                                </p>
                                <!-- Hành động -->
                                <div class="flex items-center mt-3 text-gray-500 space-x-4">
                                    <div class="flex items-center space-x-1">
                                        <i class="fa-sharp fa-regular fa-thumbs-up"></i>
                                        <span>20</span>
                                    </div>
                                    <div class="flex items-center space-x-1">
                                        <i class="fa-duotone fa-regular fa-comments"></i>
                                        <span>10</span>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>

                    <div class="relative flex items-center ml-6 mt-3">
                        <!-- Input -->
                        <input type="text" placeholder="Trả lời bình luận..."
                            class="flex-grow border border-gray-300 rounded-lg p-4 focus:outline h-15" />
                        <!-- Icon -->
                        <button class="absolute right-4 text-blue-500 hover:text-blue-600">
                            <i class="fas fa-paper-plane text-2xl"></i>
                        </button>
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>
<style scoped>
.reading-page {
    background-color: #fff8f8;
}

.content {
    line-height: 1.8;
}

.suggestions img {
    transition: transform 0.2s ease;
}

.suggestions img:hover {
    transform: scale(1.05);
}

.comment-item {
    border-top: 1px solid #ddd;
    padding-top: 8px;
}
</style>
