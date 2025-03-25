<template>
    <div
        class="border-2 rounded-lg h-56 flex shadow-xl mb-1 transform transition-transform duration-300 hover:scale-105 hover:shadow-lg">
        <!-- Image -->
        <img :src="novel.coverArt" alt="novel image" class="flex-shrink-0 w-28 h-full rounded-l-lg" />

        <!-- Info -->
        <div class="p-2 flex flex-col">

            <div class="">
                <h3 class="text-left font-semibold text-lg overflow-hidden overflow-ellipsis whitespace-nowrap">{{
                    novel.title }}</h3>
            </div>

            <div class="flex justify-between">
                <div class="flex items-center text-sm text-gray-400 mt-2 md:mt-0">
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
                </div>

                <div class="flex items-center">
                    <span class="text-sm">{{ novel.chapterCount }} Chương</span>

                    <!-- Star -->
                    <span class="text-sm ml-4 mr-1 my-0.5">{{ novel.ratingAverage }}</span>
                    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="currentColor"
                        class="size-4 text-yellow-500 my-1 mr-auto">
                        <path fill-rule="evenodd"
                            d="M10.788 3.21c.448-1.077 1.976-1.077 2.424 0l2.082 5.006 5.404.434c1.164.093 1.636 1.545.749 2.305l-4.117 3.527 1.257 5.273c.271 1.136-.964 2.033-1.96 1.425L12 18.354 7.373 21.18c-.996.608-2.231-.29-1.96-1.425l1.257-5.273-4.117-3.527c-.887-.76-.415-2.212.749-2.305l5.404-.434 2.082-5.005Z"
                            clip-rule="evenodd" />
                    </svg>
                </div>
            </div>



            <!-- Tags -->
            <div class="flex flex-wrap text-sm my-2">
                <span v-for="genre in genres.slice(0, 3)" :key="genre"
                    class="px-2 py-1 bg-gray-200 rounded-full mr-1 mb-1">
                    <i class="fas fa-tag pr-1"></i>
                    <span>{{ genre }}</span>
                </span>
            </div>

            <!-- Desscription -->
            <p class="text-left text-sm text-gray-400 description">{{ novel.description }}</p>

            <!-- ReadNovel Button -->
            <router-link :to="{ name: 'ReviewPage', params: { novelID: novel.id } }" @click.native="storeNovel(novel)"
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
    },
    data() {
        return {

        }
    },

    methods: {
        storeNovel(novel) {
            this.$store.commit("setCurrentNovel", novel);
        },
    },
    mounted() {
        this.fetchGenreById(this.novel.genreList);
    }
};
</script>


<style scoped>
.description {
    display: -webkit-box;
    -webkit-line-clamp: 3;
    /* Số lượng hàng tối đa */
    -webkit-box-orient: vertical;
    overflow: hidden;
    text-overflow: ellipsis;
}
</style>
