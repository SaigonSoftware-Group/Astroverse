<script>
// Import necessary services
import { getNovelById, getGenreById } from '../../services/contentService';
import { getLikedNovel, likeNovel, unlikeNovel } from '../../services/accountService';
// Import the new comment service function
import { getCommentTreeByTarget, createComment } from '../../services/contentService';

// Import components
import PagePagination from "../../components/PagePagination.vue";
import PaymentModal from '../../components/PaymentModal.vue';
// Import the new recursive comment item component
import CommentItem from "../../components/CommentItem.vue"; // <-- Import CommentItem

// Import Mixins
import DateFormatMixin from '../../mixins/DateFormatMixin';
import ChapterMixin from '../../mixins/ChapterMixin';
import PaginationMixin from '../../mixins/PaginationMixin';
import NovelMixin from '../../mixins/NovelMixin';
import ScrollToTop from '../../mixins/Behavior/ScrollToTop';
import { mapGetters } from 'vuex';

export default {
    mixins: [DateFormatMixin, NovelMixin, ChapterMixin, PaginationMixin, ScrollToTop],
    components: {
        PagePagination,
        PaymentModal,
        CommentItem, // <-- Register CommentItem
    },
    props: {
        novelId: {
            type: String,
            required: true
        }
    },

    data() {
        return {
            novel: {},
            genres: [],
            selectedFilter: "all",
            isPaymentModalOpen: false,
            userBalance: 1000, // This should ideally come from user data or Vuex
            chapterPrice: 100, // Use the actual price from your backend/chapter data
            isPaying: false,
            toast: {
                type: '', // success | error
                message: ''
            },
            isLiked: false, // Track if novel is liked
            isLiking: false, // Track if like operation is in progress
            likedNovels: [], // Store user's liked novels

            commentsData: [], // This will store the fetched comment tree
            isLoadingComments: false, // Add state for loading comments

            newCommentText: '', // <-- Data property for the comment input
            isSubmittingComment: false, // <-- State to track comment submission

            topRecommend: [
                // Your static recommended images (replace with actual data fetching later)
                { image: new URL("../../assets/images/ranking/top1.png", import.meta.url).href },
                { image: new URL("../../assets/images/ranking/top2.png", import.meta.url).href },
                { image: new URL("../../assets/images/ranking/top3s.png", import.meta.url).href },
                { image: new URL("../../assets/images/ranking/top4.png", import.meta.url).href },
                { image: new URL("../../assets/images/ranking/top5.png", import.meta.url).href },
                { image: new URL("../../assets/images/ranking/top6.png", import.meta.url).href },
                { image: new URL("../../assets/images/ranking/top7.png", import.meta.url).href },
                { image: new URL("../../assets/images/ranking/top8.png", import.meta.url).href },
                { image: new URL("../../assets/images/ranking/top9.png", import.meta.url).href },
            ],
            // Add state for loading comments
            isLoadingComments: false,
        };
    },

    computed: {
        ...mapGetters(['isLoggedIn', 'user']), // Lấy getter từ Vuex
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
        filteredChapters() {
            // Apply filter to the chapters fetched via ChapterMixin
            // Make sure chapters array is available from ChapterMixin
            const chaptersToFilter = [...this.chapters]; // Create a copy to avoid mutating original array
            switch (this.selectedFilter) {
                case "newest":
                    return chaptersToFilter.sort((a, b) => new Date(b.updated) - new Date(a.updated));
                case "oldest":
                    return chaptersToFilter.sort((a, b) => new Date(a.updated) - new Date(b.updated));
                case "most-viewed":
                    // Assuming chapters have a 'views' property
                    return chaptersToFilter.sort((a, b) => b.views - a.views);
                case "all":
                    // Assuming chapters have a 'chapterNumber' property
                    return chaptersToFilter.sort((a, b) => a.chapterNumber - b.chapterNumber);
                default:
                    return chaptersToFilter; // Default to 'all' sort or original order
            }
        },

        toastClass() {
            return {
                'bg-green-500 text-white': this.toast.type === 'success',
                'bg-red-500 text-white': this.toast.type === 'error'
            }
        }
    },

    methods: {
        async fetchUserLikedNovels() {
            console.log("Fetching user liked novels...");
            if (!this.isLoggedIn || !this.user || !this.user.accountId) {
                console.log("User not logged in, can't fetch liked novels");
                // If user logs out, reset liked status
                this.isLiked = false;
                this.likedNovels = [];
                return;
            }
            try {
                const response = await getLikedNovel(this.user.accountId, 0, 999);
                console.log("User liked novels response:", response);
                if (response && response.payload && response.payload.content) {
                    this.likedNovels = response.payload.content;

                    // Check if current novel is in liked novels
                    this.isLiked = this.likedNovels.some(item => item.novelId === this.novelId);
                    console.log(`Current novel ${this.novelId} is liked: ${this.isLiked}`);
                } else {
                    // Handle cases where payload or content is missing but status is OK
                    this.likedNovels = [];
                    this.isLiked = false;
                }
            } catch (error) {
                console.error("Error fetching liked novels:", error);
                this.likedNovels = [];
                this.isLiked = false; // Assume not liked on error
            }
        },

        async handleLikeNovel() {
            // Check if user is logged in
            if (!this.isLoggedIn) {
                this.showToast('Bạn cần đăng nhập để theo dõi truyện này.', 'error');
                return;
            }

            // Prevent multiple clicks
            if (this.isLiking) return;

            this.isLiking = true;

            try {
                const accountId = this.user.accountId;
                const novelId = this.novelId;
                let response;

                if (this.isLiked) {
                    // If already liked, call unlikeNovel
                    console.log(`Unliking novel ${novelId} for account ${accountId}`);
                    response = await unlikeNovel(accountId, novelId);
                    console.log('Unlike novel response:', response);
                } else {
                    // If not liked, call likeNovel
                    console.log(`Liking novel ${novelId} for account ${accountId}`);
                    response = await likeNovel(accountId, novelId);
                    console.log('Like novel response:', response);
                }

                if (response && response.status === 200) {
                    // Toggle the like status
                    this.isLiked = !this.isLiked;

                    // Update UI with toast message
                    const message = this.isLiked
                        ? 'Đã thêm truyện vào danh sách theo dõi!'
                        : 'Đã bỏ theo dõi truyện!';
                    this.showToast(message, 'success');
                    // Optionally re-fetch liked novels to update the list,
                    // but simply toggling isLiked is often sufficient for UI responsiveness.
                    // this.fetchUserLikedNovels();
                } else {
                    // Handle specific error codes if your API provides them
                    const errorMessage = response?.message || 'Không thể thực hiện. Vui lòng thử lại.';
                    this.showToast(errorMessage, 'error');
                }
            } catch (error) {
                console.error('Like/Unlike novel error:', error);
                const action = this.isLiked ? 'bỏ theo dõi' : 'theo dõi';
                this.showToast(`Không thể ${action} truyện lúc này.`, 'error');
            } finally {
                this.isLiking = false;
            }
        },

        applyFilter() {
            console.log(`Đã chọn bộ lọc: ${this.selectedFilter}`);
            // The computed property `filteredChapters` will update automatically
            // We might need to re-apply pagination after sorting
            // Reset pagination to first page if filter changes significantly
            this.pagination.chapterList.currentPage = 1;
            // The paginatedList computed property should now use filteredChapters
        },

        // The removeVietnameseTones is useful for URL slug generation, keep it.
        removeVietnameseTones(str) {
            return str
                .normalize("NFD") // Tách các ký tự có dấu thành ký tự cơ bản và dấu
                .replace(/[\u0300-\u036f]/g, "") // Loại bỏ các dấu
                .replace(/đ/g, "d") // Thay thế chữ "đ" thường thành "d"
                .replace(/Đ/g, "D") // Thay thế chữ "Đ" hoa thành "D"
                .replace(/[^a-zA-Z0-9\s-]/g, "") // Loại bỏ các ký tự đặc biệt (keep space and hyphen)
                .replace(/\s+/g, "-") // Thay khoảng trắng bằng dấu gạch ngang
                .toLowerCase(); // Chuyển tất cả thành chữ thường
        },

        goToChapter(chapterNumber, chapterId) {
            // Ensure novel and chapters are loaded before attempting to navigate
            if (!this.novel || !this.chapters || this.chapters.length === 0) {
                console.warn("Cannot navigate to chapter: Novel or chapters not loaded.");
                // Optionally show a toast or message to the user
                return;
            }
            // Ensure chapterId is valid (might check if it exists in this.chapters)
            const chapter = this.chapters.find(c => c.chapterId === chapterId);
            if (!chapter) {
                console.error(`Chapter with ID ${chapterId} not found.`);
                this.showToast('Không tìm thấy chương này.', 'error'); // Inform user
                return;
            }


            // Determine if chapter is premium and user is not premium
            if (chapter.premium && !this.user?.isPremium) {
                this.requirePayment(); // Open payment modal
                return; // Stop navigation
            }

            // Proceed with navigation if not premium or user is premium
            const novelTitleSlug = this.removeVietnameseTones(this.novel.title);

            // Store chapters in Vuex or pass them, depending on your state management strategy
            // Passing the whole chapters array might be large, storing relevant info is better.
            // Your current approach updates Vuex, which is good.
            this.$store.dispatch("updateChapters", this.chapters);

            this.$router.push({
                name: "ReadingPage",
                params: {
                    novelTitle: novelTitleSlug, // Use the slug for friendly URLs
                    chapterNumber: chapterNumber,
                    chapterId: chapterId
                }
            });
        },

        scrollToComment() {
            const commentSection = this.$refs.commentSection;
            const commentInput = this.$refs.commentInput;

            if (commentSection) {
                // Using scrollIntoViewOptions for smooth scroll and alignment
                commentSection.scrollIntoView({ behavior: "smooth", block: "start" });
            }

            // Use nextTick to ensure input is visible after scroll before focusing
            this.$nextTick(() => {
                if (commentInput) {
                    commentInput.focus();
                }
            });
        },


        async fetchGenreById() {
            try {
                if (!this.novel || !this.novel.genreList || this.novel.genreList.length === 0) {
                    console.log("No genre IDs found for novel.");
                    this.genres = []; // Ensure genres is empty if none found
                    return;
                }

                console.log("Fetching genres for IDs:", this.novel.genreList);
                const promises = this.novel.genreList.map(id => getGenreById(id).catch(e => {
                    console.error(`Error fetching genre ${id}:`, e);
                    return null; // Return null or undefined for failed fetches
                }));
                const responses = await Promise.all(promises);

                // Filter out failed responses and map to names
                this.genres = responses
                    .filter(response => response && response.payload && response.payload.name)
                    .map(response => response.payload.name);

                console.log("Fetched genres:", this.genres);

            } catch (error) {
                console.error("Get genre failed:", error);
                this.genres = []; // Reset genres on error
            }
        },

        async fetchNovelById() {
            try {
                if (!this.novelId) {
                    console.log("No novelId provided.");
                    this.novel = {}; // Reset novel
                    return;
                }

                console.log("Fetching novel by ID:", this.novelId);
                const res = await getNovelById(this.novelId);
                console.log("Novel fetch response:", res.payload);
                this.novel = res.payload || {}; // Set to empty object if payload is null/undefined

            } catch (error) {
                console.error("Get novel failed:", error);
                this.novel = {}; // Reset novel on error
            }
        },

        // This method seems unused based on the template (no author name displayed besides placeholder)
        // Keep or remove based on actual requirements. If author needs to be displayed,
        // you'll need an API call like `getAuthorById` and import it.
        // async fetchAuthorOfNovel() {
        //     try {
        //         if (!this.novel || !this.novel.authorId) {
        //             console.log("No author ID found for novel.");
        //             // Handle case where authorId is missing
        //             this.author = "Unknown Author";
        //             return;
        //         }

        //         // Make sure getAuthorById service is imported
        //         const res = await getAuthorById(this.novel.authorId);
        //         this.author = res.payload.name; // Assuming payload has a 'name' property

        //     } catch (error) {
        //         console.error("Get author failed:", error);
        //         this.author = "Unknown Author"; // Set placeholder on error
        //     }
        // },

        async fetchComments() {
            if (!this.novelId) {
                console.log("Cannot fetch comments without novelId.");
                this.commentsData = [];
                return;
            }
            console.log("Fetching comments for novel ID:", this.novelId);
            this.isLoadingComments = true;
            this.commentsData = []; // Clear previous comments

            try {
                console.log(`Fetching comments for novel ID: ${this.novelId}`);
                // Call the new API function to get the whole tree
                const response = await getCommentTreeByTarget(this.novelId, 'novel'); // Use uppercase 'NOVEL' to match backend
                console.log("Comment tree response:", response);

                if (response && response.payload) {
                    // NOTE: The payload should be an array of root CommentEntity objects,
                    // where each object might have a 'replies' array containing nested CommentEntity objects.
                    // Your backend response structure needs to match the expected recursive structure.
                    // If the backend returns a flat list, the recursive display won't work correctly.
                    // Assuming the backend endpoint /target/{targetId}/type/{targetType}/tree
                    // correctly returns the tree structure.
                    this.commentsData = response.payload;

                    // Optional: Fetch user details for all unique authorIds in the tree
                    // This is needed if you want to display usernames/avatars in CommentItem.
                    // Collect all unique authorIds:
                    // const uniqueAuthorIds = new Set();
                    // function collectAuthorIds(comments) {
                    //     if (!comments) return;
                    //     comments.forEach(comment => {
                    //         uniqueAuthorIds.add(comment.authorId);
                    //         collectAuthorIds(comment.replies);
                    //     });
                    // }
                    // collectAuthorIds(this.commentsData);
                    // Then fetch user details for these IDs and store them in a map/object
                    // this.authorMap = await fetchAuthorDetails(Array.from(uniqueAuthorIds)); // You need to implement fetchAuthorDetails service/api
                } else {
                    this.commentsData = [];
                }

            } catch (error) {
                console.error("Error fetching comment tree:", error);
                this.commentsData = [];
                this.showToast('Không thể tải bình luận.', 'error'); // Show error toast
            } finally {
                this.isLoadingComments = false;
            }
        },

        async postComment() {
            // 1. Check if user is logged in
            if (!this.isLoggedIn || !this.user || !this.user.accountId) {
                this.showToast('Bạn cần đăng nhập để bình luận.', 'error');
                return;
            }

            // 2. Check if comment text is empty or just whitespace
            const trimmedCommentText = this.newCommentText.trim();
            if (!trimmedCommentText) {
                this.showToast('Bình luận không được để trống.', 'error');
                return;
            }

            // 3. Prevent multiple submissions
            if (this.isSubmittingComment) {
                return;
            }

            this.isSubmittingComment = true;

            try {
                // Payload for a TOP-LEVEL comment (no parentCommentId)
                const commentDataPayload = {
                    content: trimmedCommentText,
                    status: 'active', // Default status
                    authorId: this.user.accountId, // Use logged-in user ID
                    targetId: this.novelId,
                    targetType: 'NOVEL', // Use uppercase 'NOVEL'
                    parentCommentId: null, // Top-level comment has no parent
                };

                console.log("Attempting to post top-level comment:", commentDataPayload);

                const response = await createComment(commentDataPayload); // Use your existing createComment service

                console.log("Top-level Comment post response:", response);

                if (response && response.status === 201 && response.payload) {
                    const newComment = response.payload;

                    // Ensure necessary properties exist, add defaults if needed
                    if (typeof newComment.likesCount === 'undefined') newComment.likesCount = 0;
                    if (!newComment.created) newComment.created = new Date().toISOString(); // Fallback timestamp
                    if (!Array.isArray(newComment.replies)) newComment.replies = []; // Ensure it's an array for recursion

                    // Add the new top-level comment to the beginning of the commentsData array
                    this.commentsData.unshift(newComment);
                    console.log("commentsData after unshift (new top-level comment):", this.commentsData);

                    this.showToast('Bình luận của bạn đã được gửi!', 'success');
                    this.newCommentText = ''; // Clear the input field

                    // Increment the total comment count on the novel object
                    if (this.novel && typeof this.novel.totalComments === 'number') {
                        this.novel.totalComments++;
                    }

                } else {
                    // Handle API error response
                    const errorMessage = response?.message || 'Không thể gửi bình luận. Vui lòng thử lại.';
                    this.showToast(errorMessage, 'error');
                }

            } catch (error) {
                console.error("Error posting top-level comment:", error);
                this.showToast('Đã xảy ra lỗi khi gửi bình luận.', 'error');
            } finally {
                this.isSubmittingComment = false;
            }
        },
        goToReviewPage(novelId) {
            // This method name is misleading, it seems to navigate to the *detail* page itself.
            // If it's meant to navigate to a separate 'review' page specifically for reviews,
            // the route name 'ReviewPage' might be confusing. Assuming it refreshes the current page or section.
            // If it should go to a *different* page for reviews/comments, adjust route name.
            console.log("Refreshing/Scrolling to Review section for novel:", novelId);
            // Since this component IS the novel detail/review page, perhaps this button
            // should just scroll to the comment section?
            this.scrollToComment(); // Better action for a button on the same page
            // If it was meant to navigate to a *different* URL for reviews, uncomment below:
            // this.$router.push({ name: "ReviewPage", params: { novelId } });
            // this.scrollToTop(); // If navigating, scroll to top is good
        },

        // Recommended novels methods from NovelMixin should be used here
        // fetchRecommendedNovelsWithLimit, fetchRecommendedNovelsWithCondition are expected from NovelMixin

        fetchRecommendedNovels(isLoggedIn) {
            // Ensure NovelMixin is correctly providing these methods and the recommendedNovels data property
            if (!this.fetchRecommendedNovelsWithLimit || !this.fetchRecommendedNovelsWithCondition) {
                console.error("NovelMixin methods are not available.");
                return;
            }

            if (!isLoggedIn) {
                console.log("User is not logged in. Fetching recommended novels for guest.");
                this.fetchRecommendedNovelsWithLimit(9); // Assuming this method exists in NovelMixin
            } else {
                console.log("User is logged in. Fetching recommended novels for logged-in user.");
                console.log("User is:", this.user);
                // Assuming this method exists in NovelMixin and handles the API call
                this.fetchRecommendedNovelsWithCondition(this.user.accountId, this.novel.title, 9);
            }
        },

        requirePayment() {
            // Check if user is logged in before opening payment modal
            if (!this.isLoggedIn) {
                this.showToast('Bạn cần đăng nhập để đọc chương này.', 'error');
                // Optionally redirect to login
                // this.$router.push({ name: 'Login' });
                return;
            }
            // Ensure user has enough balance state is accurate (e.g., from Vuex)
            if (this.userBalance < this.chapterPrice) {
                this.showToast('Không đủ số dư để thanh toán. Vui lòng nạp thêm.', 'error');
                // Open modal anyway so they see the topup option
            }
            this.isPaymentModalOpen = true;
        },

        handlePay() {
            if (this.isPaying) return;

            // Re-check balance before processing payment
            if (this.userBalance < this.chapterPrice) {
                this.showToast('Không đủ số dư để thanh toán.', 'error');
                return;
            }

            this.isPaying = true;

            // *** IMPORTANT ***
            // This is a client-side simulation. Real payment logic needs to interact
            // with your backend API to deduct balance, mark chapter as purchased for the user, etc.
            // Replace this setTimeout with an actual API call.

            console.log(`Attempting to pay ${this.chapterPrice} for a chapter.`);

            // Simulate API call delay
            setTimeout(() => {
                // Simulate successful payment effects (replace with backend response handling)
                this.userBalance -= this.chapterPrice; // Client-side update (should come from backend)
                this.isPaying = false;
                this.isPaymentModalOpen = false;
                this.showToast('Thanh toán thành công! Chương đã được mở khóa.', 'success');

                // In a real app, after successful backend payment confirmation:
                // 1. Update user's balance state (e.g., in Vuex).
                // 2. Mark the specific chapter as purchased for the user (this state needs to be tracked,
                //    likely in the backend and reflected in your `chapters` data when fetched).
                // 3. If the chapter is now "unlocked" in the fetched `chapters` data, the UI will automatically
                //    allow `goToChapter` navigation due to the logic in the template/goToChapter method.
                // 4. Consider refetching chapter list or updating the specific chapter object if its state needs to change.

            }, 1500); // Simulate API call delay
        },

        redirectToTopup() {
            this.isPaymentModalOpen = false;
            this.showToast('Chuyển đến trang nạp tiền...', 'success');
            // Simulate redirect
            setTimeout(() => {
                // Replace with actual router push
                // this.$router.push({ name: 'TopupPage' });
                console.log("Redirecting to /nap-tien (simulated)");
                // window.location.href = '/nap-tien'; // Avoid full page reload with Vue Router
            }, 1000);
        },

        showToast(message, type = 'success') {
            this.toast.message = message;
            this.toast.type = type;

            // Clear previous timeout if it exists
            if (this._toastTimeout) {
                clearTimeout(this._toastTimeout);
            }

            this._toastTimeout = setTimeout(() => {
                this.toast.message = '';
                this.toast.type = '';
                this._toastTimeout = null; // Clear reference
            }, 3000);
        }

    },

    watch: {
        '$route.params.novelId': {
            immediate: true, // Run handler on component mount
            async handler(newNovelId, oldNovelId) {
                if (newNovelId !== oldNovelId) {
                    console.log(`Novel ID changed from ${oldNovelId} to ${newNovelId}. Re-fetching data.`);
                    // Reset data relevant to the old novel before fetching new
                    this.novel = {};
                    this.genres = [];
                    this.chapters = []; // Assuming chapters is from ChapterMixin
                    this.commentsData = []; // Clear old comments
                    this.isLiked = false; // Reset like status
                    this.newCommentText = ''; // Clear comment input


                    await this.fetchNovelById(); // Fetches novel details
                    this.fetchGenreById(); // Fetches genres based on novel data
                    // Ensure novel.chapterList is available before fetching chapters
                    if (this.novel && this.novel.chapterList) {
                        await this.fetchChapterById(this.novel.chapterList); // Fetches chapter details
                        this.applyFilter(); // Apply default filter after chapters are fetched
                    } else {
                        console.warn("No chapter list found for novel, cannot fetch chapters.");
                        this.chapters = []; // Ensure chapters array is empty
                    }

                    // Fetch comments for the new novel ID (gets the tree structure)
                    await this.fetchComments();

                    // Fetch liked status for the new novel ID if user is logged in
                    if (this.isLoggedIn) {
                        await this.fetchUserLikedNovels();
                    } else {
                        this.isLiked = false;
                        this.likedNovels = [];
                    }

                    // Fetch recommended novels for the new novel
                    this.fetchRecommendedNovels(this.isLoggedIn);

                    this.scrollToTop(); // Scroll to top on novel change
                } else {
                    console.log("Novel ID is the same, skipping re-fetch in watcher.");
                    // If the component was already mounted for the same novelId,
                    // but login state changed, ensure user-specific data is refreshed.
                    if (this.isLoggedIn && this.user?.accountId && (oldValue === null || oldValue === undefined || oldValue.accountId !== newValue.accountId)) {
                        this.fetchUserLikedNovels(); // Ensure liked status is correct
                    }
                    // Ensure comments are loaded if they weren't (e.g. initial mount state)
                    if (this.commentsData.length === 0 && !this.isLoadingComments) {
                        this.fetchComments();
                    }
                    // Ensure recommended novels are based on current login state
                    this.fetchRecommendedNovels(this.isLoggedIn);
                }
            }
        },
        // Watch for changes in login status to potentially update liked status and comments
        isLoggedIn(newValue, oldValue) {
            if (newValue !== oldValue) {
                console.log("Login status changed. Refetching user specific data and comments.");
                // Refetch user-specific data (liked novels)
                this.fetchUserLikedNovels();
                // Refetch comments - important if comment visibility/features depend on login (though often they don't)
                // More importantly, CommentItem needs to know login status to show reply input etc.
                // No need to refetch commentsData tree unless filtering changes based on login.
                // But CommentItem components need the reactive `isLoggedIn` state.
                // The mapGetters in CommentItem handles this reactive update.
                // Re-fetch recommended novels as they might be personalized
                this.fetchRecommendedNovels(newValue);
            }
        },
        // Watch for user data changing (e.g., after login/logout)
        user(newValue, oldValue) {
            if (newValue?.accountId !== oldValue?.accountId) {
                console.log("User data changed. Refetching user specific data.");
                if (newValue?.accountId) { // User logged in
                    this.fetchUserLikedNovels();
                } else { // User logged out
                    this.isLiked = false;
                    this.likedNovels = [];
                }
            }
        }
    },

    async mounted() {
        // Initial fetches are handled by the immediate watcher on novelId
        // Ensure ChapterMixin provides the 'chapters' data property and 'fetchChapterById' method.
        // Ensure NovelMixin provides 'recommendedNovels' data property and recommended fetch methods.

        // The watcher with `immediate: true` handles the initial data load.
        // You might still want explicit calls here if the watcher didn't run
        // (e.g., if component is reused without route params changing, though less likely with novelId prop).
        // For robustness, ensure core data is attempted to be fetched here if not handled by watcher.
        // Let's rely on the watcher's immediate execution for initial load based on novelId prop.

        console.log("ReviewPage mounted. Initial data fetch triggered by novelId watcher.");

        // Ensure user-specific data loads if already logged in on mount
        if (this.isLoggedIn && this.user?.accountId) {
            await this.fetchUserLikedNovels();
        }

        // Ensure recommended novels load based on initial login state
        this.fetchRecommendedNovels(this.isLoggedIn);

        // Note: Initial fetch for novel, genres, chapters, comments should happen
        // via the watcher's immediate handler when the novelId prop is available.
        // If novelId might be initially empty and set later, adjust logic accordingly.
    },

    // Optional: Add beforeDestroy to clear timeouts or intervals if any
    beforeDestroy() {
        if (this._toastTimeout) {
            clearTimeout(this._toastTimeout);
            this._toastTimeout = null;
        }
        // Clear any other timers/listeners
    }
};
</script>

