<template>
    <div class="text-center mt-10">
        <h1 :class="state === 'success' ? 'text-2xl font-bold text-green-600' : 'text-2xl font-bold text-red-600'">
            {{ state === 'success' ? 'Xác minh email thành công' : 'Xác minh email thất bại' }}
        </h1>
        <p class="text-gray-500">
            Bạn sẽ được chuyển hướng về trang chủ sau vài giây...</p>
    </div>
</template>

<script>
export default {
    props: {
        state: {
            type: String,
            required: true, // "success" or "failed"
        }
    },
    mounted() {
        setTimeout(() => {
            this.$router.push('/');
        }, 3000);
    }
};
</script>
