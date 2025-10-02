<template>
    <div class="flex flex-col items-center justify-center h-screen bg-gray-100">
        <div class="bg-white p-8 rounded-lg shadow-xl text-center max-w-md w-full">
            <h1 class="text-3xl font-bold text-red-600 mb-4">Quyền truy cập bị từ chối</h1>
            <p class="text-gray-700 mb-6">
                Bạn cần đăng ký quyền <strong>tác giả</strong> để sử dụng chức năng này.
            </p>
            <div class="flex justify-center gap-4">
                <button @click="redirectToHome"
                    class="bg-gray-300 hover:bg-gray-400 text-gray-800 font-semibold py-2 px-4 rounded">
                    Quay về trang chủ
                </button>
                <button @click="showModal = true"
                    class="bg-blue-600 hover:bg-blue-700 text-white font-semibold py-2 px-4 rounded">
                    Đăng ký tác giả
                </button>
            </div>
        </div>

        <!-- Modal -->
        <div v-if="showModal" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
            <div class="bg-white w-full max-w-lg p-6 rounded-lg shadow-lg relative">
                <h2 class="text-xl font-bold text-gray-800 mb-4">🎉 Quyền lợi khi trở thành tác giả</h2>
                <ul class="list-disc list-inside text-gray-700 space-y-2 text-left">
                    <li>Đăng truyện lên hệ thống.</li>
                    <li>Truy cập bảng điều khiển tác giả.</li>
                    <li>Quản lý chương và nội dung truyện.</li>
                    <li>Thống kê lượt đọc, tương tác.</li>
                    <li>Tham gia các sự kiện, giải thưởng.</li>
                </ul>
                <div class="mt-6 flex justify-end gap-2">
                    <button @click="showModal = false"
                        class="px-4 py-2 bg-gray-200 text-gray-700 rounded hover:bg-gray-300">
                        Hủy
                    </button>
                    <button @click="registerAuthor"
                        class="px-4 py-2 bg-green-500 text-white rounded hover:bg-green-600">
                        Xác nhận đăng ký
                    </button>
                </div>
            </div>
        </div>
    </div>
</template>

<script>
import store from "../../store";
import useNotificationHandler from "../../mixins/useNotification";

import AccountMixin from "../../mixins/UserAccount/AccountMixin";

