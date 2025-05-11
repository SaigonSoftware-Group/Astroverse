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
import { useToast } from '../../components/ui/toast/use-toast';

// Import UI Components
import { Button } from '../../components/ui/button';
import { Card, CardContent, CardHeader, CardTitle } from '../../components/ui/card';
import { MoreVertical, Trash2, Pencil, Eye } from 'lucide-vue-next';
import {
    DropdownMenu,
    DropdownMenuContent,
    DropdownMenuItem,
    DropdownMenuTrigger,
} from '../../components/ui/dropdownMenu';
import {
    AlertDialog,
    AlertDialogAction,
    AlertDialogCancel,
    AlertDialogContent,
    AlertDialogDescription,
    AlertDialogFooter,
    AlertDialogHeader,
    AlertDialogTitle,
} from '../../components/ui/alert';

// Mock data based on the image - replace with actual API call
const mockStories = [
    { id: 1, title: 'Biệt đội siêu anh hùng', status: 'Chưa xét duyệt', statusIcon: '⚠️', statusColor: 'text-yellow-500' },
    { id: 2, title: 'Thám tử nhí', status: 'Đang xét duyệt', statusIcon: '⏳', statusColor: 'text-blue-500' },
    { id: 3, title: 'Những vì sao tinh tú', status: 'Đã xét duyệt', statusIcon: '✅', statusColor: 'text-green-500' },
    { id: 4, title: 'Cướp biển đen', status: 'Đã xét duyệt', statusIcon: '✅', statusColor: 'text-green-500' },
];

