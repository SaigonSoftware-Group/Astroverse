<template>
    <div class="flex flex-col items-center justify-center sm:flex-row shadow-inner border rounded-lg p-1">
        <!-- Image -->
        <img :src="book.avatar" @error="handleImageError" alt="Book image"
            class="max-sm:w-full max-sm:h-48 w-36 h-auto sm:mr-4 rounded-lg" />

        <!-- Info -->
        <div class="flex flex-col flex-grow p-2 h-auto">
            <div class="flex flex-col sm:flex-row">
                <!-- Title -->
                <div class="flex items-center">
                    <h3 class="text-left font-semibold sm:text-lg">{{ book.title }}</h3>
                </div>

                <div class="max-sm:hidden sm:ml-auto flex items-center text-sm text-gray-400">
                    <!-- Views Icon -->
                    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 16 16" fill="currentColor"
                        class="w-5 h-5 m-1 pt-0.5">
                        <path d="M8 9.5a1.5 1.5 0 1 0 0-3 1.5 1.5 0 0 0 0 3Z" />
                        <path fill-rule="evenodd"
                            d="M1.38 8.28a.87.87 0 0 1 0-.566 7.003 7.003 0 0 1 13.238.006.87.87 0 0 1 0 .566A7.003 7.003 0 0 1 1.379 8.28ZM11 8a3 3 0 1 1-6 0 3 3 0 0 1 6 0Z"
                            clip-rule="evenodd" />
                    </svg>
                    <span class="mr-4">{{ book.views.toLocaleString() }}</span>

                    <!-- Votes Icon -->
                    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 16 16" fill="currentColor" class="w-5 h-5 m-1">
                        <path
                            d="M2 6.342a3.375 3.375 0 0 1 6-2.088 3.375 3.375 0 0 1 5.997 2.26c-.063 2.134-1.618 3.76-2.955 4.784a14.437 14.437 0 0 1-2.676 1.61c-.02.01-.038.017-.05.022l-.014.006-.004.002h-.002a.75.75 0 0 1-.592.001h-.002l-.004-.003-.015-.006a5.528 5.528 0 0 1-.232-.107 14.395 14.395 0 0 1-2.535-1.557C3.564 10.22 1.999 8.558 1.999 6.38L2 6.342Z" />
                    </svg>
                    <span>{{ book.votes.toLocaleString() }}</span>
                </div>
            </div>

            <!-- Tags -->
            <div class="hidden sm:flex text-sm my-2 items-center">
                <span v-for="tag in book.tags" :key="tag" class="px-2 py-1 bg-gray-200 rounded-full mr-1">
                    <i class="fas fa-tag pr-1"></i>
                    <span>{{ tag }}</span>
                </span>
                <span class="ml-auto text-sm font-semibold">{{ book.latestChapter.number }} Chương</span>
            </div>

            <p class="max-sm:hidden line-clamp-2 text-left text-sm text-gray-400">
                {{ book.description }}
            </p>

            <!-- Footer (Ngày đọc + Buttons) -->
            <div class="mt-auto text-sm sm:text-right">
                <p class="mb-1">Ngày đọc: 10/1/2024 - Chapter 10</p>

                <router-link :to="{ name: 'ReviewPage', params: { bookID: book.id } }" @click.native="storeBook(book)"
                    class="text-blue-500 text-sm inline-block my-2"> CHI TIẾT TRUYỆN </router-link>
                <span class="max-sm:hidden mx-2">|</span>
                <router-link :to="{ name: 'ReviewPage', params: { bookID: book.id } }" @click.native="storeBook(book)"
                    class="text-blue-600 text-lg inline-block"> ĐỌC TIẾP</router-link>
            </div>
        </div>
    </div>
</template>

<script>
import ImageFallbackMixin from '../../mixins/ImageFallbackMixin';

export default {
    mixins: [ImageFallbackMixin],
    props: {
        book: {
            type: Object,
            required: true,
        },
        rank: {
            type: Number, // Thứ tự được truyền vào
            required: true,
        },
    },

    methods: {
        storeBook(book) {
            this.$store.commit("setCurrentBook", book);
        },
    },
};
</script>
