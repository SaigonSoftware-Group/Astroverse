import { getNovels, getNovelById, getNovelsByGenre, getNovelsByTopViewsWithLimit, getNovelsByTopLikesWithLimit, updateNovelById } from "../services/contentService";
import { getRecommendedNovels, getRecommendedNovelsWithCondition } from "../services/recommendService";

export default {
    data() {
        return {
            rankingNovels: {
                topViews: [],
                topLikes: [],
                topFollows: [],
                topRecommends: [],
            },
            novels: [],

            recommendedNovels: [],
        };
    },

    methods: {
        async fetchNovels() {
            try {
                const response = await getNovels();
                console.log("Fetch all novels is successfully", response);

                this.novels = response.payload;

                // this.sortNovelsBy('views');
                // this.sortNovelsBy('likes');
                // this.sortNovelsBy('follows');
                // this.sortNovelsBy('recommends');


            } catch (error) {
                console.error("Get list Novel failed:", error);
            }
        },

        async fetchNovelById(novelId) {
            try {
                console.log("Fetch novel by ID: ", novelId);
                const response = await getNovelById(novelId);
                return response.payload;

            } catch (error) {
                console.log("Get novel failed: ", error);
            }
        },

        async fetchNovelsByIds(novelIds) {
            try {
                const novelDetails = await Promise.all(
                    novelIds.map((id) => this.fetchNovelById(id))
                );
                console.log("Fetched novel details:", novelDetails);
                this.recommendedNovels = novelDetails;
            } catch (error) {
                console.error("Error fetching novels:", error);
            }
        },

        async fetchNovelsByGenre(genreId) {
            try {
                const response = await getNovelsByGenre(genreId);
                console.log("Fetch all novels by genre is successfully", response);

                this.novels = response.payload;

            } catch (error) {
                console.error("Get list Novel by genre failed:", error);
            }
        },

        async fetchNovelsByTop(topType, limit) {
            try {
                if (topType === 'topViews') {
                    const reponse = await getNovelsByTopViewsWithLimit(limit);
                    this.rankingNovels.topViews = reponse.payload;
                    this.$store.dispatch('updateRanking', { type: 'topViews', novels: reponse.payload });

                } else {
                    const reponse = await getNovelsByTopLikesWithLimit(limit);
                    this.rankingNovels.topLikes = reponse.payload;
                    this.$store.dispatch('updateRanking', { type: 'topLikes', novels: reponse.payload });
                }

            } catch (error) {
                console.error("Get list Novel by top failed:", error);

            }
        },

        async editNovel(novelId, novelData) {
            try {
                const response = await updateNovelById(novelId, novelData);
                console.log("Edit novel is successfully", response);
                return response;
            } catch (error) {
                console.error("Edit novel failed:", error);
            }
        },


        /// AI recommend novels
        async fetchRecommendedNovelsWithLimit(limit) {
            try {
                const response = await getRecommendedNovels(limit);
                console.log("Fetch recommended novels is successfully", response);

                this.recommendedNovels = response.payload;

            } catch (error) {
                console.error("Get recommended novels failed:", error);

            }
        },

        async fetchRecommendedNovelsWithCondition(userId, novelTitle, limit, timeout = 10000) {
            const controller = new AbortController();
            const signal = controller.signal;

            const timeoutId = setTimeout(() => controller.abort(), timeout);

            try {
                const response = await getRecommendedNovelsWithCondition(userId, novelTitle, limit, signal);
                clearTimeout(timeoutId);
                console.log("✅ Fetch recommended novels with condition is successfully", response);
                this.recommendedNovels = response.payload;
                return response.payload;
            } catch (error) {
                clearTimeout(timeoutId); // Clear timeout on error
                
                // Handle axios cancel error (có thể là AbortError hoặc ERR_CANCELED)
                if (error.name === "AbortError" || error.code === "ERR_CANCELED" || error.name === "CanceledError" || error.message === "canceled") {
                    console.warn(`⏱️ Recommendation request timed out or canceled after ${timeout}ms. Using fallback data.`);
                    this.recommendedNovels = [];
                    return []; // Trả về mảng rỗng khi timeout/canceled
                } 
                
                // Handle other errors
                console.error("❌ Get recommended novels with condition failed:", error.message || error);
                
                // Return empty array instead of throwing to prevent UI crash
                this.recommendedNovels = [];
                return [];
            }
        }

    },


};
