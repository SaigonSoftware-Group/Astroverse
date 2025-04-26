<script>
// Import Services
import { getCommentTreeByTarget, createComment } from '../services/contentService'; // Adjust path as needed
// Import Components
import CommentItem from './CommentItem.vue'; // Adjust path as needed
import GifPickerModal from './GifPickerModal.vue'; // Adjust path as needed
// Import Vuex helpers
import { mapGetters } from 'vuex';

export default {
    name: 'CommentSection',
    components: {
        CommentItem,
        GifPickerModal,
    },
    props: {
        targetId: {
            type: String,
            required: true,
        },
        targetType: { // 'NOVEL' or 'CHAPTER' (ensure consistency with backend)
            type: String,
            required: true,
            validator: function (value) {
                // Ensure the type is one of the expected values
                return ['NOVEL', 'CHAPTER'].includes(value.toUpperCase());
            }
        },
        // Pass the formatting function down if it's defined in parents/mixins
        formatedDate: {
            type: Function,
            required: true
        },
        // Pass the initial replies limit if you want to configure it per section
        initialRepliesLimit: {
            type: Number,
            default: 2
        }
    },
    data() {
        return {
            commentsData: [],
            isLoadingComments: false,
            newCommentText: '',
            isSubmittingComment: false,
            isGifPickerVisible: false,
            // Internal toast state - OR emit 'show-toast' for parent handling
            // Let's emit for consistency with parent pages
            // toast: { type: '', message: '' },
        };
    },
    computed: {
        ...mapGetters(['isLoggedIn', 'user']), // Get login state and user info

        // Calculate total comment count recursively
        totalCommentCount() {
            if (!this.commentsData || !Array.isArray(this.commentsData)) {
                return 0;
            }
            const countNestedComments = (comments) => {
                if (!comments || !Array.isArray(comments)) return 0;
                let count = comments.length;
                for (const comment of comments) {
                    if (comment.replies && Array.isArray(comment.replies)) {
                        count += countNestedComments(comment.replies);
                    }
                }
                return count;
            };
            return countNestedComments(this.commentsData);
        },
        sectionTitle() {
            return this.targetType === 'NOVEL' ? 'Bình luận truyện' : 'Bình luận chương';
        },
        placeholderText() {
            const base = "Hãy bình luận";
            const suffix = "(dán link GIF hoặc dùng ![alt](link.gif))...";
            return `${base} ${this.targetType === 'NOVEL' ? 'về truyện này' : 'về chương này'} ${suffix}`;
        }
    },
    methods: {
        emitShowToast(payload) {
            // Emit an event for the parent component (ReadingPage/ReviewPage) to handle
            this.$emit('show-toast', payload);
        },

        async fetchComments() {
            if (!this.targetId || !this.targetType) {
                console.warn("CommentSection: Cannot fetch comments without targetId or targetType.");
                this.commentsData = [];
                return;
            }
            console.log(`CommentSection: Fetching comments for ${this.targetType} ID: ${this.targetId}`);
            this.isLoadingComments = true;
            this.commentsData = []; // Clear previous comments

            try {
                // Use uppercase targetType consistent with backend example
                const response = await getCommentTreeByTarget(this.targetId, this.targetType.toUpperCase());
                console.log(`CommentSection: Comment tree response for ${this.targetType}`, response);

                if (response && response.payload) {
                    this.commentsData = response.payload;
                    // Optional: Pre-process comments if needed (e.g., adding author details if not included)
                } else {
                    this.commentsData = [];
                }
            } catch (error) {
                console.error(`CommentSection: Error fetching ${this.targetType} comment tree:`, error);
                this.commentsData = [];
                this.emitShowToast({ message: `Không thể tải bình luận ${this.targetType === 'NOVEL' ? 'truyện' : 'chương'}.`, type: 'error' });
            } finally {
                this.isLoadingComments = false;
            }
        },

        async postComment() {
            if (!this.isLoggedIn || !this.user || !this.user.accountId) {
                this.emitShowToast({ message: 'Bạn cần đăng nhập để bình luận.', type: 'error' });
                return;
            }

            const trimmedCommentText = this.newCommentText.trim();
            if (!trimmedCommentText) {
                this.emitShowToast({ message: 'Bình luận không được để trống.', type: 'error' });
                return;
            }

            if (!this.targetId || !this.targetType) {
                this.emitShowToast({ message: 'Không thể gửi bình luận. Thiếu thông tin target.', type: 'error' });
                console.error("CommentSection: Cannot post comment: missing targetId or targetType");
                return;
            }

            if (this.isSubmittingComment) return;
            this.isSubmittingComment = true;

            try {
                const commentDataPayload = {
                    content: trimmedCommentText,
                    status: 'ACTIVE',
                    authorId: this.user.accountId,
                    targetId: this.targetId,
                    targetType: this.targetType.toUpperCase(), // Ensure uppercase
                    parentCommentId: null, // Top-level comment
                };

                console.log("CommentSection: Attempting to post top-level comment:", commentDataPayload);
                const response = await createComment(commentDataPayload);
                console.log("CommentSection: Top-level Comment post response:", response);

                if (response && response.status === 201 && response.payload) {
                    const newComment = response.payload;

                    // Decorate with user info for immediate UI update
                    if (this.user) {
                        newComment.authorName = this.user.alias || this.user.username || 'N/A'; // Use alias/username
                        newComment.authorAvatar = this.user.avatarUrl || null; // Use avatar
                        newComment.authorId = this.user.accountId; // Ensure consistency
                    } else {
                        newComment.authorName = 'Ẩn danh';
                        newComment.authorAvatar = null;
                        newComment.authorId = newComment.authorId || 'anonymous';
                    }
                    if (!Array.isArray(newComment.likedBy)) {
                 newComment.likedBy = []; // Initialize if missing from API response
            }
                    // Ensure necessary properties exist
                    if (typeof newComment.likesCount === 'undefined') newComment.likesCount = 0;
                    if (!newComment.created) newComment.created = new Date().toISOString();
                    if (!Array.isArray(newComment.replies)) newComment.replies = [];

                    // Add to the beginning of the list for immediate visibility
                    this.commentsData.unshift(newComment);

                    this.emitShowToast({ message: 'Bình luận của bạn đã được gửi!', type: 'success' });
                    this.newCommentText = ''; // Clear input

                } else {
                    const errorMessage = response?.message || `Không thể gửi bình luận ${this.targetType === 'NOVEL' ? 'truyện' : 'chương'}. Vui lòng thử lại.`;
                    this.emitShowToast({ message: errorMessage, type: 'error' });
                }

            } catch (error) {
                console.error(`CommentSection: Error posting top-level ${this.targetType} comment:`, error);
                this.emitShowToast({ message: `Đã xảy ra lỗi khi gửi bình luận ${this.targetType === 'NOVEL' ? 'truyện' : 'chương'}.`, type: 'error' });
            } finally {
                this.isSubmittingComment = false;
            }
        },

        handleReplyPosted(payload) {
            console.log("CommentSection: Received reply-posted event:", payload);
            const { parentCommentId, reply } = payload;

            // Decorate if needed (though CommentItem might already do it)
            // Ensure basic props exist
            if (!Array.isArray(reply.likedBy)) {
         reply.likedBy = []; // Initialize if missing
    }
            if (typeof reply.likesCount === 'undefined') reply.likesCount = 0;
            if (!reply.created) reply.created = new Date().toISOString();
            if (!Array.isArray(reply.replies)) reply.replies = [];
            if (!reply.authorName && this.user?.username) reply.authorName = this.user.username;
            if (!reply.authorAvatar && this.user?.avatarUrl) reply.authorAvatar = this.user.avatarUrl;


            // Recursive function to find the parent and add the reply
            const addReplyToTree = (commentList, parentId, newReply) => {
                if (!commentList || !Array.isArray(commentList)) return false;
                for (let i = 0; i < commentList.length; i++) {
                    const comment = commentList[i];
                    if (comment.commentId === parentId) {
                        if (!Array.isArray(comment.replies)) {
                            comment.replies = []; // Ensure replies array exists
                            console.warn(`CommentSection: Comment ${comment.commentId} replies was not an array. Initialized.`);
                        }
                        comment.replies.push(newReply); // Use push for reactivity
                        console.log(`CommentSection: Added reply to comment ${parentId}. New replies count: ${comment.replies.length}`);
                        return true; // Reply added
                    }
                    // Search in nested replies
                    if (comment.replies && comment.replies.length > 0 && addReplyToTree(comment.replies, parentId, newReply)) {
                        return true; // Reply added in a nested level
                    }
                }
                return false; // Parent not found in this branch
            };

            // Start search from the root
            const added = addReplyToTree(this.commentsData, parentCommentId, reply);
            if (!added) {
                console.error(`CommentSection: Failed to find parent comment ${parentCommentId} to add reply.`);
                // Optionally show a toast if adding fails visually
                // this.emitShowToast({ message: 'Lỗi hiển thị trả lời mới.', type: 'error' });
            }
             // Optional: Auto-expand parent if needed (handled inside CommentItem's watch)
        },

        // Method to insert GIF markdown into the main comment textarea
        insertGifMain(gif) {
            const gifUrl = gif?.images?.fixed_height?.url || gif?.images?.original?.url;
            if (!gifUrl) {
                console.error("CommentSection: Selected GIF has no suitable URL:", gif);
                this.emitShowToast({ message: 'Không thể lấy URL cho GIF đã chọn.', type: 'error' });
                return;
            }
            const markdown = ` ![GIF](${gifUrl}) `; // Add spaces for separation
            const textarea = this.$refs.commentInput; // Ref on the main textarea

            if (textarea) {
                const start = textarea.selectionStart;
                const end = textarea.selectionEnd;
                const currentText = this.newCommentText;

                this.newCommentText = currentText.substring(0, start) + markdown + currentText.substring(end);

                // Use nextTick to ensure DOM is updated before setting cursor/focus
                this.$nextTick(() => {
                    const newCursorPos = start + markdown.length;
                    textarea.selectionStart = newCursorPos;
                    textarea.selectionEnd = newCursorPos;
                    textarea.focus();
                });
            } else {
                // Fallback if ref not found
                this.newCommentText += markdown;
            }
            // Modal closes itself via emit, just ensure state is false
            this.isGifPickerVisible = false;
        },

        openGifPicker() {
            if (!this.isLoggedIn) {
                 this.emitShowToast({ message: 'Đăng nhập để chèn GIF.', type: 'error' });
                return;
            }
            this.isGifPickerVisible = true;
        }
    },
    watch: {
        // Watch for changes in targetId or targetType to re-fetch comments
        targetId(newId, oldId) {
            if (newId && newId !== oldId) {
                console.log(`CommentSection: targetId changed to ${newId}. Re-fetching comments.`);
                this.newCommentText = ''; // Clear comment input
                this.fetchComments();
            }
        },
        targetType(newType, oldType) {
             if (newType && newType !== oldType) {
                console.log(`CommentSection: targetType changed to ${newType}. Re-fetching comments.`);
                this.newCommentText = ''; // Clear comment input
                this.fetchComments();
            }
        }
    },
    mounted() {
        // Fetch comments when the component is first mounted
        console.log(`CommentSection: Mounted for ${this.targetType} ID: ${this.targetId}. Fetching comments.`);
        this.fetchComments();
    }
};
</script>

