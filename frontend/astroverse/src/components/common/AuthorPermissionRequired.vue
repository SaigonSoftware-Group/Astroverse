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

                console.log(this.formData);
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
                this.$toast?.error("Có lỗi xảy ra. Vui lòng thử lại!");
                console.error(error);
            }
        },
    },
};
</script>

<style scoped>
/* Shake animation nếu muốn thêm hiệu ứng sau này */
/* Add modal transitions nếu cần */
</style>
