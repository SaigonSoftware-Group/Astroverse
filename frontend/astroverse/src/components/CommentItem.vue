<script>
import GifPickerModal from './GifPickerModal.vue'; // Adjust path as needed
import { createComment, likeComment, unlikeComment } from '../services/contentService'; // Adjust path as needed
import { mapGetters } from 'vuex';
// --- Import Markdown Parser and Sanitizer ---
import { marked } from 'marked';
import DOMPurify from 'dompurify';
// --- Import Quill ---
import { QuillEditor } from '@vueup/vue-quill';

// --- Configuration ---
marked.use({
    breaks: true, // Convert single line breaks to <br>
    gfm: true, // Use GitHub Flavored Markdown
    // Add other options as needed
});

export default {
    name: 'CommentItem', // Important for recursion
    components: {
        GifPickerModal,
        QuillEditor, // Register QuillEditor
        // CommentItem: () => import('./CommentItem.vue') // Lazy load if needed, but direct is usually fine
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
        initialRepliesLimit: {
            type: Number,
            default: 2
        }
    },
    data() {
        return {
            isReplying: false,
            replyText: '',
            isSubmittingReply: false,
            numVisibleReplies: this.initialRepliesLimit,
            isLoadingMore: false,
            isGifPickerVisibleReply: false, // Unique state for this item's reply GIF picker
            isLiking: false, // To disable button during API call
            quillReplyOptions: {
                modules: {
                    toolbar: [
                        ['bold', 'italic'], // Simpler toolbar for replies
                        ['link'],
                        // No image button, use custom GIF picker
                        ['clean']
                    ],
                },
                placeholder: 'Viết câu trả lời...',
                theme: 'snow',
                contentType: 'html', // IMPORTANT
            }
        };
    },
    computed: {
        ...mapGetters(['isLoggedIn', 'user']), // Needs access to login state/user

        commentAuthorDisplayName() {
            // Prefer alias, then username, fallback to ID snippet or 'Ẩn danh'
            return this.comment.authorName || `User...${this.comment.authorId?.slice(-4) || '????'}` || 'Ẩn danh';
        },

        // --- Computed properties for Load More ---
        allReplies() {
            return Array.isArray(this.comment.replies) ? this.comment.replies : [];
        },
        visibleReplies() {
            return this.allReplies.slice(0, this.numVisibleReplies);
        },
        totalRepliesCount() {
            return this.allReplies.length;
        },
        hasMoreReplies() {
            return this.numVisibleReplies < this.totalRepliesCount;
        },
        remainingRepliesCount() {
            return this.totalRepliesCount - this.numVisibleReplies;
        },
        // --- Computed Property for Parsed Content ---
        parsedContent() {
            if (!this.comment || !this.comment.content) {
                return '';
            }
            // 1. Parse Markdown
            const rawHtml = marked.parse(this.comment.content);
            // 2. Sanitize HTML
            const cleanHtml = DOMPurify.sanitize(rawHtml, {
                USE_PROFILES: { html: true },
                ALLOWED_TAGS: ['b', 'i', 'em', 'strong', 'a', 'p', 'br', 'img', 'code', 'pre', 'ul', 'ol', 'li', 'blockquote', 'span', 'div'], // Added span/div for flexibility
                ALLOWED_ATTR: ['href', 'title', 'alt', 'src', 'target', 'width', 'height', 'style', 'class'] // Added class for potential styling
            });
            return cleanHtml;
        },
        isLikedByCurrentUser() {
            // Ensure user is logged in, user object exists, and comment has likedBy array
            if (!this.isLoggedIn || !this.user || !this.user.accountId || !Array.isArray(this.comment.likedBy)) {
                return false;
            }
            // Check if the current user's ID is in the likedBy array
            return this.comment.likedBy.includes(this.user.accountId);
        },
        // Helper to check if Quill reply content is effectively empty
        isReplyContentEmpty() {
            if (!this.replyText || this.replyText === '<p><br></p>') {
                return true;
            }
            const tempDiv = document.createElement('div');
            tempDiv.innerHTML = this.replyText;
            const textContent = tempDiv.textContent || tempDiv.innerText || "";
            const hasImages = tempDiv.querySelector('img') !== null;
            return !textContent.trim() && !hasImages;
        }
    },
    methods: {
        getAuthorInitials(authorId, authorName) {
            const nameToUse = authorName || (authorId ? `User ${authorId.slice(-4)}` : '');
            if (nameToUse) {
                // Attempt to get initials from the first two parts of the name/id
                const parts = nameToUse.split(' ').filter(Boolean);
                if (parts.length >= 2) {
                    return (parts[0][0] + parts[1][0]).toUpperCase();
                } else if (parts.length === 1 && parts[0].length >= 2) {
                    return parts[0].substring(0, 2).toUpperCase();
                } else if (parts.length === 1) {
                    return parts[0][0].toUpperCase();
                }
            }
            return '??'; // Fallback
        },

        toggleReplyInput() {
            if (!this.isLoggedIn) {
                // Emit the event with the standard payload object
                this.$emit('show-toast', { message: 'Bạn cần đăng nhập để trả lời bình luận.', type: 'error' });
                return;
            }
            this.isReplying = !this.isReplying;
            if (!this.isReplying) {
                this.replyText = ''; // Clear text when closing
            } else {
                // Focus the textarea when opening
                this.$nextTick(() => {
                    // Use ref to target the specific textarea in this component instance
                    if (this.$refs.replyTextarea) {
                        this.$refs.replyTextarea.focus();
                    }
                });
            }
        },

        async submitReply() {
            // --- 1. Get Quill Instance and its HTML content ---
            const quill = this.$refs.quillEditorReply?.getQuill();
            if (!quill) {
                console.error("CommentItem: Quill editor instance for reply not found.");
                this.$emit('show-toast', { message: 'Lỗi trình soạn thảo. Không thể gửi.', type: 'error' });
                return;
            }
            const htmlContent = quill.root.innerHTML;

            // --- 2. Check if the *HTML* content is effectively empty ---
            const tempDiv = document.createElement('div');
            tempDiv.innerHTML = htmlContent;
            const textContent = tempDiv.textContent || tempDiv.innerText || "";
            const hasImages = tempDiv.querySelector('img') !== null;
            const isEmpty = (!textContent.trim() && !hasImages) || htmlContent === '<p><br></p>'; // Check common empty states

            if (isEmpty) {
                this.$emit('show-toast', { message: 'Nội dung trả lời không được để trống.', type: 'error' });
                return;
            }

            // --- Basic validation (login etc.) ---
            if (!this.isLoggedIn || !this.user || !this.user.accountId) {
                this.$emit('show-toast', { message: 'Lỗi xác thực người dùng.', type: 'error' });
                return;
            }
            if (this.isSubmittingReply) return;

            this.isSubmittingReply = true;
            try {
                const replyPayload = {
                    // --- 3. Use the fetched HTML content in the payload ---
                    content: htmlContent,
                    status: 'ACTIVE',
                    authorId: this.user.accountId,
                    targetId: this.comment.targetId,
                    targetType: this.comment.targetType,
                    parentCommentId: this.comment.commentId,
                };

                console.log("CommentItem: Submitting reply (Explicit HTML):", replyPayload); // Log the correct payload
                console.log("Type of content being sent:", typeof htmlContent); // Should be string

                const response = await createComment(replyPayload);

                if (response && response.status === 201 && response.payload) {
                    let newReply = response.payload; // Use let to modify
                    console.log("CommentItem: Raw API response payload:", JSON.parse(JSON.stringify(newReply)));

                    // --- START: Decorate the newReply BEFORE emitting ---
                    if (this.user) {
                        newReply.authorName = this.user.alias || this.user.username || 'N/A';
                        newReply.authorAvatar = this.user.avatarPath || null;
                        newReply.authorId = this.user.accountId;
                    } else {
                        newReply.authorName = 'Ẩn danh';
                        newReply.authorAvatar = null;
                        newReply.authorId = newReply.authorId || 'anonymous';
                    }
                    // Initialize potentially missing fields
                    if (!Array.isArray(newReply.likedBy)) {
                        console.log(`Decorating newReply ${newReply.commentId}: Initializing likedBy`);
                        newReply.likedBy = [];
                    }
                    if (typeof newReply.likesCount === 'undefined') {
                        console.log(`Decorating newReply ${newReply.commentId}: Initializing likesCount`);
                        newReply.likesCount = 0;
                    }
                    if (!newReply.created) {
                        console.log(`Decorating newReply ${newReply.commentId}: Initializing created`);
                        newReply.created = new Date().toISOString();
                    }
                    // CRITICAL: Ensure replies array exists on the new reply itself
                    if (!Array.isArray(newReply.replies)) {
                        console.log(`Decorating newReply ${newReply.commentId}: Initializing replies`);
                        newReply.replies = [];
                    }
                    if (typeof newReply.edited === 'undefined') {
                        newReply.edited = false;
                    }
                    console.log("CommentItem: Decorated Reply before emitting:", JSON.parse(JSON.stringify(newReply)));
                    // --- END: Decorate the newReply BEFORE emitting ---

                    // --- Emit the 'reply-posted' event with the *decorated* reply ---
                    this.$emit('reply-posted', {
                        parentCommentId: this.comment.commentId,
                        reply: newReply // Pass the decorated object
                    });
                    // --- End Emit ---

                    this.replyText = '';
                    // quill?.setContents([]); // Optional force clear
                    this.isReplying = false;
                    this.$emit('show-toast', { message: 'Trả lời đã được gửi!', type: 'success' });

                } else {
                    console.error("CommentItem: Reply failed response:", response);
                    const errorMessage = response?.message || 'Không thể gửi trả lời. Vui lòng thử lại.';
                    this.$emit('show-toast', { message: errorMessage, type: 'error' });
                }
            } catch (error) {
                console.error("CommentItem: Error submitting reply:", error);
                this.$emit('show-toast', { message: 'Đã xảy ra lỗi khi gửi trả lời.', type: 'error' });
            } finally {
                this.isSubmittingReply = false;
            }
        },

        loadMoreReplies() {
            this.isLoadingMore = true;
            // Simulate delay (optional)
            // setTimeout(() => {
            this.numVisibleReplies = this.totalRepliesCount; // Show all
            this.isLoadingMore = false;
            // }, 300);
        },

        // --- Updated GIF Insertion for Reply Quill ---
        insertGifReply(gif) {
            const gifUrl = gif?.images?.fixed_height?.url || gif?.images?.original?.url;
            if (!gifUrl) {
                console.error("CommentItem: Selected GIF has no suitable URL:", gif);
                this.$emit('show-toast', { message: 'Không thể lấy URL cho GIF đã chọn.', type: 'error' });
                return;
            }

            const quill = this.$refs.quillEditorReply?.getQuill(); // Use the correct ref
            if (!quill) {
                console.error("CommentItem: Quill editor instance not found for reply input.");
                // Fallback
                this.replyText += `<p><img src="${gifUrl}" alt="GIF"></p>`;
                this.isGifPickerVisibleReply = false;
                return;
            }

            quill.focus();
            let range = quill.getSelection(true);
            let index = range ? range.index : quill.getLength();

            quill.insertEmbed(index, 'image', gifUrl, 'user');
            quill.insertText(index + 1, ' ', 'user'); // Add space after
            quill.setSelection(index + 2, 0, 'user');

            this.isGifPickerVisibleReply = false;
        },
        openGifPickerReply() {
            if (!this.isLoggedIn) {
                this.$emit('show-toast', { message: 'Đăng nhập để chèn GIF.', type: 'error' });
                return;
            }
            this.isGifPickerVisibleReply = true;
        },
        // --- Method to handle Like/Unlike action ---
        async toggleLike() {
            if (!this.isLoggedIn || !this.user || !this.user.accountId) {
                this.$emit('show-toast', { message: 'Bạn cần đăng nhập để thích bình luận.', type: 'warning' });
                return;
            }
            if (this.isLiking) return; // Prevent multiple clicks while processing

            this.isLiking = true;
            const currentCommentId = this.comment.commentId;
            const currentUserId = this.user.accountId;
            // --- Determines the action based on the current liked state ---
            const wasLiked = this.isLikedByCurrentUser;

            try {
                let response;
                if (wasLiked) {
                    // --- If it WAS liked, perform UNLIKE ---
                    console.log(`CommentItem: Unliking comment ${currentCommentId} by user ${currentUserId}`);
                    response = await unlikeComment(currentCommentId, currentUserId);
                } else {
                    // --- If it was NOT liked, perform LIKE ---
                    console.log(`CommentItem: Liking comment ${currentCommentId} by user ${currentUserId}`);
                    response = await likeComment(currentCommentId, currentUserId);
                }

                // --- Update local data on success ---
                if (response && response.status === 200 && response.payload) {
                    const updatedCommentData = response.payload;
                    this.comment.likesCount = updatedCommentData.likesCount;
                    this.comment.likedBy = updatedCommentData.likedBy || []; // Update local state
                } else {
                    // Handle cases where API returns success status but no payload, or unexpected structure
                    console.error("Like/Unlike response was not successful or payload missing:", response);
                    this.$emit('show-toast', { message: 'Có lỗi xảy ra khi cập nhật lượt thích.', type: 'error' });
                    // Note: No state rollback here, relying on next fetch or refresh if API failed partially
                }

            } catch (error) {
                console.error(`CommentItem: Error ${wasLiked ? 'unliking' : 'liking'} comment:`, error);
                const errorMsg = error.message || `Không thể ${wasLiked ? 'bỏ thích' : 'thích'} bình luận.`;
                this.$emit('show-toast', { message: errorMsg, type: 'error' });
                // No rollback needed as we update based on successful response
            } finally {
                this.isLiking = false;
            }
        },
    },
    watch: {
        initialRepliesLimit(newLimit, oldLimit) {
            // Reset visible count if the prop changes AND we weren't already showing more
            if (this.numVisibleReplies === oldLimit) {
                this.numVisibleReplies = newLimit;
            }
        },
        // Watch the comment.replies array itself for changes (driven by parent)
        'comment.replies': {
            deep: true, // Needed to detect changes within the array
            handler(newReplies, oldReplies) {
                const newTotal = Array.isArray(newReplies) ? newReplies.length : 0;
                const oldTotal = Array.isArray(oldReplies) ? oldReplies.length : 0;

                // If a new reply was added externally AND we were showing all *previous* replies,
                // update numVisibleReplies to include the new one(s).
                if (newTotal > oldTotal && !this.hasMoreReplies) {
                    console.log(`CommentItem ${this.comment.commentId}: Replies changed, auto-expanding visible count from ${this.numVisibleReplies} to ${newTotal}`);
                    this.numVisibleReplies = newTotal;
                }
                // Optional: If replies are removed externally, adjust visible count?
                // else if (newTotal < oldTotal && this.numVisibleReplies > newTotal) {
                //    this.numVisibleReplies = newTotal; // Reduce visible count if needed
                // }
            }
        }
    }
};
</script>

