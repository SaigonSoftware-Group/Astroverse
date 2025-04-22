<script>
// Keep necessary imports
import HistoryCard from "../../components/storycard/HistoryCard.vue";
import PagePagination from "../../components/PagePagination.vue";
// Remove unused component imports like XStoryCard, TopSelection if not needed here

// Import the necessary service functions
import { getLikedNovel } from "../../services/accountService"; // Import the new function
import { getNovelsByNovelIds } from "../../services/contentService";

export default {
    components: {
        HistoryCard,
        PagePagination,
        // Remove XStoryCard if not used
    },

    data() {
        return {
            likedNovels: [], // To store the final liked novel details + history info
            isLoading: false,
            error: null,
            currentPage: 0, // API uses 0-based indexing
            totalPages: 0,
            pageSize: 10, // Adjust as needed
            totalElements: 0,
            // --- IMPORTANT: You need to get the actual accountId ---
            // Replace this with how you actually get the logged-in user's ID
            currentAccountId: this.$store.state.user.accountId, // <<<--- !!! REPLACE WITH ACTUAL ACCOUNT ID !!!

            // Remove or comment out dummy data if not needed elsewhere
            // chapters: [ ... ],
            // stories: [ ... ],
            // comments: [ ... ],
            // images: [ ... ],
            // currentIndex: 0,
            // selectedTop: "top-de-cu",
        };
    },

    computed: {
        // Keep computed properties if they are still relevant for this page
        // Example: routeBasedTitle might need adjustment or removal
        routeBasedTitle() {
            // Adjust this based on how LikedPage fits into your routing/rating system
            return "YÊU THÍCH"; // Example title specific to this page
        },
    },

    methods: {
        async fetchLikedAndNovelDetails() {
            if (!this.currentAccountId) {
                console.error("Account ID is missing!");
                this.error = "Account ID is required to fetch liked novels.";
                this.isLoading = false;
                return;
            }

            this.isLoading = true;
            this.error = null;
            this.likedNovels = []; // Clear previous results

            try {
                // 1. Fetch Liked Novels (paginated list of novelId, chapterId, time)
                const likedResponse = await getLikedNovel(
                    this.currentAccountId,
                    this.currentPage,
                    this.pageSize
                );

                if (likedResponse && likedResponse.payload && likedResponse.payload.content) {
                    const likedItems = likedResponse.payload.content; // e.g., [{ novelId, chapterId, time }, ...]
                    this.totalPages = likedResponse.payload.totalPages || 0;
                    this.totalElements = likedResponse.payload.totalElements || 0;

                    if (likedItems.length > 0) {
                        // 2. Fetch Novel Details using the liked items payload content
                        // NOTE: We pass likedItems which has the structure [{novelId, chapterId, time}]
                        // The backend /novel/by-ids endpoint expects this structure based on previous setup.
                        const novelsResponse = await getNovelsByNovelIds(likedItems);

                        if (novelsResponse && novelsResponse.payload) {
                            const novelDetailsList = novelsResponse.payload; // e.g., [{ novelId, title, coverArt, ...}, ...]
                            console.log("Liked Items:", likedItems);
                            // --- MERGE DATA (like in HistoryPage) ---
                            // This assumes the 'time' and 'chapterId' from the liked endpoint
                            // represent the *last interaction* or time liked. Adjust if the meaning is different.
                            const combinedLikedNovels = likedItems.map(likedItem => {
                                const novelDetail = novelDetailsList.find(
                                    detail => detail.novelId === likedItem.novelId
                                );

                                if (novelDetail) {
                                    return {
                                        ...novelDetail,
                                        // Use meaningful names if 'time'/'chapterId' represent something specific for 'liked'
                                        // Using the same names as HistoryPage for consistency with HistoryCard for now
                                        lastReadChapterId: -1, // Or maybe 'likedChapterId'?
                                        lastReadTime: likedItem.time,           // Or maybe 'likedTimestamp'?
                                    };
                                } else {
                                    console.warn(`Novel details not found for liked novelId: ${likedItem.novelId}`);
                                    // Fallback structure
                                    return {
                                    };
                                }
                            }).filter(item => item !== null);

                            this.likedNovels = combinedLikedNovels;
                            console.log("Processed Liked Novels with Details:", this.likedNovels);

                        } else {
                            console.warn("Received no payload from /novel/by-ids for liked novels");
                            this.likedNovels = [];
                        }
                    } else {
                        console.log("User has no liked novels for this page.");
                        this.likedNovels = [];
                    }
                } else {
                    console.warn("Received no payload or content from /account/liked");
                    this.likedNovels = [];
                    this.totalPages = 0;
                    this.totalElements = 0;
                }

            } catch (err) {
                console.error("Failed to fetch liked novels or details:", err);
                this.error = err.message || "An error occurred while fetching liked novels.";
                this.likedNovels = [];
            } finally {
                this.isLoading = false;
            }
        },

        // --- Pagination Handlers (keep or adapt from HistoryPage) ---
        previousPage() {
            if (this.currentPage > 0) {
                this.currentPage--;
                this.fetchLikedAndNovelDetails();
            }
        },
        nextPage() {
            if (this.currentPage < this.totalPages - 1) {
                this.currentPage++;
                this.fetchLikedAndNovelDetails();
            }
        },
        handlePageChange(newPage) {
             if (newPage >= 0 && newPage < this.totalPages) {
                 this.currentPage = newPage;
                 this.fetchLikedAndNovelDetails();
             }
        },

        // --- Date Formatting Helper (reuse from HistoryPage) ---
        formatDate(timestamp) {
            if (!timestamp) return 'N/A';
             try {
                const date = new Date(timestamp);
                 if (isNaN(date.getTime())) {
                    return 'Invalid Date';
                }
                return date.toLocaleDateString('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric' });
            } catch (e) {
                console.error("Error formatting date:", e);
                return 'Error';
            }
        },

        // Remove unused methods like filterBooks, setCurrentIndex, nextSlide, prevSlide if carousel/filtering removed
    },

    mounted() {
        // Fetch data when the component is mounted
        this.fetchLikedAndNovelDetails();
    },
};
</script>