export default {
    mixins: [AccountMixin],
    data() {
        return {
            showModal: false,

            formData: {
                accountId: '',
                username: '',
                alias: '',
                email: '',
                roleIdList: [],
            },
        };
    },

    setup() {
        const { showSuccess, showError } = useNotificationHandler();

        return {
            showSuccess,
            showError,
        };
    },

    methods: {
        redirectToHome() {
            this.$router.push("/home");
        },
        redirectToAuthorPage() {
            this.$router.push("/author/writing");
        },

        validateFormData() {
            // Ensure all required fields exist
            if (!this.formData.accountId) {
                this.showError("Thiếu thông tin Account ID!", "Vui lòng đăng nhập lại.");
                return false;
            }

            if (!this.formData.username) {
                this.showError("Thiếu thông tin tên người dùng!", "Vui lòng đăng nhập lại.");
                return false;
            }

            if (!this.formData.email) {
                this.showError("Thiếu thông tin email!", "Vui lòng đăng nhập lại.");
                return false;
            }

            // Validate alias length (4-50 characters)
            if (!this.formData.alias) {
                // If no alias, create one from username (only if username is valid length)
                if (this.formData.username.length <= 50) {
                    this.formData.alias = this.formData.username;
                    console.log(`Tạo alias mặc định từ username: "${this.formData.alias}"`);
                } else {
                    this.showError("Không thể tạo tên hiển thị!", `Tên người dùng quá dài (${this.formData.username.length} ký tự). Vui lòng liên hệ admin để cập nhật tên người dùng trước.`);
                    return false;
                }
            } else if (this.formData.alias.length > 50) {
                this.showError("Tên hiển thị quá dài!", `Tên hiển thị hiện tại có ${this.formData.alias.length} ký tự, vượt quá giới hạn 50 ký tự cho phép. Vui lòng rút ngắn tên hiển thị trong hồ sơ của bạn trước khi đăng ký tác giả.`);
                return false;
            } else if (this.formData.alias.length < 4) {
                this.showError("Tên hiển thị quá ngắn!", "Tên hiển thị phải từ 4-50 ký tự. Vui lòng cập nhật tên hiển thị dài hơn trong hồ sơ của bạn.");
                return false;
            }

            // Validate username length (8-20 characters)  
            if (this.formData.username && this.formData.username.length > 20) {
                this.showError("Tên người dùng quá dài!", `Tên người dùng hiện tại có ${this.formData.username.length} ký tự, vượt quá giới hạn 20 ký tự cho phép. Vui lòng liên hệ admin để cập nhật tên người dùng trước khi đăng ký tác giả.`);
                return false;
            }

            if (this.formData.username && this.formData.username.length < 8) {
                this.showError("Tên người dùng quá ngắn!", `Tên người dùng hiện tại chỉ có ${this.formData.username.length} ký tự, cần tối thiểu 8 ký tự. Vui lòng liên hệ admin để cập nhật tên người dùng.`);
                return false;
            }

            // Check accountId format (must be 10 characters)
            if (this.formData.accountId && this.formData.accountId.length !== 10) {
                this.showError("Lỗi Account ID!", "Account ID phải đúng 10 ký tự.");
                return false;
            }

            // Check email format
            const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
            if (this.formData.email && !emailRegex.test(this.formData.email)) {
                this.showError("Email không hợp lệ!", "Vui lòng kiểm tra định dạng email.");
                return false;
            }

            return true;
        },

        async registerAuthor() {
            try {

                if (store.getters.user) {
                    this.formData.accountId = store.getters.user.accountId;
                    this.formData.username = store.getters.user.username;
                    this.formData.alias = store.getters.user.alias;
                    this.formData.email = store.getters.user.email;
                } else {
                    alert("Bạn chưa đăng nhập!");
                    return;
                }

                // Validate data before sending
                if (!this.validateFormData()) {
                    return;
                }

                // Log final form data for debugging
                console.log("Form data được gửi:", {
                    ...this.formData,
                    aliasLength: this.formData.alias?.length,
                    usernameLength: this.formData.username?.length,
                    accountIdLength: this.formData.accountId?.length,
                    validation: {
                        aliasValid: this.formData.alias?.length >= 4 && this.formData.alias?.length <= 50,
                        usernameValid: this.formData.username?.length >= 8 && this.formData.username?.length <= 20,
                        accountIdValid: this.formData.accountId?.length === 10
                    }
                });
                
                this.formData.roleIdList = ["ROL0002", "ROL0003"]; // ROL0003 is Author's ID

                const response = await this.updateUserInfo(this.formData);

                console.log(response);
                // show info
                if (response.status === 200) {
                    this.showSuccess("Đăng ký tác giả thành công!", "Hãy thoả sức sáng tạo nội dung của riêng bạn!", "Chúc bạn thành công!");
                } else {
                    this.showError("Đăng ký tác giả thất bại!");
                }


                this.$store.dispatch('updateUser', {
                    ...this.$store.getters.user,
                    roleIdList: this.formData.roleIdList,
                });
                // Điều hướng về trang chủ
                this.redirectToHome();
            } catch (error) {
                this.$toast?.error("Lỗi đăng ký tác giả. Vui lòng thử lại!");
                console.error("Lỗi đăng ký tác giả:", error);
                
                // Show specific error messages based on error type
                if (error.status === 400 && error.message?.includes('validation')) {
                    this.showError("Lỗi validation dữ liệu!", "Vui lòng kiểm tra lại thông tin trong hồ sơ của bạn.");
                } else if (error.status === 500) {
                    this.showError("Lỗi hệ thống!", "Có lỗi xảy ra trên server. Vui lòng thử lại sau.");
                } else if (error.message) {
                    this.showError("Đăng ký thất bại!", error.message);
                } else {
                    this.showError("Có lỗi xảy ra!", "Vui lòng thử lại sau hoặc liên hệ admin.");
                }
                
                this.showModal = false; // Close modal on error
            }
        },
    },
};
</script>

<style scoped>
/* Shake animation nếu muốn thêm hiệu ứng sau này */
/* Add modal transitions nếu cần */
</style>