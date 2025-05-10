<script>



export default {
    methods: {
        switchToNormalLogin() {
            // Emit an event to the parent to switch to the normal login form
            this.$emit('switch-form', 'normal');
        },
        switchToRegister() {
            // Emit an event to the parent to switch to the forgot password form
            this.$emit('switch-form', 'register');
        },

        handleOAuthLogin() {
            // Handle OAuth login logic
            const clientId = import.meta.env.VITE_GOOGLE_CLIENT_ID;
            const redirectUri = import.meta.env.VITE_GOOGLE_REDIRECT_URI;
            window.location.href = `https://accounts.google.com/o/oauth2/auth/oauthchooseaccount?client_id=${clientId}&redirect_uri=${redirectUri}&response_type=code&scope=https%3A%2F%2Fwww.googleapis.com%2Fauth%2Fuserinfo.profile%20https%3A%2F%2Fwww.googleapis.com%2Fauth%2Fuserinfo.email&access_type=offline&service=lso&o2v=1&ddm=1&flowName=GeneralOAuthFlow`
        }
    },
};
</script>
<template>
    <div class="w-[420px] bg-white px-4 py-4 rounded-lg justify-center text-center flex flex-col">
        <!-- Close Button in the Top Right -->
        <button class="ml-auto text-gray-500 hover:text-black focus:outline-none" @click="$emit('close')">
            <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" fill="none" viewBox="0 0 24 24"
                stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
            </svg>
        </button>

        <!-- Centered content container -->
        <div class="w-11/12 mx-auto flex flex-col justify-center gap-4">
            <!-- Title -->
            <h1 class="text-2xl font-bold mb-6">Đăng nhập vào AstroVerse</h1>
            <!-- Email Login -->
            <button @click="switchToNormalLogin" class="w-full py-3 bg-black text-white rounded-full hover:bg-gray-800">
                Đăng nhập
            </button>
            <!-- Google Login Button -->


            <!-- Divider -->
            <div class="flex items-center w-full ">
                <hr class="flex-grow border-gray-300" />
                <span class="px-3 text-gray-500">hoặc</span>
                <hr class="flex-grow border-gray-300" />
            </div>

            <button
                @click="handleOAuthLogin"
                class="w-full py-3 flex items-center justify-center bg-white border border-gray-300 rounded-full text-gray-700 hover:bg-gray-100">
                <img src="https://img.icons8.com/?size=256&id=17949&format=png" class="h-6 w-6 mr-3"
                    alt="Google icon" />
                Đăng nhập bằng Google
            </button>

            <!-- Facebook Login Button -->
            <!-- <button
                class="w-full py-3 flex items-center justify-center bg-blue-600 rounded-full text-white hover:bg-blue-700">
                <img src="https://img.icons8.com/?size=512&id=13912&format=png" class="h-6 w-6 mr-3"
                    alt="Facebook icon" />
                Đăng nhập bằng Facebook
            </button> -->

            <!-- Signup -->
            <div @click="switchToRegister" class="text-gray-600 text-sm mt-1">
                Bạn không có tài khoản?
                <a href="#" class="text-blue-600 hover:underline">Hãy đăng ký</a>
            </div>
        </div>
    </div>
</template>
