<template>
    <div
        class="min-h-screen flex flex-col justify-center items-center bg-gradient-to-b from-blue-50 via-purple-50 to-pink-50 px-4">
        <div class="w-full max-w-md bg-white rounded-xl shadow-xl p-8">
            <!-- Logo + Title -->
            <div class="flex flex-col items-center mb-6">
                <img src="../assets//logo//AstroVerse_transparent.png" alt="AstroVerse" class="h-24 mb-2" />
                <h1 class="text-2xl font-bold">Đăng nhập AstroVerse</h1>
                <p class="text-gray-500 text-sm mt-1">Khám phá thế giới truyện không giới hạn!</p>
            </div>

            <!-- Google Sign In -->
            <button @click="handleLoginWithGoogle"
                class="w-full flex items-center justify-center gap-3 border border-gray-300 rounded-lg py-2 px-4 text-sm font-medium text-gray-700 hover:bg-gray-50 transition">
                <img src="https://www.svgrepo.com/show/475656/google-color.svg" class="w-5 h-5" alt="Google icon" />
                Đăng nhập bằng Google
            </button>

            <!-- Separator -->
            <div class="my-5 flex items-center justify-between">
                <div class="h-px flex-1 bg-gray-200"></div>
                <span class="mx-2 text-sm text-gray-400">hoặc</span>
                <div class="h-px flex-1 bg-gray-200"></div>
            </div>

            <!-- Email/password form -->
            <form @submit.prevent="handleLogin" class="space-y-4">

                <!-- Error Message -->
                <div v-if="errorMessage" class="text-red-500 text-sm mb-4">{{ errorMessage }}</div>

                <div>
                    <label for="email" class="block text-sm font-medium text-gray-700">Tên đăng nhập</label>
                    <input type="text" id="email" v-model="username" required
                        class="mt-1 w-full px-4 py-2 border rounded-lg focus:ring-blue-500 focus:border-blue-500" />
                </div>
                <div>
                    <label for="password" class="text-sm font-medium text-gray-700 flex justify-between">
                        <span>Mật khẩu</span>
                        <button type="button" @click="isForgotPasswordModalOpen = true"
                            class="text-sm text-blue-500 hover:underline">
                            Quên mật khẩu?
                        </button>
                    </label>
                    <input type="password" id="password" v-model="password" required
                        class="mt-1 w-full px-4 py-2 border rounded-lg focus:ring-blue-500 focus:border-blue-500" />
                </div>
                <!-- Nút Đăng nhập -->
                <button type="submit" :disabled="isLoading"
                    class="w-full flex items-center justify-center gap-2 bg-blue-600 hover:bg-blue-700 text-white font-semibold py-2 rounded-lg transition disabled:opacity-50">
                    <svg v-if="isLoading" class="animate-spin h-5 w-5 text-white" xmlns="http://www.w3.org/2000/svg"
                        fill="none" viewBox="0 0 24 24">
                        <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4">
                        </circle>
                        <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8v8z"></path>
                    </svg>
                    <span>{{ isLoading ? 'Đang đăng nhập...' : 'Đăng nhập' }}</span>
                </button>
            </form>

            <!-- Đăng ký -->
            <p class="text-sm text-center text-gray-500 mt-4">
                Chưa có tài khoản?
                <router-link to="/register" class="text-blue-600 hover:underline font-medium">
                    Đăng ký
                </router-link>

            </p>

            <!-- Demo -->
            <!-- <div class="bg-gray-50 border border-gray-200 rounded-md p-4 mt-6 text-sm text-gray-600">
                <p class="font-medium text-gray-700 mb-2">Tài khoản demo:</p>
                <ul class="list-disc pl-5 space-y-1">
                    <li>Email: demo@astroverse.vn</li>
                    <li>Mật khẩu: <span class="italic">password</span></li>
                </ul>
            </div> -->
        </div>

        <!-- Footer -->
        <p class="mt-6 text-sm text-gray-400">© 2025 AstroVerse - Nền tảng đọc truyện hiện đại</p>
    </div>


    <!-- Forgot Password Modal -->
    <div v-if="isForgotPasswordModalOpen"
        class="fixed inset-0 z-50 flex items-center justify-center bg-black bg-opacity-50">
        <div class="bg-white rounded-xl shadow-lg w-full max-w-sm p-6 relative animate-fade-in-down">
            <h2 class="text-lg font-semibold mb-2 text-center">Đặt lại mật khẩu</h2>
            <p class="text-sm text-gray-600 mb-4 text-center">
                Nhập địa chỉ email của bạn để nhận liên kết xác minh.
            </p>

            <div v-if="errorMessage" class="text-red-500 text-sm mb-4">{{ errorMessage }}</div>

            <input type="email" v-model="forgotPasswordEmail" placeholder="Email của bạn"
                class="w-full px-4 py-2 border rounded-lg focus:ring-blue-500 focus:border-blue-500 mb-4" />

            <div class="flex justify-between gap-3">
                <button @click="isForgotPasswordModalOpen = false"
                    class="flex-1 py-2 px-4 border border-gray-300 rounded-lg text-gray-700 hover:bg-gray-100">
                    Hủy
                </button>
                <button :disabled="isSendingEmail" @click="sendResetEmail"
                    class="flex items-center justify-center gap-2 w-full py-2 px-4 bg-blue-600 text-white font-semibold rounded-lg transition-all duration-200 hover:bg-blue-700 disabled:opacity-60 disabled:cursor-not-allowed">

                    <!-- Spinner -->
                    <svg v-if="isSendingEmail" class="animate-spin h-5 w-5 text-white"
                        xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
                        <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4" />
                        <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8v8z" />
                    </svg>

                    <!-- Text -->
                    <span>{{ isSendingEmail ? 'Đang gửi...' : 'Gửi email' }}</span>
                </button>

            </div>

            <!-- Close icon -->
            <button @click="isForgotPasswordModalOpen = false"
                class="absolute top-2 right-2 text-gray-400 hover:text-gray-600">
                <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24"
                    stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
                </svg>
            </button>
        </div>
    </div>


