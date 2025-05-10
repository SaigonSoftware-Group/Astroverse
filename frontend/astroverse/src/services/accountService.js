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

// Get all user accounts with pagination
export const getUsersPaginated = async (page = 0, size = 10) => {
    try {
        const response = await axios.get('/account/list', {
            params: {
                page: page,
                size: size,
            },
        });
        return response.data;
    } catch (error) {
        console.error('Get users failed:', error.response?.data || error.message);
        throw error.response?.data || { message: 'Get users failed. Please try again.' };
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

// Update account information
export const updateAccount = async (data) => {
    try {
        const response = await axios.patch('/account/update', data);
        // console.log('Response:', response.data); // Log the response data
        return response.data;
    } catch (error) {
        console.error('Update user info failed:', error);
        throw error.response?.data || { message: 'Update user info failed. Please try again.' };
    }
}

export const getWatchedHistory = async (accountId, page = 0, size = 10) => {
    try {
        const response = await axios.get(`/account/history/${accountId}`, {
            params: {
                page: page,
                size: size,
            },
        });
        console.log(`Response from /account/history/${accountId}:`, response.data); // Log the raw response
        return response.data; // The backend returns the full ApiResponse structure
    } catch (error) {
        console.error(`Error getting watched history for ${accountId}:`, error.response?.data || error.message);
        throw error.response?.data || { message: 'Get watched history failed. Please try again.' };
    }
};
export const getLikedNovel = async (accountId, page = 0, size = 10) => {
    try {
        const response = await axios.get(`/account/liked/${accountId}`, {
            params: {
                page: page,
                size: size,
            },
        });
        console.log(`Response from /account/liked/${accountId}:`, response.data); // Log the raw response
        return response.data; // The backend returns the full ApiResponse structure
    } catch (error) {
        console.error(`Error getting liked novel for ${accountId}:`, error.response?.data || error.message);
        throw error.response?.data || { message: 'Get liked novel failed. Please try again.' };
    }
};
export const watchNovel = async (accountId, novelId, chapterId) => {
    try {
        console.log(`Watching novel with ID ${novelId} for account ID ${accountId}`);
        const response = await axios.get(`/account/addHistory/${accountId}`, {
            params: {
                novelId: novelId,
                chapterId: chapterId
            }

        });
        console.log(`Response from /account/addHistory/${accountId}:`, response.data);
        return response.data;
    } catch (error) {
        console.error(`Error watching novel for ${accountId}:`, error.response?.data || error.message);
        throw error.response?.data || { message: 'Watch novel failed. Please try again.' };
    }
}
export const likeNovel = async (accountId, novelId) => {
    try {
        const response = await axios.get(`/account/like/${accountId}`,{
            params:{
                novelId: novelId,
            }
        });
        console.log(`Response from /account/like/${accountId}:`, response.data); // Log the raw response
        return response.data; // The backend returns the full ApiResponse structure
    } catch (error) {
        console.error(`Error liking novel for ${accountId}:`, error.response?.data || error.message);
        throw error.response?.data || { message: 'Like novel failed. Please try again.' };
    }
}
export const unlikeNovel = async (accountId, novelId) => {
    try {
        const response = await axios.get(`/account/unlike/${accountId}`,{
            params:{
                novelId: novelId,
            }
        });

        console.log(`Response from /account/unlike/${accountId}:`, response.data); // Log the raw response
        return response.data; // The backend returns the full ApiResponse structure
    } catch (error) {
        console.error(`Error unliking novel for ${accountId}:`, error.response?.data || error.message);
        throw error.response?.data || { message: 'Like novel failed. Please try again.' };
    }
}

export const getRatingByAccountId = async (accountId) => {
    try {
        const response = await axios.get(`/account/rated/${accountId}`);
        console.log(`Response from /account/rated/${accountId}:`, response.data); // Log the raw response
        return response.data; // The backend returns the full ApiResponse structure
    } catch (error) {
        console.error(`Error getting rating for ${accountId}:`, error.response?.data || error.message);
        throw error.response?.data || { message: 'Get rating failed. Please try again.' };
    }
}


export const createPinCode = async (accountId, pinCode, password) => {
    try {
        const response = await axios.post(`/account/enablePincode/${accountId}`, {
                pincode: pinCode,
                password: password,
        },
        {
            headers: {
                'Content-Type': 'application/json',
            },
        });
        // console.log('Response:', response.data); // Log the response data
        return response.data;
    } catch (error) {
        console.error('Create pin code failed:', error);
        throw error.response?.data || { message: 'Create pin code failed. Please try again.' };
    }
}