<template>
    <div class="comment-item" :style="{ marginLeft: depth > 0 ? '25px' : '0px' }">
        <!-- Added border-l for replies -->
        <div class="flex items-start space-x-3 md:space-x-4 p-3 md:p-4 bg-gray-50 rounded-lg border border-gray-200"
            :class="{ 'border-l-2 border-blue-200 pl-3 md:pl-4': depth > 0 }">

            <!-- Comment Avatar -->
            <div
                class="w-8 h-8 md:w-10 md:h-10 rounded-full bg-blue-300 flex items-center justify-center text-white font-bold text-xs md:text-sm shrink-0 overflow-hidden mt-1">
                <img v-if="comment.authorAvatar" :src="comment.authorAvatar" :alt="commentAuthorDisplayName + ' Avatar'"
                    class="w-full h-full object-cover" />
                <img v-else src="../../src/assets/images/default-avatar.png" class="w-full h-full object-cover" />
            </div>

            <div class="flex-1">
                <div class="flex items-center justify-between flex-wrap">
                    <!-- Username -->
                    <span class="font-semibold text-gray-800 text-sm md:text-base mr-2">{{ commentAuthorDisplayName
                        }}</span>
                    <!-- Timestamp and Edited Status -->
                    <span class="text-gray-500 text-xs md:text-sm whitespace-nowrap">
                        {{ formatedDate(comment.created) }}
                        <span v-if="comment.edited" class="italic">(Đã sửa)</span>
                    </span>
                </div>
                <!-- Comment Content (Parsed HTML) -->
                <div class="text-gray-700 mt-2 text-sm md:text-base comment-content-display break-all"
                    v-html="parsedContent"></div>

                <!-- Actions (Like, Reply) -->
                <div class="flex items-center space-x-4 mt-3 md:mt-4 text-xs md:text-sm text-gray-600">
                    <!-- Like Button - Updated -->
                    <button
                        class="flex items-center space-x-1 hover:text-blue-500 transition disabled:opacity-50 disabled:cursor-not-allowed"
                        @click="toggleLike" :disabled="isLiking || !isLoggedIn"
                        :class="{ 'text-blue-600 font-semibold': isLikedByCurrentUser }"
                        :title="isLikedByCurrentUser ? 'Bỏ thích' : 'Thích'">
                        <!-- Use fas (solid) if liked, far (regular) if not liked -->
                        <i :class="isLikedByCurrentUser ? 'fas fa-thumbs-up' : 'far fa-thumbs-up'"
                            class="w-3.5 h-3.5 md:w-4 md:h-4"></i>
                        <span>{{ comment.likesCount || 0 }} Thích</span>
                    </button>
                    <!-- Reply Button -->
                    <button
                        class="flex items-center space-x-1 hover:text-blue-500 transition disabled:opacity-50 disabled:cursor-not-allowed"
                        @click="toggleReplyInput" :disabled="!isLoggedIn">
                        <i class="far fa-comment w-3.5 h-3.5 md:w-4 md:h-4"></i>
                        <span>Trả lời</span>
                    </button>
                    <!-- More options placeholder -->
                </div>

                <div v-if="isReplying" class="mt-3 md:mt-4 p-1 bg-white rounded-lg border border-gray-200 shadow-sm">
                    <!-- Quill Editor for Reply -->
                    <QuillEditor ref="quillEditorReply" v-model:content="replyText" :options="quillReplyOptions"
                        style="min-height: 70px; display: flex; flex-direction: column;" />
                    <!-- Reply Buttons Below Editor -->
                    <div class="mt-1 px-1 pb-1 flex justify-between items-center">
                        <!-- Reply GIF Picker Button -->
                        <button type="button" @click="openGifPickerReply" title="Chèn GIF"
                            class="p-1.5 text-gray-500 hover:text-blue-500 transition rounded-full hover:bg-gray-100">
                            <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4 md:h-5 md:w-5" fill="none"
                                viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
                                <path stroke-linecap="round" stroke-linejoin="round"
                                    d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z" />
                            </svg>
                        </button>
                        <div class="flex space-x-2">
                            <button
                                class="px-3 py-1.5 text-xs md:text-sm bg-gray-200 text-gray-700 rounded-md hover:bg-gray-300 transition"
                                @click="toggleReplyInput" :disabled="isSubmittingReply">Hủy</button>
                            <button
                                class="px-3 py-1.5 text-xs md:text-sm bg-blue-500 text-white rounded-md hover:bg-blue-600 transition disabled:opacity-50 disabled:cursor-not-allowed"
                                @click="submitReply" :disabled="isSubmittingReply"> Gửi </button>
                        </div>
                    </div>
                </div>

                <!-- Display Replies Area -->
                <div v-if="allReplies.length > 0" class="mt-3 md:mt-4 space-y-3 md:space-y-4">
                    <!-- Recursive rendering of VISIBLE replies -->
                    <!-- Pass down props and forward events -->
                    <CommentItem v-for="reply in visibleReplies" :key="reply.commentId" :comment="reply"
                        :depth="depth + 1" :formatedDate="formatedDate" :initialRepliesLimit="initialRepliesLimit"
                        @show-toast="$emit('show-toast', $event)" @reply-posted="$emit('reply-posted', $event)" />

                    <!-- Load More Button -->
                    <div v-if="hasMoreReplies" class="ml-0 mt-2">
                        <!-- No extra margin needed due to parent structure -->
                        <button @click="loadMoreReplies"
                            class="text-xs md:text-sm text-blue-600 hover:text-blue-800 hover:underline font-medium focus:outline-none"
                            :disabled="isLoadingMore">
                            <span v-if="!isLoadingMore">
                                <i class="fas fa-chevron-down mr-1"></i> Xem thêm {{ remainingRepliesCount }} trả lời
                            </span>
                            <span v-else> Đang tải... </span>
                        </button>
                    </div>
                </div>
            </div>
        </div>
        <!-- GIF Picker Modal specific to this reply instance -->
        <GifPickerModal :isVisible="isGifPickerVisibleReply" @close="isGifPickerVisibleReply = false"
            @gif-selected="insertGifReply" />
    </div>
