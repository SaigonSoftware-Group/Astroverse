<template>
    <div class="flex flex-col items-center justify-center sm:flex-row shadow-inner border rounded-lg p-1">
    
        <!-- Image -->
        <img :src="book.coverArt" @error="handleImageError" alt="Book image"
            class="max-sm:w-full max-sm:h-48 w-36 h-auto sm:mr-4 rounded-lg" />

        <!-- Info -->
        <div class="flex flex-col flex-grow p-2 h-auto">
            <div class="flex flex-col sm:flex-row">
                <!-- Title -->
                <div class="flex items-center">
                    <h3 class="text-left font-semibold sm:text-lg line-clamp-1" :title="book.title">{{ book.title ||
                        'N/A' }}</h3>
                </div>

                <div class="max-sm:hidden sm:ml-auto flex items-center text-sm text-gray-400">
                    <!-- Views Icon - Use totalViews -->
                    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 16 16" fill="currentColor"
                        class="w-5 h-5 m-1 pt-0.5">
                        <path d="M8 9.5a1.5 1.5 0 1 0 0-3 1.5 1.5 0 0 0 0 3Z" />
                        <path fill-rule="evenodd"
                            d="M1.38 8.28a.87.87 0 0 1 0-.566 7.003 7.003 0 0 1 13.238.006.87.87 0 0 1 0 .566A7.003 7.003 0 0 1 1.379 8.28ZM11 8a3 3 0 1 1-6 0 3 3 0 0 1 6 0Z"
                            clip-rule="evenodd" />
                    </svg>
                    <span class="mr-4">{{ book.totalViews?.toLocaleString() || 0 }}</span>

                    <!-- Votes Icon - Use totalLikes -->
                    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 16 16" fill="currentColor" class="w-5 h-5 m-1">
                        <path
                            d="M2 6.342a3.375 3.375 0 0 1 6-2.088 3.375 3.375 0 0 1 5.997 2.26c-.063 2.134-1.618 3.76-2.955 4.784a14.437 14.437 0 0 1-2.676 1.61c-.02.01-.038.017-.05.022l-.014.006-.004.002h-.002a.75.75 0 0 1-.592.001h-.002l-.004-.003-.015-.006a5.528 5.528 0 0 1-.232-.107 14.395 14.395 0 0 1-2.535-1.557C3.564 10.22 1.999 8.558 1.999 6.38L2 6.342Z" />
                    </svg>
                    <span>{{ book.totalLikes?.toLocaleString() || 0 }}</span>
                </div>
            </div>

            <!-- Tags/Genres - Use genreList (assuming enrichment) -->
            <div class="hidden sm:flex text-xs my-2 items-center flex-wrap gap-1">
                <!-- Display Genres -->
                <span v-for="genre in book.genreList" :key="genre"
                    class="px-2 py-0.5 bg-blue-100 text-blue-800 rounded-full mr-1">
                    <i class="fas fa-tag pr-1"></i> <!-- Consider a genre icon -->
                    <span>{{ genre }}</span>
                </span>
                <!-- Optionally display Tags too -->
                <span v-for="tag in book.tagList" :key="tag"
                    class="px-2 py-0.5 bg-gray-200 text-gray-800 rounded-full mr-1">
                    <i class="fas fa-hashtag pr-1"></i>
                    <span>{{ tag }}</span>
                </span>
                <!-- Use chapterCount -->
                <span class="ml-auto text-sm font-semibold whitespace-nowrap">{{ book.chapterCount || 0 }} Chương</span>
            </div>

            <!-- Description -->
            <p class="max-sm:hidden line-clamp-2 text-left text-sm text-gray-500 my-1">
                {{ book.description || 'No description available.' }}
            </p>

            <!-- Footer (Ngày đọc + Buttons) -->
            <div class="mt-auto text-sm sm:text-right">
                <!-- Display dynamic date and chapter ID -->
                <p class="mb-1 text-xs sm:text-sm text-gray-600">
                    Ngày đọc: {{ formattedLastReadDate }}
                    <span v-if="book.lastReadChapterId != -1"> - Chapter {{ lastReadChapterDisplay }}</span>
                    <!-- Using computed properties for better organization -->
                </p>
                <!-- Use novelId for routing -->
                <!-- Assuming ReviewPage route expects 'novelId' as param -->
                <router-link :to="{ name: 'ReviewPage', params: { novelId: book.novelId } }"
                    class="text-blue-500 hover:underline text-xs sm:text-sm inline-block my-1 sm:my-2 mr-2 sm:mr-0">
                    CHI TIẾT TRUYỆN
                </router-link>
                <span class="max-sm:hidden mx-2">|</span>
                <!-- Link to continue reading - needs route adjustment -->
                <!-- Assuming ReadPage takes novelId and chapterId -->
                <router-link
                    :to="{ name: 'ReadingPage', params: { novelTitle: book.title, chapterNumber: book.chapterCount, chapterId: book.lastReadChapterId } }"
                    class="text-blue-600 hover:underline text-base sm:text-lg font-semibold inline-block">
                    ĐỌC TIẾP
                </router-link>
            </div>
        </div>
    </div>
</template>

<script>
import ImageFallbackMixin from '../../mixins/ImageFallbackMixin';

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
    computed: {
        formattedLastReadDate() {
            // Use the function passed via props
            return this.formatDate(this.book.lastReadTime);
        },
        lastReadChapterDisplay() {
            // Display the chapter ID for now.
            // Ideally, you'd fetch the chapter number/title based on this ID.
            if (this.book.lastReadChapterId == -1) {
                return 'N/A'; // Handle case where no chapter is available
            }
            return this.book.lastReadChapterId || 'N/A';
        }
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
        }
    },
};
</script>

<style scoped>
/* Add object-cover to ensure images cover the area without distortion */
img {
    object-fit: cover;
}
</style>