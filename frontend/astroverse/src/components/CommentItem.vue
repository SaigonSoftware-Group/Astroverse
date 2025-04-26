<script>
// Import Services (only createComment needed here for replies)
import { createComment } from '../services/contentService'; // Adjust path

// Import Vuex helpers (needed for reply input)
import { mapGetters } from 'vuex';
import { marked } from 'marked'; // Or import markdownit from 'markdown-it';
import DOMPurify from 'dompurify';
export default {
    name: 'CommentItem', // Important for recursive components
    props: {
        comment: { type: Object, required: true },
        depth: { type: Number, default: 0 }, // For indentation
        targetId: { type: String, required: true }, // Pass down from CommentSection
        targetType: { type: String, required: true }, // Pass down from CommentSection
        formatedDateFunction: { type: Function, required: true },
        showToastFunction: { type: Function, required: true },
        initialRepliesLimit: { type: Number, default: 2 }
    },
    data() {
        return {
            // State specific to *this* comment item
            isReplying: false,
            replyText: '',
            isSubmittingReply: false,
            visibleRepliesCount: this.initialRepliesLimit,
        };
    },
    computed: {
        ...mapGetters(['isLoggedIn', 'user']),
        // Calculate which replies to display based on the limit
        displayedReplies() {
            if (!this.comment?.replies) {
                return [];
            }
            // Sort replies by date ascending (oldest first within the level)
            const sortedReplies = [...this.comment.replies].sort((a, b) => new Date(a.created) - new Date(b.created));
            return sortedReplies.slice(0, this.visibleRepliesCount);
        },
        // Calculate total replies count for display
        totalRepliesCount() {
            return this.comment?.replies?.length || 0;
        },
        // Check if there are more replies to show
        hasMoreReplies() {
            return this.totalRepliesCount > this.visibleRepliesCount;
        },
        // Calculate indentation style
        indentationStyle() {
            // Indent replies, but not top-level comments
            const margin = this.depth > 0 ? `${this.depth * 1.5}rem` : '0'; // Example: 1.5rem per depth level
            return { marginLeft: margin };
        },
        // Default avatar path
        defaultAvatar() {
            // You can use require or a public path
            // return require('@/assets/images/default-avatar.png'); // Example with require
            return '/src/assets/images/default-avatar.png'; // Example if in public/img
        },
        sanitizedContentHtml() {
            if (!this.comment?.content) return '';
            // Configure marked (optional, e.g., enable breaks)
            marked.setOptions({
                breaks: true, // Render newline characters as <br>
                gfm: true,    // Use GitHub Flavored Markdown
            });
            // Parse Markdown to HTML
            const rawHtml = marked.parse(this.comment.content);
            // Sanitize HTML to prevent XSS
            const cleanHtml = DOMPurify.sanitize(rawHtml, {
                USE_PROFILES: { html: true }, // Allow basic HTML tags
                // Allow specific tags needed, e.g., img for GIFs
                ADD_TAGS: ['img'],
                // Allow specific attributes needed, e.g., src, alt, width, height for img
                ADD_ATTR: ['src', 'alt', 'title', 'width', 'height', 'style'] // Allow style for potential sizing
            });
            return cleanHtml;
        }
    },
    methods: {
        toggleReplyInput() {
            this.isReplying = !this.isReplying;
            if (!this.isReplying) {
                this.replyText = ''; // Clear text when closing
            } else {
                // Optional: Focus the input when opened
                this.$nextTick(() => {
                    this.$refs.replyTextarea?.focus();
                });
            }
        },
        async submitReply() {
            if (!this.isLoggedIn || !this.user || !this.user.accountId) {
                this.showToastFunction({ message: 'Bạn cần đăng nhập để trả lời.', type: 'error' });
                return;
            }
            const trimmedReplyText = this.replyText.trim();
            if (!trimmedReplyText) {
                this.showToastFunction({ message: 'Nội dung trả lời không được để trống.', type: 'error' });
                return;
            }
            if (this.isSubmittingReply) return;

            this.isSubmittingReply = true;
            try {
                const payload = {
                    content: trimmedReplyText,
                    status: 'ACTIVE',
                    authorId: this.user.accountId,
                    targetId: this.targetId, // Use targetId passed down
                    targetType: this.targetType, // Use targetType passed down
                    parentCommentId: this.comment.commentId, // This comment is the parent
                };

                const response = await createComment(payload);

                if (response && response.status === 201 && response.payload) {
                    const newReply = response.payload;
                    // Decorate with user info for immediate display *before* emitting
                    newReply.authorName = this.user.alias || this.user.username || 'Độc giả ẩn danh';
                    newReply.authorAvatar = this.user.avatarUrl || null; // Use null or default path
                    if (typeof newReply.likesCount === 'undefined') newReply.likesCount = 0;
                    if (!newReply.created) newReply.created = new Date().toISOString();
                    if (!Array.isArray(newReply.replies)) newReply.replies = [];

                    // Emit event for CommentSection to update its data structure
                    this.$emit('reply-posted', { parentCommentId: this.comment.commentId, reply: newReply });

                    this.showToastFunction({ message: 'Đã gửi trả lời!', type: 'success' });
                    this.replyText = '';
                    this.isReplying = false; // Close input after successful submission
                    // Expand replies if currently collapsed
                    this.showMoreReplies();

                } else {
                    const errorMessage = response?.message || 'Không thể gửi trả lời.';
                    this.showToastFunction({ message: errorMessage, type: 'error' });
                }
            } catch (error) {
                console.error("Error submitting reply:", error);
                const errorMsg = error.response?.data?.message || error.message || 'Đã xảy ra lỗi.';
                this.showToastFunction({ message: `Lỗi gửi trả lời: ${errorMsg}`, type: 'error' });
            } finally {
                this.isSubmittingReply = false;
            }
        },
        showMoreReplies() {
            this.visibleRepliesCount = this.totalRepliesCount;
        },
        showLessReplies() {
            this.visibleRepliesCount = this.initialRepliesLimit;
        },
        // --- Placeholder for Like Functionality ---
        handleLike() {
            // TODO: Implement like/unlike logic
            // Requires API service calls (likeComment, unlikeComment)
            // Need to update comment.likesCount and potentially track user's liked status per comment
            this.showToastFunction({ message: 'Chức năng Thích chưa được cài đặt!', type: 'error' });
            console.log("Like clicked for comment:", this.comment.commentId);
        },
        // Bubble up toast requests from nested items if needed (though less common)
        bubbleShowToast(payload) {
            this.showToastFunction(payload);
        },
        // Bubble up reply events from nested items
        bubbleReplyPosted(payload) {
            this.$emit('reply-posted', payload);
        }
    }
};
</script>

