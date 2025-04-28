<script>
import {
    createNovel,
    getNovelsByAuthor,
    getNovelById,
    deleteNovelById,
    updateNovelById,
} from "../../services/contentService";
import GenreMixin from "../../mixins/GenreMixin";
import DateFormatMixin from "../../mixins/DateFormatMixin";
import ChapterMixin from "../../mixins/ChapterMixin";
import NovelMixin from "../../mixins/NovelMixin";
import AccountMixin from "../../mixins/UserAccount/AccountMixin";
import { mapGetters } from 'vuex'; 
// Mock data based on the image - replace with actual API call
const mockStories = [
    { id: 1, title: 'Biệt đội siêu anh hùng', status: 'Chưa xét duyệt', statusIcon: '⚠️', statusColor: 'text-yellow-500' },
    { id: 2, title: 'Thám tử nhí', status: 'Đang xét duyệt', statusIcon: '⏳', statusColor: 'text-blue-500' },
    { id: 3, title: 'Những vì sao tinh tú', status: 'Đã xét duyệt', statusIcon: '✅', statusColor: 'text-green-500' },
    { id: 4, title: 'Cướp biển đen', status: 'Đã xét duyệt', statusIcon: '✅', statusColor: 'text-green-500' },
];

export default {
    name: 'PublishingManagement',
    data() {
        return {
            // Use mock data for now
            stories: mockStories,
            novels: [], // Array to hold fetched novels
            isLoading: false, // Loading state
            fetchError: null, // Error state
            // Pagination for fetched novels (optional, based on API)
            currentPage: 0, // API typically uses 0-based indexing for pages
            pageSize: 20, // Or your desired page size
            totalPages: 0,
        }
    },
    computed: {
        // Using Options API style
        ...mapGetters(['user']), // Map the 'user' getter from Vuex

        // Or define manually
        loggedInUser() {
            return this.$store.state.user;
        },
        authorId() {
            return this.loggedInUser?.accountId;
        }
    },
    // async created() {
    //     // Replace with your actual API call
    //     // this.stories = await storyApi.fetchList()
    // },
    // async mounted() {
    //     // Fetch the current user's account details first if needed
    //     await this.fetchCurrentAccount(); // Assuming AccountMixin provides this and sets currentAccountId
    //     if (this.currentAccountId) {
    //         await this.fetchNovelsByAuthor(); // Fetch novels after getting the ID
    //     } else {
    //         console.error("Author ID not available to fetch novels.");
    //         this.fetchError = "Không thể xác định ID tác giả.";
    //     }
    // },
    async mounted() {
        if (this.authorId) { // Use the computed property
            await this.fetchNovelsByAuthor();
        } else {
            console.error("Author ID not available from Vuex store.");
            this.fetchError = "Không thể xác định ID tác giả.";
        }
    },
    methods: {
        getStatusLabel(status) {
            switch (status) {
                case 'completed':
                return 'Đã hoàn thành';
                case 'ongoing':
                return 'Đang tiến hành';
                case 'hidden':
                return 'Đã ẩn';
                default:
                return status.charAt(0).toUpperCase() + status.slice(1);
            }
        },
        getStatusIcon(status) {
            switch (status) {
                case 'completed':
                    return '✅';
                case 'ongoing':
                    return '⏳';
                case 'hidden':
                    return '🔒';
                default:
                    return '❓'; // Unknown status
            }
        },
        getStatusColor(status) {
            switch (status) {
                case 'completed':
                    return 'text-green-500';
                case 'ongoing':
                    return 'text-blue-500';
                case 'hidden':
                    return 'text-gray-500';
                default:
                    return 'text-gray-500'; // Default color for unknown status
            }
        },
        
        async fetchNovelsByAuthor() {

            if (!this.authorId) {
                console.error("Cannot fetch novels: Author ID is missing.");
                this.fetchError = "ID tác giả không hợp lệ.";
                return;
            }
            else
            {
                console.log("Fetching novels by author:", this.authorId);
            }
            this.isLoading = true;
            this.fetchError = null;
            try {
                // Use the getNovelsByAuthor function from contentService
                // Pass the current author's ID and pagination parameters
                // const response = await getNovelsByAuthor(this.currentAccountId, this.currentPage, this.pageSize);
                const response = await getNovelsByAuthor(this.authorId);
                console.log("Fetched novels:", response);
                if (response && response.payload && response.payload.content) {
                    this.novels = response.payload.content; // Store the fetched novels
                    this.totalPages = response.payload.totalPages;
                    console.log("Fetched novels:", this.novels);
                } else {
                    this.novels = [];
                    console.warn("No novels found or unexpected response structure:", response);
                }
            } catch (error) {
                console.error("Error fetching novels by author:", error);
                this.fetchError = "Đã xảy ra lỗi khi tải danh sách truyện.";
                this.novels = []; // Clear novels on error
            } finally {
                this.isLoading = false;
            }
        },
        // Placeholder methods for button actions
        createNewStory() {
            console.log('Navigate to create new story');
            this.$router.push({ name: 'WritingPage', path: '/author/stories/new' }); // Use path if name isn't specific for new
        },
        openReviewBox() {
            console.log('Open review box');
            console.log("Fetching novels by author:", this.authorId);
            // Add actual logic if needed
        },
        publishAll() {
            console.log('Publish all');
            // Add actual logic if needed
        },
        viewStory(storyId) {
            console.log('Navigate to edit story:', storyId);
            // Navigate to the WritingPage route, passing the storyId as the 'id' parameter
            // This assumes your route for WritingPage when editing is named 'WritingPage'
            // and expects an 'id' parameter, like '/author/stories/edit/:id'
            this.$router.push({ name: 'WritingPageEdit', params: { id: storyId } });
        },
        showStoryOptions(storyId, event) {
            event.stopPropagation(); // Prevent triggering viewStory when clicking the options button
            console.log('Show options for story:', storyId);
            // Add logic to show a dropdown or modal with options (Edit, Delete, etc.)
        }
        // Add pagination methods if needed (nextPage, previousPage)
    }
}
</script>

