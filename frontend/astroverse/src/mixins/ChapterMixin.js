import { getChapterById } from "../services/contentService";

export default {
    data() {
        return {
            chapters: [],
        };
    },

    methods: {
        async fetchChapterById(chapterIds) {
            try {
                if (!chapterIds) {
                    console.log("No chapter found");
                }

                // console.log("Chapter IDs: ", chapterIds);

                const promises = chapterIds.map((id) => getChapterById(id));
                const responses = await Promise.all(promises);
                this.chapters = responses.map((response) => response.payload);

                // console.log("Chapters: ", this.chapters);

            } catch (error) {
                console.log("Get chapter failed: ", error);
                return;
            }
        },
    },

};
