<template>
    <div
        class="bg-white p-2 rounded-lg shadow-2xl transform transition-transform duration-300 hover:scale-105 hover:shadow-lg">
        <!-- Avatar truyện -->
        <img :src="novel.coverArt" alt="Novel Avatar" class="w-full h-64 object-cover rounded-md mb-2" />

        <div class="flex">
            <!-- Title -->
            <div
                class="text-left text-black text-sm font-semibold mb-2 overflow-hidden overflow-ellipsis whitespace-nowrap">
                {{ novel.title }}</div>

            <!-- Rating and Star -->
            <span class="text-sm ml-auto flex items-center mb-2">
                {{ novel.ratingAverage }}
                <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="currentColor"
                    class="size-4 text-yellow-500">
                    <path fill-rule="evenodd"
                        d="M10.788 3.21c.448-1.077 1.976-1.077 2.424 0l2.082 5.006 5.404.434c1.164.093 1.636 1.545.749 2.305l-4.117 3.527 1.257 5.273c.271 1.136-.964 2.033-1.96 1.425L12 18.354 7.373 21.18c-.996.608-2.231-.29-1.96-1.425l1.257-5.273-4.117-3.527c-.887-.76-.415-2.212.749-2.305l5.404-.434 2.082-5.005Z"
                        clip-rule="evenodd" />
                </svg>
            </span>
        </div>

        <!-- Tags or Genres -->
        <div class="text-xs mb-2 flex">
            <span v-for="genre in genres.slice(0, 1)" :key="genre" class="px-2 py-1 bg-gray-200 rounded-full mr-1">
                <i class="fas fa-tag pr-1"></i>
                <span>{{ genre }}</span>
            </span>
        </div>

        <!-- Số lượt xem và số người bình chọn -->
        <div class="flex items-center text-gray-400 text-sm mb-2">
            <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 16 16" fill="currentColor" class="size-5 m-1">
                <path d="M8 9.5a1.5 1.5 0 1 0 0-3 1.5 1.5 0 0 0 0 3Z" />
                <path fill-rule="evenodd"
                    d="M1.38 8.28a.87.87 0 0 1 0-.566 7.003 7.003 0 0 1 13.238.006.87.87 0 0 1 0 .566A7.003 7.003 0 0 1 1.379 8.28ZM11 8a3 3 0 1 1-6 0 3 3 0 0 1 6 0Z"
                    clip-rule="evenodd" />
            </svg>
            <span class="mr-2">{{ novel.totalViews }}</span>

            <span class="mx-2">|</span>

            <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 16 16" fill="currentColor" class="size-5 m-1">
                <path
                    d="M2 6.342a3.375 3.375 0 0 1 6-2.088 3.375 3.375 0 0 1 5.997 2.26c-.063 2.134-1.618 3.76-2.955 4.784a14.437 14.437 0 0 1-2.676 1.61c-.02.01-.038.017-.05.022l-.014.006-.004.002h-.002a.75.75 0 0 1-.592.001h-.002l-.004-.003-.015-.006a5.528 5.528 0 0 1-.232-.107 14.395 14.395 0 0 1-2.535-1.557C3.564 10.22 1.999 8.558 1.999 6.38L2 6.342Z" />
            </svg>
            <span>{{ novel.totalLikes }}</span>
        </div>
    </div>
</template>
<script>
import { getGenreById } from '../../services/contentService';


export default {
    props: {
        novel: {
            type: Object,
            required: true,
        },
    },
    data() {
        return {
            genres: [],
        }
    },

    methods: {

        async fetchGenreById() {
            try {

                if (!this.novel || !this.novel.genreId || this.novel.genreList.length === 0) {
                    console.log("No genre found")
                }

                const promises = this.novel.genreList.map(id => getGenreById(id));
                const responses = await Promise.all(promises);

                this.genres = responses.map(response => response.payload.name);

                console.log("Fetch all genres by ID: ", response.data);

            } catch (error) {
                console.log("Get genre failed: ", error);
            }
        }
    },

    mounted() {
        this.fetchGenreById();

        setInterval(() => {
            // this.fetchGenreById();
        }, 5000) 
    }
};
</script>
