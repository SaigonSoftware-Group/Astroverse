import { getNovelsPaginated, getNovelsApproved, getNovelsByGenre, getNovelsByKeyWord } from '../services/contentService'; // Adjust the import path as necessary
import { getNovelsByTopViews, getNovelsByTopLikes, getNovelsByTopUpVotes, getNovelsByTopFollows } from '../services/contentService'; // Adjust the import path as necessary
import ScrollSmooth from './Behavior/ScrollSmooth';
import { getUsersPaginated } from '../services/accountService'
import { getTransactionHistory, getUserTransactionHistory } from '../services/transactionService';

export default {
    mixins: [ScrollSmooth], // Include the ScrollSmooth mixin for smooth scrolling behavior
    props: {
        isCrollToTop: {
            type: Boolean,
            require: false,
            default: false,
        },
    },
    data() {
        return {
            pagination: {
                recentList: {
                    currentPage: 1,
                    numberOfItems: 5, // Number of items per page
                    totalPages: 0, // Total pages from the backend
                    items: [], // Fetched items
                },

                recentAllList: {
                    currentPage: 1,
                    numberOfItems: 12, // Number of items per page
                    totalPages: 0, // Total pages from the backend
                    items: [], // Fetched items
                },

                recommendList: {
                    currentPage: 1,
                    numberOfItems: 6,
                    totalPages: 0,
                    items: [],
                },

                recommendAllList: {
                    currentPage: 1,
                    numberOfItems: 12,
                    totalPages: 0,
                    items: [],
                },

                chapterList: {
                    currentPage: 1,
                    numberOfItems: 10,
                    totalPages: 0,
                    items: [],
                },
                novelByGenre: {
                    currentPage: 1,
                    numberOfItems: 6,
                    totalPages: 0,
                    items: [],
                },

                rankingNovels: {
                    currentPage: 1,
                    numberOfItems: 10,
                    totalPages: 0,
                    items: [],
                },

                searchNovels: {
                    currentPage: 1,
                    numberOfItems: 15,
                    totalPages: 0,
                    items: [],
                },

                novelsManagement: {
                    currentPage: 1,
                    numberOfItems: 10,
                    totalElements: 0,
                    totalPages: 0,
                    items: [],
                },

                usersManagement: {
                    currentPage: 1,
                    numberOfItems: 10,
                    totalElements: 0,
                    totalPages: 0,
                    items: [],
                },

                transactionManagement: {
                    currentPage: 1,
                    numberOfItems: 10,
                    totalPages: 0,
                    items: [],
                },

                searchTrans: {
                    currentPage: 1,
                    numberOfItems: 10,
                    totalPages: 0,
                    items: [],
                },
                userTransactions: {
                    currentPage: 1,
                    numberOfItems: 10, // Default page size for user transactions
                    totalPages: 0,
                    items: [],
                    isLoading: false,
                    error: null,
                },
                pendingNovels: {
                    currentPage: 1,
                    numberOfItems: 10,
                    totalPages: 0,
                    items: [],
                    isLoading: false,
                    error: null,
                }
            },
        };
    },

    computed: {

    },

    methods: {
        async fetchNovelsByGenre(genreId) {

            this.$store.dispatch('updateGenreId', genreId); // Set the genre ID in the store

            const { currentPage, numberOfItems } = this.pagination['novelByGenre'];
            try {

                // console.log("Fetching novels by genre...");
                const response = await getNovelsByGenre(genreId, currentPage - 1, numberOfItems);
                // console.log("Fetched novels by genre:", response.payload);

                const data = response.payload;
                this.pagination['novelByGenre'].items = data.content; // Items for the current page
                this.pagination['novelByGenre'].totalPages = data.totalPages; // Total pages
            } catch (error) {
                console.error(`Error fetching ${listType}:`, error);
            }
        },

        async fetchNovelsPaginated(listType) {
            const { currentPage, numberOfItems } = this.pagination[listType];
            try {
                let response;
                // console.log(`Fetching ${listType}...`);
                if (listType === 'recentList' || listType === 'recentAllList') {
                    response = await getNovelsApproved(currentPage - 1, numberOfItems, ['updated', 'desc']);
                } else if (listType === 'recommendList' || listType === 'recommendAllList') {
                    response = await getNovelsApproved(currentPage - 1, numberOfItems, ['totalUpvotes', 'desc']);
                } else {
                    response = await getNovelsPaginated(currentPage - 1, numberOfItems, ['created', 'desc']);
                }
                // console.log(`Fetched ${listType}:`, response.payload);
                

                const data = response.payload;
                this.pagination[listType].items = data.content; // Items for the current page
                if (listType === 'novelsManagement') {
                    this.pagination[listType].totalElements = data.totalElements; // Total elements for management
                }
                this.pagination[listType].totalPages = data.totalPages; 

                // Lưu vào Vuex
                if (listType === 'recentList') {
                    this.$store.dispatch('updateRecentList', this.pagination[listType]);
                } else if (listType === 'recommendList') {
                    this.$store.dispatch('updateRecommendList', this.pagination[listType]);
                }

            } catch (error) {
                console.error(`Error fetching ${listType}:`, error);
            }
        },

        async fetchNovelByTop(topType) {
            const { currentPage, numberOfItems } = this.pagination['rankingNovels'];
            try {
                let response;
                if (topType === 'topViews') {
                    response = await getNovelsByTopViews(currentPage - 1, numberOfItems);
                    // console.log(`Fetched ${topType}:`, response.payload);
                } else if (topType === 'topLikes') {
                    response = await getNovelsByTopLikes(currentPage - 1, numberOfItems);
                    // console.log(`Fetched ${topType}:`, response.payload);
                } else if (topType === 'topUpVotes') {
                    response = await getNovelsByTopUpVotes(currentPage - 1, numberOfItems);
                    // console.log(`Fetched ${topType}:`, response.payload);
                } else if (topType === 'topFollows') {
                    response = await getNovelsByTopFollows(currentPage - 1, numberOfItems);
                    // console.log(`Fetched ${topType}:`, response.payload);
                }
                else {
                    console.error(`Unknown top type: ${topType}`);
                    return;
                }
                const data = response.payload;
                this.pagination['rankingNovels'].items = data.content; // Items for the current page
                this.pagination['rankingNovels'].totalPages = data.totalPages; // Total pages

                // console.log(this.pagination['rankingNovels']);

                // Save to Vuex
                // if (topType === "topViews") {
                //     this.$store.dispatch('updateRanking', { type: 'topViews', novels: data.content });
                // } else if (topType === "topLikes") {
                //     this.$store.dispatch('updateRanking', { type: 'topLikes', novels: data.content });
                // } else if (topType === "topUpVotes") {
                //     this.$store.dispatch('updateRanking', { type: 'topUpVotes', novels: data.content });
                // } else if (topType === "topFollows") {
                //     this.$store.dispatch('updateRanking', { type: 'topFollows', novels: data.content });
                // }

            } catch (error) {
                console.error(`Error fetching ${topType}:`, error);
            }
        },

        async fetchNovelsByKeyWord(searchKeyword) {
            const { currentPage, numberOfItems } = this.pagination['searchNovels'];
            try {
                // console.log(`Fetching searchNovels}...`);
                const response = await getNovelsByKeyWord(currentPage - 1, numberOfItems, searchKeyword);
                // console.log(`Fetched searchNovels:`, response.payload);

                const data = response.payload;
                this.pagination['searchNovels'].items = data.content; // Items for the current page
                this.pagination['searchNovels'].totalPages = data.totalPages; // Total pages
            } catch (error) {
                console.error(`Error fetching searchNovels:`, error);
            }
        },

        async fetchUsersPaginated() {
            const { currentPage, numberOfItems } = this.pagination['usersManagement'];
            try {
                // console.log(`Fetching usersManagement...`);
                const response = await getUsersPaginated(currentPage - 1, numberOfItems);
                // console.log(`Fetched usersManagement:`, response.payload);

                const data = response.payload;
                this.pagination['usersManagement'].items = data.content; // Items for the current page
                this.pagination['usersManagement'].totalPages = data.totalPages; // Total pages
            } catch (error) {
                console.error(`Error fetching usersManagement:`, error);
            }
        },

        async fetchTransactionData() {
            const { currentPage, numberOfItems } = this.pagination['transactionManagement'];
            try {
                // console.log(`Fetching TransactionManagement...`);
                const response = await getTransactionHistory(currentPage - 1, numberOfItems);
                // console.log(`Fetched TransactionManagement:`, response.payload);

                const data = response.payload;
                this.pagination['transactionManagement'].items = data.content; // Items for the current page
                this.pagination['transactionManagement'].totalPages = data.totalPages; // Total pages
            } catch (error) {
                console.error(`Error fetching transactionManagement:`, error);
            }
        },
        async fetchUserTransactionData() {
            const listState = this.pagination.userTransactions;
            // --- This method relies on the consuming component providing `userIdForApi` ---
             if (!this.userIdForApi) { // Accessing computed property expected from component
                listState.error = "User ID not available.";
                console.error("fetchUserTransactionData: userIdForApi is missing in the component context.");
                return;
            }
            listState.isLoading = true;
            listState.error = null;

            try {
                // console.log(`Fetching user transactions for ${this.userIdForApi}, page ${listState.currentPage}...`);
                const response = await getUserTransactionHistory(this.userIdForApi, listState.currentPage - 1, listState.numberOfItems);
                // console.log("Fetched user transactions:", response); // Check raw response

                 // Adjust based on getUserTransactionHistory's actual response structure
                 // Assuming it returns { content: [], totalPages: X, number: Y } like others
                 const data = response; // Or response.payload if nested
                 if (data && data.payload.content !== undefined) {
                    listState.items = data.payload.content;
                    listState.totalPages = data.payload.totalPages;
                    listState.currentPage = data.payload.number + 1; // API is 0-based, we use 1-based
                 } else {
                     console.warn("Unexpected user transaction response structure:", response);
                     listState.items = [];
                     listState.totalPages = 0;
                     listState.error = "Invalid data format received.";
                 }

            } catch (error) {
                console.error("Failed to fetch user transactions:", error);
                listState.error = "Could not load transaction history.";
                listState.items = [];
                listState.totalPages = 0;
            } finally {
                listState.isLoading = false;
            }
        },
        async nextPage(listType) {
            if (this.isCrollToTop) {
                console.log("Scrolling to top..."); // Log the action of scrolling to top
                this.scrollToTop(); 
            }
            if (this.pagination[listType].currentPage < this.pagination[listType].totalPages) {
                this.pagination[listType].currentPage++;
                this.checkTypeToCallFucntion(listType);
            }
        },

        async previousPage(listType) {
            if (this.isCrollToTop) {
                console.log("Scrolling to top..."); // Log the action of scrolling to top
                this.scrollToTop();
            }

            if (this.pagination[listType].currentPage > 1) {
                this.pagination[listType].currentPage--;
                this.checkTypeToCallFucntion(listType);
            }
        },

        async goToPage(listType, pageNumber) {
            if (this.isCrollToTop) {
                console.log("Scrolling to top..."); // Log the action of scrolling to top
                this.scrollToTop();
            }

            if (pageNumber >= 1 && pageNumber <= this.pagination[listType].totalPages) {
                this.pagination[listType].currentPage = pageNumber;
                this.checkTypeToCallFucntion(listType);
            }
        },

        async checkTypeToCallFucntion(listType) {
            if (listType === 'novelByGenre') {
                await this.fetchNovelsByGenre(this.$store.getters.genreId);
            }
            else if (
                listType !== 'transactionManagement' &&
                listType !== 'pendingNovels'
            ) {
                await this.fetchNovelsPaginated(listType);
            }
        },
    },

};