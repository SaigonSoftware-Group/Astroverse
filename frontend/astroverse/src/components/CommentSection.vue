<script>
// Import Services
import { getCommentTreeByTarget, createComment } from '../services/contentService'; // Adjust path as needed
// Import Components
import CommentItem from './CommentItem.vue'; // Adjust path as needed
import GifPickerModal from './GifPickerModal.vue'; // Adjust path as needed
// Import Vuex helpers
import { mapGetters } from 'vuex';
import { QuillEditor } from '@vueup/vue-quill';

export default {
    name: 'CommentSection',
    components: {
        CommentItem,
        GifPickerModal,
        QuillEditor,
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
            // --- Quill Configuration ---
            quillMainOptions: {
                modules: {
                    toolbar: [
                        ['bold', 'italic', 'underline'],        // toggled buttons
                        ['link'], // Add link button
                        // We handle GIF insertion via button, not Quill's image uploader
                        // ['image'], // Removed - use custom GIF picker
                        [{ 'list': 'ordered' }, { 'list': 'bullet' }],
                        ['clean'] // remove formatting button
                    ],
                    // Optional: Auto-detect links
                    // clipboard: { matchVisual: false } // if needed
                },
                placeholder: '', // We'll set this dynamically via :placeholder prop
                theme: 'snow', // Or 'bubble'
                contentType: 'html', // IMPORTANT: Work with HTML
            }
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
        },
        // Dynamic placeholder for Quill
        quillPlaceholderText() {
            const base = "Hãy bình luận";
            const suffix = this.targetType === 'NOVEL' ? 'về truyện này...' : 'về chương này...';
            // Note: Quill doesn't show complex placeholders like the markdown hint easily
            return `${base} ${suffix}`;
        },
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
            // --- Basic validation (login etc.) ---
            if (!this.isLoggedIn || !this.user || !this.user.accountId) {
                this.emitShowToast({ message: 'Bạn cần đăng nhập để bình luận.', type: 'error' });
                return;
            }

            // --- 1. Get Quill Instance ---
            const quill = this.$refs.quillEditorMain?.getQuill();
            if (!quill) {
                console.error("CommentSection: Quill editor instance for main comment not found.");
                this.emitShowToast({ message: 'Lỗi trình soạn thảo. Không thể gửi.', type: 'error' });
                return;
            }

            // --- 2. Get HTML content using quill.root.innerHTML ---
            const htmlContent = quill.root.innerHTML;

            // --- 3. Check if the HTML content is effectively empty ---
            const tempDiv = document.createElement('div');
            tempDiv.innerHTML = htmlContent;
            const textContent = tempDiv.textContent || tempDiv.innerText || "";
            const hasImages = tempDiv.querySelector('img') !== null;
            const isEmpty = (!textContent.trim() && !hasImages && !htmlContent.includes('<img')) || htmlContent === '<p><br></p>';

            if (isEmpty) {
                this.emitShowToast({ message: 'Bình luận không được để trống.', type: 'error' });
                return;
            }

            // --- Target validation ---
            if (!this.targetId || !this.targetType) {
                this.emitShowToast({ message: 'Không thể gửi bình luận. Thiếu thông tin target.', type: 'error' });
                console.error("CommentSection: Cannot post comment: missing targetId or targetType");
                return;
            }

            if (this.isSubmittingComment) return;
            this.isSubmittingComment = true;

            try {
                const commentDataPayload = {
                    // --- 4. Use the fetched HTML content ---
                    content: htmlContent,
                    status: 'ACTIVE',
                    authorId: this.user.accountId,
                    targetId: this.targetId,
                    targetType: this.targetType.toUpperCase(),
                    parentCommentId: null,
                };

                console.log("CommentSection: Posting top-level comment (Using quill.root.innerHTML):", commentDataPayload);
                console.log("Type of content being sent:", typeof htmlContent);

                const response = await createComment(commentDataPayload);

                if (response && response.status === 201 && response.payload) {
                    const newComment = response.payload;
                    console.log("CommentSection: Raw API response payload:", JSON.parse(JSON.stringify(newComment)));
                    console.log(this.user);
                    // --- START: Robust Decoration ---
                    if (this.user) {
                        newComment.authorName = this.user.alias || this.user.username || 'N/A';
                        newComment.authorAvatar = this.user.avatarPath || null;
                        newComment.authorId = this.user.accountId; // Ensure consistent ID
                    } else {
                        newComment.authorName = 'Ẩn danh';
                        newComment.authorAvatar = null;
                        newComment.authorId = newComment.authorId || 'anonymous';
                    }
                    // CRITICAL: Initialize potentially missing fields needed for rendering/reactivity
                    if (!Array.isArray(newComment.likedBy)) {
                        console.log(`Decorating newComment ${newComment.commentId}: Initializing likedBy`);
                        newComment.likedBy = [];
                    }
                    if (typeof newComment.likesCount === 'undefined') {
                        console.log(`Decorating newComment ${newComment.commentId}: Initializing likesCount`);
                        newComment.likesCount = 0;
                    }
                    if (!newComment.created) { // Should come from API, but fallback
                        console.log(`Decorating newComment ${newComment.commentId}: Initializing created`);
                        newComment.created = new Date().toISOString();
                    }
                    // CRITICAL: Initialize replies array ON THE NEW COMMENT ITSELF
                    if (!Array.isArray(newComment.replies)) {
                        console.log(`Decorating newComment ${newComment.commentId}: Initializing replies`);
                        newComment.replies = [];
                    }
                    // Add any other fields your CommentItem relies on (e.g., edited status if applicable)
                    if (typeof newComment.edited === 'undefined') {
                        newComment.edited = false; // Assuming new comments aren't edited
                    }
                    console.log("CommentSection: Decorated newComment:", JSON.parse(JSON.stringify(newComment)));
                    // --- END: Robust Decoration ---


                    // Add the *decorated* comment to the beginning of the list
                    this.commentsData.unshift(newComment);
                    console.log("CommentSection: commentsData after unshift", this.commentsData.length); // Check length

                    this.emitShowToast({ message: 'Bình luận của bạn đã được gửi!', type: 'success' });
                    this.newCommentText = ''; // Clear input
                    quill?.setContents([]); // Optional force clear

                } else {
                    const errorMessage = response?.message || `Không thể gửi bình luận ${this.targetType === 'NOVEL' ? 'truyện' : 'chương'}. Vui lòng thử lại.`;
                    this.emitShowToast({ message: errorMessage, type: 'error' });
                }

            } catch (error) {
                // ... handle catch error ...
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
        // --- Updated GIF Insertion for Quill ---
        insertGifMain(gif) {
            const gifUrl = gif?.images?.fixed_height?.url || gif?.images?.original?.url;
            if (!gifUrl) {
                console.error("CommentSection: Selected GIF has no suitable URL:", gif);
                this.emitShowToast({ message: 'Không thể lấy URL cho GIF đã chọn.', type: 'error' });
                return;
            }

            const quill = this.$refs.quillEditorMain?.getQuill();
            if (!quill) {
                console.error("CommentSection: Quill editor instance not found for main input.");
                // Fallback: Append HTML string (less ideal)
                this.newCommentText += `<p><img src="${gifUrl}" alt="GIF"></p>`;
                this.isGifPickerVisible = false;
                return;
            }

            quill.focus(); // Ensure editor has focus
            let range = quill.getSelection(true); // Get current selection or cursor position
            let index = range ? range.index : quill.getLength(); // Insert at cursor or end

            // Insert the image using Quill's API
            quill.insertEmbed(index, 'image', gifUrl, 'user'); // 'user' source
            // Optionally add a space or newline after the GIF
            quill.insertText(index + 1, ' ', 'user');
            // Move cursor after the inserted image + space
            quill.setSelection(index + 2, 0, 'user');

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
            <!-- 1. Quill Editor Container (Takes full width) -->
            <div
                class="quill-editor-container rounded-lg border border-gray-300 focus-within:ring-2 focus-within:ring-blue-500 focus-within:border-blue-500 overflow-hidden mb-2">
                <QuillEditor ref="quillEditorMain" v-model:content="newCommentText" :options="quillMainOptions"
                    :placeholder="quillPlaceholderText"
                    style="min-height: 100px; display: flex; flex-direction: column;" />
            </div>

            <!-- 2. Buttons Container (Below the editor) -->
            <div class="flex items-center justify-between mt-2">
                <!-- GIF Picker Button (Aligned Left) -->
                <button type="button" @click="openGifPicker" title="Chèn GIF"
                    class="p-2 text-gray-500 hover:text-blue-500 transition rounded-full hover:bg-gray-100">
                    <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24"
                        stroke="currentColor" stroke-width="2">
                        <path stroke-linecap="round" stroke-linejoin="round"
                            d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z" />
                    </svg>
                </button>

                <!-- Submit Button (Aligned Right) -->
                <button
                    class="w-auto px-4 md:px-6 py-2 text-white bg-blue-500 rounded-lg hover:bg-blue-600 focus:outline-none disabled:opacity-50 disabled:cursor-not-allowed"
                    @click="postComment" :disabled="isSubmittingComment"> <!-- Check happens inside postComment -->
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
                <CommentItem v-for="comment in commentsData" :key="comment.commentId" :comment="comment" :depth="0"
                    :formatedDate="formatedDate" :initialRepliesLimit="initialRepliesLimit" @show-toast="emitShowToast"
                    @reply-posted="handleReplyPosted" />
            </div>
            <div v-else class="text-center text-gray-600 py-10">
                Chưa có bình luận nào. Hãy là người đầu tiên!
            </div>
        </div>

        <!-- GIF Picker Modal -->
        <GifPickerModal :isVisible="isGifPickerVisible" @close="isGifPickerVisible = false"
            @gif-selected="insertGifMain" />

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
    min-height: 60px;
    /* Ensure a minimum height */
}

.quill-editor-container {
    background-color: #f9fafb;
    /* bg-gray-50 */
}

/* Style Quill elements using ::v-deep */
.quill-editor-container ::v-deep(.ql-toolbar) {
    border-top-left-radius: 0.5rem;
    /* rounded-lg */
    border-top-right-radius: 0.5rem;
    border: none;
    /* Remove default border */
    border-bottom: 1px solid #d1d5db;
    /* border-gray-300 */
    background-color: #f9fafb;
    /* bg-gray-50 */
    padding: 8px 8px;
}

.quill-editor-container ::v-deep(.ql-container) {
    border-bottom-left-radius: 0.5rem;
    /* rounded-lg */
    border-bottom-right-radius: 0.5rem;
    border: none !important;
    /* Remove default border */
    font-size: inherit;
    /* Match surrounding text size */
    color: #1f2937;
    /* text-gray-900 */
    flex-grow: 1;
    /* Allow editor to grow */
    background-color: #f9fafb;
    /* bg-gray-50 */
}

.quill-editor-container ::v-deep(.ql-editor) {
    min-height: 80px;
    /* Minimum height */
    padding: 12px 15px;
    /* Adjust padding */
    line-height: 1.6;
    /* Improve readability */
}

.quill-editor-container ::v-deep(.ql-editor.ql-blank::before) {
    color: #6b7280;
    /* text-gray-500 */
    font-style: normal;
    /* Override Quill's italic */
    left: 15px;
    /* Match padding */
    right: 15px;
    pointer-events: none;
}

/* Ensure images inserted via Quill are responsive */
.quill-editor-container ::v-deep(.ql-editor img) {
    max-width: 100%;
    max-height: 250px;
    /* Adjust max height if needed */
    height: auto;
    display: block;
    /* Prevent extra space below */
    margin: 0.5rem 0;
    /* Add some vertical spacing */
    border-radius: 4px;
    /* Optional: slightly rounded corners */
}
</style>