<template>
    <div
        class="min-h-screen flex flex-col items-center justify-center bg-gradient-to-br from-blue-50 via-purple-50 to-pink-50 px-4">
        <div class="w-full max-w-md bg-white rounded-2xl shadow-2xl p-8 border border-gray-100">
            <div class="text-center mb-6">
                <h1 class="text-3xl font-bold text-gray-800">Đặt lại mật khẩu</h1>
                <p class="text-sm text-gray-500 mt-2">Nhập mật khẩu mới và mã khôi phục từ email của bạn.</p>
            </div>

            <form @submit.prevent="handleResetPassword" class="space-y-5">
                <!-- New Password -->
                <div>
                    <label for="newPassword" class="block text-sm font-medium text-gray-700 mb-1">Mật khẩu mới</label>
                    <input type="password" id="newPassword" v-model="newPassword" placeholder="Nhập mật khẩu mới"
                        required
                        class="w-full px-4 py-2 border border-gray-300 rounded-lg shadow-sm focus:ring-blue-500 focus:border-blue-500" />
                </div>

                <!-- Confirm password -->
                <div>
                    <label class="block text-sm font-medium text-gray-700">Xác nhận mật khẩu</label>
                    <input v-model="confirmPassword" type="password" placeholder="Nhập lại mật khẩu" required
                        class="mt-1 w-full px-4 py-2 border rounded-lg focus:ring-blue-500 focus:border-blue-500" />
                </div>

                <div class="my-2">
                    <p v-if="!passwordsMatch" class="text-sm text-red-500 mt-1">
                        Mật khẩu không khớp.
                    </p>
                </div>

                <!-- Recovery Code -->
                <div>
                    <label for="recoveryCode" class="block text-sm font-medium text-gray-700 mb-1">Mã khôi phục</label>
                    <input type="text" id="recoveryCode" v-model="recoveryCode" placeholder="Nhập mã 8 chữ số" required
                        class="w-full px-4 py-2 border border-gray-300 rounded-lg shadow-sm focus:ring-blue-500 focus:border-blue-500" />
                </div>

                <div v-if="errorMessage" class="text-red-500 text-sm mt-2">
                    {{ errorMessage }}
                </div>

                <!-- Submit Button -->
                <button :disabled="!passwordsMatch" type="submit"
                    class="w-full flex justify-center items-center gap-2 bg-blue-600 hover:bg-blue-700 text-white font-semibold py-2 rounded-lg transition duration-200">
                    Đặt lại mật khẩu
                </button>
            </form>

            <!-- Link to login -->
            <p class="text-sm text-center text-gray-500 mt-6">
                Quay lại
                <router-link to="/login" class="text-blue-600 hover:underline font-medium">
                    Đăng nhập
                </router-link>
            </p>
        </div>

        <!-- Footer -->
        <p class="mt-6 text-sm text-gray-400">© 2025 AstroVerse</p>
    </div>
</template>
<script>
import useNotificationHandler from '../mixins/useNotification';
import { resetPassword } from "../services/authService";

export default {
    data() {
        return {
            errorMessage: "",
            newPassword: "",
            recoveryCode: "",
            confirmPassword: "",
            token: "",

            showSuccess: null,
            showError: null,
        };
    },

    computed: {
        passwordsMatch() {
            return this.newPassword === this.confirmPassword;
        },
    },

    // setup() {
    //     const { showSuccess, showError } = useNotificationHandler();

    //     return {
    //         showSuccess,
    //         showError,
    //     };
    // },

    mounted() {
        const urlParams = new URLSearchParams(window.location.search);
        this.token = urlParams.get("token");
        if (!this.token) {
            this.showError("Token không hợp lệ hoặc đã hết hạn.");
            this.$router.push("/login");
        }
    },

    created() {
        const notify = useNotificationHandler();
        this.showSuccess = notify.showSuccess;
        this.showError = notify.showError;
    },

    methods: {

        // ...useNotificationHandler(),

        async handleResetPassword() {
            this.errorMessage = "";

            if (!this.newPassword || !this.recoveryCode || !this.confirmPassword) {
                this.errorMessage = "Vui lòng nhập đầy đủ thông tin.";
                return;
            }

            if (!this.passwordsMatch) {
                this.errorMessage = "Mật khẩu không khớp.";
                return;
            }

            try {

                console.log("Token:", this.token);
                console.log("New Password:", this.newPassword);
                console.log("Recovery Code:", this.recoveryCode);

                const res = await resetPassword(this.token, this.newPassword, this.recoveryCode);

                console.log("Response:", res);

                if (res.payload) {
                    this.showSuccess("Mật khẩu đã được đặt lại thành công. Vui lòng đăng nhập.");
                    this.$router.push("/login");
                } else {
                    this.showError("Mã khôi phục không hợp lệ hoặc đã hết hạn.");
                }
            } catch (error) {
                console.error("Lỗi đặt lại mật khẩu:", error);
                this.showError("Đã xảy ra lỗi. Vui lòng thử lại.");
            }
        },
    },
};
</script>
