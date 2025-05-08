<script>
import HistoryCard from "../../components/storycard/HistoryCard.vue";
import PagePagination from "../../components/PagePagination.vue";
import TopSelection from "../../components/TopSelection.vue";
import { getWatchedHistory } from "../../services/accountService";
import { getNovelsByNovelIds } from "../../services/contentService";
// Optional: Import a date formatting library if needed
// import { format } from 'date-fns';

export default {
    components: {
        HistoryCard,
        PagePagination,
        TopSelection,
    },

    data() {
        return {
            historyNovels: [], // Will store combined novel details + history info
            isLoading: false,
            error: null,
            currentPage: 0,
            totalPages: 0,
            pageSize: 10,
            totalElements: 0,
            currentAccountId: this.$store.state.user.accountId, // <<<--- !!! REPLACE WITH ACTUAL ACCOUNT ID !!!
        };
    },

    computed: {
        routeBasedTitle() {
            return "";
        },
    },

    methods: {
        async fetchHistoryAndNovels() {
            // ... (validation and loading setup as before) ...
            if (!this.currentAccountId) {
                console.error("Account ID is missing!");
                this.error = "Account ID is required to fetch history.";
                this.isLoading = false; // Stop loading if no ID
                return;
            }

            this.isLoading = true;
            this.error = null;
            this.historyNovels = []; // Clear previous results

            try {
                // 1. Fetch Watched History
                const historyResponse = await getWatchedHistory(
                    this.currentAccountId,
                    this.currentPage,
                    this.pageSize
                );
                if (historyResponse && historyResponse.payload && historyResponse.payload.content) {
                    const historyItems = historyResponse.payload.content; // e.g., [{ novelId, chapterId, time }, ...]
                    this.totalPages = historyResponse.payload.totalPages || 0;
                    this.totalElements = historyResponse.payload.totalElements || 0;

                    if (historyItems.length > 0) {
                        // 2. Fetch Novel Details using the history payload content
                        const novelsResponse = await getNovelsByNovelIds(historyItems); // Pass the original history items

                        if (novelsResponse && novelsResponse.payload) {
                            const novelDetailsList = novelsResponse.payload; // e.g., [{ novelId, title, coverArt, ...}, ...]

                            // --- MERGE DATA ---
                            const combinedHistory = historyItems.map(historyItem => {
                                // Find the matching novel detail
                                const novelDetail = novelDetailsList.find(
                                    detail => detail.novelId === historyItem.novelId
                                );

                                if (novelDetail) {
                                    // Return a new object combining novel details and specific history info
                                    return {
                                        ...novelDetail, // Spread all properties from novel detail
                                        lastReadChapterId: historyItem.chapterId, // Add specific chapter ID
                                        lastReadTime: historyItem.time, // Add specific read time (timestamp)
                                    };
                                } else {
                                    console.warn(`Novel details not found for novelId: ${historyItem.novelId}`);
                                    // Optionally return a placeholder or the historyItem itself if details are missing
                                    return {
                                        novelId: historyItem.novelId,
                                        lastReadChapterId: historyItem.chapterId,
                                        lastReadTime: historyItem.time,
                                        title: `Novel ${historyItem.novelId} (Details Missing)`, // Placeholder title
                                        // Add other fallback properties if needed by HistoryCard
                                        totalViews: 0,
                                        totalLikes: 0,
                                        genreList: [],
                                        chapterCount: 0,
                                        description: 'Details could not be loaded.',
                                        coverArt: '/path/to/placeholder-image.png' // Placeholder image
                                    };
                                }
                            }).filter(item => item !== null); // Filter out any potential nulls if needed

                            // Assign the merged data
                            this.historyNovels = combinedHistory;

                            // <<<--- CONSOLE LOG AS REQUESTED (now contains merged data) --- >>>
                            console.log("Processed History with Novel Details:", this.historyNovels);
                            // <<<------------------------------------------------------------- >>>

                        } else {
                            console.warn("Received no payload from /novel/by-ids");
                            this.historyNovels = [];
                        }
                    } else {
                        console.log("User has no watched history for this page.");
                        this.historyNovels = [];
                    }
                } else {
                    console.warn("Received no payload or content from /account/watched");
                    this.historyNovels = [];
                    this.totalPages = 0;
                    this.totalElements = 0;
                }

            } catch (err) {
                // ... (error handling as before) ...
                 console.error("Failed to fetch history or novel details:", err);
                 this.error = err.message || "An error occurred while fetching data.";
                 this.historyNovels = [];
            } finally {
                this.isLoading = false;
            }
        },

        // --- Pagination Handlers (keep as before or adapt) ---
        previousPage() {
            if (this.currentPage > 0) {
                this.currentPage--;
                this.fetchHistoryAndNovels();
            }
        },
        nextPage() {
            if (this.currentPage < this.totalPages - 1) {
                this.currentPage++;
                this.fetchHistoryAndNovels();
            }
        },
        handlePageChange(newPage) {
             if (newPage >= 0 && newPage < this.totalPages) {
                 this.currentPage = newPage;
                 this.fetchHistoryAndNovels();
             }
        },

        // --- Helper to format timestamp ---
        formatDate(timestamp) {
            if (!timestamp) return 'N/A';
            try {
                // Basic formatting, consider using a library for more robust formatting
                const date = new Date(timestamp);
                 if (isNaN(date.getTime())) { // Check if the date is valid
                    return 'Invalid Date';
                }
                return date.toLocaleDateString('vi-VN', { // Vietnamese locale
                    day: '2-digit',
                    month: '2-digit',
                    year: 'numeric'
                });
            } catch (e) {
                console.error("Error formatting date:", e);
                return 'Error';
            }
        }
    },

    mounted() {
        this.fetchHistoryAndNovels();
    },
};
</script>

