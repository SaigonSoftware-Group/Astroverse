import { uploadImage, getAccountById, updateAccount, createPinCode } from "../../services/accountService";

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

        async fetchAccountById(id) {
            try {
                console.log("Fetching user by ID:", id);
                const response = await getAccountById(id);
                console.log("Get user by ID is successfully", response);

                return response.payload; // Assuming the response contains the author data

            } catch (error) {
                console.error("Get user by ID failed:", error);
                throw error;
            }
        },

        async updateUserInfo(data) {
            try {
                const response = await updateAccount(data);
                console.log("Update user info is successfully", response);
                return response;   
            } catch (error) {
                console.error("Update user info failed:", error);
                throw error;
            }
        },

        async createPinCode(accountId, pinCode, password) {
            try {
                const response = await createPinCode(accountId, pinCode, password);
                console.log("Create pin code is successfully", response);
                return response;   
            } catch (error) {
                console.error("Create pin code failed:", error);
                throw error;
            }
        }
    },

};