<template>
    <div class="background-img text-gray-800 px-16 max-md:px-0 py-10 min-h-screen border-b-4">
        <!-- Toast -->
        <div v-if="toast.message" :class="toastClass"
            class="fixed bottom-4 right-4 px-4 py-2 rounded shadow-md z-[1050]">
            {{ toast.message }}
        </div>

        <!-- Header Section -->
        <div
            class="mt-16 flex flex-row max-md:flex-col w-full h-full items-start pt-4 p-8 max-md:p-2 bg-white rounded-lg shadow-lg">
            <!-- Mobile Title -->
            <div class="flex-1 mx-auto text-center md:hidden">
                <h1 class="text-3xl title-mobile-scale font-bold text-blue-600">{{ novel.title }}</h1>
                <!-- Assuming novel.updated is available for mobile -->
                <h2 class="italic update-mobile-scale text-black">[Cập nhật lúc: {{ formatedDate(novel.updated) }}]</h2>
            </div>

            <div class="flex-1 lg:flex flex-row pt-2">
                <div class="flex max-sm:flex-col flex-row">
                    <!-- novel Cover -->
                    <div class="avar-width-custom avar-mobile-scale mr-3 rounded-lg">
                        <!-- Use v-if or a placeholder if novel.coverArt might be null -->
                        <img :src="novel.coverArt || 'placeholder-cover.jpg'" :alt="novel.title + ' Cover'"
                            class="rounded-xl shadow-md transition-transform hover:scale-105 fixed-size" />
                    </div>

                    <!-- novel Information -->
                    <div class="w-full max-w-xl flex flex-col mx-auto">
                        <!-- Added max-w-xl for better control on larger screens -->
                        <div class="ml-3 max-md:hidden">
                            <h1 class="text-3xl title-mobile-scale font-bold text-blue-600">{{ novel.title }}</h1>
                            <h2 class="italic update-mobile-scale text-black">[Cập nhật lúc: {{
                                formatedDate(novel.updated) }}]</h2>
                        </div>
                        <div class="w-full ml-3">
                            <div class="">
                                <h2 class="text-lg font-semibold text-blue-600">Thông Tin</h2>
                                <p class="my-2"><strong class="text-gray-800">Tên khác: </strong>{{ novel.altTitle ||
                                    'N/A' }}</p>
                                <!-- NOTE: Author name display requires fetching author details -->
                                <p class="my-2"><strong class="text-gray-800">Tác giả: </strong>{{ novel.authorName ||
                                    'Unknown Author' }}</p>
                                <p class="my-2"><strong class="text-gray-800">Trạng thái: </strong>{{ novel.status ||
                                    'Loading...' }}</p>
                            </div>
                        </div>
                        <p class="block mx-3 text-gray-600 leading-relaxed">{{ novel.description ||
                            'Loadingdescription...' }}</p>

                        <!-- Tags -->
                        <div class="flex flex-wrap text-sm mx-2 my-2">
                            <span v-if="genres.length === 0" class="px-2 py-1 bg-gray-200 rounded-full mr-1 mb-1">
                                <i class="fas fa-tag pr-1"></i>
                                <span>Loading Genres...</span>
                            </span>
                            <span v-for="genre in genres" :key="genre"
                                class="px-2 py-1 bg-gray-200 rounded-full mr-1 mb-1">
                                <i class="fas fa-tag pr-1"></i>
                                <span>{{ genre }}</span>
                            </span>
                        </div>
                    </div>
                </div>

                <!-- Control Center -->
                <div class="max-w-96 min-w-80 max-lg:mt-4 flex flex-col items-center gap-4 max-lg:mx-auto lg:ml-auto">
                    <!-- Main Content Container -->
                    <div class="w-4/5 gap-4 bg-gray-50 py-4 px-3 rounded-lg shadow-md text-black sm:max-w-md">
                        <!-- Stats Section -->
                        <div class="flex gap-4 justify-center">
                            <!-- Stat Item -->
                            <div
                                class="w-14 flex flex-col h-16 shadow-inner items-center justify-center p-4 stat-bg rounded-md">
                                <i class="fas fa-star text-xl"></i>
                                <span class="mt-1 text-sm">{{ novel.totalRating || 0 }} </span>
                            </div>
                            <!-- Stat Item -->
                            <div
                                class="flex flex-col w-40 h-16 shadow-inner items-center justify-center p-4 stat-bg rounded-md">
                                <i class="fas fa-eye text-xl"></i>
                                <span class="mt-1 text-sm">{{ novel.totalViews || 0 }}</span>
                            </div>
                            <!-- Stat Item -->
                            <div
                                class="w-14 flex flex-col h-16 shadow-inner items-center justify-center p-4 stat-bg rounded-md">
                                <i class="fas fa-comment text-xl mb-1"></i>
                                <span class="mt-1 text-sm">{{ novel.totalComments || 0 }}</span>
                            </div>
                        </div>

                        <!-- Rating Section -->
                        <div class="flex items-center gap-2 justify-center mt-4">
                            <div class="flex">
                                <template v-for="n in 5">
                                    <i v-if="n <= Math.floor(novel.ratingAverage || 0)" :key="'full-' + n"
                                        class="fas fa-star text-yellow-400 text-xl"></i>

                                    <i v-else-if="n === Math.floor(novel.ratingAverage || 0) + 1 && (novel.ratingAverage || 0) % 1 >= 0.5"
                                        :key="'half-' + n" class="fas fa-star-half-alt text-yellow-400 text-xl"></i>

                                    <i v-else :key="'empty-' + n" class="fas fa-star text-gray-400 text-xl"></i>
                                </template>
                            </div>
                            <span class="ml-2 text-sm">{{ (novel.ratingAverage || 0).toFixed(1) }}/5</span>
                        </div>


                        <!-- Action Buttons Container -->
                        <div class="flex flex-col gap-2 w-full mt-4">
                            <!-- Action Buttons -->
                            <div class="flex gap-2 w-full whitespace-nowrap">
                                <button class="flex-1 flex items-center justify-center gap-2 px-2 py-2 rounded-md"
                                    :class="[isLiked ? 'bg-red-600 hover:bg-red-700 text-white' : 'bg-heart hover:bg-heart-dark text-white']"
                                    :disabled="isLiking" @click="handleLikeNovel">
                                    <i class="fas" :class="[isLiked ? 'fa-heart-circle-check' : 'fa-heart']"></i>
                                    <span>{{ isLiked ? 'Đã Theo Dõi' : 'Theo Dõi' }}</span>
                                </button>
                                <button
                                    class="flex-1 flex items-center justify-center gap-2 px-1 py-2 bg-blue-500 text-white rounded-md hover:bg-blue-600 transition">
                                    <i class="fas fa-share-alt"></i>
                                    <span>Chia sẻ</span>
                                </button>
                            </div>

                            <!-- Main Action Buttons -->
                            <div class="flex gap-2 w-full my-2 whitespace-nowrap">
                                <!-- Check if chapters exist before enabling "Read from start" -->
                                <button
                                    class="flex-1 flex items-center justify-center gap-2 px-1 py-2 text-white rounded-lg transition"
                                    :class="{
                                        'bg-orange-500 hover:bg-orange-600': chapters && chapters.length > 0,
                                        'bg-gray-400 cursor-not-allowed': !chapters || chapters.length === 0
                                    }" :disabled="!chapters || chapters.length === 0"
                                    @click="goToChapter(1, chapters[0]?.chapterId)">
                                    <i class="fas fa-book-open"></i>
                                    <span>Đọc từ đầu</span>
                                </button>
                            </div>

                            <!-- Comment button -->
                            <button
                                class="flex-1 flex items-center justify-center gap-2 px-1 py-2 bg-green-600 text-white rounded-md hover:bg-green-700 transition"
                                @click="scrollToComment">
                                <i class="fas fa-comment"></i>
                                <span>Bình Luận</span>
                            </button>
                        </div>
                    </div>

                    <!-- Report Section -->
                    <div
                        class="w-4/5 flex items-center whitespace-nowrap gap-4 bg-gray-50 px-4 py-3 rounded-lg shadow-md text-black max-w-md cursor-pointer hover:bg-gray-100 transition">
                        <i class="fas fa-flag text-red-500"></i>
                        <!-- Report Icon -->
                        <p class="">Báo cáo truyện này</p>
                        <i class="fa-solid fa-arrow-right ml-auto"></i>
                    </div>
                </div>
            </div>
        </div>

        <!-- Chapter List -->
        <div class="flex flex-col lg:flex-row gap-4">
            <div class="lg:w-4/6 mt-5 px-5 py-4 bg-white rounded-xl border-2 border-slate-600">
                <div class="flex max-sm:flex-col sm:items-center justify-center ">
                    <h2 class="sm:w-1/2 text-2xl max-sm:text-xl font-bold text-blue-600 whitespace-nowrap">DANH SÁCH CÁC
                        CHƯƠNG
                    </h2>

                    <!-- Bộ lọc -->
                    <div class="sm:w-1/2 flex items-center sm:justify-end max-sm:mt-2"> <!-- Align right on desktop -->
                        <label for="filter"
                            class="mr-2 text-lg max-sm:text-base font-medium text-gray-700 whitespace-nowrap">Lọc
                            theo:</label>
                        <select id="filter"
                            class="block w-auto px-3 py-2 text-gray-700 bg-white border border-gray-300 rounded-lg shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                            v-model="selectedFilter" @change="applyFilter">
                            <option value="all">Mặc định</option>
                            <option value="newest">Mới nhất</option>
                            <option value="oldest">Cũ nhất</option>
                            <option value="most-viewed">Xem nhiều nhất</option>
                        </select>
                    </div>
                </div>

                <hr class="border-t-2 border-gray-300 my-4" />

                <div class="flex flex-col h-85c">
                    <!-- Danh sách chapter -->
                    <div v-if="chapters && chapters.length > 0"
                        class="md:grid grid-cols-1 lg:grid-cols-2 gap-4 h-fit flex-1 overflow-auto pr-2">
                        <div v-for="chapter in paginatedList('chapterList')" :key="chapter.chapterId"
                            @click="goToChapter(chapter.chapterNumber, chapter.chapterId)" :class="{
                                'bg-gray-100 hover:bg-blue-50 cursor-pointer': !chapter.premium || user?.isPremium,
                                'bg-yellow-100 hover:bg-yellow-200 cursor-pointer': chapter.premium && !user?.isPremium, // Make premium chapters clickable to open modal
                            }" class="p-4 h-fit max-md:mb-3 rounded-lg shadow transition-colors">
                            <div class="flex flex-row items-center">
                                <div class="chap-text-color font-semibold sm:text-lg whitespace-nowrap shrink-0 mr-2">
                                    Chương {{ chapter.chapterNumber }}
                                </div>
                                <div
                                    class="text-black font-medium sm:text-lg overflow-hidden overflow-ellipsis whitespace-nowrap flex-grow">
                                    : {{ chapter.title || 'Không tiêu đề' }}
                                </div>
                                <!-- Display price if chapter is premium and user does not have premium -->
                                <span v-if="chapter.premium && !user?.isPremium"
                                    class="ml-auto flex items-center text-yellow-700 font-medium text-sm shrink-0">
                                    <!-- Using static price 100, replace with actual chapter.price if available -->
                                    100
                                    <svg xmlns="http://www.w3.org/2000/svg"
                                        class="h-4 w-4 ml-1 fill-current text-yellow-500" viewBox="0 0 24 24"
                                        stroke="currentColor">
                                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="0"
                                            d="M12 17.27L18.18 21l-1.64-7.03L22 9.24l-7.19-.61L12 2 9.19 8.63 2 9.24l5.46 4.73L5.82 21z" />
                                    </svg>
                                </span>
                            </div>
                            <p class="text-sm text-gray-500">{{ formatedDate(chapter.updated) }}</p>
                        </div>
                    </div>
                    <div v-else-if="chapters" class="text-center text-gray-600 py-10">
                        Không có chương nào được tìm thấy.
                    </div>
                    <div v-else class="text-center text-gray-600 py-10">
                        Đang tải chương...
                    </div>

                    <!-- Pagination always at the bottom -->
                    <div v-if="chapters && chapters.length > 0" class="mt-auto pt-4">
                        <PagePagination :currentPage="this.pagination.chapterList.currentPage"
                            :totalPages="calculateTotalPages('chapterList')" @previousPage="previousPage('chapterList')"
                            @nextPage="nextPage('chapterList')" />
                    </div>
                </div>

                <!-- Payment Modal -->
                <!-- Bind the balance from user data or Vuex if available -->
                <PaymentModal v-model="isPaymentModalOpen" :balance="userBalance" @pay="handlePay"
                    @topup="redirectToTopup" />

            </div>


            <!-- RecommendedStories -->
            <!-- Ensure recommendedNovels data is provided by NovelMixin -->
            <div class="lg:w-2/6 mt-5 px-5 py-4 bg-white rounded-xl border-2 border-slate-600">
                <h2 class="text-2xl font-bold text-blue-600 mb-4">Truyện bạn có thể thích</h2>

                <hr class="border-t-2 border-gray-300 my-4" />

                <div v-if="recommendedNovels && recommendedNovels.length > 0">
                    <div v-for="(recNovel, index) in recommendedNovels" :key="recNovel.novelId"
                        class="flex gap-3 py-2 border-b" :class="{ 'mt-2': index === 0 }">
                        <!-- Using static images for top recommend, replace with actual coverArt from recNovel if available -->
                        <img :src="topRecommend[index % topRecommend.length]?.image || recNovel.coverArt || 'placeholder-cover.jpg'"
                            :alt="recNovel.title" loading="lazy"
                            class="object-contain shrink-0 aspect-[1.09] w-[47px]" />
                        <div class="self-start mt-2 text-lg overflow-hidden overflow-ellipsis whitespace-nowrap cursor-pointer hover:text-blue-600 transition"
                            @click="goToReviewPage(recNovel.novelId)">
                            <!-- Clicking navigates to the detail page of the recommended novel -->
                            {{ recNovel.title || 'Loading...' }}
                        </div>
                    </div>
                </div>
                <div v-else-if="recommendedNovels" class="text-center text-gray-600 py-10">
                    Không tìm thấy truyện đề xuất.
                </div>
                <div v-else class="text-center text-gray-600 py-10">
                    Đang tải truyện đề xuất...
                </div>
            </div>
        </div>

        <!-- Comment section -->
        <div ref="commentSection" class="mt-6 p-8 bg-white rounded-lg border-2 border-black">
            <h2 class="text-2xl font-bold text-blue-600 mb-6">Bình luận ({{ totalCommentCount || 0 }})</h2>
            <!-- Top-level Comment Input Area -->
            <div
                class="mb-6 flex items-center border border-gray-300 rounded-lg bg-gray-50 focus-within:ring-2 focus-within:ring-blue-500">
                <input ref="commentInput" type="text" placeholder="Hãy bình luận ý kiến của bạn..."
                    class="flex-1 p-4 text-gray-900 bg-transparent border-none focus:outline-none"
                    v-model="newCommentText" />
                <button
                    class="w-auto px-6 p-3 m-2 text-white bg-blue-500 rounded-lg hover:bg-blue-600 focus:outline-none disabled:opacity-50 disabled:cursor-not-allowed"
                    @click="postComment" :disabled="isSubmittingComment || !isLoggedIn">
                    Gửi
                </button>
            </div>
            <p v-if="!isLoggedIn" class="text-sm text-red-500 text-center mb-4">
                Đăng nhập để gửi bình luận.
            </p>


            <!-- Display Fetched Comments (Top Level) -->
            <div class="space-y-6">
                <div v-if="isLoadingComments" class="text-center text-gray-600 py-10">
                    Đang tải bình luận...
                </div>
                <div v-else-if="commentsData && commentsData.length > 0">
                    <!-- Iterate over the top-level comments -->
                    <!-- Pass the comment object, initial depth (0), and the date formatting function -->
                    <!-- Listen for the custom 'show-toast' event from CommentItem -->
                    <CommentItem v-for="comment in commentsData" :key="comment.commentId" :comment="comment" :depth="0"
                        :formatedDate="formatedDate" @show-toast="showToast" />
                </div>
                <div v-else class="text-center text-gray-600 py-10">
                    Chưa có bình luận nào. Hãy là người đầu tiên!
                </div>
            </div>
        </div>
    </div>