export default {
    name: 'PublishingManagement',
    mixins: [AccountMixin], // Include AccountMixin
    components: { // Register components
        Button,
        Card,
        CardContent,
        // CardHeader, // Not used in the provided template snippet
        // CardTitle, // Not used
        MoreVertical,
        Trash2,
        Pencil,
        // Eye, // Not used
        DropdownMenu,
        DropdownMenuContent,
        DropdownMenuItem,
        DropdownMenuTrigger,
        AlertDialog,
        AlertDialogAction,
        AlertDialogCancel,
        AlertDialogContent,
        AlertDialogDescription,
        AlertDialogFooter,
        AlertDialogHeader,
        AlertDialogTitle,
    },
    data() {
        return {
            // Use mock data for now
            stories: mockStories,
            novels: [], // Array to hold fetched novels
            isLoading: true, // Loading state, start as true
            fetchError: null, // Error state
            // Delete confirmation state
            isDeleteDialogOpen: false,
            novelToDelete: null,
            // Toast function placeholder - will be initialized
            toast: null,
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
            // return this.loggedInUser?.accountId;
            return this.user?.accountId;
        }
    },
    methods: {
        // Method to fetch novels for the current author
        async fetchNovels() {
            if (!this.authorId) {
                console.error("Cannot fetch novels: Author ID is missing.");
                this.fetchError = "Không thể xác định ID tác giả.";
                this.isLoading = false;
                return;
            }

            this.isLoading = true;
            this.fetchError = null;
            try {
                // Call the service function
                const response = await getNovelsByAuthor(this.authorId);
                console.log("Fetched novels response:", response);

                // Process the response - adjust based on actual API structure
                if (response && response.payload && Array.isArray(response.payload.content)) {
                    this.novels = response.payload.content.map(novel => ({
                        ...novel,
                        statusText: this.mapStatus(novel.status), // Use helper methods
                        statusColor: this.getStatusColor(novel.status),
                    }));
                    console.log("Processed novels:", this.novels);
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
        // Helper function to map status codes to readable text
        mapStatus(status) {
            const statusMap = {
                PUBLISHED: 'Đã xuất bản',
                DRAFT: 'Bản nháp',
                PENDING: 'Chờ duyệt',
                REJECTED: 'Bị từ chối',
                // Add other statuses from your backend if needed
            };
            return statusMap[status] || status || 'Không xác định';
        },

        // Helper function to get color based on status
        // getStatusColor(status) {
        //      switch (status) {
        //         case 'PUBLISHED': return 'text-green-600';
        //         case 'DRAFT': return 'text-gray-600';
        //         case 'PENDING': return 'text-yellow-600';
        //         case 'REJECTED': return 'text-red-600';
        //         default: return 'text-gray-500';
        //     }
        // },

        getStatusLabel(status) {
            switch (status) {
                case 'completed':
                    return 'Đã hoàn thành';
                case 'ongoing':
                    return 'Đang tiến hành';
                case 'pending':
                    return 'Đang chờ duyệt';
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
                    return '🔄';
                case 'pending':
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
        // Navigate to create new story page
        createNewStory() {
            this.$router.push({ name: 'WritingPageNew' }); // Use route name
        },
        // Navigate to edit story page
        viewStory(storyId) {
            if (storyId) {
                this.$router.push({ name: 'WritingPageEdit', params: { id: storyId } });
            } else {
                console.error("Cannot view story: Invalid ID provided.");
            }
        },
        // --- Delete Logic ---
        openDeleteConfirmation(novel) {
            if (novel && novel.novelId) {
                this.novelToDelete = novel;
                this.isDeleteDialogOpen = true;
            } else {
                 console.error("Cannot open delete confirmation: Invalid novel object provided.");
            }
        },

        async handleDeleteConfirmed() {
            if (!this.novelToDelete || !this.novelToDelete.novelId) return;

            const novelId = this.novelToDelete.novelId;
            const novelTitle = this.novelToDelete.title; // For toast message

            try {
                // Call the delete service function
                await deleteNovelById(novelId);

                // Show success toast
                this.toast({
                    title: 'Thành công',
                    description: `Truyện "${novelTitle}" đã được xóa.`,
                    variant: 'success', // Use a success variant if your toast component supports it
                });

                // Remove the novel from the local list reactively
                this.novels = this.novels.filter(n => n.novelId !== novelId);

            } catch (error) {
                console.error(`Error deleting novel ${novelId}:`, error);
                // Show error toast
                this.toast({
                    title: 'Lỗi',
                    description: `Không thể xóa truyện "${novelTitle}". Vui lòng thử lại.`,
                    variant: 'destructive',
                });
            } finally {
                // Close the dialog and clear the novel to delete
                this.isDeleteDialogOpen = false;
                this.novelToDelete = null;
            }
        },
        // --- End Delete Logic ---
        // Placeholder methods (if needed from original template)
        openReviewBox() {
            console.log('Open review box');
            console.log("Fetching novels by author:", this.authorId);
            // Add actual logic if needed
        },
        publishAll() {
            console.log('Publish all');
            // Add actual logic if needed
        },
        // showStoryOptions(storyId, event) {
        //     event.stopPropagation(); // Prevent triggering viewStory when clicking the options button
        //     console.log('Show options for story:', storyId);
        //     // Add logic to show a dropdown or modal with options (Edit, Delete, etc.)
        // }
        // Add pagination methods if needed (nextPage, previousPage)
    },
    mounted() {
        // Initialize toast function
        this.toast = useToast().toast;

        // Fetch novels when the component is mounted
        if (this.authorId) {
            this.fetchNovels();
            console.log(this.novels.length);
        } else {
            // Handle case where authorId might not be available immediately
            // Could use a watcher if authorId depends on an async action in the mixin/store
            console.warn("Author ID not available on mount, potentially waiting for user data...");
            // Optional: Set up a watcher if needed
            this.$watch('authorId', (newVal) => {
                if (newVal && this.novels.length === 0 && !this.isLoading) { // Fetch only if ID becomes available and data hasn't been loaded
                    console.log("Author ID became available, fetching novels...");
                    this.fetchNovels();
                }
            });
             // Fallback if authorId never becomes available
            if (!this.authorId) {
                this.fetchError = "Không thể xác định ID tác giả để tải truyện.";
                this.isLoading = false;
            }
        }
    },
}
</script>

<template>
    <div class="background-img text-gray-800 p-8 min-h-screen">
        <div class="max-w-4xl mx-auto">
            <!-- Header -->
            <div class="flex justify-between items-center mb-8">
                <h1 class="text-2xl font-bold text-gray-700">Các truyện đã viết</h1>
                <div class="flex space-x-3">
                    <Button @click="createNewStory" variant="outline">
                        Truyện mới
                    </Button>
                    <Button @click="openReviewBox"
                        class="px-4 py-2 bg-yellow-400 border border-yellow-400 rounded-full text-sm font-medium text-white hover:bg-yellow-500">
                        Hộp thư kiểm duyệt
                    </Button>
                    <Button @click="publishAll"
                        class="px-4 py-2 bg-indigo-600 border border-indigo-600 rounded-full text-sm font-medium text-white hover:bg-indigo-700">
                        Xuất bản tất cả
                    </Button>
                </div>
            </div>
            <!-- Loading State -->
            <div v-if="isLoading" class="text-center py-10">
                <p class="text-gray-500">Đang tải danh sách truyện...</p>
                <!-- Optional: Add a spinner component here -->
            </div>

            <!-- Error State -->
            <div v-else-if="fetchError" class="text-center py-10 bg-red-50 text-red-700 p-4 rounded-lg">
                <p>{{ fetchError }}</p>
            </div>

            <!-- Story List -->
            <div v-else-if="novels.length > 0" class="space-y-4">
                <Card v-for="story in novels" :key="story.novelId" class="overflow-hidden">
                    <CardContent class="p-4 flex items-center justify-between space-x-4">
                        <!-- Story Info -->
                        <div class="flex items-center space-x-4 flex-grow min-w-0">
                            <img :src="story.coverArt || '/placeholder-cover.png'" alt="Bìa truyện"
                                class="h-16 w-12 object-cover rounded flex-shrink-0" />
                            <div class="flex-grow min-w-0">
                                <h3 class="text-lg font-semibold truncate text-gray-800 hover:text-indigo-600 cursor-pointer" @click="viewStory(story.novelId)">
                                    {{ story.title || 'Chưa có tiêu đề' }}
                                </h3>
                                <p class="text-sm text-gray-500">
                                    Cập nhật: {{ story.updated ? new Date(story.updated).toLocaleDateString() : 'N/A' }}
                                </p>
                                <p class="text-sm font-medium" :class="story.statusColor">
                                    Trạng thái: {{ getStatusLabel(story.statusText) }} {{ getStatusIcon(story.statusText) }}
                                </p>
                            </div>
                        </div>
                        <!-- Actions -->
                        <div class="flex-shrink-0">
                            <DropdownMenu>
                                <DropdownMenuTrigger as-child>
                                    <Button variant="ghost" size="icon" class="h-8 w-8 text-gray-500 hover:text-gray-700">
                                        <MoreVertical :size="18" />
                                    </Button>
                                </DropdownMenuTrigger>
                                <DropdownMenuContent align="end">
                                    <DropdownMenuItem @click="viewStory(story.novelId)" class="cursor-pointer">
                                        <Pencil class="mr-2 h-4 w-4" />
                                        <span>Chỉnh sửa</span>
                                    </DropdownMenuItem>
                                    <DropdownMenuItem @click="openDeleteConfirmation(story)" class="cursor-pointer text-red-600 focus:text-red-700 focus:bg-red-50">
                                        <Trash2 class="mr-2 h-4 w-4" />
                                        <span>Xóa truyện</span>
                                    </DropdownMenuItem>
                                    <!-- Add other relevant options here -->
                                </DropdownMenuContent>
                            </DropdownMenu>
                        </div>
                    </CardContent>
                </Card>
            </div>

            <!-- Empty State -->
            <div v-else class="text-center py-10">
                <p class="text-gray-500">Bạn chưa có truyện nào. Hãy bắt đầu sáng tác!</p>
                <Button @click="createNewStory" class="mt-4">
                    Viết truyện mới
                </Button>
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

            <!-- Pagination (If needed, add pagination component and logic) -->
            <!-- <div v-if="totalPages > 1" class="mt-6"> ... </div> -->
        </div>

        <!-- Delete Confirmation Dialog -->
        <AlertDialog :open="isDeleteDialogOpen" @update:open="isDeleteDialogOpen = $event">
            <AlertDialogContent>
                <AlertDialogHeader>
                    <AlertDialogTitle>Xác nhận xóa truyện</AlertDialogTitle>
                    <AlertDialogDescription>
                        Bạn có chắc chắn muốn xóa truyện
                        <span class="font-semibold">{{ novelToDelete?.title }}</span>?
                        Hành động này không thể hoàn tác và sẽ xóa toàn bộ nội dung liên quan.
                    </AlertDialogDescription>
                </AlertDialogHeader>
                <AlertDialogFooter>
                    <AlertDialogCancel @click="isDeleteDialogOpen = false">Hủy</AlertDialogCancel>
                    <AlertDialogAction @click="handleDeleteConfirmed" class="bg-red-600 hover:bg-red-700">
                        Xác nhận xóa
                    </AlertDialogAction>
                </AlertDialogFooter>
            </AlertDialogContent>
        </AlertDialog>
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