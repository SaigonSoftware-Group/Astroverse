<template>
    <div
        class="group border border-gray-200 rounded-2xl overflow-hidden shadow-md hover:shadow-xl transition-shadow duration-300 flex h-60 bg-white hover:scale-[1.01] hover:border-blue-500">

        <!-- Cover Image -->
        <img :src="novel.coverArt" @error="handleImageError" alt="novel image"
            class="flex-shrink-0 w-28 h-full rounded-l-2xl object-cover" />

        <!-- Content -->
        <div class="flex flex-col justify-between px-4 py-3 w-[calc(100%-7rem)]">

            <div class="flex flex-row items-center justify-center w-full">
                <!-- Title -->
                <div class="overflow-hidden">
                    <h3 class="text-lg font-bold truncate text-gray-800 group-hover:text-blue-600 transition">
                        {{ novel.title }}
                    </h3>
                </div>

                <!-- Rating -->
                <div class="ml-auto flex items-center text-sm text-yellow-500 font-semibold">
                    {{ novel.ratingAverage.toFixed(1) }}
                    <i class="fas fa-star ml-1 mb-1"></i>
                </div>
            </div>

            <!-- Author -->
            <div class="w-full">
                <p class="text-sm text-gray-500 mb-1 truncate">
                    <i class="fas fa-user mr-1"></i>{{ novel.authorName || 'Tác giả ẩn danh' }}
                </p>
            </div>

            <!-- Stats -->
            <div class="flex justify-between items-center text-gray-500 text-xs mb-1">
                <div class="flex items-center gap-2">
                    <i class="fas fa-eye"></i>
                    <span>{{ novel.totalViews }} lượt xem</span>
                </div>
                <div class="flex items-center gap-2">
                    <i class="fas fa-heart text-pink-400"></i>
                    <span>{{ novel.totalLikes }}</span>
                </div>
                <div class="flex items-center gap-2">
                    <i class="fas fa-book-open"></i>
                    <span>{{ novel.chapterList !== null ? novel.chapterList.length : novel.chapterCount }} chương</span>
                </div>
            </div>

            <!-- Tags -->
            <div class="flex gap-1 text-xs text-blue-600 font-medium mb-2">
                <span v-for="genre in genres.slice(0, 3)" :key="genre" class="bg-blue-50 px-2 py-1 rounded-full">
                    <i class="fas fa-tag mr-1 text-xs"></i>{{ genre }}
                </span>
            </div>

            <!-- Description -->
            <div v-if="isNovelDescriptionHtml"
                 class="text-sm text-left text-gray-600 line-clamp-2"
                 v-html="sanitizedNovelDescriptionHtml">
            </div>
            <p v-else class="text-sm text-left text-gray-600 line-clamp-2">
                {{ novel.description }}
            </p>

            <!-- Button -->
            <router-link :to="{ name: 'ReviewPage', params: { novelId: novel.novelId } }"
                class="mt-2 w-full p-2 flex items-center justify-center gap-2 text-sm font-medium py-2 border rounded-2xl hover:bg-gray-50 transition">
                <i class="fas fa-book-reader"></i> Đọc Truyện
            </router-link>
        </div>
    </div>
</template>



<script>
import GenreMixin from '../../mixins/GenreMixin';
import ImageFallbackMixin from '../../mixins/ImageFallbackMixin';
import DOMPurify from 'dompurify';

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

        }
    },
    computed: {
        isNovelDescriptionHtml() {
            if (this.novel && this.novel.description) {
                const description = this.novel.description;
                // Basic check for HTML tags.
                return /<[a-z][\s\S]*>/i.test(description);
            }
            return false;
        },
        sanitizedNovelDescriptionHtml() {
            if (this.isNovelDescriptionHtml && this.novel && this.novel.description) {
                return DOMPurify.sanitize(this.novel.description, {
                    USE_PROFILES: { html: true },
                    // Allow a limited set of tags suitable for a card description
                    ALLOWED_TAGS: ['p', 'br', 'strong', 'em', 'b', 'i', 'u', 'span'],
                    ALLOWED_ATTR: [] // No attributes allowed for simplicity in cards
                });
            }
            return '';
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
