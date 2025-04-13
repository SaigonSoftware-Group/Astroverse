import { getNovelsPaginated, getNovelsByGenre } from '../services/contentService'; // Adjust the import path as necessary
import {getNovelsByTopViews, getNovelsByTopLikes, getNovelsByTopUpVotes, getNovelsByTopFollows } from '../services/contentService'; // Adjust the import path as necessary


export default {
    data() {
        return {
            pagination: {
                recentList: {
                    currentPage: 1,
                    numberOfItems: 6, // Number of items per page
                    totalPages: 0, // Total pages from the backend
                    items: [], // Fetched items
                },
                recommendList: {
                    currentPage: 1,
                    numberOfItems: 6,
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

                console.log("Fetching novels by genre...");
                const response = await getNovelsByGenre(genreId, currentPage - 1, numberOfItems);
                console.log("Fetched novels by genre:", response.payload);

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

                console.log(`Fetching ${listType}...`);
                const response = await getNovelsPaginated(currentPage - 1, numberOfItems);
                console.log(`Fetched ${listType}:`, response.payload);

                const data = response.payload;
                this.pagination[listType].items = data.content; // Items for the current page
                this.pagination[listType].totalPages = data.totalPages; // Total pages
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
                    console.log(`Fetched ${topType}:`, response.payload);
                } else if (topType === 'topLikes') {
                    response = await getNovelsByTopLikes(currentPage - 1, numberOfItems);
                    console.log(`Fetched ${topType}:`, response.payload);
                } else if (topType === 'topUpVotes') {
                    response = await getNovelsByTopUpVotes(currentPage - 1, numberOfItems);
                    console.log(`Fetched ${topType}:`, response.payload);
                } else if (topType === 'topFollows') {
                    response = await getNovelsByTopFollows(currentPage - 1, numberOfItems);
                    console.log(`Fetched ${topType}:`, response.payload);
                }
                else {
                    console.error(`Unknown top type: ${topType}`);
                    return;
                }
                const data = response.payload;
                this.pagination['rankingNovels'].items = data.content; // Items for the current page
                this.pagination['rankingNovels'].totalPages = data.totalPages; // Total pages

                console.log(this.pagination['rankingNovels']);

            } catch (error) {
                console.error(`Error fetching ${topType}:`, error);
            }
        },

        async nextPage(listType) {
            if (this.pagination[listType].currentPage < this.pagination[listType].totalPages) {
                this.pagination[listType].currentPage++;
                if (listType === 'novelByGenre') {
                    await this.fetchNovelsByGenre(this.$store.getters.genreId);
                } else {
                    await this.fetchNovelsPaginated(listType);
                }
            }
        },

        async previousPage(listType) {
            if (this.pagination[listType].currentPage > 1) {
                this.pagination[listType].currentPage--;
                if (listType === 'novelByGenre') {
                    await this.fetchNovelsByGenre(this.$store.getters.genreId);
                } else {
                    await this.fetchNovelsPaginated(listType);
                }
            }
        },
    },




};