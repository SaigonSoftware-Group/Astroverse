import axios from 'axios';
import store from '../store';

const instance = axios.create({
    baseURL: import.meta.env.VITE_API_BASE_URL,
});

instance.interceptors.request.use(
    (config) => {
        const token = localStorage.getItem('accessToken');
        if(token) {
            config.headers['Accept'] = 'application/json';
            config.headers['Authorization'] = `Bearer ${token}`;
        }
        // console.log('Request:', config);
        return config;
    },
    (error) => {
        return Promise.reject(error);
    }
);

instance.interceptors.response.use(
    (response) => {
        return response;
    },
    (error) => {
        if(error.response && error.response.status === 401) {
            store.dispatch('logout');
        }
        return Promise.reject(error);
    }

);

export default instance;