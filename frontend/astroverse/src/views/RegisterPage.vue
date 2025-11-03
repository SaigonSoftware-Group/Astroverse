<template>
    <div
        class="min-h-screen flex flex-col justify-center items-center bg-gradient-to-b from-blue-50 via-purple-50 to-pink-50 px-4">
        <div class="w-full max-w-md bg-white rounded-xl shadow-xl p-8">
            <!-- Logo + Title -->
            <div class="flex flex-col items-center mb-6">
                <img src="../assets/logo/AstroVerse_transparent.png" alt="AstroVerse" class="h-24 mb-2" />
                <h1 class="text-2xl font-bold">Đăng ký AstroVerse</h1>
                <p class="text-gray-500 text-sm mt-1">Tạo tài khoản để theo dõi truyện yêu thích!</p>
            </div>

            <!-- Form -->
            <form @submit.prevent="handleRegister" class="space-y-4">
                <!-- Full name -->
                <div>
                    <label class="flex text-sm font-medium text-gray-700">Họ và tên
                        <p class="text-xs text-gray-400 mt-1 ml-1">
                            * Tên dùng để hiển thị
                        </p>
                    </label>

                    <input v-model="alias" type="text" placeholder="Nhập họ tên" required
                        class="mt-1 w-full px-4 py-2 border rounded-lg focus:ring-blue-500 focus:border-blue-500" />
                </div>

                <!-- Email -->
                <div>
                    <label class="block text-sm font-medium text-gray-700">Email</label>
                    <input v-model="email" type="email" placeholder="Nhập email" required
                        class="mt-1 w-full px-4 py-2 border rounded-lg focus:ring-blue-500 focus:border-blue-500" />
                </div>

                <!-- Role -->
                <div>
                    <label class="block text-sm font-medium text-gray-700">Vai trò</label>
                    <select v-model="role" required
                        class="mt-1 w-full px-4 py-2 border rounded-lg focus:ring-blue-500 focus:border-blue-500">
                        <option value="USER">Người đọc</option>
                        <!-- <option value="editor">Biên tập viên</option> -->
                        <!-- <option value="AUTHOR">Tác giả</option> -->
                        <!-- <option value="ADMIN">Quản trị viên</option> -->
                    </select>
                    <p class="text-xs text-gray-400 mt-1">
                        * Vai trò <b>Tác giả</b> và <b>Quản trị viên</b> sẽ cần xét duyệt thủ công.
                    </p>
                </div>

                <!-- Username -->
                <div>
                    <label class="block text-sm font-medium text-gray-700">Tên đăng nhập</label>
                    <input v-model="username" type="text" placeholder="Nhập tên đăng nhập" required
                        class="mt-1 w-full px-4 py-2 border rounded-lg focus:ring-blue-500 focus:border-blue-500" />
                </div>

                <!-- Password -->
                <div>
                    <label class="block text-sm font-medium text-gray-700">Mật khẩu</label>
                    <input v-model="password" type="password" placeholder="Tạo mật khẩu" required
                        class="mt-1 w-full px-4 py-2 border rounded-lg focus:ring-blue-500 focus:border-blue-500" />
                    <p class="text-xs text-gray-400 mt-1">
                        Mật khẩu tối thiểu 8 ký tự, bao gồm 1 chữ hoa, 1 chữ thường, 1 số và 1 ký tự đặc biệt.
                    </p>
                    <p v-if="password && !isPasswordValid" class="text-xs text-red-500 mt-1">
                        Mật khẩu không hợp lệ. Vui lòng kiểm tra lại.
                    </p>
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

                <!-- Register button -->
                <button type="submit" :disabled="isLoading || !passwordsMatch || !isPasswordValid"
                    class="w-full flex items-center justify-center gap-2 bg-blue-600 hover:bg-blue-700 text-white font-semibold py-2 rounded-lg transition disabled:opacity-50">
                    <svg v-if="isLoading" class="animate-spin h-5 w-5 text-white" xmlns="http://www.w3.org/2000/svg"
                        fill="none" viewBox="0 0 24 24">
                        <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4" />
                        <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8v8z" />
                    </svg>
                    <span>{{ isLoading ? 'Đang tạo tài khoản...' : 'Tạo tài khoản' }}</span>
                </button>


            </form>

            <!-- Login link -->
            <p class="text-sm text-center text-gray-500 mt-4">
                Đã có tài khoản?
                <router-link to="/login" class="text-blue-600 hover:underline font-medium">
                    Đăng nhập
                </router-link>
            </p>
        </div>

        <p class="mt-6 text-sm text-gray-400">© 2025 AstroVerse - Nền tảng đọc truyện hiện đại</p>

        <!-- Modal -->
        <!-- Backdrop -->
        <div v-if="showModal" class="fixed inset-0 z-40 flex items-center justify-center bg-black bg-opacity-50">
            <!-- Modal card -->
            <div class="bg-white rounded-2xl shadow-lg w-full max-w-md p-6 text-center relative z-50 animate-fade-in">
                <h2 class="text-2xl font-semibold text-green-600 mb-4">Đăng ký thành công!</h2>
                <p class="text-gray-700 mb-6">
                    Vui lòng kiểm tra email để xác nhận tài khoản của bạn.
                </p>
                <button @click="handleClose"
                    class="px-6 py-2 bg-blue-600 hover:bg-blue-700 text-white font-medium rounded-lg transition duration-300">
                    Đóng
                </button>
            </div>
        </div>
    </div>
</template>

<script>
import { register } from "../services/authService";

export default {
    data() {
        return {
            alias: '', // display name
            email: '',
            role: 'USER',
            username: "",
            password: '',
            confirmPassword: '',
            isLoading: false,

            showModal: false, // Modal visibility state
        }
    },

    computed: {
        isPasswordValid() {
            return this.password && this.validatePassword(this.password);
        },

        passwordsMatch() {
            return this.password === this.confirmPassword;
        },
    },
    methods: {

        validatePassword(password) {
            // Regex: At least 8 characters, 1 uppercase, 1 lowercase, 1 number, 1 special character
            const passwordRegex = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{8,}$/;
            return passwordRegex.test(password);
        },

        handleClose() {
            this.showModal = false;
                            
            this.$router.push('/login'); // Redirect to login page after closing the modal
        },

        async handleRegister() {
            // Validate the form inputs
            if (!this.email || !this.username || !this.password || !this.confirmPassword) {
                alert("Vui lòng điền đầy đủ thông tin.");
                return;
            }

            // if (!this.isPasswordValid(this.password)) {
            //     alert("Mật khẩu không hợp lệ. Vui lòng kiểm tra lại.");
            //     return;
            // }

            // if (!this.passwordsMatch) {
            //     alert("Mật khẩu không khớp.");
            //     return;
            // }


            this.isLoading = true;

            // Create the user data object
            const userRegisterData = {
                email: this.email,
                username: this.username,
                // role: this.role,
                password: this.password,
                alias: this.alias,
            }
            console.log("User data:", userRegisterData);

            try {
                const response = await register(userRegisterData);
                console.log("Register successful:", response);

                this.showModal = true; // Show the modal on successful registration

            } catch (error) {
                alert('Đăng ký thất bại. Vui lòng thử lại.');
            } finally {
                this.isLoading = false;
            }
        },
    }
}
</script>
