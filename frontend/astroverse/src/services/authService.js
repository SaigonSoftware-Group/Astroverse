import axios from '../config/axios';

export const login = async (credentials) => {
    try {
        const response = await axios.post('/auth/login', credentials);
        return response.data;
    } catch (error) {
        console.error('Login failed:', error);
        // Optionally, rethrow or format the error for UI
        throw error.response?.data || { message: 'Login failed. Please try again.' };
    }
};

export const register = async (userData) => {
    try {
        const response = await axios.post('/auth/register', userData);
        return response.data;
    } catch (error) {
        console.error('Register failed:', error);
        throw error.response?.data || { message: 'Registration failed. Please try again.' };
    }
};

// Oauth2 with Google
export const authorizeLogin = async (token) => {
    try {
        const response = await axios.get(`/auth/authorize?code=${token}`);
        return response.data;
    } catch (error) {
        console.error('Authorization failed:', error);
        throw error.response?.data || { message: 'Authorization failed. Please try again.' };
    }
}