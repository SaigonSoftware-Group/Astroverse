<template>
    <div
        class="flex flex-col sm:flex-row bg-white rounded-xl shadow-md overflow-hidden border hover:shadow-lg transition duration-300">
        <!-- Image -->
        <img :src="book.coverArt" @error="handleImageError" alt="Book image"
            class="w-full sm:w-36 h-48 object-cover sm:h-auto sm:rounded-l-xl" />

        <!-- Content -->
        <div class="flex flex-col justify-between p-4 w-full">
            <!-- Title + Stats -->
            <div>
                <div class="flex justify-between items-center">
                    <h3 class="text-lg font-semibold line-clamp-1" :title="book.title">{{ book.title || 'N/A' }}</h3>
                    <div class="flex items-center space-x-3 text-gray-500 text-sm">
                        <div class="flex items-center space-x-1">
                            <i class="fas fa-eye"></i>
                            <span>{{ book.totalViews?.toLocaleString() || 0 }}</span>
                        </div>
                        <div class="flex items-center space-x-1">
                            <i class="fas fa-heart"></i>
                            <span>{{ book.totalLikes?.toLocaleString() || 0 }}</span>
                        </div>
                    </div>
                </div>

                <!-- Tags -->
                <div class="flex flex-wrap gap-1 mt-2 text-xs">
                    <template v-for="genre in book.genreList" :key="genre">
                        <span class="bg-blue-100 text-blue-800 px-2 py-0.5 rounded-full">
                            <i class="fas fa-tag mr-1"></i>{{ genre }}
                        </span>
                    </template>
                    <template v-for="tag in book.tagList" :key="tag">
                        <span class="bg-gray-200 text-gray-800 px-2 py-0.5 rounded-full">
                            <i class="fas fa-hashtag mr-1"></i>{{ tag }}
                        </span>
                    </template>
                    <span class="ml-auto font-semibold text-gray-600">{{ book.chapterCount || 0 }} chương</span>
                </div>

                <!-- Description -->
                <p class="text-gray-600 text-sm mt-2 line-clamp-2 max-sm:hidden">
                    {{ book.description || 'No description available.' }}
                </p>
            </div>

            <!-- Footer -->
            <div class="mt-3 text-sm text-gray-600 flex flex-col sm:flex-row sm:justify-between sm:items-center">
                <p>
                    Ngày đọc: {{ formattedLastReadDate }}
                    <!-- <span v-if="book.lastReadChapterId != -1"> - Chương {{ book.lastReadChapterId }}</span> -->
                </p>
                <div class="flex items-center gap-2 mt-2 sm:mt-0">
                    <router-link :to="{ name: 'ReviewPage', params: { novelId: book.novelId } }"
                        class="text-blue-500 hover:underline">
                        Chi tiết truyện
                    </router-link>
                    <span class="hidden sm:inline">|</span>
                    <router-link
                        :to="{ name: 'ReadingPage', params: { novelTitle: book.title, chapterNumber: book.chapterCount, chapterId: book.lastReadChapterId } }"
                        class="text-blue-600 font-semibold hover:underline">
                        Đọc tiếp
                    </router-link>
                </div>
            </div>
        </div>
    </div>
</template>


<script>
import ImageFallbackMixin from '../../mixins/ImageFallbackMixin';
import { getChapterById } from '../../services/contentService';

export default {
    mixins: [ImageFallbackMixin],
    props: {
        book: { // Renamed prop still acceptable, it receives the merged object
            type: Object,
            required: true,
        },
        rank: { // Keep if needed, though unused in template
            type: Number,
            // required: true, // Make optional if not always needed/used
        },
        formatDate: { // Receive the formatting function from parent
            type: Function,
            required: true,
        }
    },

    data() {
        return {

        };
    },

    computed: {
        formattedLastReadDate() {
            // Use the function passed via props
            return this.formatDate(this.book.lastReadTime);
        },
    },
    methods: {
        // storeBook method might not be needed if navigation handles state
        storeBook(book) {
            // Consider if using Vuex store is still the best approach
            // Or if route params are sufficient
            // this.$store.commit("setCurrentBook", book); // If still using Vuex
        },

        // Placeholder for navigation if needed differently
        navigateToDetails() {
            this.$router.push({ name: 'ReviewPage', params: { bookID: this.book.novelId } });
        },
        navigateToContinueReading() {
            this.$router.push({ name: 'ReadPage', params: { novelId: this.book.novelId, chapterId: this.book.lastReadChapterId } });
        },
    },

};
</script>

<style scoped>
/* Add object-cover to ensure images cover the area without distortion */
img {
    object-fit: cover;
}
</style>