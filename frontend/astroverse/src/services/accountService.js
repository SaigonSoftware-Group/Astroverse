import axios from '../config/axios';

export const getAccountById = async (accountId) => {
    try {

        const token = localStorage.getItem('accessToken');
        console.log('Access Token:', token);

        const response = await axios.get(`/account/searchById?accountId=${accountId}`, {
            headers: {
                Accept: 'application/json',
                Authorization: `Bearer ${token}`,
            }
        });
        return response.data;
    } catch (error) {
        console.error('Get account failed:', error);
        throw error.response?.data || { message: 'Get account failed. Please try again.' };
    }
}