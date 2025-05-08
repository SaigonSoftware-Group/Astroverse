<template>
    <div class="w-[420px] rounded-lg bg-white px-8 py-8 text-left flex flex-col gap-6">
        <!-- Close Button in the Top Right -->
        <button class="ml-auto text-gray-500 hover:text-black focus:outline-none" @click="$emit('close')">
            <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" fill="none" viewBox="0 0 24 24"
                stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
            </svg>
        </button>
        <div class="w-11/12 mx-auto flex flex-col justify-center gap-4">
            <!-- Title -->
            <h1 class="text-2xl font-bold">Quên mật khẩu của bạn?</h1>

            <!-- Instruction Text -->
            <p class="text-gray-600">
                Gõ tên người dùng hoặc email của bạn vào bên dưới và chúng tôi sẽ gửi bạn hướng dẫn cách đặt lại.
            </p>
            <p class="text-gray-600">
                Ghé thăm
                <a href="#" class="text-purple-700 font-semibold hover:underline">BKUniverse Support</a>
                để biết thêm thông tin.
            </p>

            <!-- Divider -->
            <hr class="border-gray-300">

            <!-- Input Field -->
            <div class="mb-4">
                <input type="email" id="email"
                    class="w-full px-4 py-3 border border-gray-300 rounded-md text-gray-700 focus:outline-none focus:ring-2 focus:ring-blue-500"
                    placeholder="Tên đăng nhập hoặc Email" />
            </div>

            <!-- Action Buttons -->
            <div class="flex gap-4">
                <!-- Submit Button -->
                <button class="flex-1 py-3 bg-black text-white rounded-full hover:bg-gray-800 focus:outline-none">
                    Gửi hướng dẫn
                </button>
                <!-- Cancel Button -->
                <button @click="switchToNormalLogin"
                    class="flex-1 py-3 bg-gray-100 text-gray-800 rounded-full hover:bg-gray-200 focus:outline-none">
                    Huỷ
                </button>
            </div>
        </div>

    </div>
</template>

<script>
export default {
    data() {
        return {
            // Add any necessary data here
        };
    },
    methods: {
        switchToNormalLogin() {
            // Emit an event to the parent to switch to the normal login form
            this.$emit('switch-form', 'normal');
        },
        switchToForgotPassword() {
            // Emit an event to the parent to switch to the forgot password form
            this.$emit('switch-form', 'forgotPassword');
        }
    }
};
</script>

<style scoped>
/* Custom styling can go here */
</style>