<script>
import { authorizeLogin } from '../../services/authService.js';
import { getAccountById } from '../../services/accountService.js';
import AuthMixin from '../../mixins/AuthMixin.js'; // Import the authMixin

export default {
    mixins: [AuthMixin],
    async mounted() {
        // Extract the 'code' parameter from the URL
        const urlParams = new URLSearchParams(window.location.search);
        const code = urlParams.get('code');
        
        if (code) {
            try {
                const decodedCode = decodeURIComponent(code);
                console.log('Decoded code:', decodedCode); // Log the decoded code for debugging
                // Call the backend API to exchange the code for tokens
                const response = await authorizeLogin(decodedCode);

                console.log('Log in successfully:', response); // Log the response for debugging


                await this.handleAuthResponse(response); // Call the mixin method to handle the response

                
                // Redirect to the homepage
                this.$router.push('/home');
                alert('Đăng nhập thành công!');
            } catch (error) {
                console.error('Error exchanging code for tokens:', error);
                alert('Đăng nhập thất bại. Vui lòng thử lại.');
                this.$router.push('/home'); // Redirect back to login on failure
            }
        } else {
            alert('Không tìm thấy mã xác thực. Vui lòng thử lại.');
            this.$router.push('/home');
        }
    },
};
</script>

<template>
    <div class="text-center mt-10">
        <h1 class="text-2xl font-bold">Đang xử lý đăng nhập...</h1>
    </div>
</template>