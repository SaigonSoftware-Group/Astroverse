<template>
    <div class="w-[420px] bg-white px-8 py-8 rounded-lg  justify-center text-center flex flex-col gap-4">
        <!-- Title -->
        <h1 class="text-2xl font-bold mb-6 mt-10">Đăng nhập vào YourApp</h1>

        <!-- Google Login Button -->
        <button
            class="w-full py-3 flex items-center justify-center bg-white border border-gray-300 rounded-full text-gray-700 hover:bg-gray-100">
            <img src="https://img.icons8.com/?size=256&id=17949&format=png" class="h-6 w-6 mr-3" alt="Google icon" />
            Đăng nhập bằng tài khoản Google
        </button>

        <!-- Facebook Login Button -->
        <button
            class="w-full py-3 flex items-center justify-center bg-blue-600 rounded-full text-white hover:bg-blue-700">
            <img src="https://img.icons8.com/?size=512&id=13912&format=png" class="h-6 w-6 mr-3" alt="Facebook icon" />
            Đăng nhập bằng Facebook
        </button>

        <!-- Divider -->
        <div class="flex items-center w-full">
            <hr class="flex-grow border-gray-300" />
            <span class="px-3 text-gray-500">hoặc</span>
            <hr class="flex-grow border-gray-300" />
        </div>

        <!-- Email Login -->
        <button @click="switchToNormalLogin" class="w-full py-3 bg-black text-white rounded-full hover:bg-gray-800">
            Đăng nhập
        </button>

        <!-- Forgot Password -->
        <!-- <a href="#" @click="switchToForgotPassword" class="text-gray-600 text-sm hover:underline mt-20">Quên mật khẩu?</a> -->

        <!-- Signup -->
        <div @click="switchToRegister" class="text-gray-600 text-sm mt-1">
            Bạn không có tài khoản?
            <a href="#" class="text-blue-600 hover:underline">Hãy đăng ký</a>
        </div>
    </div>
</template>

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
        }
    }
};
</script>