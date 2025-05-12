<script>
import { mapGetters } from "vuex";
import DOMPurify from 'dompurify';
import { getChapterById, increaseChapterView } from "../../services/contentService";
import { watchNovel } from "../../services/accountService";

// Import components
import YStoryCard from "../../components/storycard/YStoryCard.vue";
import PagePagination from "../../components/PagePagination.vue";
import Navigation from "../../components/Navigation.vue";
// --- IMPORT CommentSection ---
import CommentSection from "../../components/CommentSection.vue"
// Import Mixins (assuming DateFormatMixin provides formatedDate)
// import DateFormatMixin from '../../mixins/DateFormatMixin'; // <-- Uncomment/Use if you have it
import NovelMixin from "../../mixins/NovelMixin";


import PaymentModal from '../../components/PaymentModal.vue'
import CreatePinCodeModal from '../../components/authentication/CreatePinCodeModal.vue'

import PaymentMixin from "../../mixins/PaymentMixin";

export default {
    mixins: [NovelMixin, PaymentMixin],
    components: {
        YStoryCard,
        PagePagination,
        Navigation,
        CommentSection,
        PaymentModal,
        CreatePinCodeModal,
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
            hasIncreasedView: false,
            chapterData: {},
            chapterNumber: 0,
            accountId: this.$store.state.user ? this.$store.state.user.accountId : "", // Still needed for watchNovel
            readingTimer: null,
            hasRecordedRead: false,
            // Add toast data
            toast: {
                type: '', // success | error
                message: ''
            },
            isPaymentModalOpen: false,
            openCreatePinCodeModal: false,
            isDeposit: false,

        };
    },
    computed: {
        ...mapGetters(["chapters", "isLoggedIn", "user", "objectToHandlePay", "recommendNovelWithAI"]), // <-- Get user and isLoggedIn from Vuex
        currentChapterIndex() {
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

        novelId() {
            // Extract novel ID from chapter data - correct
            return this.chapterData?.novelId;
        },

        // Add toast class computed property
        toastClass() {
            return {
                'bg-green-500 text-white': this.toast.type === 'success',
                'bg-red-500 text-white': this.toast.type === 'error'
            }
        },

        isContentHtml() {
            if (this.chapterData && this.chapterData.content) {
                const content = this.chapterData.content;
                // Basic check for HTML tags.
                return /<[a-z][\s\S]*>/i.test(content);
            }
            return false;
        },
        sanitizedHtmlContent() {
            if (this.isContentHtml && this.chapterData && this.chapterData.content) {
                return DOMPurify.sanitize(this.chapterData.content, {
                    USE_PROFILES: { html: true },
                    ALLOWED_TAGS: [
                        'p', 'br', 'b', 'strong', 'i', 'em', 'u', 's', 'strike',
                        'a', 'ul', 'ol', 'li', 'blockquote', 'code', 'pre',
                        'h1', 'h2', 'h3', 'h4', 'h5', 'h6',
                        'img', 'span', 'div',
                    ],
                    ALLOWED_ATTR: [
                        'href', 'target', 'alt', 'src', 'title', // Common attributes
                        'class', // Allow class for Quill's formatting (e.g., ql-align-center)
                        'style', // For inline styles from Quill (e.g., color, background-color)
                        'dir',   // For text direction
                    ],
                });
            }
            return '';
        }
    },

    methods: {
        // Add formatedDate method if not using a mixin
        formatedDate(dateString) {
            if (!dateString) return '';
            const date = new Date(dateString);
            // Use Intl.DateTimeFormat for better localization if needed
            return date.toLocaleDateString('vi-VN', {
                day: '2-digit',
                month: '2-digit',
                year: 'numeric',
                hour: '2-digit',
                minute: '2-digit'
            });
        },
        // Add showToast method
        showToast(payload) { // Expect an object { message, type }
            console.log("Show Toast Event Received:", payload);
            if (typeof payload === 'string') {
                // Handle older string-based calls if necessary (for backward compatibility)
                this.toast.message = payload;
                this.toast.type = 'success'; // Assume success if only string provided
            } else if (payload && payload.message) {
                this.toast.message = payload.message;
                this.toast.type = payload.type || 'success'; // Default to success if type missing
            } else {
                console.warn("Received invalid payload for showToast:", payload);
                return; // Don't show toast if payload is invalid
            }


            if (this._toastTimeout) {
                clearTimeout(this._toastTimeout);
            }

            this._toastTimeout = setTimeout(() => {
                this.toast.message = '';
                this.toast.type = '';
                this._toastTimeout = null;
            }, 3000);
        },

        async fetchChapterById(chapterId) {
            try {
                const response = await getChapterById(chapterId);

                this.chapterData = response.payload;
                this.chapterNumber = response.payload.chapterNumber;
                this.startReadingTimer(); // Start timer after fetching chapter data

            } catch (error) {
                console.error("Error fetching chapter data:", error);

            }
        },

        // recordChapterRead() {
        //     // ... (existing logic) ...
        //     // Ensure accountId, novelId, chapterId are available and user is logged in
        //     if (this.isLoggedIn && this.user?.accountId && this.novelId && this.chapterId && !this.hasRecordedRead) {
        //         console.log(`Recording read for chapter ${this.chapterId} by account ${this.user.accountId}`);
        //         watchNovel(this.user.accountId, this.novelId, this.chapterId)
        //             .then(() => {
        //                 this.hasRecordedRead = true;
        //                 console.log("Successfully recorded chapter read");
        //             })
        //             .catch(error => console.error("Failed to record chapter read:", error));

        //         // Increase view count (assuming this should happen regardless of login or read timer)
        //         // Or maybe only if logged in? Your original code checks accountId here.
        //         console.log(`Increasing view count for chapter ${this.chapterId}`);
        //         increaseChapterView(this.user?.accountId || 'anonymous', this.novelId, this.chapterId) // Pass accountId or 'anonymous'
        //             .then(() => console.log("Successfully recorded chapter view"))
        //             .catch(error => console.error("Failed to record chapter view:", error));

        //     } else {
        //         console.log("Skipping recordChapterRead: not logged in or missing data or already recorded.", {
        //             isLoggedIn: this.isLoggedIn,
        //             accountId: this.user?.accountId,
        //             novelId: this.novelId,
        //             chapterId: this.chapterId,
        //             hasRecordedRead: this.hasRecordedRead
        //         });

        //         // Ensure view count is still potentially increased even for guests if needed
        //         if (this.novelId && this.chapterId) {
        //             increaseChapterView(this.user?.accountId || 'anonymous', this.novelId, this.chapterId)
        //                 .then(() => console.log("Successfully recorded chapter view (guest/fallback)"))
        //                 .catch(error => console.error("Failed to record chapter view (guest/fallback):", error));
        //         }
        //     }
        // },

        startReadingTimer() {
            if (this.hasIncreasedView) {
                console.log("Reading timer already started, skipping.");
                return; // Skip if already started
            }
            
            // Clear any existing timer
            if (this.readingTimer) {
                clearTimeout(this.readingTimer);
            }

            this.hasRecordedRead = false; // Reset for the new chapter
            // Set a timer to mark the chapter as read after X seconds (e.g., 30s for watchNovel)
            // View count can potentially be increased immediately or after a shorter duration.
            // Let's trigger view count increase here on load and use timer for watchNovel.
            // This requires splitting the increaseChapterView call.

            // Increase view count immediately or shortly after load
            if (this.novelId && this.chapterId) { // Ensure IDs exist
                // You might want a small delay or check if content loaded before counting view
                // setTimeout(() => { // Optional slight delay
                console.log(`Increasing view count for chapter ${this.chapterId} on load`);
                increaseChapterView(this.user?.accountId || 'anonymous', this.novelId, this.chapterId)
                    .then(() => {
                        console.log("Successfully recorded chapter view on load")
                        this.hasIncreasedView= true;
                    })
                    .catch(error => console.error("Failed to record chapter view on load:", error));
                    
                // }, 1000); // Example: 1-second delay
            }


            // Set timer for 'watchNovel' (marking as read after minimum reading time)
            // Only set if user is logged in, as watchNovel is tied to account
            if (this.isLoggedIn && this.user?.accountId && this.novelId && this.chapterId) {
                console.log("Starting reading timer for watchNovel...");
                this.readingTimer = setTimeout(() => {
                    // Check again if user is still logged in and on the same chapter
                    if (this.isLoggedIn && this.user?.accountId && this.chapterId === this.$route.params.chapterId && !this.hasRecordedRead) {
                        console.log("Timer finished, recording chapter read via watchNovel...");
                        watchNovel(this.user.accountId, this.novelId, this.chapterId)
                            .then(() => {
                                this.hasRecordedRead = true;
                                console.log("Successfully recorded chapter read via timer");
                            })
                            .catch(error => console.error("Failed to record chapter read via timer:", error));
                    } else {
                        console.log("Skipping watchNovel after timer: user logged out, changed chapter, or already recorded.");
                    }
                }, 30000); // 30 seconds for watchNovel
            } else {
                console.log("Skipping watchNovel timer: user not logged in or missing data.");
            }
        },

        redirectToTopup() {
            // Check if the user has a pincode
            if (this.user?.pinCodeEnable) {
                this.isPaymentModalOpen = false
                // this.showToast('Chuyển đến trang nạp tiền...', 'success')
                this.$router.push('/payment')
            } else {
                this.isPaymentModalOpen = false;
                this.isDeposit = true; // Set isDeposit to true
                console.log("isDeposit: ", this.isDeposit);
                this.openCreatePinCodeModal = true;
            }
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

        async handlePayWithPinCode(pincode) {
            console.log("Handling payment with pin code:", pincode);
            this.objectToHandlePay.verifyString = pincode;
            const isDone = await this.handlePay(this.objectToHandlePay);
            console.log("Payment result:", isDone);
            if(!isDone) {
                this.isPaymentModalOpen = true;
            }
        },

        handleCreatePinCode({ isDeposit }) {
            this.openCreatePinCodeModal = true;
            console.log("isDeposit: ", isDeposit);
            this.isDeposit = isDeposit; // Convert to boolean
            console.log("isDeposit: ", this.isDeposit);
        },
    },
    watch: {
        "$route.params.chapterId": {
            immediate: true,
            async handler(newChapterId, oldChapterId) {
                if (newChapterId && newChapterId !== oldChapterId) {
                    console.log(`Chapter ID changed from ${oldChapterId} to ${newChapterId}. Re-fetching chapter`);
                    // Clear timer and record read for the OLD chapter before navigating
                    if (this.readingTimer && oldChapterId && this.isLoggedIn && this.user?.accountId && this.novelId && !this.hasRecordedRead) {
                        clearTimeout(this.readingTimer);
                        console.log(`Chapter changed, recording read for old chapter ${oldChapterId}`);
                        watchNovel(this.user.accountId, this.novelId, oldChapterId)
                            .then(() => console.log(`Successfully recorded read for old chapter ${oldChapterId}`))
                            .catch(error => console.error(`Failed to record read for old chapter ${oldChapterId}:`, error));
                    }
                    if (this.readingTimer) {
                        clearTimeout(this.readingTimer); // Ensure timer is cleared
                        this.readingTimer = null;
                    }
                    this.hasRecordedRead = false; // Reset for the new chapter

                    // Reset data for the new chapter
                    this.chapterData = {};
                    this.chapterNumber = 0;

                    // await this.fetchChapterById(newChapterId); // This method now also
                    this.checkPremium();

                } else if (newChapterId && newChapterId === oldChapterId) {
                    console.log("Chapter ID is the same, skipping re-fetch in watcher.");
                    // Restart timer if component was somehow remounted for same chapter without watcher firing
                    if (!this.readingTimer) {
                        console.log("Reading timer not active, restarting for current chapter.");
                        this.startReadingTimer();
                    }
                }
            },
        },
        // Watch for login state changes to potentially record read for current chapter
        isLoggedIn(newValue, oldValue) {
            if (newValue !== oldValue && newValue === true && this.user?.accountId) {
                console.log("User logged in. Attempting to record read for current chapter if timer already expired or leaving.");
                // If user logs in while on the page, attempt to record read if timer finished
                // or if they navigate away shortly after logging in.
                // The beforeUnmount hook and the timer logic should handle this,
                // but an explicit check here might be useful if timing is critical.
                // For simplicity, rely on the timer and beforeUnmount logic for now.
            }
            if (newValue !== oldValue && newValue === false) {
                console.log("User logged out. Clearing read timer.");
                if (this.readingTimer) {
                    clearTimeout(this.readingTimer);
                    this.readingTimer = null;
                }
                this.hasRecordedRead = false; // Reset for logout
            }
        },
        // Watch for user data change (e.g. after login)
        user(newValue, oldValue) {
            if (newValue?.accountId !== oldValue?.accountId) {
                console.log("User data changed. Account ID:", newValue?.accountId);
                // If user logs in while on the page, ensure accountId for watchNovel/increaseView is updated
                this.accountId = newValue?.accountId;
                // Timer logic and beforeUnmount already reference this.user?.accountId, so they should pick up the change.
            }
        }
    },
    async mounted() {
        // Fetch chapter data based on chapterID prop
        // await this.fetchChapterById(this.chapterId);

        // Check Premium state
        this.checkPremium();
        // this.fetchNovels();
        // this.fetchBookData(this.bookID);

        if (this.recommendNovelWithAI && this.recommendNovelWithAI.length > 0) {
            const novelIds = this.recommendNovelWithAI.map((novel) => novel.novelId);
            this.fetchNovelsByIds(novelIds);
        } else {
            console.log("No recommended novels found or still loading.");
        }
    },
    beforeUnmount() {
        // Clear the timer
        if (this.readingTimer) {
            clearTimeout(this.readingTimer);
            this.readingTimer = null; // Clear reference
        }

        // *** Record read for the CURRENT chapter if not already recorded when leaving the page ***
        // This handles cases where the user leaves before the timer finishes.
        if (!this.hasRecordedRead && this.isLoggedIn && this.user?.accountId && this.novelId && this.chapterId) {
            console.log(`Component unmounting, recording read for chapter ${this.chapterId}`);
            // Do not await here as component is unmounting
            watchNovel(this.user.accountId, this.novelId, this.chapterId)
                .then(() => console.log("Successfully recorded chapter read on unmount"))
                .catch(error => console.error("Failed to record chapter read on unmount:", error));
        }
        // View count increase is handled on load or by timer (if needed for specific logic),
        // usually not needed again on unmount unless you have complex logic.
    },
    // Optional: Add beforeRouteLeave guard for better timing control on navigation away
    beforeRouteLeave(to, from, next) {
        // Similar logic to beforeUnmount for recording read on navigation away
        if (this.readingTimer) {
            clearTimeout(this.readingTimer);
            this.readingTimer = null;
        }
        if (!this.hasRecordedRead && this.isLoggedIn && this.user?.accountId && this.novelId && this.chapterId) {
            console.log(`Leaving route, recording read for chapter ${this.chapterId}`);
            watchNovel(this.user.accountId, this.novelId, this.chapterId)
                .then(() => console.log("Successfully recorded chapter read before leaving"))
                .catch(error => console.error("Failed to record chapter read before leaving:", error))
                .finally(() => {
                    // Important: call next() only after attempting the API call
                    next();
                });
        } else {
            next(); // Continue navigation immediately
        }
    }
};
</script>

<template>
    <div class="reading-page pb-20">
        <!-- Toast -->
        <div v-if="toast.message" :class="toastClass"
            class="fixed bottom-4 right-4 px-4 py-2 rounded shadow-md z-[1050]">
            {{ toast.message }}
        </div>

        <!-- Header -->
        <!-- Removed static image, maybe replace with novel cover? -->
        <img src="../../assets/images/bg-chapter6.jpg" alt="" class="w-full h-64 object-cover" />

        <div class="flex justify-center header mt-4 py-4 px-6 whitespace-nowrap">
            <div class="text-center rounded-lg border-2 border-black p-5">
                <h2 class="text-gray-500 text-xl font-semibold">
                    {{ chapterData.authorName || 'Loading Author...' }}
                    <!-- Use chapterData's authorName if available -->
                </h2>
                <h1 class="text-3xl font-bold cursor-pointer" @click="navigateToReview">{{ chapterData.novelTitle ||
                    novelTitle || 'Loading Novel...' }}</h1>
                <!-- Use novelTitle prop or chapterData title -->
                <p class="text-gray-700 text-xl mt-1">
                    Chương {{ chapterData.chapterNumber || chapterNumber || '...' }}: {{ chapterData.title || 'Loading Chapter Title...' }}
                </p>
                <!-- Action buttons - placeholders for now -->
                <div class="flex gap-4 mt-3 whitespace-nowrap">
                    <button class="flex-1 flex items-center border-2 border-black px-4 py-1 rounded justify-center">
                        <i class="fas fa-cog mr-2"></i> CÀI ĐẶT
                    </button>
                    <!-- Link to novel table of contents (ReviewPage) -->
                    <router-link v-if="novelId" :to="{ name: 'ReviewPage', params: { novelId: novelId } }"
                        class="flex-1 flex items-center border-2 border-black px-4 py-1 rounded justify-center hover:bg-gray-100 transition">
                        <i class="fas fa-list mr-2"></i> MỤC LỤC
                    </router-link>
                    <button class="flex-1 flex items-center border-2 border-black px-4 py-1 rounded justify-center">
                        <i class="fa-regular fa-bookmark mr-2"></i> LƯU
                    </button>
                </div>
            </div>
        </div>

        <!-- Modal thanh toán -->
        <PaymentModal v-model="isPaymentModalOpen" :balance="user?.balance" :preventClose="true"
            :inReadingPage="true" @pay="handlePayWithPinCode" @topup="redirectToTopup" @createPinCode="handleCreatePinCode">
            <template #footer>
                <div class="text-center mt-4">
                    <button @click="redirectToPreviousPage"
                        class="px-4 py-2 bg-gray-200 text-gray-700 rounded hover:bg-gray-300 transition">
                        Quay lại
                    </button>
                </div>
            </template>
        </PaymentModal>

        <CreatePinCodeModal :isOpen="openCreatePinCodeModal" :accountId="user?.accountId || ''"
        :isDeposit="isDeposit" @close="openCreatePinCodeModal = false" />

        <!-- Toast -->
        <div v-if="toast.message" :class="toastClass"
            class="fixed bottom-4 right-4 px-4 py-2 rounded shadow-md z-[1050]">
            {{ toast.message }}
        </div>

        <!-- Điều hướng chương -->
        <Navigation :novelTitle="novelTitle" :chapterNumber="chapterNumber" :chaptersLength="chapters.length"
            :previousChapterId="previousChapterId" :nextChapterId="nextChapterId" :authorName="authorName" />

        <!-- Nội dung chương -->
        <!-- Apply base styling. If Tailwind Typography is available, 
        you might add 'prose prose-xl max-w-none' for enhanced HTML rendering. -->
        <div class="content p-6 md:mx-20 lg:mx-40 border-t-2">
            <div v-if="chapterData && chapterData.content">
                <!-- Render as HTML if content is HTML -->
                <div v-if="isContentHtml"
                     v-html="sanitizedHtmlContent"
                     class="text-gray-800 leading-relaxed text-xl text-justify">
                </div>
                <!-- Render as plain text otherwise -->
                <p v-else
                   class="text-gray-800 leading-relaxed whitespace-pre-line text-xl text-justify">
                    {{ chapterData.content }}
                </p>
            </div>
            <div v-else class="text-center text-gray-600 py-10">
                Đang tải nội dung chương...
            </div>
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
                <!-- Grid layout for story cards -->
                <div v-if="recommendedNovels && recommendedNovels.length > 0"
                    class="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-5 gap-4">
                    <!-- Use the recommendedNovels from NovelMixin, limit to 6 -->
                    <router-link v-for="novel in recommendedNovels.slice(0, 5)" :key="novel.novelId"
                        :to="{ name: 'ReviewPage', params: { novelId: novel.novelId } }" class="block">
                        <YStoryCard :novel="novel" />
                    </router-link>
                </div>
                <div v-else-if="recommendedNovels" class="text-center text-gray-600 py-10">
                    Không tìm thấy truyện đề xuất.
                </div>
                <div v-else class="text-center text-gray-600 py-10">
                    Đang tải truyện đề xuất...
                </div>
            </div>

            <!-- Pagination for recommended novels - currently static, connect to NovelMixin pagination if implemented -->
            <!-- <PagePagination :currentPage="1" :totalPages="2" /> -->
        </section>

        <!-- Comment Section Component -->
        <div class="px-2 md:mx-20 lg:mx-40">
            <CommentSection v-if="chapterId" :targetId="chapterId" targetType="CHAPTER" :formatedDate="formatedDate"
                @show-toast="showToast" :initialRepliesLimit="2" /> <!-- Optional: Override default limit -->
            <div v-else class="text-center text-gray-500 py-5">
                Đang tải ID chương để hiển thị bình luận...
            </div>
        </div>
        <GifPickerModal :isVisible="isGifPickerVisible" @close="isGifPickerVisible = false"
            @gif-selected="insertGifMain" />
    </div>
</template>
<style scoped>
.reading-page {
    background-color: #fff8f8;
    /* Ensure padding/margins match ReviewPage if you want the same look */
}

/* Add ReviewPage's background style if desired */
/* .reading-page {
    background-image: url("../../assets/images/bg-1.png");
    background-size: cover;
    background-position: center;
    background-attachment: fixed;
} */


.content {
    line-height: 1.8;
    /* Ensure padding/margins match ReviewPage chapter list area if desired */
}

.suggestions img {
    transition: transform 0.2s ease;
}

.suggestions img:hover {
    transform: scale(1.05);
}
</style>