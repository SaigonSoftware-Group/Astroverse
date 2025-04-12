<template>
    <div class="flex shadow-inner border rounded-lg mb-4 h-48">
        <!-- Image -->
        <img :src="novel.coverArt" alt="novel image" class="w-36 h-full object-cover flex-shrink-0 mr-4 rounded-l-lg" />

        <!-- Info -->
        <div class="flex flex-col p-2">
            <div class="flex flex-row">
                <!-- Rank -->

                <!-- Rank Icon -->
                <div class="flex items-center">
                    <template v-if="rank === 1">
                        <img src="../../assets/images/ranking/top1.png" alt="Top 1" class="w-12 h-12" />
                    </template>
                    <template v-else-if="rank === 2">
                        <img src="../../assets/images/ranking/top2.png" alt="Top 2" class="w-12 h-12" />
                    </template>
                    <template v-else-if="rank === 3">
                        <img src="../../assets/images/ranking/top3s.png" alt="Top 3" class="w-12 h-12" />
                    </template>
                    <template v-else>
                        <span class="w-9 h-9 flex items-center justify-center rounded-full bg-red-600 text-white">
                            {{ rank }}
                        </span>
                    </template>

                    <h3 class="text-left font-semibold text-lg ml-2">{{ novel.title }}</h3>
                </div>

                <span class="ml-auto text-sm text-gray-400 flex items-center">
                    <!-- Icon mắt và lượt xem -->
                    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 16 16" fill="currentColor"
                        class="w-5 h-5 m-1 pt-0.5">
                        <path d="M8 9.5a1.5 1.5 0 1 0 0-3 1.5 1.5 0 0 0 0 3Z" />
                        <path fill-rule="evenodd"
                            d="M1.38 8.28a.87.87 0 0 1 0-.566 7.003 7.003 0 0 1 13.238.006.87.87 0 0 1 0 .566A7.003 7.003 0 0 1 1.379 8.28ZM11 8a3 3 0 1 1-6 0 3 3 0 0 1 6 0Z"
                            clip-rule="evenodd" />
                    </svg>
                    <span class="mr-4">{{ novel.totalViews }}</span>

                    <!-- Icon trái tim và bình chọn -->
                    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 16 16" fill="currentColor" class="size-5 m-1">
                        <path
                            d="M2 6.342a3.375 3.375 0 0 1 6-2.088 3.375 3.375 0 0 1 5.997 2.26c-.063 2.134-1.618 3.76-2.955 4.784a14.437 14.437 0 0 1-2.676 1.61c-.02.01-.038.017-.05.022l-.014.006-.004.002h-.002a.75.75 0 0 1-.592.001h-.002l-.004-.003-.015-.006a5.528 5.528 0 0 1-.232-.107 14.395 14.395 0 0 1-2.535-1.557C3.564 10.22 1.999 8.558 1.999 6.38L2 6.342Z" />
                    </svg>
                    <span>{{ novel.totalLikes }}</span>
                </span>
            </div>

            <div class="flex items-center mb-2">
                
            </div>

            <div class="text-sm mb-2 flex flex-wrap items-center">
                <!-- Tags -->
                <span v-for="genre in genres.slice(0,3)" :key="genre" class="px-2 py-1 bg-gray-200 rounded-full mr-1">
                    <i class="fas fa-tag pr-1"></i>
                    <span>{{ genre }}</span>
                </span>

                <!-- Chương -->
                <span class="ml-auto text-sm font-semibold mb-3">{{ novel.chapterCount }} Chương</span>
            </div>

            <!-- Description -->
            <p class="text-left text-sm text-gray-400 h-16 overflow-hidden">{{ novel.description }}</p>

            <!-- Readnovel Button -->
            <router-link :to="{ name: 'ReviewPage', params: { novelId: novel.novelId } }"
                class="text-blue-600 flex mt-auto justify-center"> ĐỌC TRUYỆN </router-link>
        </div>
    </div>
</template>
<script>
import GenreMixin from '../../mixins/GenreMixin';

export default {
    mixins: [GenreMixin],
    props: {
        novel: {
            type: Object,
            required: true,
        },
        rank: {
            type: Number, // Thứ tự được truyền vào
            required: true,
        },
    },
    mounted() {
        this.fetchGenreById(this.novel.genreList);
    },
};
</script>