<template>
    <div class="comment-item-structure" :style="indentationStyle">
        <div class="flex space-x-3">
            <img :src="comment.authorAvatar || defaultAvatar" @error="event => event.target.src = defaultAvatar"
                alt="Avatar" class="w-10 h-10 rounded-full shrink-0 border border-gray-200 dark:border-gray-600" />
            <div class="flex-1">
                <div class="bg-gray-100 dark:bg-gray-700 rounded-lg px-3 py-2">
                    <!-- Author Name and Time -->
                    <div class="flex justify-between items-center mb-1">
                        <span class="font-semibold text-sm text-gray-900 dark:text-gray-100">{{ comment.authorName ||
                            'Độc giả ẩn danh' }}</span>
                        <span class="text-xs text-gray-500 dark:text-gray-400">{{ formatedDateFunction(comment.created)
                            }}</span>
                    </div>

                    <!-- Content Display (using v-html) -->
                    <!-- *** ADD break-words CLASS HERE *** -->
                    <div class="text-sm text-gray-800 dark:text-gray-200 prose prose-sm dark:prose-invert max-w-none comment-content-display break-all"
                        v-html="sanitizedContentHtml">
                    </div>
                </div>
                <div class="flex items-center space-x-3 text-xs text-gray-500 dark:text-gray-400 mt-1">
                    <button @click="handleLike" class="hover:underline font-medium">Thích ({{ comment.likesCount || 0
                        }})</button>
                    <button v-if="isLoggedIn" @click="toggleReplyInput" class="hover:underline font-medium">Trả
                        lời</button>
                    <!-- Add Edit/Delete here if needed -->
                </div>

                <!-- Reply Input Area (Conditional) -->
                <div v-if="isReplying && isLoggedIn" class="mt-3 flex items-start space-x-2">
                    <img :src="user?.avatarUrl || defaultAvatar" @error="event => event.target.src = defaultAvatar"
                        alt="My Avatar"
                        class="w-8 h-8 rounded-full shrink-0 border border-gray-200 dark:border-gray-600" />
                    <div
                        class="flex-1 border border-gray-300 dark:border-gray-600 rounded-lg flex items-center bg-white dark:bg-gray-800 focus-within:ring-1 focus-within:ring-blue-500">
                        <textarea ref="replyTextarea" v-model="replyText" placeholder="Viết trả lời..."
                            class="flex-1 p-2 text-sm bg-transparent border-none focus:outline-none resize-none"
                            rows="1" :disabled="isSubmittingReply" @keyup.enter.exact="submitReply"
                            @keydown.enter.exact.prevent>
                        </textarea>
                        <button @click="submitReply" :disabled="!replyText.trim() || isSubmittingReply"
                            class="px-3 py-1 m-1 text-xs text-white bg-blue-500 rounded hover:bg-blue-600 disabled:opacity-50">
                            <span v-if="!isSubmittingReply">Gửi</span>
                            <i v-else class="fas fa-spinner fa-spin"></i>
                        </button>
                    </div>
                </div>

                <!-- Replies Section (Recursive) -->
                <div v-if="totalRepliesCount > 0" class="mt-3 space-y-3">
                    <!-- Render Replies using this same component -->
                    <CommentItem v-for="reply in displayedReplies" :key="reply.commentId" :comment="reply"
                        :depth="depth + 1" :targetId="targetId" :targetType="targetType"
                        :formatedDateFunction="formatedDateFunction" :showToastFunction="showToastFunction"
                        :initialRepliesLimit="initialRepliesLimit" @reply-posted="bubbleReplyPosted" />
                    <!-- @show-toast="bubbleShowToast" -->
                    <!-- Remove bubbleShowToast if CommentItem never emits it -->

                    <!-- Show More/Less Replies Buttons -->
                    <div v-if="totalRepliesCount > initialRepliesLimit" class="text-xs"
                        :style="{ paddingLeft: '2.75rem' }"> <!-- Indent buttons slightly less than replies -->
                        <button v-if="hasMoreReplies" @click="showMoreReplies"
                            class="text-blue-600 dark:text-blue-400 hover:underline font-medium">
                            Xem thêm {{ totalRepliesCount - visibleRepliesCount }} trả lời
                        </button>
                        <button v-else @click="showLessReplies"
                            class="text-gray-600 dark:text-gray-400 hover:underline font-medium">
                            Ẩn bớt trả lời
                        </button>
                    </div>
                </div>

            </div> <!-- End flex-1 -->
        </div> <!-- End flex -->
    </div> <!-- End comment-item-structure -->
