import { getChaptersByIds } from "../services/contentService";

export default {
    data() {
        return {
            chapters: [],
        };
    },

    methods: { 

        async fetchChapterById(chapterIds) {
            try {
                if (!chapterIds || chapterIds.length === 0) {
                    console.log("No chapter IDs provided.");
                    return;
                }

                console.log("Fetching chapters for IDs:", chapterIds);
                const response = await getChaptersByIds(chapterIds); // Batch API call
                this.chapters = response.payload || []; // Set chapters to the response payload
                console.log("Fetched chapters:", this.chapters);
            } catch (error) {
                console.error("Error fetching chapters:", error);
                this.chapters = []; // Reset chapters on error
            }
        },
    },

};
