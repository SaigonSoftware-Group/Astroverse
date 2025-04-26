<template>
    <div class="comment-item" :style="{ marginLeft: depth * 25 + 'px' }">
        <div class="flex items-start space-x-4 p-4 bg-gray-50 rounded-lg border border-gray-200">
            <!-- Comment Avatar -->
            <div
                class="w-10 h-10 rounded-full bg-blue-300 flex items-center justify-center text-white font-bold text-sm shrink-0 overflow-hidden">
                <img v-if="comment.authorAvatar" :src="comment.authorAvatar" :alt="commentAuthorDisplayName + ' Avatar'"
                    class="w-full h-full object-cover" />
                <span v-else>{{ getAuthorInitials(comment.authorId, comment.authorName) }}</span>
            </div>

            <div class="flex-1">
                <div class="flex items-center justify-between">
                    <!-- Username -->
                    <span class="font-semibold text-gray-800">{{ commentAuthorDisplayName }}</span>
                    <!-- Timestamp and Edited Status -->
                    <span class="text-gray-500 text-sm">
                        {{ formatedDate(comment.created) }}
                        <span v-if="comment.edited" class="italic text-gray-500 text-xs">(Đã sửa)</span>
                    </span>
                </div>
                <!-- Comment Content -->
                <div class="text-gray-700 mt-2 comment-content-display" v-html="parsedContent"></div>

                <!-- Actions (Like, Reply) -->
                <div class="flex items-center space-x-4 mt-4 text-sm text-gray-600">
                    <button
                        class="flex items-center space-x-1 hover:text-blue-500 transition disabled:opacity-50 disabled:cursor-not-allowed">
                        <i class="w-4 h-4 mr-1 fa-regular fa-thumbs-up"></i>
                        <span>{{ comment.likesCount || 0 }} Thích</span>
                    </button>
                    <button
                        class="flex items-center space-x-1 hover:text-blue-500 transition disabled:opacity-50 disabled:cursor-not-allowed"
                        @click="toggleReplyInput" :disabled="!isLoggedIn">
                        <i class="w-4 h-4 mr-1 fa-regular fa-comment"></i>
                        <span>Trả lời</span>
                    </button>
                </div>

                <!-- Reply Input Area -->
                <div v-if="isReplying" class="mt-4 p-3 bg-white rounded-lg shadow-inner">
                    <div class="flex items-start space-x-3 mb-3">
                        <!-- ... (avatar) ... -->
                        <div class="flex-1">
                            <textarea ref="replyTextarea" v-model="replyText"
                                placeholder="Viết câu trả lời (dán link GIF hoặc dùng ![alt](link.gif))..." rows="3"
                                class="w-full p-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 text-gray-900"></textarea>
                        </div>
                    </div>
                    <div class="mt-2 flex justify-between items-center"> <!-- Adjusted for GIF button -->
                        <!-- GIF Picker Button -->
                        <button type="button" @click="isGifPickerVisible = true" title="Chọn GIF"
                            class="p-2 text-gray-500 hover:text-blue-500 transition rounded-full hover:bg-gray-100"
                            v-if="isLoggedIn">
                            <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24"
                                stroke="currentColor" stroke-width="2">
                                <path stroke-linecap="round" stroke-linejoin="round"
                                    d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z" />
                            </svg>
                        </button>
                        <div class="flex space-x-2"> <!-- Group cancel/submit buttons -->
                            <button class="px-4 py-2 bg-gray-300 text-gray-700 rounded-md hover:bg-gray-400 transition"
                                @click="toggleReplyInput" :disabled="isSubmittingReply"> Hủy </button>
                            <button
                                class="px-4 py-2 bg-blue-500 text-white rounded-md hover:bg-blue-600 transition disabled:opacity-50 disabled:cursor-not-allowed"
                                @click="submitReply" :disabled="isSubmittingReply || !replyText.trim() || !isLoggedIn">
                                Gửi trả lời </button>
                        </div>
                    </div>
                    <p v-if="!isLoggedIn" class="text-sm text-red-500 text-right mt-2"> Đăng nhập để trả lời. </p>
                </div>

                <!-- Display Replies Area -->
                <div v-if="comment.replies && comment.replies.length > 0" class="mt-4 space-y-4">

                    <!-- Recursive rendering of VISIBLE replies -->
                    <CommentItem v-for="reply in visibleReplies" :key="reply.commentId" :comment="reply"
                        :depth="depth + 1" :formatedDate="formatedDate" :initialRepliesLimit="initialRepliesLimit"
                        @show-toast="$emit('show-toast', $event)" @reply-posted="$emit('reply-posted', $event)" />

                    <!-- Load More Button -->
                    <div v-if="hasMoreReplies" class="ml-0 mt-3"> <!-- Adjust margin as needed -->
                        <button @click="loadMoreReplies"
                            class="text-sm text-blue-600 hover:text-blue-800 hover:underline font-medium focus:outline-none"
                            :disabled="isLoadingMore">
                            <span v-if="!isLoadingMore">
                                Xem thêm {{ remainingRepliesCount }} trả lời
                            </span>
                            <span v-else>
                                Đang tải...
                            </span>
                        </button>
                    </div>
                </div>
            </div>
        </div>
        <GifPickerModal
            :isVisible="isGifPickerVisible"
            @close="isGifPickerVisible = false"
            @gif-selected="insertGifReply"
        />
    </div>
