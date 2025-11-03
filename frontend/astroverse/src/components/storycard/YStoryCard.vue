<template>
    <div
        class="flex flex-col border border-gray-200 bg-white p-3 rounded-xl shadow-sm hover:shadow-lg transition-all duration-300 hover:scale-[1.015] hover:border-blue-500">

        <!-- Cover -->
        <img :src="novel.coverArt" @error="handleImageError" alt="Novel Avatar"
            class="aspect-[3/4] object-cover rounded-lg mb-3 bg-gray-100 w-full transition-all" />

        <!-- Title & Rating -->
        <div class="flex items-start justify-between mb-2">
            <h2 class="font-semibold text-sm text-gray-800 truncate pr-2">{{ novel.title }}</h2>
            <span class="flex items-center text-sm text-yellow-500">
                {{ novel.ratingAverage.toFixed(1) }}
                <svg xmlns="http://www.w3.org/2000/svg" fill="currentColor" class="w-4 h-4 ml-1" viewBox="0 0 24 24">
                    <path fill-rule="evenodd"
                        d="M10.788 3.21c.448-1.077 1.976-1.077 2.424 0l2.082 5.006 5.404.434c1.164.093 1.636 1.545.749 2.305l-4.117 3.527 1.257 5.273c.271 1.136-.964 2.033-1.96 1.425L12 18.354 7.373 21.18c-.996.608-2.231-.29-1.96-1.425l1.257-5.273-4.117-3.527c-.887-.76-.415-2.212.749-2.305l5.404-.434 2.082-5.005Z"
                        clip-rule="evenodd" />
                </svg>
            </span>
        </div>

        <!-- Genre -->
        <div class="mb-2 text-left overflow-hidden overflow-ellipsis whitespace-nowrap">
            <span v-for="genre in genres.slice(0, 1)" :key="genre"
                class="text-xs text-blue-600 bg-blue-50 px-2 py-1 rounded-full mr-1 ">
                <i class="fas fa-tag mr-1"></i>{{ genre }}
            </span>
        </div>

        <!-- Stats -->
        <div class="flex flex-col text-left gap-1 text-xs text-gray-500">
            <div><i class="fa-solid fa-book-open mr-1"></i> {{ novel.chapterCount }} chương</div>
            <div><i class="fa-regular fa-eye mr-1"></i> {{ formatViews(novel.totalViews) }} lượt xem</div>
            <div><i class="fa-regular fa-heart mr-1"></i> {{ formatViews(novel.totalLikes) }} lượt thích</div>
        </div>

        <!-- Button -->
        <router-link :to="{ name: 'ReviewPage', params: { novelId: novel.novelId } }"
            class="mt-2 w-full flex items-center justify-center gap-2 text-sm font-medium py-2 border rounded-3xl hover:bg-gray-50 transition">
            <i class="fas fa-book-reader"></i> Đọc Truyện
        </router-link>
    </div>
</template>

<script>
import GenreMixin from '../../mixins/GenreMixin';
import ImageFallbackMixin from '../../mixins/ImageFallbackMixin';


export default {
    mixins: [GenreMixin, ImageFallbackMixin],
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
        formatViews(views) {
            if (views >= 1000000) return (views / 1000000).toFixed(1) + "M";
            if (views >= 1000) return (views / 1000).toFixed(1) + "K";
            return views;
        },
    },

    mounted() {
        this.fetchGenreById(this.novel.genreList);

        setInterval(() => {
            // this.fetchGenreById();
        }, 5000)
    }
};
</script>
