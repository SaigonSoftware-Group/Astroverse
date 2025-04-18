<script>
import XStoryCard from "../../components/storycard/XStoryCard.vue"; // Assuming you might use this later
import HistoryCard from "../../components/storycard/HistoryCard.vue";
import PagePagination from "../../components/PagePagination.vue";
import TopSelection from "../../components/TopSelection.vue";

// Import the necessary service functions
import { getWatchedHistory } from "../../services/accountService";
import { getNovelsByNovelIds } from "../../services/contentService";

export default {
    components: {
        // XStoryCard, // Keep if needed
        HistoryCard,
        PagePagination,
        TopSelection,
    },

    data() {
        return {
            historyNovels: [], // To store the final novel details
            isLoading: false, // Optional: for loading state
            error: null, // Optional: for error handling
            currentPage: 0, // API uses 0-based indexing
            totalPages: 0,
            pageSize: 10, // Adjust as needed
            totalElements: 0,
            // --- IMPORTANT: You need to get the actual accountId ---
            // Replace this with how you actually get the logged-in user's ID
            // Example: from Vuex store, props, local storage, etc.
            currentAccountId: "ACC0000001", // <<<--- !!! REPLACE WITH ACTUAL ACCOUNT ID !!!
        };
    },

    computed: {
        // Example computed property (not strictly needed for the request)
        routeBasedTitle() {
            // Placeholder for potential future use based on route params
            return "";
        },
        // You don't seem to have 'novels' or 'stories' in data(),
        // so these computed properties or loops in the template might need adjustment
        // based on where 'novels' and 'stories' should come from.
        // For this task, we focus on 'historyNovels'.
    },

    methods: {
        async fetchHistoryAndNovels() {
            if (!this.currentAccountId) {
                console.error("Account ID is missing!");
                this.error = "Account ID is required to fetch history.";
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
                    const historyPayloadContent = historyResponse.payload.content;
                    this.totalPages = historyResponse.payload.totalPages || 0;
                    this.totalElements = historyResponse.payload.totalElements || 0;

                    if (historyPayloadContent.length > 0) {
                        // 2. Fetch Novel Details using the history payload
                        const novelsResponse = await getNovelsByNovelIds(historyPayloadContent);

                        if (novelsResponse && novelsResponse.payload) {
                            // Assign the fetched novel details to our data property
                            this.historyNovels = novelsResponse.payload;

                            // <<<--- CONSOLE LOG AS REQUESTED --- >>>
                            console.log("Fetched Novel Details for History:", this.historyNovels);
                            // <<<------------------------------------ >>>

                        } else {
                            console.warn("Received no payload from /novel/by-ids");
                            this.historyNovels = []; // Ensure it's an empty array
                        }
                    } else {
                        console.log("User has no watched history.");
                        this.historyNovels = []; // No history items
                    }
                } else {
                    console.warn("Received no payload or content from /account/watched");
                    this.historyNovels = [];
                    this.totalPages = 0;
                    this.totalElements = 0;
                }

            } catch (err) {
                console.error("Failed to fetch history or novel details:", err);
                this.error = err.message || "An error occurred while fetching data.";
                this.historyNovels = []; // Clear on error
            } finally {
                this.isLoading = false;
            }
        },

        // Basic Pagination Handlers (adapt as needed)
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

        // --- Adapt the pagination methods to your specific component logic ---
        // The 'listType' parameter seems unused in your original code, removed for clarity here.
        // Re-add if it serves a purpose in your full component.
        handlePageChange(newPage) { // Example using a direct page number
             if (newPage >= 0 && newPage < this.totalPages) {
                 this.currentPage = newPage;
                 this.fetchHistoryAndNovels();
             }
        }
    },

    mounted() {
        // Fetch data when the component is mounted
        this.fetchHistoryAndNovels();
    },
};
</script>

<template>
    <div class="background-img text-gray-800 p-2 sm:p-8 min-h-screen">
        <!-- Optional: Loading Indicator -->
        <div v-if="isLoading" class="text-center mt-20">Loading history...</div>

        <!-- Optional: Error Message -->
        <div v-if="error" class="text-center mt-20 text-red-600 bg-white p-4 rounded border border-red-700">
            Error: {{ error }}
        </div>

        <!-- Carousel (Keep as is) -->
        <div class="w-full max-w-7xl mx-auto py-1 mt-20">
            <!-- Placeholder for Carousel -->
        </div>

        <!-- Header Section -->
        <div v-if="!isLoading && !error" class="mt-2 flex flex-col lg:flex-row lg:mx-8 gap-4">
            <!-- History Section -->
            <div class="lg:w-9/12 h-full items-start px-2 sm:px-4 md:px-8 py-4 bg-white rounded-lg border-2 border-black">
                <div class="flex flex-col sm:flex-row items-center justify-between mb-4">
                    <div class="">
                        <h2 class="text-2xl font-bold text-red-700">
                            TRUYỆN BẠN ĐÃ ĐỌC {{ routeBasedTitle }}
                        </h2>
                        <p v-if="totalElements === 0" class="text-gray-600 mt-2">Bạn chưa đọc truyện nào gần đây.</p>
                    </div>
                    <!-- Bộ lọc (Keep as is, functionality not implemented here) -->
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
                     <!-- Make sure HistoryCard expects the novel object format from historyNovels -->
                    <HistoryCard v-for="(novelDetail) in historyNovels" :key="novelDetail.novelId" :novel="novelDetail" />
                </div>

                <!-- Pagination - Bind to component data -->
                 <PagePagination v-if="totalPages > 1"
                    :currentPage="currentPage + 1"  
                    :totalPages="totalPages"
                    @previousPage="previousPage"
                    @nextPage="nextPage"
                    @goToPage="handlePageChange($event - 1)"  /> <!-- Adjust event handling based on PagePagination component -->

            </div>

            <!-- Right Sidebar (Keep as is, data sources need review) -->
            <div class="max-sm:hidden lg:w-3/12">
                <!-- RecommendedStories -->
                <div class="mb-4 p-4 bg-white rounded-lg border border-gray-700">
                    <h2 class="text-xl font-fbold text-blue-600">
                        Truyện bạn có thể thích
                    </h2>
                    <hr class="border-t-2 border-gray-300 my-2" />
                    <!-- Ensure 'stories' data is populated elsewhere or remove loop -->
                    <!-- <div v-for="(story, index) in stories" :key="index" class="flex gap-3 py-2 border-b"> ... </div> -->
                     <p class="text-gray-500 text-sm">Recommendation feature coming soon.</p>
                </div>

                <!-- Top Selection -->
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