<template>
    <div class="background-img text-gray-800 p-8 min-h-screen">
        <div class="max-w-4xl mx-auto">
            <!-- Header -->
            <div class="flex justify-between items-center mb-8">
                <h1 class="text-2xl font-bold text-gray-700">Các truyện đã viết</h1>
                <div class="flex space-x-3">
                    <button @click="createNewStory"
                        class="px-4 py-2 bg-white border border-gray-300 rounded-full text-sm font-medium text-gray-700 hover:bg-gray-50">
                        Truyện mới
                    </button>
                    <button @click="openReviewBox"
                        class="px-4 py-2 bg-yellow-400 border border-yellow-400 rounded-full text-sm font-medium text-white hover:bg-yellow-500">
                        Hộp thư kiểm duyệt
                    </button>
                    <button @click="publishAll"
                        class="px-4 py-2 bg-indigo-600 border border-indigo-600 rounded-full text-sm font-medium text-white hover:bg-indigo-700">
                        Xuất bản tất cả
                    </button>
                </div>
            </div>

            <!-- <div class="space-y-4">
                <div v-for="story in stories" :key="story.id" @click="viewStory(story.id)"
                    class="flex justify-between items-center px-6 py-4 border border-gray-200 rounded-full bg-white shadow-sm cursor-pointer hover:shadow-md transition-shadow duration-200">
                    <div>
                        <h2 class="text-lg font-semibold text-gray-800">{{ story.title }}</h2>
                    </div>
                    <div class="flex items-center space-x-3">
                        <span class="text-sm font-medium" :class="story.statusColor">{{ story.status }}</span>
                        <span :class="story.statusColor">{{ story.statusIcon }}</span>
                        <button @click="showStoryOptions(story.id, $event)" class="text-gray-400 hover:text-gray-600">
                            <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" viewBox="0 0 20 20"
                                fill="currentColor">
                                <path
                                    d="M10 6a2 2 0 110-4 2 2 0 010 4zM10 12a2 2 0 110-4 2 2 0 010 4zM10 18a2 2 0 110-4 2 2 0 010 4z" />
                            </svg>
                        </button>
                    </div>
                </div>

                <div v-if="stories.length === 0" class="text-center py-10 text-gray-500">
                    Chưa có truyện nào được viết.
                </div>
            </div> -->

            <!-- Story List -->
            <div class="space-y-4">
                <div v-if="isLoading" class="text-center py-10 text-gray-500">Đang tải truyện...</div>
                <div v-else-if="fetchError" class="text-center py-10 text-red-500">{{ fetchError }}</div>
                <div v-else>
                    <div v-for="novel in novels" :key="novel.novelId" @click="viewStory(novel.novelId)"
                        class="flex justify-between items-center px-6 py-4 border border-gray-200 rounded-full bg-white shadow-sm cursor-pointer hover:shadow-md transition-shadow duration-200">
                        <div>
                            <h2 class="text-lg font-semibold text-gray-800">{{ novel.title }}</h2>
                            <!-- Optional: Add more details like last updated date -->
                        </div>
                        <div class="flex items-center space-x-3">
                            <span class="text-sm font-medium" :class="getStatusColor(novel.status)">
                                {{ getStatusLabel(novel.status) }}
                            </span>
                            <span>{{ getStatusIcon(novel.status) }}</span>
                            <!-- Pass novel.novelId to showStoryOptions -->
                            <button @click="showStoryOptions(novel.id, $event)" class="text-gray-400 hover:text-gray-600">
                                <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" viewBox="0 0 20 20"
                                    fill="currentColor">
                                    <path
                                        d="M10 6a2 2 0 110-4 2 2 0 010 4zM10 12a2 2 0 110-4 2 2 0 010 4zM10 18a2 2 0 110-4 2 2 0 010 4z" />
                                </svg>
                            </button>
                        </div>
                    </div>

                    <div v-if="stories.length === 0" class="text-center py-10 text-gray-500">
                        Chưa có truyện nào được viết.
                    </div>
                </div>
            </div>
            <!-- Optional: Add Pagination Controls here if needed -->
        </div>
    </div>
</template>

<style scoped>
/* Reusing background style from WritingPage.vue */
.background-img {
    background-image: url("../../assets/images/bg-1.png");
    background-size: cover;
    background-position: center;
    background-attachment: fixed;
    /* Optional: makes the background fixed during scroll */
}

/* Add any additional specific styles if needed */
</style>