</template>

<script>
import GifPickerModal from './GifPickerModal.vue';
import { createComment } from '../services/contentService';
import { mapGetters } from 'vuex';
// --- Import Markdown Parser and Sanitizer ---
import { marked } from 'marked';
import DOMPurify from 'dompurify';

// --- Configuration ---
// const INITIAL_REPLIES_LIMIT = 2; // How many replies to show initially
marked.use({
    breaks: true, // Convert single line breaks to <br>
    gfm: true, // Use GitHub Flavored Markdown
    // Add other options as needed
});
export default {
    name: 'CommentItem',
    components: { // Register the modal component
        GifPickerModal,
    },
    props: {
        comment: {
            type: Object,
            required: true,
        },
        depth: {
            type: Number,
            default: 0,
        },
        formatedDate: {
            type: Function,
            required: true
        },
        // Prop to control initial reply limit, can be passed down
        initialRepliesLimit: {
            type: Number,
            default: 2 // Default value if not passed from parent
        }
    },
    data() {
        return {
            isReplying: false,
            replyText: '',
            isSubmittingReply: false,
            // --- State for Load More ---
            numVisibleReplies: this.initialRepliesLimit, // Initialize with the limit
            isLoadingMore: false, // Optional: for loading indicator feedback
            isGifPickerVisible: false, // State to control modal visibility
        };
    },
    computed: {
        ...mapGetters(['isLoggedIn', 'user']),

        commentAuthorDisplayName() {
            return this.comment.authorName || 'Loading User...';
        },

        loggedInUserAvatarUrl() {
            return this.user?.avatarUrl || null;
        },
        loggedInUserInitials() {
            if (this.user?.username) {
                return this.user.username.substring(0, 2).toUpperCase();
            }
            if (this.user?.accountId) {
                return this.user.accountId.substring(0, 2).toUpperCase();
            }
            return '??';
        },

        // --- Computed properties for Load More ---
        allReplies() {
            // Ensure we always work with an array
            return Array.isArray(this.comment.replies) ? this.comment.replies : [];
        },

        visibleReplies() {
            // Slice the replies array based on numVisibleReplies
            return this.allReplies.slice(0, this.numVisibleReplies);
        },

        totalRepliesCount() {
            return this.allReplies.length;
        },

        hasMoreReplies() {
            // Check if the number visible is less than the total
            return this.numVisibleReplies < this.totalRepliesCount;
        },

        remainingRepliesCount() {
            // Calculate how many are hidden
            return this.totalRepliesCount - this.numVisibleReplies;
        },
        // --- Computed Property for Parsed Content ---
        parsedContent() {
            if (!this.comment || !this.comment.content) {
                return '';
            }
            // 1. Parse the Markdown content
            const rawHtml = marked.parse(this.comment.content);

            // 2. Sanitize the HTML to prevent XSS
            // Allow common tags, specifically allow <img> for GIFs
            const cleanHtml = DOMPurify.sanitize(rawHtml, {
                USE_PROFILES: { html: true }, // Allows common HTML tags
                ALLOWED_TAGS: ['b', 'i', 'em', 'strong', 'a', 'p', 'br', 'img', 'code', 'pre', 'ul', 'ol', 'li', 'blockquote'], // Explicitly allow img
                ALLOWED_ATTR: ['href', 'title', 'alt', 'src', 'target', 'width', 'height', 'style'] // Allow necessary img attributes + target for links
            });

            return cleanHtml;
        }

    },
    methods: {
        getAuthorInitials(authorId, authorName) {
            if (authorName) {
                return authorName.substring(0, 2).toUpperCase();
            }
            if (authorId) {
                return authorId.substring(0, 2).toUpperCase();
            }
            return '??';
        },

        toggleReplyInput() {
            if (!this.isLoggedIn) {
                this.$emit('show-toast', { message: 'Bạn cần đăng nhập để trả lời bình luận.', type: 'error' });
                return;
            }
            this.isReplying = !this.isReplying;
            if (!this.isReplying) {
                this.replyText = '';
            } else {
                this.$nextTick(() => {
                    const textarea = this.$el.querySelector('textarea');
                    if (textarea) textarea.focus();
                });
            }
        },

        async submitReply() {
            const trimmedReplyText = this.replyText.trim();
            if (!trimmedReplyText) {
                this.$emit('show-toast', { message: 'Nội dung trả lời không được để trống.', type: 'error' });
                return;
            }

            if (!this.isLoggedIn || !this.user || !this.user.accountId) {
                this.$emit('show-toast', { message: 'Bạn cần đăng nhập để trả lời bình luận.', type: 'error' });
                return;
            }

            if (this.isSubmittingReply) return;
            this.isSubmittingReply = true;

            try {
                const replyPayload = {
                    content: trimmedReplyText,
                    status: 'ACTIVE',
                    authorId: this.user.accountId,
                    targetId: this.comment.targetId,
                    targetType: this.comment.targetType,
                    parentCommentId: this.comment.commentId,
                };

                const response = await createComment(replyPayload);

                if (response && response.status === 201 && response.payload) {
                    const newReply = response.payload;

                    // Decorate new reply
                    if (typeof newReply.likesCount === 'undefined') newReply.likesCount = 0;
                    if (!newReply.created) newReply.created = new Date().toISOString();
                    if (!Array.isArray(newReply.replies)) newReply.replies = [];
                    if (!newReply.authorName && this.user.username) newReply.authorName = this.user.username;
                    if (!newReply.authorAvatar && this.user.avatarUrl) newReply.authorAvatar = this.user.avatarUrl;

                    this.$emit('reply-posted', { parentCommentId: this.comment.commentId, reply: newReply });
                    console.log("Emitted 'reply-posted' event.");

                    // *** Important: After posting, make sure the new reply is visible ***
                    // If we're currently showing fewer replies than the limit, it will appear automatically.
                    // If all replies were already shown, it will also appear.
                    // If the limit was reached, and this new reply makes it exceed the limit,
                    // we might want to automatically increase numVisibleReplies to show it.
                    // Let's increment numVisibleReplies to ensure the just-added one is shown.
                    // Check if the reply was actually added to the parent's list first though
                    // (parent ReadingPage handles the actual addition via handleReplyPosted)
                    // For simplicity now, we won't auto-expand here, rely on parent update.
                    // Parent needs to ensure the `comment.replies` array is updated reactively.

                    this.replyText = '';
                    this.isReplying = false;
                    this.$emit('show-toast', { message: 'Trả lời đã được gửi!', type: 'success' });

                } else {
                    const errorMessage = response?.message || 'Không thể gửi trả lời. Vui lòng thử lại.';
                    this.$emit('show-toast', { message: errorMessage, type: 'error' });
                }

            } catch (error) {
                console.error("Error submitting reply:", error);
                this.$emit('show-toast', { message: 'Đã xảy ra lỗi khi gửi trả lời.', type: 'error' });
            } finally {
                this.isSubmittingReply = false;
            }
        },

        // --- Method for Load More ---
        loadMoreReplies() {
            // Optional: Add loading state visual feedback
            this.isLoadingMore = true;

            // Simulate network delay for visual feedback (REMOVE for production)
            // setTimeout(() => {
            // Increase the number of visible replies - show ALL remaining
            this.numVisibleReplies = this.totalRepliesCount;
            this.isLoadingMore = false;
            // }, 300); // Simulate 300ms loading
        },

        // Adjust how show-toast is emitted to pass an object
        // (Already done in toggleReplyInput and submitReply)
        insertGifReply(gif) {
            const gifUrl = gif?.images?.fixed_height?.url || gif?.images?.original?.url; // Prefer fixed_height, fallback to original
            if (!gifUrl) {
                console.error("Selected GIF has no suitable URL:", gif);
                this.$emit('show-toast', { message: 'Không thể lấy URL cho GIF đã chọn.', type: 'error' });
                return;
            }

            const markdown = `![GIF](${gifUrl})`;
            const textarea = this.$refs.replyTextarea; // Get ref to textarea

            if (textarea) {
                const start = textarea.selectionStart;
                const end = textarea.selectionEnd;
                const currentText = this.replyText;

                // Insert markdown at cursor position
                this.replyText = currentText.substring(0, start) + markdown + currentText.substring(end);

                // Optional: Move cursor to after the inserted text
                // Use nextTick to wait for DOM update
                this.$nextTick(() => {
                    const newCursorPos = start + markdown.length;
                    textarea.selectionStart = newCursorPos;
                    textarea.selectionEnd = newCursorPos;
                    textarea.focus(); // Re-focus the textarea
                });
            } else {
                // Fallback if ref not found (shouldn't happen often)
                this.replyText += markdown; // Append to end
            }

            this.isGifPickerVisible = false; // Close modal handled by modal itself, but ensure state is false
        }
    },
    watch: {
        // Optional: If the initial limit changes, reset the visible count
        initialRepliesLimit(newLimit) {
            // Only reset if the number currently visible IS the OLD limit
            // Avoids resetting if user has already clicked "Load More"
            if (this.numVisibleReplies === this.initialRepliesLimit) {
                this.numVisibleReplies = newLimit;
            }
            // Or simply always reset:
            // this.numVisibleReplies = newLimit;
        },

        // Watch the total number of replies. If a new reply is added externally
        // (by the parent component updating the comment prop), and we have already
        // loaded all *previously existing* replies, we might want to increment
        // numVisibleReplies to show the new one immediately.
        totalRepliesCount(newTotal, oldTotal) {
            if (newTotal > oldTotal && !this.hasMoreReplies) {
                // If new replies were added AND we were already showing all previous ones
                this.numVisibleReplies = newTotal; // Update to show all, including the new one
            }
        }
    }
};
</script>