</template>

<style scoped>
/* Add specific styles for CommentItem if needed */
.comment-item {
    /* Removed margin-top, handled by parent's space-y */
}

/* Style embedded images (GIFs) */
.comment-content-display ::v-deep(img) {
    /* Use ::v-deep or >>> */
    max-width: 100%;
    max-height: 200px;
    /* Slightly smaller max height */
    height: auto;
    display: block;
    margin-top: 0.5rem;
    margin-bottom: 0.5rem;
    border-radius: 4px;
}

/* Style links */
.comment-content-display ::v-deep(a) {
    color: #3b82f6;
    /* blue-500 */
    text-decoration: underline;
}

.comment-content-display ::v-deep(a:hover) {
    color: #2563eb;
    /* blue-600 */
}

/* Style code blocks */
.comment-content-display ::v-deep(pre) {
    background-color: #f3f4f6;
    /* gray-100 */
    padding: 0.5rem 0.75rem;
    border-radius: 4px;
    overflow-x: auto;
    margin-top: 0.5rem;
    margin-bottom: 0.5rem;
    font-size: 0.875em;
    /* Slightly smaller code font */
}

.comment-content-display ::v-deep(code) {
    font-family: monospace;
}

textarea {
    resize: vertical;
    min-height: 60px;
}

/* --- Styling for Quill Reply Editor --- */
/* Apply similar ::v-deep styles as in CommentSection, maybe adjusted for size */
.comment-item ::v-deep(.ql-toolbar) {
    border-top-left-radius: 0.375rem;
    /* rounded-md */
    border-top-right-radius: 0.375rem;
    border: none;
    border-bottom: 1px solid #d1d5db;
    /* border-gray-300 */
    background-color: #fff;
    /* white background */
    padding: 6px 8px;
    /* Slightly tighter padding */
}

.comment-item ::v-deep(.ql-container) {
    border-bottom-left-radius: 0.375rem;
    /* rounded-md */
    border-bottom-right-radius: 0.375rem;
    border: none !important;
    font-size: 0.875rem;
    /* text-sm */
    color: #1f2937;
    /* text-gray-900 */
    flex-grow: 1;
    background-color: #fff;
    /* white background */
}

.comment-item ::v-deep(.ql-editor) {
    min-height: 60px;
    /* Slightly shorter min-height for replies */
    padding: 8px 12px;
    /* Adjust padding */
    line-height: 1.5;
}

.comment-item ::v-deep(.ql-editor.ql-blank::before) {
    color: #9ca3af;
    /* gray-400 */
    font-style: normal;
    left: 12px;
    right: 12px;
    font-size: 0.875rem;
    /* text-sm */
    pointer-events: none;
}

/* Ensure images inside reply editor are also responsive */
.comment-item ::v-deep(.ql-editor img) {
    max-width: 100%;
    max-height: 200px;
    height: auto;
    display: block;
    margin: 0.5rem 0;
    border-radius: 4px;
}
</style>