</template>

<style scoped>
/* Add styling for visual separation and indentation */
.comment-item-structure {
    padding-top: 0.75rem;
    /* Add space above each item */
    /* Use border on the container div instead of hr for better control with margin */
}

/* Add a top border to replies to separate them from the parent */
.comment-item-structure[style*="margin-left"]:not([style*="margin-left: 0rem"]) {
    border-top: 1px dashed #e5e7eb;
    /* Light dashed line for replies */
    margin-top: 0.75rem;
    /* Space above the border */
    padding-top: 0.75rem;
    /* Space below the border */
}

.dark .comment-item-structure[style*="margin-left"]:not([style*="margin-left: 0rem"]) {
    border-top-color: #4b5563;
    /* Darker dashed line */
}

/* Remove bottom padding/border from the very last item in the whole list */
.comment-section-container>.space-y-6>.comment-item-structure:last-child {
    padding-bottom: 0;
}

/* Remove bottom padding/border from the last reply in a sub-list */
.comment-item-structure .space-y-3>.comment-item-structure:last-child {
    padding-bottom: 0;
}

/* Add focus ring to reply textarea container */
.dark .focus-within\:ring-blue-500:focus-within {
    --tw-ring-color: theme('colors.blue.400');
}

.comment-content-display :deep(p) {
    margin-bottom: 0.5rem;
    /* Add space between paragraphs */
}

.comment-content-display :deep(p:last-child) {
    margin-bottom: 0;
    /* No space after the last paragraph */
}

.comment-content-display :deep(img) {
    max-width: 100%;
    /* Ensure images don't overflow */
    max-height: 200px;
    /* Limit GIF height */
    display: inline-block;
    /* Or block if you want them on their own line */
    margin-top: 0.25rem;
    margin-bottom: 0.25rem;
    border-radius: 0.25rem;
    /* Optional rounded corners for images */
}
</style>