<script>
import { getNovelById, getGenreById, getChapterById, rateNovel } from '../../services/contentService';
import { getLikedNovel, likeNovel, unlikeNovel, getRatingByAccountId } from '../../services/accountService';

// Import components
import PagePagination from "../../components/PagePagination.vue";
import PaymentModal from '../../components/PaymentModal.vue';
import CommentSection from "../../components/CommentSection.vue"; // <--- ADDED
import CreatePinCodeModal from '../../components/authentication/CreatePinCodeModal.vue';
import DOMPurify from 'dompurify';

// Import Mixins
import DateFormatMixin from '../../mixins/DateFormatMixin';
import ChapterMixin from '../../mixins/ChapterMixin';
import PaginationMixin from '../../mixins/PaginationMixin';
import NovelMixin from '../../mixins/NovelMixin';
import ScrollToTop from '../../mixins/Behavior/ScrollToTop';
import { mapGetters } from 'vuex';
import AccountMixin from '../../mixins/UserAccount/AccountMixin';
import PaymentMixin from '../../mixins/PaymentMixin';


export default {
    mixins: [PaymentMixin, DateFormatMixin, NovelMixin, ChapterMixin, AccountMixin, PaginationMixin, ScrollToTop],
    components: {
        PagePagination,
        PaymentModal,
        CommentSection, // <-- Register CommentItem
        CreatePinCodeModal,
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

            authorInfo: {
                name: null,
                walletAddress: null,
            },

            selectedFilter: "all",
            showFullDescription: false,
            isPaymentModalOpen: false,

            isPaying: false,
            toast: { type: '', message: '' }, // Page-level toast
            isLiked: false,
            isLiking: false,
            likedNovels: [],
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

            // Payment var
            isPaymentModalOpen: false,
            openCreatePinCodeModal: false,

            objectToHandlePay: {
                fromAccountId: null,
                fromAccountWalletAddress: null,
                toAccountId: null,
                toAccountWalletAddress: null,
                verifyType: "PINCODE",
                verifyString: null,
                amount: null,

                isPaying: false,
                userBalance: 0,
                chapterPrice: 10,

                novelId: null,
                novelTitle: null,
                selectedChapter: null,
            },
            // --- RATING DATA ---
            userRating: 0,       // Store the user's rating for THIS novel (0 = not rated)
            isRating: false     // Loading state for rating action

        };
    },

    computed: {
        ...mapGetters(['isLoggedIn', 'user']), // Lấy getter từ Vuex

        isNovelDescriptionHtml() {
            if (this.novel && this.novel.description) {
                const description = this.novel.description;
                // Basic check for HTML tags.
                return /<[a-z][\s\S]*>/i.test(description);
            }
            return false;
        },
        sanitizedNovelDescriptionHtml() {
            if (this.isNovelDescriptionHtml && this.novel && this.novel.description) {
                return DOMPurify.sanitize(this.novel.description, {
                    USE_PROFILES: { html: true },
                    ALLOWED_TAGS: [
                        'p', 'br', 'b', 'strong', 'i', 'em', 'u', 's', 'strike',
                        'a', 'ul', 'ol', 'li', 'blockquote', 'code', 'pre',
                        'h1', 'h2', 'h3', 'h4', 'h5', 'h6',
                        'img', 'span', 'div',
                    ],
                    ALLOWED_ATTR: [
                        'href', 'target', 'alt', 'src', 'title',
                        'class', // Allow class for potential Quill formatting
                        'style', // For inline styles from Quill (e.g., color, background-color)
                        'dir',   // For text direction
                    ],
                });
            }
            return '';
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
            console.log(`Selected filter: ${this.selectedFilter}`);
            this.pagination.chapterList.currentPage = 1; // Reset pagination to the first page

            // Apply the filter directly to `this.chapters`
            switch (this.selectedFilter) {
                case "newest":
                    this.chapters.sort((a, b) => new Date(b.updated) - new Date(a.updated));
                    break;
                case "oldest":
                    this.chapters.sort((a, b) => new Date(a.updated) - new Date(b.updated));
                    break;
                case "most-viewed":
                    this.chapters.sort((a, b) => b.views - a.views);
                    break;
                case "all":
                    this.chapters.sort((a, b) => a.chapterNumber - b.chapterNumber);
                    break;
                default:
                    console.warn("Unknown filter selected:", this.selectedFilter);
            }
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
            // Scroll to the CommentSection component ref
            const commentSectionEl = this.$refs.commentSectionRef?.$el; // Access underlying element
            if (commentSectionEl) {
                commentSectionEl.scrollIntoView({ behavior: "smooth", block: "start" });
                // Optional: Focus input inside CommentSection (might be complex/fragile)
                // this.$refs.commentSectionRef.focusInput(); // Requires adding focusInput method to CommentSection
            } else {
                console.warn("Could not find comment section to scroll to.");
            }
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
        goToReviewPage(novelId) {
            console.log("Refreshing/Scrolling to Review section for novel:", novelId);
            
            this.$router.push({ name: "ReviewPage", params: { novelId } });

        },
        goToChapter(chapterNumber, chapterId) {
            // Điều hướng đến trang đọc chương
            // const chapNumberOnly = chapNumber.replace(/\D/g, "");
            // const novelTitle = this.removeVietnameseTones(this.novel.title);
            const novelTitle = this.novel.title;
            // console.log("Novel Title: ", novelTitle);

            this.$store.dispatch("updateChapters", this.chapters);

            this.$router.push({ name: "ReadingPage", params: { novelTitle, chapterNumber, chapterId }, query: { authorName: this.author } });
        },

        async fetchRecommendedNovelsWithTimeout(accountId, novelTitle, limit, timeout = 2000) {
            try {
                
                const timeoutPromise = new Promise((_, reject) =>
                    setTimeout(() => reject(new Error("Timeout")), timeout)
                );

                const result = await Promise.race([
                    this.fetchRecommendedNovelsWithCondition(accountId, novelTitle, limit),
                    timeoutPromise,
                ]);

                return result; 
            } catch (error) {
                if (error.message === "Timeout") {
                    console.warn("fetchRecommendedNovelsWithCondition timed out.");
                } else {
                    console.error("Error fetching recommended novels:", error);
                }
                return []; // Trả về giá trị mặc định nếu timeout hoặc lỗi
            }
        },

        async fetchRecommendedNovels(isLoggedIn) {
            // Ensure NovelMixin is correctly providing these methods and the recommendedNovels data property
            if (!this.fetchRecommendedNovelsWithLimit || !this.fetchRecommendedNovelsWithCondition) {
                console.error("NovelMixin methods are not available.");
                return;
            }

            if (!isLoggedIn) {
                console.log("User is not logged in. Fetching recommended novels for guest.");
                await this.fetchRecommendedNovelsWithLimit(9); // Assuming this method exists in NovelMixin
            } else {
                console.log("User is logged in. Fetching recommended novels for logged-in user.");
                // console.log("User is:", this.user);
                // Assuming this method exists in NovelMixin and handles the API call
                const res = await this.fetchRecommendedNovelsWithTimeout(this.user.accountId, this.novel.title, 9, 2000);
            
                if (res && res.length === 0) {
                    console.log("Change to fetch recommended novels with limit");
                    await this.fetchRecommendedNovelsWithLimit(9);
                }
            }

            this.$store.dispatch("updateRecommendNovelWithAI", this.recommendedNovels);
        },

        showToast(payload) { // Expect { message, type }
            console.log("ReviewPage: Show Toast Event Received:", payload);
            if (payload && payload.message) {
                this.toast.message = payload.message;
                this.toast.type = payload.type || 'success';
            } else {
                console.warn("ReviewPage received invalid payload for showToast:", payload); return;
            }
            if (this._toastTimeout) clearTimeout(this._toastTimeout);
            this._toastTimeout = setTimeout(() => {
                this.toast.message = ''; this.toast.type = ''; this._toastTimeout = null;
            }, 3000);
        },

        requirePayment(chapter) {
            this.isPaymentModalOpen = true;
            this.objectToHandlePay.selectedChapter = chapter;
        },

        getChapterById(chapterNumber) {
            return chapterId = this.chapters.find(chapter => chapter.chapterNumber === chapterNumber)?.chapterId
        },

        redirectToTopup() {
            // Check if the user has a pincode
            if (this.user.pinCodeEnable) {
                this.isPaymentModalOpen = false
                // this.showToast('Chuyển đến trang nạp tiền...', 'success')
                this.$router.push('/payment')
            } else {
                this.isPaymentModalOpen = false;
                this.openCreatePinCodeModal = true;
            }

        },

        getAuthorInfo() {
            if (this.novel && this.novel.authorId) {
                this.fetchAccountById(this.novel.authorId)
                    .then((author) => {
                        console.log("Author name: ", author.alias);
                        console.log("Author's walletAddress: ", author.walletAddress);
                        this.authorInfo.name = author.alias;
                        this.authorInfo.walletAddress = author.walletAddress;
                    })
                    .catch((error) => {
                        console.error("Error fetching author name:", error);
                    })
            }
            else {
                console.log("No author found")
            }
        },

        handleChapterClick(chapter) {
            const isPremiumChapter = chapter.premium
            const isUserPremium = this.user?.isPremium
            const isChapterBought = this.user?.boughtList?.includes(chapter.chapterId)

            if (!isPremiumChapter || isUserPremium || isChapterBought) {
                this.goToChapter(chapter.chapterNumber, chapter.chapterId)
            } else {
                this.requirePayment(chapter)
            }
        },
        async fetchUserRating() {
            console.log("Fetching user ratings...");
            if (!this.isLoggedIn || !this.user || !this.user.accountId) {
                console.log("User not logged in, cannot fetch ratings.");
                this.userRating = 0; // Reset rating if user logs out or not logged in
                this.userRatedList = [];
                return;
            }
            try {
                const response = await getRatingByAccountId(this.user.accountId);
                console.log("User ratings response:", response);
                if (response && response.payload && response.payload.ratedList) {
                    this.userRatedList = response.payload.ratedList;
                    // Find the rating for the current novel
                    const currentNovelRating = this.userRatedList.find(
                        (ratedItem) => ratedItem.novelId === this.novelId
                    );

                    if (currentNovelRating) {
                        this.userRating = parseInt(currentNovelRating.rating, 10); // Store the specific rating as a number
                        console.log(`User rating for novel ${this.novelId} is: ${this.userRating}`);
                    } else {
                        this.userRating = 0; // User hasn't rated this novel
                        console.log(`User has not rated novel ${this.novelId}.`);
                    }
                } else {
                    // Handle cases where payload or ratedList is missing but status is OK
                    this.userRatedList = [];
                    this.userRating = 0;
                    console.log("No rated list found in the response.");
                }
            } catch (error) {
                console.error("Error fetching user ratings:", error);
                this.userRatedList = [];
                this.userRating = 0; // Assume not rated on error
                // Optional: Show a toast for fetch error? Maybe not necessary unless critical.
                // this.showToast('Không thể tải đánh giá của bạn.', 'error');
            }
        },

        async handleRateNovel(ratingValue) {
            if (!this.isLoggedIn) {
                this.showToast({ message: 'Bạn cần đăng nhập để đánh giá truyện.', type: 'error' });
                return;
            }
            if (this.isRating) {
                console.log("Rating action already in progress.");
                return;
            }
            if (!this.novelId || !this.user?.accountId) {
                console.error("Missing novelId or accountId for rating.");
                this.showToast({ message: 'Đã xảy ra lỗi, không thể đánh giá.', type: 'error' });
                return;
            }

    // --- OPTIMISTIC UI UPDATE ---
    const previousUserRating = this.userRating;
    console.log('Previous rating:', previousUserRating); // Debug line 1
    this.userRating = ratingValue; // The crucial update
    console.log('Optimistic rating set to:', this.userRating); // Debug line 2
    // --- END OPTIMISTIC UI UPDATE ---

            this.isRating = true; // Set loading state
            console.log(`Attempting to rate novel ${this.novelId} with ${ratingValue} stars by account ${this.user.accountId}`);

            try {
                const response = await rateNovel(this.novelId, this.user.accountId, ratingValue);
                console.log("Rate novel response:", response);

                if (response && (response.status === 201 || response.status === 0)) { // Adjust status check if needed
                    // SUCCESS!
                    this.showToast({ message: `Đã đánh giá ${ratingValue} sao!`, type: 'success' });

                    await this.fetchNovelById();
                    await this.fetchUserRating(); // Re-fetch user rating to ensure it's in sync

                } else {
                    // API returned an error message (but request itself succeeded)
                    const errorMessage = response?.message || 'Không thể đánh giá. Vui lòng thử lại.';
                    this.showToast({ message: errorMessage, type: 'error' });

                    // --- REVERT OPTIMISTIC UPDATE ON API ERROR ---
                    this.userRating = previousUserRating;
                    // --- END REVERT ---
                }
            } catch (error) {
                // Network error or other exception during the API call
                console.error('Rate novel error:', error);
                const errorMessage = error?.message || 'Không thể gửi đánh giá lúc này.';
                this.showToast({ message: errorMessage, type: 'error' });

                // --- REVERT OPTIMISTIC UPDATE ON EXCEPTION ---
                this.userRating = previousUserRating;
                // --- END REVERT ---

            } finally {
                this.isRating = false; // End loading state
            }
        },

        handlePayWithPinCode(pincode) {
            console.log("Handling payment with pin code:", pincode);
            this.objectToHandlePay.verifyString = pincode;
            this.handlePay(this.objectToHandlePay);
        }
    },

    watch: {
        '$route.params.novelId': {
            immediate: true,
            async handler(newNovelId, oldNovelId) {
                if (newNovelId && newNovelId !== oldNovelId) {
                    console.log(`ReviewPage: Novel ID changed from ${oldNovelId} to ${newNovelId}. Re-fetching data.`);
                    // Reset data
                    this.novel = {}; this.genres = []; this.chapters = []; this.isLiked = false;
                    this.userRating = 0; // Reset user rating
                    await this.fetchNovelById();
                    this.fetchGenreById();
                    if (this.novel && this.novel.chapterList) {
                        await this.fetchChapterById(this.novel.chapterList); // From ChapterMixin
                        this.applyFilter();
                    } else { this.chapters = []; }

                    if (this.isLoggedIn) {
                        await this.fetchUserLikedNovels();
                        await this.fetchUserRating(); // <-- FETCH USER RATING HERE
                    }
                    else { this.isLiked = false; this.likedNovels = []; this.userRating = 0; }

                    // this.fetchRecommendedNovels(this.isLoggedIn);
                    this.scrollToTop();
                }
                else if (newNovelId && newNovelId === oldNovelId) {
                    console.log("ReviewPage: Novel ID is the same, checking for user-specific updates.");
                    if (this.isLoggedIn && this.user?.accountId) {
                        if (!this.isLiked && this.likedNovels.length === 0) {
                            this.fetchUserLikedNovels();
                        }
                        if (this.userRating === 0 && this.userRatedList.length === 0) { // Check if rating might be stale
                            this.fetchUserRating(); // <-- FETCH USER RATING HERE
                        }
                    }
                    // this.fetchRecommendedNovels(this.isLoggedIn); // Refresh recommendations based on login state
                }
            }
        },
        // Watch for changes in login status to potentially update liked status 
        isLoggedIn(newValue, oldValue) {
            if (newValue !== oldValue) {
                console.log("Login status changed. Refetching user specific data.");
                // Refetch user-specific data
                if (newValue) {
                    this.fetchUserLikedNovels();
                    this.fetchUserRating(); // <-- FETCH USER RATING ON LOGIN
                } else {
                    // Reset user-specific data on logout
                    this.isLiked = false; this.likedNovels = [];
                    this.userRating = 0; this.userRatedList = []; // <-- RESET RATING ON LOGOUT
                }
                this.fetchRecommendedNovels(newValue);
            }
        },
        // Watch for user data changing (e.g., after login/logout)
        user(newValue, oldValue) {
            if (newValue?.accountId !== oldValue?.accountId) {
                console.log("ReviewPage: User data changed. Refetching user specific data.");
                if (newValue?.accountId) { this.fetchUserLikedNovels(); this.fetchUserRating(); } // <-- FETCH USER RATING ON LOGIN
                else { this.isLiked = false; this.likedNovels = []; this.userRating = 0 } // <-- RESET RATING ON LOGOUT
                // this.fetchRecommendedNovels(!!newValue?.accountId); // Refresh recommendations
            }
        }
    },

    async mounted() {
        if (this.isLoggedIn && this.user?.accountId) {
            await this.fetchUserLikedNovels();
            await this.fetchUserRating();
        }

        await this.fetchNovelById();

        this.fetchGenreById();
        // Get Author's information (name, walletAddress)
        this.getAuthorInfo();
        this.fetchChapterById(this.novel.chapterList);
        this.applyFilter();
        // Get AI recommendations
        this.fetchRecommendedNovels(this.isLoggedIn);

        // Update Info User when mounted if logged in
        if (this.isLoggedIn) {
            const user = await this.fetchAccountById(this.user.accountId);
            this.$store.dispatch('updateUser', user);
            this.objectToHandlePay.userBalance = user?.balance || 0;
            this.objectToHandlePay.fromAccountId = user?.accountId || null;
            this.objectToHandlePay.fromAccountWalletAddress = user?.walletAddress || null;
            this.objectToHandlePay.toAccountId = this.novel?.authorId || null;
            this.objectToHandlePay.toAccountWalletAddress = this.authorInfo.walletAddress || null;
            this.objectToHandlePay.novelTitle = this.novel?.title || null;
            this.objectToHandlePay.novelId = this.novel?.novelId || null;
            this.$store.dispatch('updateObjectToHandlePay', this.objectToHandlePay);
        }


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
                                <p class="my-2"><strong class="text-gray-800">Tác giả: </strong>{{ authorInfo.name ||
                                    'Unknown Author' }}</p>
                                <p class="my-2"><strong class="text-gray-800">Trạng thái: </strong>{{ novel.status ||
                                    'Loading...' }}</p>
                            </div>
                        </div>
                        <!-- Novel Description Preview -->
                        <!-- Using prose for basic HTML styling, adjust as needed -->
                        <div class="block mx-3 text-gray-600 leading-relaxed">
                            <div v-if="isNovelDescriptionHtml" 
                                v-html="sanitizedNovelDescriptionHtml"
                                class="line-clamp-4 prose prose-sm max-w-none">
                            </div>
                            <p v-else 
                            class="line-clamp-4 whitespace-pre-line">
                                {{ novel.description || 'Loading description...' }}
                            </p>
                        </div>

                        <button v-if="novel.description && novel.description.length > 200" @click="showFullDescription = true" 
                                class="text-blue-500 hover:underline my-1 ml-3 text-left">
                            Xem thêm
                        </button>

                        <!-- Full Description Modal -->
                        <!-- Using prose for basic HTML styling -->
                        <div v-if="showFullDescription"
                            class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4">
                            <div class="bg-white rounded-lg shadow-lg p-6 max-w-2xl w-full max-h-[80vh] overflow-y-auto">
                                <h2 class="text-xl font-bold mb-4">Mô tả</h2>
                                <div v-if="isNovelDescriptionHtml" 
                                    v-html="sanitizedNovelDescriptionHtml"
                                    class="text-gray-600 leading-relaxed prose max-w-none">
                                </div>
                                <p v-else 
                                class="text-gray-600 leading-relaxed whitespace-pre-line">
                                    {{ novel.description }}
                                </p>
                                <div class="flex justify-end mt-4">
                                    <button @click="showFullDescription = false"
                                        class="px-4 py-2 bg-blue-500 text-white rounded-lg hover:bg-blue-600">
                                        Đóng
                                    </button>
                                </div>
                            </div>
                        </div>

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
                                <!-- <i class="fas fa-book-open"></i> -->
                                <span>Đọc từ đầu</span>
                            </button>
                            <button
                                class="flex-1 flex items-center justify-center gap-2 px-1 py-2 text-white rounded-lg transition"
                                :class="{
                                    'bg-yellow-500 hover:bg-yellow-600': chapters && chapters.length > 0,
                                    'bg-gray-400 cursor-not-allowed': !chapters || chapters.length === 0
                                }" :disabled="!chapters || chapters.length === 0"
                                @click="goToChapter(chapters?.length, chapters[chapters?.length - 1]?.chapterId)">
                                <!-- <i class="fas fa-book-open"></i> -->
                                <span>Đọc mới nhất</span>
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


                <!-- Rating Section -->
                <!-- Rating Section - UPDATED FOR USER INTERACTION -->
                <div class="flex flex-col items-center gap-3 rounded-lg shadow-md w-4/5 py-3 bg-gray-50">
                    <!-- Average Rating Display -->
                    <div class="flex flex-col items-center text-center">
                        <span class="text-sm text-gray-500 mb-1">Đánh giá trung bình</span>
                        <div class="flex gap-1">
                            <template v-for="n in 5">
                                <i v-if="n <= Math.floor(novel.ratingAverage || 0)" :key="'avg-full-' + n"
                                    class="fas fa-star text-yellow-400 text-base"></i>
                                <i v-else-if="n === Math.floor(novel.ratingAverage || 0) + 1 && (novel.ratingAverage || 0) % 1 >= 0.5"
                                    :key="'avg-half-' + n" class="fas fa-star-half-alt text-yellow-400 text-base"></i>
                                <i v-else :key="'avg-empty-' + n" class="far fa-star text-gray-300 text-base"></i>
                            </template>
                        </div>
                        <span class="text-sm text-gray-600 mt-1">
                            {{ (novel.ratingAverage || 0).toFixed(1) }}/5 ({{ novel.totalRating || 0 }} lượt)
                        </span>
                    </div>

                    <!-- User's Rating Input -->
                    <div class="flex flex-col items-center text-center">
                        <span class="text-sm text-gray-500 mb-1">Đánh giá của bạn</span>
                        <div class="flex gap-1">
                            <template v-for="n in 5" :key="'rate-star-' + n">
                                <button @click="handleRateNovel(n)" :disabled="!isLoggedIn || isRating"
                                    class="focus:outline-none disabled:opacity-50 disabled:cursor-not-allowed"
                                    :aria-label="`Rate ${n} star`">
                                    <i :class="[
                                        n <= userRating ? 'fas fa-star text-yellow-500' : 'far fa-star text-gray-300',
                                        'text-xl',
                                        isLoggedIn ? 'cursor-pointer hover:text-yellow-400' : 'cursor-default'
                                    ]"></i>
                                </button>
                            </template>
                        </div>
                        <div class="text-sm mt-1">
                            <span v-if="isRating" class="text-blue-500">Đang gửi...</span>
                            <span v-else-if="userRating > 0" class="text-green-600">Đã đánh giá {{ userRating }}
                                sao</span>
                            <span v-else-if="isLoggedIn" class="text-gray-500">Chạm để đánh giá</span>
                            <span v-else class="text-gray-400">Đăng nhập để đánh giá</span>
                        </div>
                    </div>
                </div>
                <!-- END Rating Section -->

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

                <div v-if="paginatedList('chapterList')?.length !== 0" class="flex flex-col h-85c">
                    <!-- Danh sách chapter -->
                    <div v-if="chapters && chapters.length > 0"
                        class="md:grid grid-cols-1 lg:grid-cols-2 gap-4 overflow-auto pr-2">
                        <div v-for="chapter in paginatedList('chapterList')" :key="chapter.chapterId"
                            @click="handleChapterClick(chapter)"
                            class="cursor-pointer p-4 h-fit max-md:mb-3 rounded-lg bg-gray-100 shadow hover:bg-blue-50 transition-colors">
                            <div class="flex flex-row items-center">
                                <div class="chap-text-color font-semibold sm:text-lg whitespace-nowrap shrink-0 mr-2">
                                    Chương {{ chapter.chapterNumber }}
                                </div>
                                <div
                                    class="text-black font-medium sm:text-lg overflow-hidden overflow-ellipsis whitespace-nowrap flex-grow">
                                    : {{ chapter.title || 'Không tiêu đề' }}
                                </div>
                                <!-- Hiển thị giá nếu chương là premium và user không có premium -->
                                <!-- Nếu chưa mua chương premium -->
                                <span
                                    v-if="chapter.premium && !user?.isPremium && !user?.boughtList.includes(chapter.chapterId)"
                                    class="ml-auto flex items-center text-yellow-500 font-medium text-sm">
                                    <i class="fas fa-lock mr-1"></i>
                                    {{ objectToHandlePay.chapterPrice || "Đang cập nhật" }}
                                    <svg xmlns="http://www.w3.org/2000/svg"
                                        class="h-4 w-4 ml-1 fill-current text-yellow-500" viewBox="0 0 24 24"
                                        stroke="currentColor">
                                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="0"
                                            d="M12 17.27L18.18 21l-1.64-7.03L22 9.24l-7.19-.61L12 2 9.19 8.63 2 9.24l5.46 4.73L5.82 21z" />
                                    </svg>
                                </span>

                                <!-- Nếu đã mua chương premium -->
                                <span v-if="chapter.premium && user?.boughtList.includes(chapter.chapterId)"
                                    class="ml-auto flex items-center text-green-500 font-medium text-sm">
                                    <i class="fas fa-lock-open mr-1"></i>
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
                    <div v-if="chapters && chapters.length > 0" class="mb-2">
                        <PagePagination :currentPage="this.pagination.chapterList.currentPage"
                            :totalPages="calculateTotalPages('chapterList')" @previousPage="previousPage('chapterList')"
                            @nextPage="nextPage('chapterList')" @goToPage="goToPage('chapterList', $event)" />
                    </div>
                </div>

                <!-- PaymentModal -->
                <PaymentModal v-model="isPaymentModalOpen" :balance="objectToHandlePay.userBalance"
                    @pay="handlePayWithPinCode" @topup="redirectToTopup"
                    @createPinCode="openCreatePinCodeModal = true" />

                <!--  -->
                <CreatePinCodeModal :isOpen="openCreatePinCodeModal" :accountId="user?.accountId || ''"
                    @close="openCreatePinCodeModal = false" />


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
        <CommentSection ref="commentSectionRef" v-if="novelId" :targetId="novelId" targetType="NOVEL"
            :formatedDate="formatedDate" @show-toast="showToast" :initialRepliesLimit="3" />
        <div v-else class="mt-6 p-8 bg-white rounded-lg border-2 border-black text-center text-gray-500">
            Đang tải ID truyện để hiển thị bình luận...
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
    height: 500px;
}

.fixed-size {
    width: 300px;
    height: 500px;
    object-fit: cover;
}

.h-85c {

    /* Use vh for viewport height */

    /* Optional: Set a max height */
    height: 90%;
}

/* Add some padding/margin for the scrollbar area in the chapter list */
.md\:grid>div {
    /* Add padding or margin if scrollbar is visible */
}

.line-clamp-4 {
    display: -webkit-box;
    -webkit-line-clamp: 7;
    /* Giới hạn 4 dòng */
    -webkit-box-orient: vertical;
    overflow: hidden;
    text-overflow: ellipsis;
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