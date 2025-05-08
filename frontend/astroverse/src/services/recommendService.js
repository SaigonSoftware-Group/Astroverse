import axios from "../config/axios";

// recommend novel with AI
// Get recommended novels based on user preferences (non-logged in users)
export const getRecommendedNovels = async (limit) => {
    try {
        const response = await axios.get(`/recommendations/newbie?limit=${limit}`);
        return response.data;
    } catch (error) {
        console.error("Error getting recommended novels:", error);
        throw error;
    }
}

// Get recommended novels based on user preferences (logged in users)
export const getRecommendedNovelsWithCondition = async (userId, novelTitle, limit) => {
    try {
        const response = await axios.get(`/recommendations/hybrid?accountId=${userId}&novelTitle=${novelTitle}&limit=${limit}`);
        return response.data;
    } catch (error) {
        console.error("Error getting recommended novels:", error);
        throw error;
    }
}