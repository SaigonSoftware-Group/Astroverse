<template>
    <div
        class="bg-white shadow-md rounded-xl overflow-hidden transition hover:shadow-lg hover:-translate-y-1 duration-300">
        <!-- Image -->
        <div class="aspect-square bg-gray-100">
            <img :src="novel.coverArt" @error="handleImageError" :alt="novel.title"
                class="object-cover w-full h-full" />
        </div>

        <!-- Content -->
        <div class="p-4 space-y-2">
            <!-- Title -->
            <h3 class="text-lg font-bold text-gray-800 overflow-hidden overflow-ellipsis whitespace-nowrap">{{
                novel.title }}</h3>

            <!-- Author -->
            <p class="text-sm text-gray-500 flex items-center gap-2">
                <i class="fa-solid fa-user text-gray-400"></i>
                {{ novel.author }}
            </p>

            <!-- Description -->
            <div v-if="isNovelDescriptionHtml"
                 class="text-sm text-left text-gray-600 line-clamp-2"
                 v-html="sanitizedNovelDescriptionHtml">
            </div>
            <p v-else class="text-sm text-left text-gray-600 line-clamp-2">
                {{ novel.description }}
            </p>

            <!-- Stats -->
            <div class="flex flex-wrap items-center text-sm text-gray-500 gap-3 mt-2">
                <span><i class="fa-solid fa-star text-yellow-400"></i> {{ novel.ratingAverage }}</span>
                <span><i class="fa-solid fa-book-open"></i> {{ novel.chapterCount }} chương</span>
                <span><i class="fa-regular fa-eye"></i> {{ formatViews(novel.totalViews) }} lượt xem</span>
            </div>

            <!-- Button -->
            <router-link :to="{ name: 'ReviewPage', params: { novelId: novel.novelId } }"
                class="w-full flex items-center justify-center gap-2 text-sm font-medium py-2 border rounded-lg hover:bg-gray-50 transition">
                <i class="fas fa-book-reader"></i> Đọc Ngay
            </router-link>
        </div>
    </div>
</template>

<script>
import ImageFallbackMixin from '../../mixins/ImageFallbackMixin';
import DOMPurify from 'dompurify';

export default {
    name: "GenreCard",
    mixins: [ImageFallbackMixin],
    props: {
        novel: {
            type: Object,
            required: true,
        },
    },
    methods: {
        formatViews(views) {
            if (views >= 1000000) return (views / 1000000).toFixed(1) + "M";
            if (views >= 1000) return (views / 1000).toFixed(1) + "K";
            return views;
        },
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
    }
};
</script>

<style scoped>
/* For line clamping */
.line-clamp-3 {
    display: -webkit-box;
    -webkit-line-clamp: 3;
    -webkit-box-orient: vertical;
    overflow: hidden;
}
</style>