<template>
    <div class="background-img text-gray-800 p-2 sm:p-8 min-h-screen">
        <!-- Optional: Loading Indicator -->
        <div v-if="isLoading" class="text-center mt-20">Loading liked novels...</div>

        <!-- Optional: Error Message -->
        <div v-if="error" class="text-center mt-20 text-red-600 bg-white p-4 rounded border border-red-700">
            Error: {{ error }}
        </div>

        <!-- Remove or adapt Carousel if not needed -->
        <!-- <div class="w-full max-w-7xl mx-auto py-1 mt-20"> ... Carousel HTML ... </div> -->
         <div class="mt-20"></div> <!-- Placeholder for spacing if carousel removed -->


        <!-- Main Content Area -->
        <div v-if="!isLoading && !error" class="mt-2 flex flex-col lg:flex-row lg:mx-8 gap-4">
            <!-- Liked Novels Section -->
            <div class="lg:w-9/12 h-full items-start px-2 sm:px-4 md:px-8 py-4 bg-white rounded-lg border-2 border-black">
                <div class="flex flex-col sm:flex-row items-center justify-between mb-4">
                    <div class="">
                         <!-- Update Title -->
                        <h2 class="text-2xl font-bold text-red-700">TRUYỆN BẠN ĐÃ THÍCH</h2>
                        <p v-if="totalElements === 0 && !isLoading" class="text-gray-600 mt-2">Bạn chưa thích truyện nào.</p>
                    </div>
                    <!-- Remove Sorting buttons if not applicable -->
                    <!-- <div class="flex gap-2 max-sm:mt-2"> ... buttons ... </div> -->
                </div>

                <!-- Grid for Liked Novels -->
                <div v-if="likedNovels.length > 0" class="grid container max-sm:grid-cols-2 gap-2">
                    <!-- Use HistoryCard, passing the combined liked novel object -->
                    <HistoryCard
                        v-for="(likedEntry, index) in likedNovels"
                        :key="likedEntry.novelId" 
                        :book="likedEntry"
                        :rank="index + 1" 
                        :formatDate="formatDate"
                         />
                </div>

                <!-- Pagination -->
                <PagePagination v-if="totalPages > 1"
                    :currentPage="currentPage + 1"
                    :totalPages="totalPages"
                    @previousPage="previousPage"
                    @nextPage="nextPage"
                    @goToPage="handlePageChange($event - 1)"
                    />
            </div>

            <!-- Right Sidebar (Adapt or Remove) -->
            <div class="max-sm:hidden lg:w-3/12">
                <!-- Keep RecommendedStories/TopSelection if they are generic, otherwise remove/adapt -->
                <div class="mb-4 p-4 bg-white rounded-lg border border-gray-700">
                     <h2 class="text-xl font-fbold text-blue-600">Truyện bạn có thể thích</h2>
                     <hr class="border-t-2 border-gray-300 my-2" />
                     <!-- Replace dummy data loop -->
                     <p class="text-gray-500 text-sm">Recommendation feature coming soon.</p>
                     <!-- <div v-for="(story, index) in stories" ...> ... </div> -->
                 </div>

                 <!-- Remove TopSelection if filtering logic is removed -->
                 <!-- <div class="h-min p-4 bg-white rounded-lg border border-gray-700"> ... TopSelection links ... </div> -->
            </div>
        </div>
    </div>
</template>

<style scoped>
/* Keep relevant styles */
.red-custom { /* If still needed */
    color: #c66264;
}

.background-img {
    background-image: url("../../assets/images/bg-1.png");
    background-size: cover;
    background-position: center;
}

@media screen and (min-width: 450px) and (max-width: 640px) {
    .container {
        display: grid;
        grid-template-columns: repeat(3, 1fr);
        gap: 1px;
    }
}
</style>