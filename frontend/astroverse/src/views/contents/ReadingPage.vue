<script>
// Import necessary services
import { getChapterById, increaseChapterView } from "../../services/contentService";
import { watchNovel } from "../../services/accountService";
// Import comment services
import { getCommentTreeByTarget, createComment } from '../../services/contentService';


// Import components
import YStoryCard from "../../components/storycard/YStoryCard.vue";
import PagePagination from "../../components/PagePagination.vue";
import Navigation from "../../components/Navigation.vue";
// Import CommentItem
import CommentItem from "../../components/CommentItem.vue";
import GifPickerModal from '../../components/GifPickerModal.vue';
// Import Mixins (assuming DateFormatMixin provides formatedDate)
// import DateFormatMixin from '../../mixins/DateFormatMixin'; // <-- Uncomment/Use if you have it
import NovelMixin from "../../mixins/NovelMixin";
import { mapGetters } from "vuex";

export default {
    // mixins: [NovelMixin, DateFormatMixin], // <-- Include DateFormatMixin if it exists
    mixins: [NovelMixin], // Assuming you'll add formatedDate method manually if not using mixin
    components: {
        YStoryCard,
        PagePagination,
        Navigation,
        CommentItem, // <-- Register CommentItem
        GifPickerModal,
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
    },
    data() {
        return {
            chapterData: {},
            chapterNumber: 0,

            // Remove static comments and newComment data
            // comments: [ /* ... */ ],
            // newComment: "",

            accountId: this.$store.state.user ? this.$store.state.user.accountId : "", // Still needed for watchNovel

            readingTimer: null,
            hasRecordedRead: false,

            // Add comment-related data properties (like ReviewPage)
            commentsData: [], // This will store the fetched comment tree for the chapter
            isLoadingComments: false, // State for loading comments
            newCommentText: '', // Data property for the comment input
            isSubmittingComment: false, // State to track comment submission

            // Add toast data
            toast: {
                type: '', // success | error
                message: ''
            },
            isGifPickerVisible: false,
        };
    },
    computed: {
        ...mapGetters(["chapters", "isLoggedIn", "user"]), // <-- Get user and isLoggedIn from Vuex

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

        // Add total comment count computed property (like ReviewPage)
        totalCommentCount() {
            if (!this.commentsData || !Array.isArray(this.commentsData)) {
                return 0;
            }

            // Helper function to count comments recursively
            const countNestedComments = (comments) => {
                if (!comments || !Array.isArray(comments)) {
                    return 0;
                }

                let count = comments.length;

                // Add counts from all replies recursively
                for (const comment of comments) {
                    if (comment.replies && Array.isArray(comment.replies)) {
                        count += countNestedComments(comment.replies);
                    }
                }

                return count;
            };

            return countNestedComments(this.commentsData);
        },

        // Add toast class computed property
        toastClass() {
            return {
                'bg-green-500 text-white': this.toast.type === 'success',
                'bg-red-500 text-white': this.toast.type === 'error'
            }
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

                // *** Trigger comment fetching after chapter data is loaded ***
                if (this.chapterData?.chapterId) {
                    await this.fetchComments(this.chapterData.chapterId);
                } else {
                    console.warn("Chapter data missing chapterId, cannot fetch comments.");
                    this.commentsData = [];
                }

            } catch (error) {
                console.error("Error fetching chapter data:", error);
                // Optionally clear comments on chapter fetch error
                this.commentsData = [];
            }
        },

        // Add fetchComments method (adapted from ReviewPage)
        async fetchComments(targetId) {
            if (!targetId) {
                console.log("Cannot fetch comments without targetId (chapterId).");
                this.commentsData = [];
                return;
            }
            console.log("Fetching comments for chapter ID:", targetId);
            this.isLoadingComments = true;
            this.commentsData = []; // Clear previous comments

            try {
                // Call the API function for comments, targetting the CHAPTER
                // Make sure targetType is correct for your backend
                const response = await getCommentTreeByTarget(targetId, 'CHAPTER'); // *** VERIFY 'CHAPTER' with backend ***
                console.log("Chapter comment tree response:", response);

                if (response && response.payload) {
                    // Assuming the payload is an array of root comments with nested replies
                    this.commentsData = response.payload;
                    // No need to fetch author details separately if payload includes authorName/Avatar
                } else {
                    this.commentsData = [];
                }

            } catch (error) {
                console.error("Error fetching chapter comment tree:", error);
                this.commentsData = [];
                this.showToast('Không thể tải bình luận chương.', 'error');
            } finally {
                this.isLoadingComments = false;
            }
        },

        // Add postComment method (adapted from ReviewPage)
        async postComment() {
            // ... (existing login, validation, and submitting checks) ...

            if (!this.isLoggedIn || !this.user || !this.user.accountId) {
                this.showToast('Bạn cần đăng nhập để bình luận.', 'error');
                return;
            }

            const trimmedCommentText = this.newCommentText.trim();
            if (!trimmedCommentText) {
                this.showToast('Bình luận không được để trống.', 'error');
                return;
            }

            if (!this.chapterData?.chapterId) {
                this.showToast('Không thể gửi bình luận. Dữ liệu chương không đầy đủ.', 'error');
                console.error("Cannot post comment: chapter data missing targetId");
                return;
            }

            if (this.isSubmittingComment) {
                return;
            }

            this.isSubmittingComment = true;

            try {
                const commentDataPayload = {
                    content: trimmedCommentText,
                    status: 'ACTIVE',
                    authorId: this.user.accountId,
                    targetId: this.chapterData.chapterId,
                    targetType: 'CHAPTER', // <-- VERIFY THIS CASE WITH BACKEND
                    parentCommentId: null,
                };

                console.log("Attempting to post top-level chapter comment:", commentDataPayload);

                const response = await createComment(commentDataPayload);

                console.log("Top-level Chapter Comment post response:", response);

                if (response && response.status === 201 && response.payload) {
                    const newComment = response.payload;

                    // *** FIX: Decorate the new comment object with logged-in user's display info ***
                    // This ensures it displays correctly immediately in the UI
                    if (this.user) {
                        newComment.authorName = this.user.alias || 'Unknown User'; // Use username from Vuex state
                        newComment.authorAvatar = this.user.avatarUrl || 'default_avatar.png'; // Use avatarUrl from Vuex state
                        newComment.authorId = this.user.accountId; // Ensure authorId is also consistent
                    } else {
                        // Fallback (should ideally not happen if isLoggedIn check passes, but for robustness)
                        newComment.authorName = 'Unknown User';
                        newComment.authorAvatar = 'default_avatar.png';
                        // Keep authorId from payload or set to 'anonymous' if needed
                        newComment.authorId = newComment.authorId || 'anonymous';
                    }


                    // Ensure necessary properties exist for frontend display/recursion
                    if (typeof newComment.likesCount === 'undefined') newComment.likesCount = 0;
                    if (!newComment.created) newComment.created = new Date().toISOString(); // Fallback timestamp
                    if (!Array.isArray(newComment.replies)) newComment.replies = []; // Ensure it's an array


                    // Add the new top-level comment to the beginning of the commentsData array
                    this.commentsData.unshift(newComment);
                    console.log("commentsData after unshift (new top-level comment):", this.commentsData);


                    this.showToast('Bình luận của bạn đã được gửi!', 'success');
                    this.newCommentText = ''; // Clear the input field


                } else {
                    const errorMessage = response?.message || 'Không thể gửi bình luận chương. Vui lòng thử lại.';
                    this.showToast(errorMessage, 'error');
                }

            } catch (error) {
                console.error("Error posting top-level chapter comment:", error);
                this.showToast('Đã xảy ra lỗi khi gửi bình luận chương.', 'error');
            } finally {
                this.isSubmittingComment = false;
            }
        },

        // Add handleReplyPosted method (adapted from ReviewPage)
        handleReplyPosted(payload) {
            console.log("Received reply-posted event for chapter comment:", payload);
            const { parentCommentId, reply } = payload;

            // Decorate the reply first (moved from CommentItem for consistency maybe?)
            // Or keep decoration in CommentItem, it's fine either way.
            if (!reply.authorName && this.user.username) reply.authorName = this.user.username;
            if (!reply.authorAvatar && this.user.avatarUrl) reply.authorAvatar = this.user.avatarUrl;
            // Ensure basic properties for display
            if (typeof reply.likesCount === 'undefined') reply.likesCount = 0;
            if (!reply.created) reply.created = new Date().toISOString();
            if (!Array.isArray(reply.replies)) reply.replies = [];


            const addReplyToTree = (commentList, parentId, newReply) => {
                if (!commentList || !Array.isArray(commentList)) return false; // Guard against non-arrays
                for (let i = 0; i < commentList.length; i++) {
                    const comment = commentList[i];
                    if (comment.commentId === parentId) {
                        // Found the parent comment
                        if (!Array.isArray(comment.replies)) {
                            // Ensure replies array exists and is reactive
                            // Using this.$set is robust if simple assignment fails reactivity
                            // this.$set(comment, 'replies', []);
                            // However, simply assigning often works if the parent object is reactive
                            comment.replies = [];
                            console.warn(`Comment ${comment.commentId} replies was not an array. Initialized.`);
                        }
                        // *** Use push for reactivity ***
                        comment.replies.push(newReply);
                        console.log(`Added reply to chapter comment ${parentId}. New replies count: ${comment.replies.length}`);
                        return true; // Reply added
                    }
                    // Recursively search in replies
                    // Make sure comment.replies exists before recursing
                    if (comment.replies && comment.replies.length > 0 && addReplyToTree(comment.replies, parentId, newReply)) {
                        return true; // Reply added in a nested level
                    }
                }
                return false; // Parent not found in this branch
            };

            // Start the recursive search from the root comments
            const added = addReplyToTree(this.commentsData, parentCommentId, reply);
            if (!added) {
                console.error(`Failed to find parent comment ${parentCommentId} to add reply.`);
            }
        },

        recordChapterRead() {
            // ... (existing logic) ...
            // Ensure accountId, novelId, chapterId are available and user is logged in
            if (this.isLoggedIn && this.user?.accountId && this.novelId && this.chapterId && !this.hasRecordedRead) {
                console.log(`Recording read for chapter ${this.chapterId} by account ${this.user.accountId}`);
                watchNovel(this.user.accountId, this.novelId, this.chapterId)
                    .then(() => {
                        this.hasRecordedRead = true;
                        console.log("Successfully recorded chapter read");
                    })
                    .catch(error => console.error("Failed to record chapter read:", error));

                // Increase view count (assuming this should happen regardless of login or read timer)
                // Or maybe only if logged in? Your original code checks accountId here.
                console.log(`Increasing view count for chapter ${this.chapterId}`);
                increaseChapterView(this.user?.accountId || 'anonymous', this.novelId, this.chapterId) // Pass accountId or 'anonymous'
                    .then(() => console.log("Successfully recorded chapter view"))
                    .catch(error => console.error("Failed to record chapter view:", error));

            } else {
                console.log("Skipping recordChapterRead: not logged in or missing data or already recorded.", {
                    isLoggedIn: this.isLoggedIn,
                    accountId: this.user?.accountId,
                    novelId: this.novelId,
                    chapterId: this.chapterId,
                    hasRecordedRead: this.hasRecordedRead
                });

                // Ensure view count is still potentially increased even for guests if needed
                if (this.novelId && this.chapterId) {
                    increaseChapterView(this.user?.accountId || 'anonymous', this.novelId, this.chapterId)
                        .then(() => console.log("Successfully recorded chapter view (guest/fallback)"))
                        .catch(error => console.error("Failed to record chapter view (guest/fallback):", error));
                }
            }
        },

        startReadingTimer() {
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
                    .then(() => console.log("Successfully recorded chapter view on load"))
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
        insertGifMain(gif) {
            const gifUrl = gif?.images?.fixed_height?.url || gif?.images?.original?.url;
            if (!gifUrl) {
                 console.error("Selected GIF has no suitable URL:", gif);
                 this.showToast({ message: 'Không thể lấy URL cho GIF đã chọn.', type: 'error' });
                return;
            }
             const markdown = ` ![GIF](${gifUrl}) `; // Add spaces for potential separation
             const textarea = this.$refs.commentInput; // Use the correct ref

            if (textarea) {
                 const start = textarea.selectionStart;
                 const end = textarea.selectionEnd;
                 const currentText = this.newCommentText;

                 this.newCommentText = currentText.substring(0, start) + markdown + currentText.substring(end);

                 this.$nextTick(() => {
                     const newCursorPos = start + markdown.length;
                     textarea.selectionStart = newCursorPos;
                     textarea.selectionEnd = newCursorPos;
                     textarea.focus();
                 });
            } else {
                 this.newCommentText += markdown;
            }
             // Modal closes itself via emit, just ensure state is false
            // this.isGifPickerVisible = false;
        }

        // Remove addComment method
        // addComment() { /* ... */ }
    },
    watch: {
        "$route.params.chapterId": {
            immediate: true,
            async handler(newChapterId, oldChapterId) {
                if (newChapterId && newChapterId !== oldChapterId) {
                    console.log(`Chapter ID changed from ${oldChapterId} to ${newChapterId}. Re-fetching chapter and comments.`);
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
                    this.commentsData = []; // Clear old comments
                    this.newCommentText = ''; // Clear comment input

                    await this.fetchChapterById(newChapterId); // This method now also fetches comments
                    // No need to call fetchComments directly here, fetchChapterById does it.
                } else if (newChapterId && newChapterId === oldChapterId) {
                    console.log("Chapter ID is the same, skipping re-fetch in watcher.");
                    // If component is reused for same chapterId (less likely), ensure comments are loaded
                    if (this.commentsData.length === 0 && !this.isLoadingComments) {
                        console.log("Comments not loaded for current chapter, fetching...");
                        await this.fetchComments(newChapterId);
                    }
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
    mounted() {
        // Initial fetch is handled by the immediate watcher on chapterId
        console.log("ReadingPage mounted. Initial chapter/comment fetch triggered by chapterId watcher.");
        // Ensure view count is increased on mount if not handled by watcher
        if (!this.$route.params.chapterId || (this.$route.params.chapterId === this.chapterData?.chapterId && !this.chapterData?.content)) {
            // If watcher somehow didn't trigger or data isn't loaded yet
            this.fetchChapterById(this.$route.params.chapterId);
        }

        // The timer for watchNovel starts inside fetchChapterById
        // The immediate view count increase is also inside fetchChapterById/startReadingTimer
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
                <h1 class="text-3xl font-bold">{{ chapterData.novelTitle || novelTitle || 'Loading Novel...' }}</h1>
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

        <!-- Điều hướng chương -->
        <Navigation :novelTitle="novelTitle" :chapterNumber="chapterNumber" :chaptersLength="chapters.length"
            :previousChapterId="previousChapterId" :nextChapterId="nextChapterId" />

        <!-- Nội dung chương -->
        <div class="content p-6 md:mx-20 lg:mx-40 border-t-2">
            <p v-if="chapterData && chapterData.content"
                class="text-gray-800 leading-relaxed whitespace-pre-line text-xl text-justify">
                {{ chapterData.content }}
            </p>
            <div v-else class="text-center text-gray-600 py-10">
                Đang tải nội dung chương...
            </div>
        </div>


        <!-- Điều hướng chương -->
        <Navigation :novelTitle="novelTitle" :chapterNumber="chapterNumber" :chaptersLength="chapters.length"
            :previousChapterId="previousChapterId" :nextChapterId="nextChapterId" />


        <!-- Recommended Stories Section -->
        <!-- Re-using the NovelMixin's novels data -->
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
                <div v-if="novels && novels.length > 0"
                    class="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 xl:grid-cols-6 gap-4">
                    <!-- Use the recommendedNovels from NovelMixin, limit to 6 -->
                    <router-link v-for="novel in recommendedNovels.slice(0, 6)" :key="novel.novelId"
                        :to="{ name: 'ReviewPage', params: { novelId: novel.novelId } }" class="block">
                        <YStoryCard :novel="novel" />
                    </router-link>
                </div>
                <div v-else-if="novels" class="text-center text-gray-600 py-10">
                    Không tìm thấy truyện đề xuất.
                </div>
                <div v-else class="text-center text-gray-600 py-10">
                    Đang tải truyện đề xuất...
                </div>
            </div>

            <!-- Pagination for recommended novels - currently static, connect to NovelMixin pagination if implemented -->
            <!-- <PagePagination :currentPage="1" :totalPages="2" /> -->
        </section>

        <!-- Comment section (adapted from ReviewPage) -->
        <!-- Use ref for scrolling if needed, maybe scroll to top comment input? -->
        <div ref="commentSection" class="mx-2 lg:mx-40 mt-6 p-8 bg-white rounded-lg border-2 border-black">
            <h2 class="text-2xl font-bold text-blue-600 mb-6">Bình luận chương ({{ totalCommentCount || 0 }})</h2>
            <!-- Use chapter comment count -->

            <!-- Top-level Comment Input Area -->
            <div
                class="mb-6 flex items-center border border-gray-300 rounded-lg bg-gray-50 focus-within:ring-2 focus-within:ring-blue-500">
                <input
        ref="commentInput" 
        type="text"
        placeholder="Hãy bình luận (dán link GIF hoặc dùng ![alt](link.gif))..."
        class="flex-1 p-4 text-gray-900 bg-transparent border-none focus:outline-none"
        v-model="newCommentText"
        @keyup.enter="postComment" />

    <!-- GIF Picker Button -->
    <button
        type="button"
        @click="isGifPickerVisible = true"
        title="Chọn GIF"
        class="p-2 text-gray-500 hover:text-blue-500 transition rounded-full hover:bg-gray-100 mr-2"
        v-if="isLoggedIn"
    >
         <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
           <path stroke-linecap="round" stroke-linejoin="round" d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z" />
         </svg>
    </button>

    <button
        class="w-auto px-6 py-2.5 text-white bg-blue-500 rounded-lg hover:bg-blue-600 focus:outline-none disabled:opacity-50 disabled:cursor-not-allowed"
        @click="postComment" :disabled="isSubmittingComment || !isLoggedIn || !newCommentText.trim()">
        Gửi
    </button>
            </div>
            <p v-if="!isLoggedIn" class="text-sm text-red-500 text-center mb-4">
                Đăng nhập để gửi bình luận.
            </p>

            <!-- Filter - Optional for chapters, remove if not needed -->
            <!-- <div class="flex justify-end mb-4">
                <select
                    class="border border-gray-300 rounded-md py-2 px-3 focus:outline-none focus:ring focus:ring-blue-200">
                    <option>Mới nhất</option>
                    <option>Cũ nhất</option>
                </select>
            </div> -->

            <!-- Display Fetched Comments (Top Level) -->
            <div class="space-y-6">
                <div v-if="isLoadingComments" class="text-center text-gray-600 py-10">
                    Đang tải bình luận chương...
                </div>
                <div v-else-if="commentsData && commentsData.length > 0">
                    <CommentItem v-for="comment in commentsData" :key="comment.commentId" :comment="comment" :depth="0"
                        :formatedDate="formatedDate" :initialRepliesLimit="2" @show-toast="showToast"
                        @reply-posted="handleReplyPosted" />
                </div>
                <div v-else class="text-center text-gray-600 py-10">
                    Chưa có bình luận nào cho chương này. Hãy là người đầu tiên!
                </div>
            </div>
        </div>
        <GifPickerModal
    :isVisible="isGifPickerVisible"
    @close="isGifPickerVisible = false"
    @gif-selected="insertGifMain"
/>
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
    /* For content, maybe narrower than comments section? */
}

.suggestions img {
    transition: transform 0.2s ease;
}

.suggestions img:hover {
    transform: scale(1.05);
}

/* Remove comment-item specific styles if CommentItem component handles them */
/* .comment-item {
    border-top: 1px solid #ddd;
    padding-top: 8px;
} */

/* Add spacing for comment replies if not handled by CommentItem */
/* .comment-item .ml-6 {
    margin-left: 1.5rem;
} */

/* Remove hardcoded styles that are now handled by CommentItem or global styles */
/* .bg-white.border.border-black.rounded-lg.p-4 { ... } */
/* .relative.flex.items-center.ml-6.mt-3.mb-6 { ... } */
/* .bg-white.border.border-black.rounded-lg.p-4.mt-3.ml-6 { ... } */

/* Match comment section container padding/margin to ReviewPage */
.mx-2.lg\:mx-40 {
    /* Example from ReviewPage: px-16 max-md:px-0 */
    /* Need to adjust based on desired page width */
}

/* Ensure comment input height is consistent */
/* .h-20 { height: 5rem; } */
/* .h-15 { height: 3.75rem; } */
/* Adjust these if using static heights */
</style>