<style scoped>
/* Add specific styles for CommentItem */
.comment-item {
    margin-top: 1rem;
}

/* Ensure textarea allows vertical resizing */
textarea {
    resize: vertical;
}

/* Ensure pre-line works for comment content */
.whitespace-pre-line {
    white-space: pre-line;
}

/* Optional: Style for loading state */
button:disabled span {
    /* Slightly faded look when loading */
    opacity: 0.7;
}

.comment-content-display {
    /* Retain line breaks and spacing */
    /* white-space: pre-line; */
    word-wrap: break-word;
    /* Ensure long text/links wrap */
}

/* Style embedded images (GIFs) */
.comment-content-display ::v-deep(img) {
    /* Use ::v-deep or >>> to pierce scoped styles */
    max-width: 100%;
    /* Prevent image overflow */
    max-height: 250px;
    /* Limit vertical size */
    height: auto;
    /* Maintain aspect ratio */
    display: block;
    /* Prevent extra space below */
    margin-top: 0.5rem;
    /* Add some space above image */
    margin-bottom: 0.5rem;
    /* Add some space below image */
    border-radius: 4px;
    /* Optional: slightly rounded corners */
}

/* Style links generated by marked */
.comment-content-display ::v-deep(a) {
    color: #3b82f6;
    /* blue-500 */
    text-decoration: underline;
}

.comment-content-display ::v-deep(a:hover) {
    color: #2563eb;
    /* blue-600 */
}

/* Optional: Style code blocks if you allow markdown */
.comment-content-display ::v-deep(pre) {
    background-color: #f3f4f6;
    /* gray-100 */
    padding: 0.75rem;
    border-radius: 4px;
    overflow-x: auto;
    /* Allow horizontal scrolling for long code */
    margin-top: 0.5rem;
    margin-bottom: 0.5rem;
}

.comment-content-display ::v-deep(code) {
    font-family: monospace;
    font-size: 0.9em;
}

textarea {
    resize: vertical;
}

.whitespace-pre-line {
    white-space: pre-line;
}
</style>