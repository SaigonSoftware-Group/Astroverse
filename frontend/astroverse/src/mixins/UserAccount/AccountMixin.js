import { uploadImage, getAccountById } from "../../services/accountService";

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

        async uploadImage(file) {
            try {
                const response = await uploadImage(file);
                console.log("Upload image is successfully", response);

                return response.payload; // Assuming the response contains the uploaded image URL

            } catch (error) {
                console.error("Upload image failed:", error);
                throw error;
            }
        },

        async fetchAuthorById(authorId) {
            try {
                const response = await getAccountById(authorId);
                console.log("Get author by ID is successfully", response);

                return response.payload; // Assuming the response contains the author data

            } catch (error) {
                console.error("Get author by ID failed:", error);
                throw error;
            }
        }
    },

};