</template>
<script>
import { login, sendEmailToResetPassword } from "../services/authService.js"; // Import the login function from authService
import AuthMixin from '../mixins/UserAccount/AuthMixin.js'; // Import the authMixin
import useNotificationHandler from "../mixins/useNotification";



export default {
    mixins: [AuthMixin],
    data() {
        return {
            username: '',
            password: '',
            isLoading: false,
            errorMessage: "",

            isSendingEmail: false,

            isForgotPasswordModalOpen: false,
            forgotPasswordEmail: "",
        }
    },

    setup() {
        const { showSuccess, showError } = useNotificationHandler();

        return {
            showSuccess,
            showError,
        };
    },

    methods: {

        async handleLogin() {
            if (this.isLoading) return;
            this.isLoading = true;

            try {
                const response = await login({
                    username: this.username,
                    password: this.password,
                });
                console.log("Login successful:", response);
                // console.log("Token will be saved:", response.payload.accessToken);

                await this.handleAuthResponse(response); // Call the mixin method to handle the response

                window.location.href = '/'; // Redirect to the home page after successful login

            } catch (error) {
                this.errorMessage = "Sai tên đăng nhập hoặc mật khẩu!";
                console.error("Login failed:", error);
            } finally {
                this.isLoading = false;
            }
        },

        handleLoginWithGoogle() {
            if (this.isLoading) return;
            this.isLoading = true;

            // Handle OAuth login logic
            try {
                // Giả lập đăng nhập Google
                window.location.href = "https://accounts.google.com/o/oauth2/auth/oauthchooseaccount?client_id=148077091226-kre8m92kiblq3s3krpkhls87jnc15udl.apps.googleusercontent.com&redirect_uri=https://astroverse.online/oauth-callback&response_type=code&scope=https%3A%2F%2Fwww.googleapis.com%2Fauth%2Fuserinfo.profile%20https%3A%2F%2Fwww.googleapis.com%2Fauth%2Fuserinfo.email&access_type=offline&service=lso&o2v=1&ddm=1&flowName=GeneralOAuthFlow"
                console.log('Đăng nhập bằng Google');
            } catch (err) {
                alert('Đăng nhập Google thất bại');
            } finally {
                this.isLoading = false;
            }

        },

        async signInWithGoogle() {
            if (this.isLoading) return;
            this.isLoading = true;

            try {
                // Giả lập đăng nhập Google
                await new Promise(resolve => setTimeout(resolve, 2000));
                console.log('Đăng nhập bằng Google');
            } catch (err) {
                alert('Đăng nhập Google thất bại');
            } finally {
                this.isLoading = false;
            }
        },

        async sendResetEmail() {
            if (!this.forgotPasswordEmail) {
                this.errorMessage = "Vui lòng nhập địa chỉ email của bạn.";
                return;
            }

            if (this.isSendingEmail) return;
            this.isSendingEmail = true;

            try {
                const res = await sendEmailToResetPassword(this.forgotPasswordEmail);
                console.log("Reset email sent:", res);

                if(res.payload) {
                    this.showSuccess(
                        "Email đã được gửi thành công!",
                        "Vui lòng kiểm tra email của bạn để đặt lại mật khẩu.",
                    );
                } else {
                    this.showError(
                        "Gửi email thất bại!",
                        "Đã xảy ra lỗi khi gửi email. Vui lòng thử lại.",
                    );
                }
                this.isForgotPasswordModalOpen = false;
            } catch (error) {
                console.error("Error sending reset email:", error);
                alert("Đã xảy ra lỗi khi gửi email. Vui lòng thử lại.");
            } finally {
                this.isSendingEmail = false;
            }
        },
    }
}

</script>


<style scoped>
@keyframes fade-in-down {
    from {
        opacity: 0;
        transform: translateY(-20px);
    }

    to {
        opacity: 1;
        transform: translateY(0);
    }
}

.animate-fade-in-down {
    animation: fade-in-down 0.3s ease-out;
}
</style>
