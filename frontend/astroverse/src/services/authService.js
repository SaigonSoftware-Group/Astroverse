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

// Sent token to email for password reset
export const sendEmailToResetPassword = async (email) => {
    try {
        const response = await axios.get(`/auth/send-reset-email`, {
            params: { email: email },
        });
        return response.data;

    } catch (error) {
        throw error.response?.data || { message: 'Failed to send reset email. Please try again.' };
    }
}

// Reset password with token
export const resetPassword = async (token, newPassword, recoveryCode) => {
    try {
        const response = await axios.post(`/auth/reset-password?token=${token}`, {
            newPassword: newPassword,
            recoveryCode: recoveryCode,
        });
        return response.data;
    } catch (error) {
        throw error.response?.data || { message: 'Failed to reset password. Please try again.' };
    }
}