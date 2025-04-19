import axios from '../config/axios';

export const getAccountById = async (accountId) => {
    try {
        const response = await axios.get('/account/searchById', {
            params: { accountId }, // Pass accountId as a query parameter
        });

        return response.data;
    } catch (error) {
        console.error('Get account failed:', error);
        throw error.response?.data || { message: 'Get account failed. Please try again.' };
    }
}

// Get all roles
export const getRoleList = async () => {
    try {

        const response = await axios.get('/role/list');
        // console.log('Response:', response.data); // Log the response data
        return response.data;

    } catch (error) {
        console.error('Get role list failed:', error);
        throw error.response?.data || { message: 'Get role list failed. Please try again.' };
    }
}

// Get role by id
export const getRoleById = async (roleId) => {
    try {
        const response = await axios.get('/role/find', {
            params: { roleId }, // Pass roleId as a query parameter
        });

        // console.log('Response:', response.data); // Log the response data

        return response.data;

    } catch (error) {
        console.error('Get role failed:', error);
        throw error.response?.data || { message: 'Get role failed. Please try again.' };
    }
}

// Upload avatar
export const uploadImage = async (file) => {
    try {
        const response = await axios.post('/account/upload', file, {
            headers: {
                'Content-Type': 'multipart/form-data',
            },
        })

        console.log('Response:', response.data); // Log the response data

        return response.data;
    } catch (error) {
        console.error('Upload image failed:', error);
        throw error.response?.data || { message: 'Upload image failed. Please try again.' };
    }
}