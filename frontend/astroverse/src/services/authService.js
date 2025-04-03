import axios from '../config/axios';

export const login = async (credentials) => {
    const response = await axios.post('/account/auth/login', credentials);
    return response.data;
}

export const register = async (userData) => {
    const resposne = await axios.post('/account/auth/register', userData);
    return resposne.data;
}