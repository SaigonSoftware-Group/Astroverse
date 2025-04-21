<template>
    <div class="flex flex-col items-center justify-center h-screen bg-gray-100">
        <div class="bg-white p-6 rounded-lg shadow-md text-center">
            <h1 class="text-2xl font-bold text-red-500 mb-4">Quyền truy cập bị từ chối</h1>
            <p class="text-gray-700 mb-6">
                Bạn cần đăng ký quyền tác giả để sử dụng chức năng này.
            </p>
            <button @click="redirectToRegister"
                class="bg-blue-500 hover:bg-blue-600 text-white font-bold py-2 px-4 rounded">
                Quay trở về trang chủ
            </button>
        </div>
    </div>
</template>

<script>
export default {
    methods: {
        redirectToRegister() {
            this.$router.push('/home'); // Điều hướng đến trang đăng ký quyền tác giả
        },
    },
};
</script>

<style scoped>
/* Thêm CSS tùy chỉnh nếu cần */
</style>