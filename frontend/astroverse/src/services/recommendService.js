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
export const getRecommendedNovelsWithCondition = async (userId, novelTitle, limit, signal) => {
    try {
        const response = await axios.get(`/recommendations/hybrid`, {
            params: { accountId: userId, novelTitle, limit },
            signal,
        });        
        return response.data;
    } catch (error) {
        if (error.code === "ERR_CANCELED") { 
            console.warn("Request canceled:", error.message);
        } else {
            console.error("Error getting recommended novels:", error);
        }
        throw error;
    }
}