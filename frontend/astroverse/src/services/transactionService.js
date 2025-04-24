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

export const createTransferBill = async (billData) => {
    try {
        const response = await axios.post("/transaction/transfer", billData);
        return response.data;
    } catch (error) {
        console.error("Error creating transfer bill:", error);
        throw error;
    }
}