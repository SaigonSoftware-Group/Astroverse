<template>
    <div class="bg-white p-2 rounded-lg shadow-2xl">
        <!-- Avatar truyện -->
        <img :src="book.avatar" alt="Book Avatar" class="w-full h-48 object-cover rounded-md mb-2" />

        <!-- Thông tin mô tả truyện -->
        <div class="text-left text-black text-sm font-semibold mb-2">{{ book.title }}</div>

        <!-- Số lượt xem và số người bình chọn -->
        <div class="flex items-center text-gray-400 text-sm mb-2">
            <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 16 16" fill="currentColor" class="size-5 m-1">
                <path d="M8 9.5a1.5 1.5 0 1 0 0-3 1.5 1.5 0 0 0 0 3Z" />
                <path
                    fill-rule="evenodd"
                    d="M1.38 8.28a.87.87 0 0 1 0-.566 7.003 7.003 0 0 1 13.238.006.87.87 0 0 1 0 .566A7.003 7.003 0 0 1 1.379 8.28ZM11 8a3 3 0 1 1-6 0 3 3 0 0 1 6 0Z"
                    clip-rule="evenodd"
                />
            </svg>
            <span class="mr-2">{{ book.views }}</span>

            <span class="mx-2">|</span>

            <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 16 16" fill="currentColor" class="size-5 m-1">
                <path
                    d="M2 6.342a3.375 3.375 0 0 1 6-2.088 3.375 3.375 0 0 1 5.997 2.26c-.063 2.134-1.618 3.76-2.955 4.784a14.437 14.437 0 0 1-2.676 1.61c-.02.01-.038.017-.05.022l-.014.006-.004.002h-.002a.75.75 0 0 1-.592.001h-.002l-.004-.003-.015-.006a5.528 5.528 0 0 1-.232-.107 14.395 14.395 0 0 1-2.535-1.557C3.564 10.22 1.999 8.558 1.999 6.38L2 6.342Z"
                />
            </svg>
            <span>{{ book.votes }}</span>
        </div>
    </div>
</template>
<script>
export default {
    props: {
        book: {
            type: Object,
            required: true,
        },
    },
};
</script>