<template>
    <div class="comment-section-container mt-6 p-4 md:p-8 bg-white rounded-lg border-2 border-black">
        <!-- Title -->
        <h2 class="text-xl md:text-2xl font-bold text-blue-600 mb-6">
            {{ sectionTitle }} ({{ totalCommentCount || 0 }})
        </h2>

        <!-- Top-level Comment Input Area -->
        <div v-if="isLoggedIn" class="mb-6">
            <div class="flex items-center border border-gray-300 rounded-lg bg-gray-50 focus-within:ring-2 focus-within:ring-blue-500">
                <textarea
                    ref="commentInput"
                    :placeholder="placeholderText"
                    rows="3"
                    class="flex-1 p-3 md:p-4 text-gray-900 bg-transparent border-none focus:outline-none resize-y"
                    v-model="newCommentText"
                    @keyup.enter.exact="postComment"
                    ></textarea> <!-- Removed ctrl+enter for simplicity, enter submits -->

                 <!-- GIF Picker Button -->
                <button
                    type="button"
                    @click="openGifPicker"
                    title="Chọn GIF"
                    class="p-2 text-gray-500 hover:text-blue-500 transition rounded-full hover:bg-gray-100 mx-2"
                 >
                     <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
                       <path stroke-linecap="round" stroke-linejoin="round" d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z" />
                     </svg>
                 </button>

                <button
                    class="w-auto px-4 md:px-6 py-2.5 m-1 md:m-2 text-white bg-blue-500 rounded-lg hover:bg-blue-600 focus:outline-none disabled:opacity-50 disabled:cursor-not-allowed"
                    @click="postComment"
                    :disabled="isSubmittingComment || !newCommentText.trim()">
                    Gửi
                </button>
            </div>
        </div>
        <p v-else class="text-sm text-red-500 text-center mb-4">
            <router-link to="/login" class="underline hover:text-red-700">Đăng nhập</router-link> để gửi bình luận.
        </p>

        <!-- Filter (Optional - Kept commented out as before) -->
        <!-- <div class="flex justify-end mb-4"> ... </div> -->

        <!-- Display Comments -->
        <div class="space-y-4 md:space-y-6">
            <div v-if="isLoadingComments" class="text-center text-gray-600 py-10">
                Đang tải bình luận...
            </div>
            <div v-else-if="commentsData && commentsData.length > 0">
                <CommentItem
                    v-for="comment in commentsData"
                    :key="comment.commentId"
                    :comment="comment"
                    :depth="0"
                    :formatedDate="formatedDate"
                    :initialRepliesLimit="initialRepliesLimit"
                    @show-toast="emitShowToast"
                    @reply-posted="handleReplyPosted" />
            </div>
            <div v-else class="text-center text-gray-600 py-10">
                Chưa có bình luận nào. Hãy là người đầu tiên!
            </div>
        </div>

        <!-- GIF Picker Modal -->
        <GifPickerModal
            :isVisible="isGifPickerVisible"
            @close="isGifPickerVisible = false"
            @gif-selected="insertGifMain"
        />

    </div>
</template>

<style scoped>
/* Add styles if needed, e.g., for the container */
.comment-section-container {
    /* Example: Add max-width if desired */
    /* max-width: 900px; */
    /* margin-left: auto; */
    /* margin-right: auto; */
}

textarea {
    min-height: 60px; /* Ensure a minimum height */
}
</style>