</template>

<style scoped>
/* Custom styles for further customization if needed */
.bg-orange-cus {
    background-color: #f6b93b;
}

.bg-orange-cus:hover {
    background-color: rgb(238, 162, 54);
}

.background-img {
    background-image: url("../../assets/images/bg-1.png");
    background-size: cover;
    background-position: center;
    background-attachment: fixed;
    /* Optional: makes background fixed */
}

.stat-bg {
    background-color: #ececec;
}

.bg-heart {
    background-color: #e04f5f;
}

.bg-heart:hover {
    background-color: #d73d4f;
}

.chap-text-color {
    color: #f97316;
}

.avar-width-custom {
    width: 300px;
    height: 400px;
}

.fixed-size {
    width: 300px;
    height: 400px;
    object-fit: cover;
}

.h-85c {
    height: 86vh;
    /* Use vh for viewport height */
    max-height: 800px;
    /* Optional: Set a max height */
}

/* Add some padding/margin for the scrollbar area in the chapter list */
.md\:grid>div {
    /* Add padding or margin if scrollbar is visible */
}


@media screen and (max-width: 768px) {
    .custom-size {
        width: 250px;
        padding: 3px;
    }
}

@media screen and (max-width: 640px) {
    .px-16.max-md\:px-0 {
        padding-left: 1rem;
        padding-right: 1rem;
    }

    .p-8.max-md\:p-2 {
        padding: 0.5rem;
    }

    .title-mobile-scale {
        font-size: 1.5rem;
        /* text-transform: uppercase; /* Keep if you want uppercase on mobile */
    }

    .update-mobile-scale {
        font-size: 0.9rem;
    }

    .avar-mobile-scale {
        width: 70%;
        height: auto;
        /* Allow height to adjust */
        margin: 1rem auto;
        display: block;
    }

    .avar-width-custom,
    .fixed-size {
        width: 70%;
        height: auto;
    }

    .lg\:flex,
    .max-sm\:flex-col {
        flex-direction: column;
    }

    .sm\:w-1\/2 {
        width: 100%;
    }

    .sm\:items-center {
        align-items: flex-start;
    }

    .sm\:justify-between,
    .sm\:justify-end {
        justify-content: flex-start;
    }

    .sm\:ml-auto {
        margin-left: 0;
    }

    .max-sm\:mt-2 {
        margin-top: 0.5rem;
    }

    .h-85c {
        height: auto;
        /* Allow height to be auto on small screens */
        max-height: none;
    }

    .md\:grid {
        display: block;
        /* Disable grid on small screens */
    }

    .max-md\:mb-3 {
        margin-bottom: 0.75rem;
    }
}

.control-center {
    margin-left: auto;
    /* Đẩy sang bên phải */
}
</style>