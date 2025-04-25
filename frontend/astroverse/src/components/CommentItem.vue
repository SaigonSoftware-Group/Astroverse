<template>
    <div class="comment-item" :style="{ marginLeft: depth * 25 + 'px' }">
      <div class="flex items-start space-x-4 p-4 bg-gray-50 rounded-lg border border-gray-200">
        <!-- Comment Avatar -->
        <div class="w-10 h-10 rounded-full bg-blue-300 flex items-center justify-center text-white font-bold text-sm shrink-0 overflow-hidden">
             <img v-if="comment.authorAvatar" :src="comment.authorAvatar" :alt="commentAuthorDisplayName + ' Avatar'" class="w-full h-full object-cover"/>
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
          <p class="text-gray-700 mt-2 whitespace-pre-line">
            {{ comment.content }}
          </p>
  
          <!-- Actions (Like, Reply) -->
          <div class="flex items-center space-x-4 mt-4 text-sm text-gray-600">
              <button class="flex items-center space-x-1 hover:text-blue-500 transition disabled:opacity-50 disabled:cursor-not-allowed">
                  <i class="w-4 h-4 mr-1 fa-regular fa-thumbs-up"></i>
                  <span>{{ comment.likesCount || 0 }} Thích</span>
              </button>
              <button class="flex items-center space-x-1 hover:text-blue-500 transition disabled:opacity-50 disabled:cursor-not-allowed"
                      @click="toggleReplyInput"
                      :disabled="!isLoggedIn"
              >
                  <i class="w-4 h-4 mr-1 fa-regular fa-comment"></i>
                  <span>Trả lời</span>
              </button>
          </div>
  
          <!-- Recursive rendering of replies -->
          <div v-if="comment.replies && comment.replies.length > 0" class="mt-4 space-y-4">
            <CommentItem
              v-for="reply in comment.replies"
              :key="reply.commentId"
              :comment="reply"
              :depth="depth + 1"
              :formatedDate="formatedDate"
              @show-toast="$emit('show-toast', $event)"
              @reply-posted="$emit('reply-posted', $event)"
            />
          </div>
  
          <!-- Reply Input Area (MOVED HERE) -->
          <div v-if="isReplying" class="mt-4 p-3 bg-white rounded-lg shadow-inner">
               <div class="flex items-start space-x-3 mb-3">
                    <div class="w-8 h-8 rounded-full bg-green-300 flex items-center justify-center text-white font-bold text-xs shrink-0 overflow-hidden">
                        <img v-if="loggedInUserAvatarUrl" :src="loggedInUserAvatarUrl" :alt="user?.username + ' Avatar'" class="w-full h-full object-cover"/>
                        <span v-else>{{ loggedInUserInitials }}</span>
                    </div>
                    <div class="flex-1">
                        <textarea
                             v-model="replyText"
                             placeholder="Viết câu trả lời của bạn..."
                             rows="3"
                             class="w-full p-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 text-gray-900"
                         ></textarea>
                    </div>
               </div>
              <div class="mt-2 flex justify-end space-x-2">
                  <button
                      class="px-4 py-2 bg-gray-300 text-gray-700 rounded-md hover:bg-gray-400 transition"
                      @click="toggleReplyInput"
                      :disabled="isSubmittingReply"
                  >
                      Hủy
                  </button>
                   <button
                      class="px-4 py-2 bg-blue-500 text-white rounded-md hover:bg-blue-600 transition disabled:opacity-50 disabled:cursor-not-allowed"
                      @click="submitReply"
                      :disabled="isSubmittingReply || !replyText.trim() || !isLoggedIn"
                  >
                      Gửi trả lời
                  </button>
              </div>
               <p v-if="!isLoggedIn" class="text-sm text-red-500 text-right mt-2">
                   Đăng nhập để trả lời.
               </p>
          </div>
        </div>
      </div>
    </div>
  </template>
  
  <script>
  import { createComment } from '../services/contentService'; // Import the create comment service
  import { mapGetters } from 'vuex'; // Import mapGetters to get user data
  
  export default {
    name: 'CommentItem', // Required for recursive components
    props: {
      comment: {
        type: Object,
        required: true,
      },
      depth: {
        type: Number,
        default: 0,
      },
      formatedDate: { // Pass the function down from parent
        type: Function,
        required: true
      },
      // Removed authorMap prop as author details are directly in comment object
    },
    data() {
        return {
            isReplying: false, // Controls visibility of reply input for this comment
            replyText: '', // Holds the text of the reply being composed
            isSubmittingReply: false, // Prevents multiple submissions
        };
    },
     computed: {
        ...mapGetters(['isLoggedIn', 'user']), // Get login status and user object from Vuex
  
         // Helper to get the name to display (prioritize authorName from comment)
         commentAuthorDisplayName() {
             return this.comment.authorName || 'Loading User...'; // Use authorName from prop
         },
  
          // Helper to get logged-in user's avatar URL (for the reply input)
         loggedInUserAvatarUrl() {
              // Get avatar URL from the user object from Vuex
              return this.user?.avatarUrl || null; // Assuming user object has avatarUrl
         },
          // Helper to get logged-in user's initials (for the reply input placeholder)
         loggedInUserInitials() {
              // Get initials from the user object username/accountId
               if (this.user?.username) { // Assuming user object has username
                   return this.user.username.substring(0, 2).toUpperCase();
               }
               if (this.user?.accountId) { // Fallback to accountId
                    return this.user.accountId.substring(0, 2).toUpperCase();
               }
               return '??'; // Default if no user data
         }
     },
    methods: {
        // Helper to get initials from author (for the comment's avatar placeholder if no avatarUrl)
         getAuthorInitials(authorId, authorName) {
              // Prefer initials from authorName in prop
              if (authorName) {
                   return authorName.substring(0, 2).toUpperCase();
              }
              // Fallback to authorId if no name
              if (authorId) {
                   return authorId.substring(0, 2).toUpperCase();
              }
              return '??';
         },
  
        toggleReplyInput() {
            // Check if user is logged in before showing reply form
            if (!this.isLoggedIn) {
                 // Emit event to parent to show toast in a consistent place
                 this.$emit('show-toast', 'Bạn cần đăng nhập để trả lời bình luận.', 'error');
                 return;
            }
            this.isReplying = !this.isReplying;
            if (!this.isReplying) {
                this.replyText = ''; // Clear text when closing
            } else {
                // Optional: Auto-focus the textarea when it becomes visible
                this.$nextTick(() => {
                    const textarea = this.$el.querySelector('textarea');
                    if (textarea) {
                        textarea.focus();
                    }
                });
            }
        },
  
        async submitReply() {
            // Basic validation
            const trimmedReplyText = this.replyText.trim();
            if (!trimmedReplyText) {
                 this.$emit('show-toast', 'Nội dung trả lời không được để trống.', 'error');
                return;
            }
  
             // Double check login status
            if (!this.isLoggedIn || !this.user || !this.user.accountId) {
                 this.$emit('show-toast', 'Bạn cần đăng nhập để trả lời bình luận.', 'error');
                return;
            }
  
            if (this.isSubmittingReply) return; // Prevent duplicate submissions
  
            this.isSubmittingReply = true;
  
            try {
                 // Construct the payload for the new reply
                const replyPayload = {
                    content: trimmedReplyText,
                    status: 'ACTIVE', // Use uppercase, consistent with backend enum suggestion
                    authorId: this.user.accountId, // Use the logged-in user's ID
                    targetId: this.comment.targetId, // Reply belongs to the same target (chapter/novel) as the parent comment
                    targetType: this.comment.targetType, // Same target type as the parent comment
                    parentCommentId: this.comment.commentId, // The ID of THIS comment is the parent ID for the reply
                };
  
                console.log("Attempting to post reply with payload:", replyPayload);
  
                const response = await createComment(replyPayload); // Use your existing createComment service
  
                console.log("Reply submission response:", response);
  
                if (response && response.status === 201 && response.payload) {
                    const newReply = response.payload;
  
                    // Ensure necessary properties exist for frontend display/recursion
                    if (typeof newReply.likesCount === 'undefined') newReply.likesCount = 0;
                    if (!newReply.created) newReply.created = new Date().toISOString(); // Fallback timestamp
                    if (!Array.isArray(newReply.replies)) newReply.replies = []; // Ensure it's an array for future replies to THIS reply
  
                    // Add authorName and authorAvatar from the current user if not in payload
                    // This helps the frontend display immediately if backend doesn't echo it back
                    if (!newReply.authorName && this.user.username) newReply.authorName = this.user.username;
                    if (!newReply.authorAvatar && this.user.avatarUrl) newReply.authorAvatar = this.user.avatarUrl;
  
  
                    // *** IMPORTANT: Emit event instead of mutating prop ***
                    // The parent component (ReadingPage) will listen for this and update the state.
                    this.$emit('reply-posted', { parentCommentId: this.comment.commentId, reply: newReply });
                    console.log("Emitted 'reply-posted' event.");
  
                    this.replyText = ''; // Clear the input field
                    this.isReplying = false; // Hide the reply input
                    this.$emit('show-toast', 'Trả lời đã được gửi!', 'success');
  
  
                } else {
                    const errorMessage = response?.message || 'Không thể gửi trả lời. Vui lòng thử lại.';
                    this.$emit('show-toast', errorMessage, 'error'); // Emit error toast event
                }
  
            } catch (error) {
                console.error("Error submitting reply:", error);
                this.$emit('show-toast', 'Đã xảy ra lỗi khi gửi trả lời.', 'error'); // Emit generic error toast
            } finally {
                this.isSubmittingReply = false;
            }
        },
  
        // Add methods for like/unlike, edit, delete here as needed
        // These would also likely emit events like @comment-liked, @comment-deleted etc.
    },
  };
  </script>
  
  <style scoped>
  /* Add specific styles for CommentItem */
  .comment-item {
      margin-top: 1rem; /* Space between comments/replies */
      /* Margin left is controlled by the inline style based on depth */
  }
  
  .comment-item .bg-gray-50 {
      /* Ensure this matches the comment background in ReviewPage */
  }
  
  /* Ensure textarea allows vertical resizing */
  textarea {
      resize: vertical;
  }
  
  /* Ensure pre-line works for comment content */
  .whitespace-pre-line {
    white-space: pre-line;
  }
  </style>