import axios from "../config/axios";

export const payment = async (data) => {
    try {
        const response = await axios.post("/transaction/deposit", data);
        return response.data;
    } catch (error) {
        console.error("Error processing payment:", error);
        throw error;
    }
}