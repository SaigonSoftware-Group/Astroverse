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
            <!-- Back Button -->
            <div @click="switchToO2uthLogin" class="flex items-center justify-start mb-6">
                <button class="text-gray-600 hover:text-gray-900 focus:outline-none">
                    <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"
                        xmlns="http://www.w3.org/2000/svg">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7">
                        </path>
                    </svg>
                </button>
                <span class="ml-2 text-black font-bold text-base">Quay trở lại các tuỳ chọn đăng nhập</span>
            </div>

            <!-- Email or Username Input -->
            <form @submit.prevent="handleLogin">
                <div class="">
                    <label for="email" class="block text-left text-lg font-bold text-gray-700 mb-1">Email hoặc tên đăng
                        nhập</label>
                    <input v-model="username" type="text" id="email"
                        class="w-full px-4 py-2 border rounded-md text-gray-700 focus:outline-none focus:ring-2 focus:ring-blue-500"
                        placeholder="Email hoặc tên đăng nhập" required />
                </div>

                <!-- Password Input with Eye Icon Button Inside the Input Field -->
                <div class="mb-6 relative">
                    <label for="password" class="block text-left text-lg font-bold text-gray-700 mb-1">Mật Khẩu</label>
                    <div>
                        <input :type="showPassword ? 'text' : 'password'" id="password"
                            class="w-full px-4 py-2 pr-12 border rounded-md text-gray-700 focus:outline-none focus:ring-2 focus:ring-blue-500"
                            v-model="password" placeholder="Mật Khẩu" required />
                        <!-- Eye Icon Button inside the input -->
                        <button
                            class="absolute inset-y-5 right-3 flex items-center text-gray-500 focus:outline-none transform translate-y-1/2"
                            @click="togglePasswordVisibility">
                            <!-- Show Password Icon -->
                            <svg v-if="showPassword" xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none"
                                viewBox="0 0 24 24" stroke="currentColor">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                                    d="M12 4.5c-4.83 0-8.49 4-9.93 7.5C3.51 16 7.17 20 12 20s8.49-4 9.93-7.5C20.49 8.5 16.83 4.5 12 4.5zM12 16a4 4 0 110-8 4 4 0 010 8z" />
                            </svg>

                            <!-- Hide Password Icon -->
                            <svg v-else xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none"
                                viewBox="0 0 24 24" stroke="currentColor">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                                    d="M13.875 18.825A10.048 10.048 0 0112 19C7.523 19 3.732 16.057 2.458 12a10.03 10.03 0 011.145-2.954m2.271-2.723A10.056 10.056 0 0112 5c4.477 0 8.268 2.943 9.542 7a10.03 10.03 0 01-2.458 4.121M15 12a3 3 0 01-6 0M3 3l18 18" />
                            </svg>
                        </button>
                    </div>
                </div>

                <!-- Error Message -->
                 <div v-if="errorMessage" class="text-red-500 text-sm mb-4">{{ errorMessage }}</div>

                <!-- Login Button -->
                <button type="submit"
                    class="w-full py-3 bg-black text-white rounded-full hover:bg-gray-800 focus:outline-none">
                    Đăng nhập
                </button>

                <!-- Forgot Password Link -->
                <a href="#" @click="switchToForgotPassword" class="text-gray-600 text-sm hover:underline block">Quên mật
                    khẩu?</a>
            </form>
        </div>
    </div>
</template>

<script>
import { mapActions } from 'vuex';
import { login } from "../../services/authService";

export default {
    data() {
        return {
            username: "",
            password: "",
            showPassword: false,
            errorMessage: "",
        };
    },
    methods: {
        ...mapActions(["login", "initializeLoginState"]),
        
        async handleLogin() {
            try {
                const response = await login({
                    username: this.username,
                    password: this.password,
                });
                console.log("Login successful:", response);
                // console.log("Token will be saved:", response.payload.accessToken);
                const user = { username: "duynguyen38" };
                // Store the token and user info in vuex
                this.login({
                    isLoggedIn: true,
                    user: user,
                });
                
                localStorage.setItem("accessToken", response.payload.accessToken);
                localStorage.setItem("accessTokenExpiry", response.payload.accessTokenExpiry);

                // Emit an event to the parent to close the modal
                this.$emit('close');

                // Redirect to the homepage
                // this.$router.push("/home");

            } catch (error) {
                this.errorMessage = "Sai tên đăng nhập hoặc mật khẩu!";
                console.error("Login failed:", error);
            }
        },

        togglePasswordVisibility() {
            this.showPassword = !this.showPassword;
        },
        switchToO2uthLogin() {
            // Emit an event to the parent to switch to the normal login form
            this.$emit("switch-form", "oauth");
        },
        switchToForgotPassword() {
            // Emit an event to the parent to switch to the forgot password form
            this.$emit("switch-form", "forgotPassword");
        },
    },
};
</script>
