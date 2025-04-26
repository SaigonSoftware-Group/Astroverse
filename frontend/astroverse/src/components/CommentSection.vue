<script>
// Import Services
import { getCommentTreeByTarget, createComment } from '../services/contentService'; // Adjust path

// Import Components
import GifPickerModal from './GifPickerModal.vue';
import CommentItem from './CommentItem.vue'; // Import the item component

// Import Vuex helpers
import { mapGetters } from 'vuex';

export default {
    name: 'CommentSection',
    components: {
        GifPickerModal,
        CommentItem, // Register CommentItem
    },
    props: {
        targetId: { type: String, required: true },
        targetType: {
            type: String, required: true,
            validator: (value) => ['NOVEL', 'CHAPTER'].includes(value.toUpperCase()),
        },
        formatedDateFunction: { type: Function, required: true },
        showToastFunction: { type: Function, required: true },
        initialRepliesLimit: { type: Number, default: 2 } // Pass down to CommentItem
    },
    data() {
        return {
            commentsData: [], // Root comments array
            isLoadingComments: false,
            // --- Top-Level Input State ---
            newCommentText: '',
            isSubmittingTopLevel: false,
            isGifPickerVisible: false,
        };
    },
    computed: {
        ...mapGetters(['isLoggedIn', 'user']),
        validTargetType() {
            return this.targetType.toUpperCase();
        },
        totalCommentCount() {
            if (!this.commentsData || !Array.isArray(this.commentsData)) return 0;
            // Recursive counter function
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
    },
    methods: {
        async fetchComments() {
            if (!this.targetId || !this.validTargetType) {
                console.warn("CommentSection: Cannot fetch comments without valid targetId and targetType.");
                this.commentsData = [];
                return;
            }
            console.log(`CommentSection: Fetching comments for ${this.validTargetType} ID: ${this.targetId}`);
            this.isLoadingComments = true;
            this.commentsData = [];

            try {
                const response = await getCommentTreeByTarget(this.targetId, this.validTargetType);
                 if (response && response.payload) {
                     // Sort top-level comments by date descending (newest first)
                     this.commentsData = response.payload.sort((a, b) => new Date(b.created) - new Date(a.created));
                 } else {
                    this.commentsData = [];
                 }
            } catch (error) {
                console.error(`CommentSection: Error fetching ${this.validTargetType} comment tree:`, error);
                this.commentsData = [];
                this.showToastFunction({ message: `Không thể tải bình luận.`, type: 'error' });
            } finally {
                this.isLoadingComments = false;
            }
        },

        async postTopLevelComment() {
            if (!this.isLoggedIn || !this.user || !this.user.accountId) {
                 this.showToastFunction({ message: 'Bạn cần đăng nhập để bình luận.', type: 'error' }); return;
            }
            const trimmedCommentText = this.newCommentText.trim();
            if (!trimmedCommentText) {
                 this.showToastFunction({ message: 'Bình luận không được để trống.', type: 'error' }); return;
            }
            if (this.isSubmittingTopLevel) return;

            this.isSubmittingTopLevel = true;
            try {
                const payload = {
                    content: trimmedCommentText,
                    status: 'ACTIVE',
                    authorId: this.user.accountId,
                    targetId: this.targetId,
                    targetType: this.validTargetType,
                    parentCommentId: null,
                };
                const response = await createComment(payload);
                if (response && response.status === 201 && response.payload) {
                    const newComment = response.payload;
                    // Decorate with user info
                    newComment.authorName = this.user.alias || this.user.username || 'Độc giả ẩn danh';
                    newComment.authorAvatar = this.user.avatarUrl || null;
                    if (typeof newComment.likesCount === 'undefined') newComment.likesCount = 0;
                    if (!newComment.created) newComment.created = new Date().toISOString();
                    if (!Array.isArray(newComment.replies)) newComment.replies = [];

                    // Add to the beginning of the list for newest first
                    this.commentsData.unshift(newComment);
                    this.showToastFunction({ message: 'Bình luận đã được gửi!', type: 'success' });
                    this.newCommentText = '';
                } else {
                     const errorMessage = response?.message || `Không thể gửi bình luận.`;
                     this.showToastFunction({ message: errorMessage, type: 'error' });
                }
            } catch (error) {
                 console.error(`CommentSection: Error posting top-level ${this.validTargetType} comment:`, error);
                 const errorMsg = error.response?.data?.message || error.message || 'Đã xảy ra lỗi.';
                 this.showToastFunction({ message: `Lỗi gửi bình luận: ${errorMsg}`, type: 'error' });
            } finally {
                this.isSubmittingTopLevel = false;
            }
        },

        // --- Handle Reply Event Emitted by CommentItem ---
        handleReplyPosted(payload) {
            console.log("CommentSection received reply-posted:", payload);
            const { parentCommentId, reply } = payload;

            // Recursive function to find the parent and add the reply
            const addReplyToTree = (commentList, pId, newReply) => {
                if (!commentList || !Array.isArray(commentList)) return false;
                for (let i = 0; i < commentList.length; i++) {
                    const comment = commentList[i];
                    if (comment.commentId === pId) {
                        // Found the parent comment
                        if (!Array.isArray(comment.replies)) {
                             // Ensure replies array exists and is reactive (Vue 3 often handles this)
                             comment.replies = [];
                        }
                        // Add the new reply using push for reactivity
                        comment.replies.push(newReply);
                        console.log(`CommentSection: Added reply to comment ${pId}.`);
                        return true; // Reply added
                    }
                    // Recursively search in this comment's replies
                    if (comment.replies && comment.replies.length > 0) {
                        if (addReplyToTree(comment.replies, pId, newReply)) {
                            return true; // Reply added in a nested level
                        }
                    }
                }
                return false; // Parent not found in this branch
            };

            // Start the search from the root commentsData
            const added = addReplyToTree(this.commentsData, parentCommentId, reply);
            if (!added) {
                console.error(`CommentSection: Failed to find parent comment ${parentCommentId} to add reply.`);
                // Maybe refetch as fallback?
                // this.fetchComments();
            }
        },

        insertGifMain(gif) {
             const gifUrl = gif?.images?.fixed_height?.url || gif?.images?.original?.url;
             if (!gifUrl) {
                 this.showToastFunction({ message: 'Không thể lấy URL cho GIF.', type: 'error' }); return;
             }
             const markdown = ` ![GIF](${gifUrl}) `;
             const textarea = this.$refs.commentInputRef;
             if (textarea) {
                 const start = textarea.selectionStart;
                 const end = textarea.selectionEnd;
                 const currentText = this.newCommentText;
                 this.newCommentText = currentText.substring(0, start) + markdown + currentText.substring(end);
                 this.$nextTick(() => { /* ... focus logic ... */ });
             } else { this.newCommentText += markdown; }
             this.isGifPickerVisible = false;
        },

        focusInput() { this.$refs.commentInputRef?.focus(); },
        scrollToSection() { this.$el?.scrollIntoView({ behavior: 'smooth', block: 'start' }); }
    },
    watch: {
        targetId(newId, oldId) { if (newId && newId !== oldId) { this.fetchComments(); } },
        targetType(newType, oldType) { if (newType && newType !== oldType) { this.fetchComments(); } },
    },
    mounted() {
        this.fetchComments();
    },
};
</script>

<template>
    <div class="comment-section-container">
        <!-- Heading -->
        <h2 class="text-2xl font-bold text-blue-600 dark:text-blue-400 mb-6">
            Bình luận {{ targetType === 'NOVEL' ? 'truyện' : 'chương' }} ({{ totalCommentCount || 0 }})
        </h2>

        <!-- Top-Level Input Form -->
        <div v-if="isLoggedIn"
            class="mb-6 flex items-start sm:items-center border border-gray-300 dark:border-gray-600 rounded-lg bg-gray-50 dark:bg-gray-700 focus-within:ring-2 focus-within:ring-blue-500 dark:focus-within:ring-blue-400">
            <textarea
                ref="commentInputRef"
                placeholder="Hãy bình luận..."
                class="flex-1 p-3 sm:p-4 text-gray-900 dark:text-gray-100 bg-transparent border-none focus:outline-none resize-none min-h-[60px] sm:min-h-[40px]"
                rows="2"
                v-model="newCommentText"
                @keyup.enter.exact="postTopLevelComment"
                @keydown.enter.exact.prevent>
            </textarea>
            <button type="button" @click="isGifPickerVisible = true" title="Chọn GIF" class="p-2 text-gray-500 dark:text-gray-400 hover:text-blue-500 dark:hover:text-blue-400 transition rounded-full hover:bg-gray-200 dark:hover:bg-gray-600 mx-1 sm:mx-2 mt-2 sm:mt-0 self-center">
                 <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 sm:h-6 sm:w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
                    <path stroke-linecap="round" stroke-linejoin="round" d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z" />
                 </svg>
            </button>
            <button class="px-4 sm:px-6 py-2.5 m-2 text-white bg-blue-500 dark:bg-blue-600 rounded-lg hover:bg-blue-600 dark:hover:bg-blue-700 focus:outline-none disabled:opacity-50 disabled:cursor-not-allowed transition self-center"
                @click="postTopLevelComment"
                :disabled="isSubmittingTopLevel || !newCommentText.trim()">
                <span v-if="!isSubmittingTopLevel">Gửi</span>
                <i v-else class="fas fa-spinner fa-spin"></i>
            </button>
        </div>
        <p v-if="!isLoggedIn" class="text-sm text-red-500 dark:text-red-400 text-center mb-4 bg-red-50 dark:bg-red-900 dark:bg-opacity-30 p-2 rounded border border-red-200 dark:border-red-700">
             <router-link :to="{ name: 'LoginPage' }" class="font-semibold hover:underline">Đăng nhập</router-link> để gửi bình luận.
        </p>

        <!-- Comment List Rendering -->
        <div class="space-y-6 mt-8">
            <div v-if="isLoadingComments" class="text-center text-gray-600 dark:text-gray-400 py-10">
                Đang tải bình luận... <i class="fas fa-spinner fa-spin ml-2"></i>
            </div>
             <!-- Use CommentItem to render each top-level comment -->
            <div v-else-if="commentsData && commentsData.length > 0">
                 <CommentItem
                    v-for="comment in commentsData"
                    :key="comment.commentId"
                    :comment="comment"
                    :depth="0"
                    :targetId="targetId"
                    :targetType="validTargetType"
                    :formatedDateFunction="formatedDateFunction"
                    :showToastFunction="showToastFunction"
                    :initialRepliesLimit="initialRepliesLimit"
                    @reply-posted="handleReplyPosted" />
                    <!-- Removed @show-toast listener here, handled by CommentItem itself -->
            </div>
            <div v-else class="text-center text-gray-500 dark:text-gray-400 py-10 border-t border-dashed border-gray-300 dark:border-gray-600 mt-6 pt-6">
                Chưa có bình luận nào. Hãy là người đầu tiên!
            </div>
        </div>

        <!-- GIF Picker Modal -->
        <GifPickerModal :isVisible="isGifPickerVisible" @close="isGifPickerVisible = false" @gif-selected="insertGifMain" />
    </div>
</template>

<style scoped>
/* Scoped styles for CommentSection container if needed */
.comment-section-container {
 /* Add margin/padding if necessary */
}
</style>