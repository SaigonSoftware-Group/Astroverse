<template>
    <div class="w-[420px] bg-white px-8 rounded-lg py-6 text-left w-2/5 mx-auto flex flex-col">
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
            <div @click="switchToRegister" class="flex items-center justify-start">
                <button class="text-gray-600 hover:text-gray-900 focus:outline-none">
                    <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"
                        xmlns="http://www.w3.org/2000/svg">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7">
                        </path>
                    </svg>
                </button>
                <span class="ml-2 text-black font-bold text-base">Trở lại các mục đăng ký</span>
            </div>

            <form @submit.prevent="handleRegister">
                <!-- Email Input -->
                <div class="">
                    <label for="email" class="block text-lg font-bold text-gray-700 mb-1">Địa chỉ Email</label>
                    <input v-model="email" type="email" id="email"
                        class="w-full px-4 py-2 border rounded-md text-gray-700 focus:outline-none focus:ring-2 focus:ring-blue-500"
                        placeholder="Nhập địa chỉ email" />
                </div>

                <!-- Username Input -->
                <div class="relative">
                    <label for="username" class="block text-lg font-bold text-gray-700 mb-1">Tên đăng nhập <i
                            class="fas fa-info-circle"></i></label>
                    <input v-model="username" type="text" id="username"
                        class="w-full px-4 py-2 border rounded-md text-gray-700 focus:outline-none focus:ring-2 focus:ring-blue-500"
                        placeholder="Nhập tên đăng nhập của bạn" />
                </div>
                <!-- Birthday Input -->
                <!-- <div class="">
          <label class="block text-lg font-bold text-gray-700 mb-1"
            >Sinh Nhật <i class="fas fa-info-circle"></i
          ></label>
          <div class="grid grid-cols-3 gap-4">
            <select class="border rounded-md px-4 py-2 focus:outline-none">
              <option value="">Tháng</option>
              
            </select>
            <select class="border rounded-md px-4 py-2 focus:outline-none">
              <option value="">Ngày</option>
              
            </select>
            <select class="border rounded-md px-4 py-2 focus:outline-none">
              <option value="">Năm</option>
              
            </select>
          </div>
        </div> -->

                <!-- Password Input -->
                <div class="relative">
                    <label for="password" class="block text-left text-lg font-bold text-gray-700 mb-1">Mật Khẩu</label>
                    <div>
                        <input v-model="password" :type="showPassword ? 'text' : 'password'" id="password"
                            class="w-full px-4 py-2 pr-12 border rounded-md text-gray-700 focus:outline-none focus:ring-2 focus:ring-blue-500"
                            placeholder="Mật Khẩu" />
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

                <!-- Confirm Password Input -->
                <div class="relative">
                    <label for="password" class="block text-left text-lg font-bold text-gray-700 mb-1">Xác Nhận Mật
                        Khẩu</label>
                    <div>
                        <input :type="showCofirmPassword ? 'text' : 'password'" id="passwordConfirm"
                            class="w-full px-4 py-2 pr-12 border rounded-md text-gray-700 focus:outline-none focus:ring-2 focus:ring-blue-500"
                            placeholder="Mật Khẩu" />
                        <!-- Eye Icon Button inside the input -->
                        <button
                            class="absolute inset-y-5 right-3 flex items-center text-gray-500 focus:outline-none transform translate-y-1/2">
                            <!-- Show Password Icon -->
                            <svg v-if="showCofirmPassword" xmlns="http://www.w3.org/2000/svg" class="h-5 w-5"
                                fill="none" viewBox="0 0 24 24" stroke="currentColor">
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
                <div class="gap-2">
                    <!-- Marketing Emails Checkbox -->
                    <div class="text-sm">
                        <label class="inline-flex items-center">
                            <input type="checkbox" class="form-checkbox h-3 w-3 text-blue-600" />
                            <span class="ml-2 text-gray-700">Tôi muốn nhận các email tiếp thị từ BKUni
                            </span>
                        </label>
                    </div>

                    <!-- Agreement Checkbox -->
                    <div class="text-sm">
                        <label class="inline-flex items-center">
                            <input type="checkbox" class="form-checkbox h-3 w-3 text-blue-600" />
                            <span class="ml-2 text-gray-700">
                                Tôi đã đọc và đồng ý với
                                <a href="#" class="text-blue-600 hover:underline">Điều khoản Dịch vụ</a>
                                và
                                <a href="#" class="text-blue-600 hover:underline">Chính Sách Bảo Mật</a>
                                của BKUni.
                            </span>
                        </label>
                    </div>
                </div>

                <!-- Submit Button -->
                <button type="submit" class="w-full py-3 bg-black text-white rounded-full hover:bg-gray-800 focus:outline-none">
                    Đăng ký
                </button>
            </form>
        </div>
    </div>
</template>

<script>
import { register } from "../../services/authService";


export default {
    data() {
        return {
            email: "",
            username: "",
            password: "",

            showPassword: false,
            showCofirmPassword: false,
        };
    },
    methods: {

        async handleRegister() {
            try {
                const reponse = await register({
                    username: this.username,
                    email: this.email,
                    password: this.password,
                    alias: 'user',
                    roleIdList: 'ROL0002',
                });
                console.log("Register successful:", response);
            } catch (error) {
                console.error("Register failed:", error);
            }
        },

        togglePasswordVisibility() {
            this.showPassword = !this.showPassword;
        },
        switchToRegister() {
            // Emit an event to the parent to switch to the normal login form
            this.$emit("switch-form", "register");
        },
    },
};
</script>
