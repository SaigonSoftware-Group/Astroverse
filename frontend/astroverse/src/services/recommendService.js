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
        // Handle cancel/abort errors gracefully
        if (error.code === "ERR_CANCELED" || error.name === "AbortError" || error.name === "CanceledError" || error.message === "canceled") { 
            console.warn("⚠️ Recommendation request was canceled/aborted:", error.message);
            // Don't throw for canceled requests, just propagate the error
            throw error;
        } 
        
        // Handle other errors (network, server, etc.)
        console.error("❌ Error getting recommended novels:", error.response?.data || error.message);
        throw error;
    }
}