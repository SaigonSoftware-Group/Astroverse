import { getNovels, getNovelsByGenre, getNovelsByTopViewsWithLimit, getNovelsByTopLikesWithLimit } from "../services/contentService";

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

        async fetchNovelsByGenre(genreId) {
            try {
                const response = await getNovelsByGenre(genreId);
                console.log("Fetch all novels by genre is successfully", response);

                this.novels = response.payload.content;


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
        }
    },

};
