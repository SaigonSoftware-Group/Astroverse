<template>
    <div class="w-[420px] bg-white px-8 py-6  text-center w-2/5 mx-auto">
        <!-- Title -->
        <h1 class="text-2xl font-bold mb-4">Hãy đăng ký để tham gia vào cộng đồng sáng tác truyện quy mô nhất</h1>

        <!-- Google Sign-Up Button -->
        <button
            class="w-full py-3 flex items-center justify-center bg-white border border-gray-300 rounded-full text-gray-700 hover:bg-gray-100 mb-4">
            <img src="https://img.icons8.com/color/48/000000/google-logo.png" class="h-6 w-6 mr-3" alt="Google icon" />
            Đăng ký qua Google
        </button>

        <!-- Facebook Sign-Up Button -->
        <button
            class="w-full py-3 flex items-center justify-center bg-white border border-gray-300 rounded-full text-gray-700 hover:bg-gray-100 mb-4">
            <img src="https://img.icons8.com/color/48/000000/facebook-new.png" class="h-6 w-6 mr-3"
                alt="Facebook icon" />
            Đăng ký qua Facebook
        </button>

        <!-- Divider -->
        <div class="flex items-center mb-4">
            <hr class="flex-grow border-gray-300" />
            <span class="px-2 text-gray-500">or</span>
            <hr class="flex-grow border-gray-300" />
        </div>

        <!-- Email Sign-Up Button -->
        <button @click="switchToEmailRegister" class="w-full py-3 bg-black text-white rounded-full hover:bg-gray-800 mb-4">
            Đăng ký bằng email
        </button>

        <!-- Already have an account -->
        <a href="#" @click="switchToO2uthLogin" class="text-gray-800 hover:underline">Tôi đã có tài khoản</a>
    </div>
</template>

<script>
export default {
    methods: {
        switchToO2uthLogin() {
            // Emit an event to the parent to switch to the normal login form
            this.$emit('switch-form', 'oauth');
        },
        switchToEmailRegister(){
            this.$emit('switch-form', 'emailRegister');
        }
    }
};
</script>