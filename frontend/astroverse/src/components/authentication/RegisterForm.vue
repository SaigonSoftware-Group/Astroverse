<template>
    <div class="w-[420px] bg-white px-4 py-4 rounded-lg text-center w-2/5 mx-auto flex flex-col">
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
            <h1 class="text-2xl font-bold mb-6">Hãy đăng ký để tham gia vào cộng đồng sáng tác truyện quy mô nhất</h1>


            <!-- Email Sign-Up Button -->
            <button @click="switchToEmailRegister"
                class="w-full py-3 bg-black text-white rounded-full hover:bg-gray-800">
                Đăng ký bằng email
            </button>

            <!-- Divider -->
            <div class="flex items-center w-full">
                <hr class="flex-grow border-gray-300" />
                <span class="px-2 text-gray-500">or</span>
                <hr class="flex-grow border-gray-300" />
            </div>

            <!-- Google Sign-Up Button -->
            <button
                class="w-full py-3 flex items-center justify-center bg-white border border-gray-300 rounded-full text-gray-700 hover:bg-gray-100">
                <img src="https://img.icons8.com/color/48/000000/google-logo.png" class="h-6 w-6 mr-3"
                    alt="Google icon" />
                Đăng ký qua Google
            </button>

            <!-- Facebook Sign-Up Button -->
            <!-- <button
                class="w-full py-3 flex items-center justify-center bg-white border border-gray-300 rounded-full text-gray-700 hover:bg-gray-100">
                <img src="https://img.icons8.com/color/48/000000/facebook-new.png" class="h-6 w-6 mr-3"
                    alt="Facebook icon" />
                Đăng ký qua Facebook
            </button> -->

            <!-- Already have an account -->
            <a href="#" @click="switchToO2uthLogin" class="text-gray-800 hover:underline">Tôi đã có tài khoản</a>

        </div>
    </div>
</template>

<script>
export default {
    methods: {
        switchToO2uthLogin() {
            // Emit an event to the parent to switch to the normal login form
            this.$emit('switch-form', 'oauth');
        },
        switchToEmailRegister() {
            this.$emit('switch-form', 'emailRegister');
        }
    }
};
</script>