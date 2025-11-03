import { getAccountById } from '../../services/accountService.js';

export default {
    methods: {
        async handleAuthResponse(response) {
            try {
                // Extract tokens from the response
                const { accessToken, accessTokenExpiry, refreshToken, accountId } = response.payload;

                console.log('Access Token:', accessToken); // Log the access token for debugging
                console.log('Refresh Token:', refreshToken); // Log the refresh token for debugging

                // Save tokens to localStorage or cookies
                localStorage.setItem('accessToken', accessToken);
                localStorage.setItem('accessTokenExpiry', accessTokenExpiry);
                localStorage.setItem('refreshToken', refreshToken);

                if (accountId) {
                    // Fetch user information using the account ID
                    const userData = await getAccountById(accountId);
                    console.log('User information:', userData); // Log the user information for debugging
                    
                    // window.location.reload(); // Reload the page to apply changes

                    // Store the token and user info in Vuex
                    this.$store.dispatch('login', {
                        isLoggedIn: true,
                        user: userData.payload,
                    });
                    console.log('User logged in successfully:', userData.payload); // Log the successful login
                } else {
                    console.error('Account ID not found in response:', response);
                    throw new Error('Account ID not found in response.');
                }
            } catch (error) {
                console.error('Error handling authentication response:', error);
                throw error;
            }
        },
    },
};