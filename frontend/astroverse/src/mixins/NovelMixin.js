import { getNovels, getNovelsByGenre } from "../services/contentService";

export default {
    data() {
        return {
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
        }
    },

};
