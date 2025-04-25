<!-- CommentItem.vue -->
<template>
  <div class="comment-item" :style="{ marginLeft: depth * 25 + 'px' }"> <!-- Adjust indentation -->
    <div class="flex items-start space-x-4 p-4 bg-gray-50 rounded-lg border border-gray-200">
      <!-- Comment Avatar -->
      <!-- NOTE: Placeholder. Replace with actual avatar fetching based on comment.authorId -->
      <div class="w-10 h-10 rounded-full bg-blue-300 flex items-center justify-center text-white font-bold text-sm shrink-0 overflow-hidden">
          <!-- Basic placeholder using initials or a static image -->
           <img v-if="getAuthorAvatarUrl(comment.authorId)" :src="getAuthorAvatarUrl(comment.authorAvatar)" :alt="comment.authorAvatar" class="w-full h-full object-cover"/>
           <span v-else>{{ getAuthorInitials(comment.authorId) }}</span>
      </div>

      <div class="flex-1">
        <div class="flex items-center justify-between">
          <!-- Username (Placeholder/Author Fetching needed) -->
          <!-- NOTE: Replace with fetched username based on comment.authorId -->
          <span class="font-semibold text-gray-800">{{ getAuthorUsername(comment.authorName) || comment.authorName || 'Loading User...' }}</span>
          <!-- Timestamp and Edited Status -->
          <span class="text-gray-500 text-sm">
              {{ formatedDate(comment.created) }}
              <span v-if="comment.isEdited" class="italic text-gray-500 text-xs">(Đã sửa)</span>
          </span>
        </div>
        <!-- Comment Content -->
        <p class="text-gray-700 mt-2">
          {{ comment.content }}
        </p>

        <!-- Actions (Like, Reply) -->
        <div class="flex items-center space-x-4 mt-4 text-sm text-gray-600">
            <button class="flex items-center space-x-1 hover:text-blue-500 transition">
                <i class="w-4 h-4 mr-1 fa-regular fa-thumbs-up"></i>
                <span>{{ comment.likesCount || 0 }} Thích</span>
            </button>
            <button class="flex items-center space-x-1 hover:text-blue-500 transition" @click="toggleReplyInput">
                <i class="w-4 h-4 mr-1 fa-regular fa-comment"></i>
                <span>Trả lời</span>
            </button>
             <!-- Optional: Add Edit/Delete buttons here, visible only if authorId matches logged-in user -->
             <!-- <template v-if="isLoggedIn && user?.accountId === comment.authorId">
                 <button class="flex items-center space-x-1 text-gray-600 hover:text-yellow-600 transition">
                     <i class="w-4 h-4 mr-1 fa-regular fa-pen-to-square"></i>
                     <span>Sửa</span>
                 </button>
                 <button class="flex items-center space-x-1 text-gray-600 hover:text-red-600 transition">
                      <i class="w-4 h-4 mr-1 fa-regular fa-trash-can"></i>
                     <span>Xóa</span>
                 </button>
             </template> -->
        </div>

        <!-- Reply Input Area (conditionally shown) -->
        <div v-if="isReplying" class="mt-4 p-3 bg-white rounded-lg shadow-inner">
             <!-- Add a user avatar/placeholder here for the reply input user -->
             <div class="flex items-start space-x-3 mb-3">
                  <div class="w-8 h-8 rounded-full bg-green-300 flex items-center justify-center text-white font-bold text-xs shrink-0 overflow-hidden">
                      <!-- Placeholder for the user posting the reply -->
                      <img v-if="getUserAvatarUrl()" :src="getUserAvatarUrl()" alt="Your Avatar" class="w-full h-full object-cover"/>
                      <span v-else>{{ getUserInitials() }}</span>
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


        <!-- Recursive rendering of replies -->
        <!-- Ensure replies array exists and is not empty before rendering -->
        <div v-if="comment.replies && comment.replies.length > 0" class="mt-4 space-y-4">
          <CommentItem
            v-for="reply in comment.replies"
            :key="reply.commentId"
            :comment="reply"
            :depth="depth + 1"
            :formatedDate="formatedDate"
            @show-toast="$emit('show-toast', $event)" 
          />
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
    // Optional: If you fetch author details in the parent, pass them down like this
    // authorMap: {
    //     type: Object,
    //     default: () => ({})
    // }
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

       // Optional: Helper to get author username from map if available
       getAuthorUsername() {
            return (authorId) => {
                // if (this.authorMap[authorId] && this.authorMap[authorId].username) {
                //     return this.authorMap[authorId].username;
                // }
                return null; // Or return a default like 'Unknown'
            };
       },
        // Optional: Helper to get author avatar URL from map if available
       getAuthorAvatarUrl() {
            return (authorId) => {
                // if (this.authorMap[authorId] && this.authorMap[authorId].avatarUrl) {
                //     return this.authorMap[authorId].avatarUrl;
                // }
                return null; // Or a default avatar path
            };
       },
        // Helper to get logged-in user's avatar URL (for the reply input)
       getUserAvatarUrl() {
            return () => {
                // if (this.user && this.user.avatarUrl) { // Assuming user object has avatarUrl
                //     return this.user.avatarUrl;
                // }
                return null; // Default avatar for logged-in user
            };
       },
        // Helper to get logged-in user's initials (for the reply input placeholder)
       getUserInitials() {
            return () => {
                // if (this.user && this.user.username) { // Assuming user object has username
                //     return this.user.username.substring(0, 2).toUpperCase();
                // }
                if (this.user && this.user.accountId) { // Using accountId as fallback
                     return this.user.accountId.substring(0, 2).toUpperCase();
                }
                return '??'; // Default if no user data
            };
       }
   },
  methods: {
      // Helper to get initials from authorId (for the comment's avatar placeholder)
       getAuthorInitials(authorId) {
            if (!authorId) return '??';
            // if (this.authorMap[authorId] && this.authorMap[authorId].username) {
            //      return this.authorMap[authorId].username.substring(0, 2).toUpperCase();
            // }
            return authorId.substring(0, 2).toUpperCase(); // Using accountId as fallback
       },

      toggleReplyInput() {
          // Check if user is logged in before showing reply form
          if (!this.isLoggedIn) {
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
                  targetId: this.comment.targetId, // Reply belongs to the same target as the parent comment
                  targetType: this.comment.targetType, // Same target type as the parent comment
                  parentCommentId: this.comment.commentId, // The ID of THIS comment is the parent ID for the reply
              };

              console.log("Attempting to post reply with payload:", replyPayload);

              const response = await createComment(replyPayload); // Use your existing createComment service

              console.log("Reply submission response:", response);

              if (response && response.status === 201 && response.payload) {
                  const newReply = response.payload;

                  // Ensure necessary properties exist, add defaults if needed (frontend prediction)
                  if (typeof newReply.likesCount === 'undefined') newReply.likesCount = 0;
                  if (!newReply.created) newReply.created = new Date().toISOString(); // Fallback timestamp
                  if (!Array.isArray(newReply.replies)) newReply.replies = []; // Ensure it's an array for future replies to THIS reply

                  // Add the newly created reply to the parent comment's replies array IN THE FRONTEND STATE
                  // This makes the UI update immediately
                  // Use $set if 'replies' might not be initially reactive on the comment object
                   if (!Array.isArray(this.comment.replies)) {
                       // Vue 2 reactivity workaround if replies wasn't initially present or reactive
                       this.$set(this.comment, 'replies', []);
                   }
                  this.comment.replies.push(newReply);
                   console.log("Added new reply to parent comment.replies array:", this.comment.replies);


                  this.replyText = ''; // Clear the input field
                  this.isReplying = false; // Hide the reply input
                  this.$emit('show-toast', 'Trả lời đã được gửi!', 'success');

                   // Note: The total comment count on the novel needs to be updated in the parent (ReviewPage).
                   // You could emit another event here like @reply-posted to notify the parent.
                   // Or, the parent could re-fetch the comment tree after *any* post,
                   // but that's less efficient. Emitting is better for immediate count update.

              } else {
                  // Handle API error response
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
   // Optional: Watch for changes in user/isLoggedIn if you need to dynamically enable/disable
   // reply input without clicking the button first. Current logic checks on click.
};
</script>

<style scoped>
/* Add specific styles for CommentItem */
.comment-item {
    margin-top: 1rem; /* Space between comments/replies */
    /* Margin left is controlled by the inline style based on depth */
    /* Add a visual indicator for nested comments if desired */
    /* border-left: 2px solid #e0e0e0; */
    /* padding-left: 15px; */ /* Space inside the optional border */
}

/* Adjust the padding left for depth 0 comments if using the border */
/* .comment-item:first-child { border-left: none; padding-left: 0; } */

textarea {
    resize: vertical; /* Allow vertical resizing */
}
</style>