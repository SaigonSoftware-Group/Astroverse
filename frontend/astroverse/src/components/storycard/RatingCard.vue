<template>
    <div
        class="flex border border-gray-200 bg-white rounded-xl shadow-sm hover:shadow-md transition overflow-hidden h-52">

        <!-- Cover -->
        <img :src="novel.coverArt" @error="handleImageError" alt="novel image"
            class="w-36 h-full flex-shrink-0 object-cover rounded-l-xl" />

        <!-- Info -->
        <div class="flex flex-col flex-grow px-4 py-3 relative">

            <!-- Title + Rank -->
            <div class="flex items-center mb-2">
                <!-- Rank -->
                <div class="w-12 h-12 flex items-center justify-center">
                    <template v-if="rank === 1">
                        <img src="../../assets/images/ranking/top1.png" class="w-full h-full object-contain" />
                    </template>
                    <template v-else-if="rank === 2">
                        <img src="../../assets/images/ranking/top2.png" class="w-full h-full object-contain" />
                    </template>
                    <template v-else-if="rank === 3">
                        <img src="../../assets/images/ranking/top3s.png" class="w-full h-full object-contain" />
                    </template>
                    <template v-else>
                        <div
                            class="bg-red-600 text-white w-9 h-9 text-center rounded-full flex items-center justify-center font-bold text-sm">
                            {{ rank }}
                        </div>
                    </template>
                </div>

                <!-- Title -->
                <h3 class="ml-3 text-base sm:text-lg font-semibold text-gray-800 truncate">
                    {{ novel.title }}
                </h3>

                <!-- Stats -->
                <div class="ml-auto flex items-center text-sm text-gray-500 gap-4">
                    <span class="flex items-center">
                        <i class="fa-regular fa-eye mr-1 text-gray-400"></i>{{ novel.totalViews }}
                    </span>
                    <span class="flex items-center">
                        <i class="fa-regular fa-heart mr-1 text-gray-400"></i>{{ novel.totalLikes }}
                    </span>
                </div>
            </div>

            <!-- Tags + Chapter Count -->
            <div class="flex flex-wrap gap-2 text-xs text-blue-700 font-medium mb-2">
                <span v-for="genre in genres.slice(0, 3)" :key="genre" class="bg-blue-50 px-2 py-1 rounded-full">
                    <i class="fas fa-tag mr-1"></i>{{ genre }}
                </span>
                <span class="ml-auto text-sm text-gray-600 font-semibold">
                    {{ novel.chapterCount }} chương
                </span>
            </div>

            <!-- Description -->
            <p class="text-sm text-gray-500 line-clamp-2 mb-3">
                {{ novel.description }}
            </p>

            <!-- CTA -->
            <router-link :to="{ name: 'ReviewPage', params: { novelId: novel.novelId } }"
                class="text-center text-sm text-blue-600 hover:underline font-medium mt-auto">
                <i class="fas fa-book-reader mr-1"></i> ĐỌC TRUYỆN
            </router-link>
        </div>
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