<template>
    <!-- ... (v-if loading/error, outer divs, etc. remain the same) ... -->
    <div class="background-img text-gray-800 p-2 sm:p-8 min-h-screen">
        <!-- Carousel -->
        <div class="w-full max-w-7xl mx-auto py-1 mt-20">

        </div>
        <!-- History Section -->
        <div v-if="!isLoading && !error" class="mt-2 flex flex-col lg:flex-row lg:mx-8 gap-4">
             <div class="lg:w-9/12 h-full items-start px-2 sm:px-4 md:px-8 py-4 bg-white rounded-lg border-2 border-black">
                 <!-- ... (Header section with title and buttons) ... -->
                <div class="flex flex-col sm:flex-row items-center justify-between mb-4">
                     <div class="">
                        <h2 class="text-2xl font-bold text-red-700">
                            TRUYỆN BẠN ĐÃ ĐỌC {{ routeBasedTitle }}
                        </h2>
                        <p v-if="totalElements === 0 && !isLoading" class="text-gray-600 mt-2">Bạn chưa đọc truyện nào gần đây.</p>
                    </div>
                    <div v-if="totalElements > 0" class="flex gap-2 max-sm:mt-2">
                        <button class="bg-yellow-400 hover:bg-yellow-500 text-black py-1 px-4 rounded shadow border border-black">
                            Gần đây nhất
                        </button>
                        <button class="bg-yellow-400 hover:bg-yellow-500 text-black py-1 px-4 rounded shadow border border-black">
                            Đọc lâu nhất
                        </button>
                    </div>
                </div>

                <!-- Use historyNovels here -->
                <div v-if="historyNovels.length > 0" class="grid container max-sm:grid-cols-2 gap-2">
                    <!-- Pass the combined object as 'book' prop -->
                    <!-- The 'rank' prop seems unused in HistoryCard, passing index+1 for now -->
                    <HistoryCard
                        v-for="(historyEntry, index) in historyNovels"
                        :key="historyEntry.novelId + '-' + historyEntry.lastReadChapterId"
                        :book="historyEntry"
                        :rank="index + 1"
                        :formatDate="formatDate"
                         /> <!-- Pass formatDate method as prop -->
                </div>

                 <!-- Pagination -->
                <PagePagination v-if="totalPages > 1"
                    :currentPage="currentPage + 1"
                    :totalPages="totalPages"
                    @previousPage="previousPage"
                    @nextPage="nextPage"
                    @goToPage="handlePageChange($event - 1)"  />
             </div>

            <!-- Right Sidebar (keep as is) -->
             <div class="max-sm:hidden lg:w-3/12">
                 <!-- ... (RecommendedStories / TopSelection) ... -->
                  <div class="mb-4 p-4 bg-white rounded-lg border border-gray-700">
                    <h2 class="text-xl font-fbold text-blue-600">
                        Truyện bạn có thể thích
                    </h2>
                    <hr class="border-t-2 border-gray-300 my-2" />
                     <p class="text-gray-500 text-sm">Recommendation feature coming soon.</p>
                </div>
                <TopSelection />
             </div>
        </div>
    </div>
</template>

<style scoped>
/* (Keep existing styles) */
.color-custom {
    background-color: #f6b93b;
}

.color-custom:hover {
    background-color: rgb(238, 162, 54);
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