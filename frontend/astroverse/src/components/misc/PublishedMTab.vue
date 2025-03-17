<template>
    <div>
        <!-- Summary Cards -->
        <div class="grid grid-cols-1 md:grid-cols-3 gap-4 mb-6">
            <!-- Total Revenue -->
            <div class="bg-blue-100 p-4 rounded-lg shadow-md">
                <h3 class="text-lg font-semibold text-blue-700">Total Revenue</h3>
                <p class="text-2xl font-bold text-blue-800">{{ totalRevenue }} USD</p>
            </div>

            <!-- Total Stars -->
            <div class="bg-yellow-100 p-4 rounded-lg shadow-md">
                <h3 class="text-lg font-semibold text-yellow-700">Total Stars</h3>
                <p class="text-2xl font-bold text-yellow-800">{{ totalStars }}</p>
            </div>

            <!-- Total Novels -->
            <div class="bg-green-100 p-4 rounded-lg shadow-md">
                <h3 class="text-lg font-semibold text-green-700">Total Novels</h3>
                <p class="text-2xl font-bold text-green-800">{{ totalNovels }}</p>
            </div>
        </div>

        <!-- Detailed Statistics Table -->
        <div class="overflow-x-auto bg-white shadow-md rounded-lg p-4">
            <table class="min-w-full bg-white border border-gray-200">
                <thead>
                    <tr class="bg-gray-100">
                        <th class="py-2 px-2 border-b text-left text-sm font-semibold text-gray-700">Tiêu đề</th>
                        <th class="py-2 px-2 border-b text-left text-sm font-semibold text-gray-700">Trạng thái</th>
                        <th class="flex-item py-2 px-2 border-b text-left text-sm font-semibold text-gray-700">
                            Doanh thu
                            <a href="#" @click.prevent="sortTable('revenue')">
                                <svg class="relative w-5 h-5 pb-1 ms-1.5 inline" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="currentColor" viewBox="0 0 24 24">
                                    <path :d="sortKey === 'revenue' && sortOrder === 'asc' ? 'M12 2l4 8H8l4-8zm0 18l4-8H8l4 8z' : 'M12 22l4-8H8l4 8zm0-18l4 8H8l4-8z'" />
                                </svg>
                            </a>
                        </th>
                        <th class="flex-item py-2 px-2 border-b text-left text-sm font-semibold text-gray-700">
                            Tương tác<a href="#" @click.prevent="sortTable('interact')">
                                <svg class="relative w-5 h-5 pb-1 ms-1.5 inline" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="currentColor" viewBox="0 0 24 24">
                                    <path :d="sortKey === 'interact' && sortOrder === 'asc' ? 'M12 2l4 8H8l4-8zm0 18l4-8H8l4 8z' : 'M12 22l4-8H8l4 8zm0-18l4 8H8l4-8z'" />
                                </svg>
                            </a>
                        </th>
                        <th class="flex-item py-2 px-2 border-b text-left text-sm font-semibold text-gray-700">
                            Ngày tải lên<a href="#" @click.prevent="sortTable('uploadedAt')">
                                <svg class="relative w-5 h-5 pb-1 ms-1.5 inline" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="currentColor" viewBox="0 0 24 24">
                                    <path :d="sortKey === 'uploadedAt' && sortOrder === 'asc' ? 'M12 2l4 8H8l4-8zm0 18l4-8H8l4 8z' : 'M12 22l4-8H8l4 8zm0-18l4 8H8l4-8z'" />
                                </svg>
                            </a>
                        </th>
                        <th class="flex-item py-2 px-2 border-b text-left text-sm font-semibold text-gray-700">
                            Ngày cập nhật<a href="#" @click.prevent="sortTable('updatedAt')">
                                <svg class="relative w-5 h-5 pb-1 ms-1.5 inline" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="currentColor" viewBox="0 0 24 24">
                                    <path :d="sortKey === 'updatedAt' && sortOrder === 'asc' ? 'M12 2l4 8H8l4-8zm0 18l4-8H8l4 8z' : 'M12 22l4-8H8l4 8zm0-18l4 8H8l4-8z'" />
                                </svg>
                            </a>
                        </th>
                        <th class="py-2 px-2 border-b text-left text-sm font-semibold text-gray-700"></th>
                    </tr>
                </thead>
                <tbody>
                    <!-- <tr v-for="novel in novels" :key="novel.id" class="border-b"></tr> -->
                    <tr v-for="novel in sortedNovels" :key="novel.id" class="border-b">
                        <td class="py-2 px-2">{{ novel.title }}</td>
                        <td class="py-2 px-2">
                            <i class="fa-solid fa-globe fa-xl" style="color: #74c0fc"></i>
                        </td>
                        <td class="py-2 px-2">{{ novel.revenue.toFixed(2) }}</td>
                        <td class="py-2 px-2 flex flex-col gap-1">
                            <!-- Followers -->
                            <div class="flex items-center space-x-1">
                                <i class="fa-solid fa-user-group text-blue-500"></i>
                                <span>{{ novel.followers }}</span>
                            </div>

                            <!-- Likes -->
                            <div class="flex items-center space-x-1">
                                <i class="fa-solid fa-thumbs-up text-green-500"></i>
                                <span>{{ novel.likes }}</span>
                            </div>

                            <!-- Comments -->
                            <div class="flex items-center space-x-1">
                                <i class="fa-solid fa-comment text-yellow-500"></i>
                                <span>{{ novel.comments }}</span>
                            </div>
                        </td>

                        <td class="py-2 px-2">{{ novel.uploadedAt }}</td>
                        <td class="py-2 px-2">{{ novel.updatedAt }}</td>
                        <!-- Table cell with button that triggers dropdown menu -->
                        <td class="py-2 px-2 text-center relative">
                            <!-- Button to trigger the dropdown -->
                            <button class="bg-blue-500 hover:bg-blue-700 min-w-[50px] text-white py-1 px-2 rounded-lg" @click="toggleDropdown(novel.id)">...</button>

                            <!-- Dropdown menu, visible only if this row's dropdown is active -->
                            <div v-if="activeDropdown === novel.id" class="absolute right-0 w-40 bg-white rounded-lg shadow-lg border border-gray-200 z-10">
                                <ul class="">
                                    <li>
                                        <button class="w-full text-left px-2 py-2 hover:bg-gray-100" @click="handleOption('Visualize', novel.id)">Visualize</button>
                                    </li>
                                    <li>
                                        <button class="w-full text-left px-2 py-2 hover:bg-gray-100" @click="handleOption('Detail', novel.id)">Detail</button>
                                    </li>
                                    <li>
                                        <button class="w-full text-left px-2 py-2 hover:bg-gray-100" @click="handleOption('Add Chapter', novel.id)">Add Chapter</button>
                                    </li>
                                </ul>
                            </div>
                        </td>
                    </tr>
                </tbody>
            </table>
        </div>
    </div>
</template>

<script>
export default {
    data() {
        return {
            activeDropdown: null,
            totalRevenue: 12456, // Example data
            totalStars: 320, // Example data
            totalNovels: 10, // Example data
            sortKey: "", // The key currently being used for sorting
            sortOrder: "asc", // The current sorting order, can be 'asc' or 'desc'
            novels: [
                {
                    id: 1,
                    title: "Shadow of the Moon",
                    revenue: 2167.69,
                    stars: 89,
                    likes: 271,
                    comments: 37,
                    followers: 26,
                    uploadedAt: "2022-06-10",
                    updatedAt: "2022-02-21",
                    interact: 112,
                },
                {
                    id: 2,
                    title: "Whispers of Time",
                    revenue: 1285.7,
                    stars: 23,
                    likes: 131,
                    comments: 18,
                    followers: 66,
                    uploadedAt: "2022-09-20",
                    updatedAt: "2022-12-12",
                    interact: 111,
                },
                {
                    id: 3,
                    title: "The Forgotten Path",
                    revenue: 2456.58,
                    stars: 43,
                    likes: 118,
                    comments: 54,
                    followers: 42,
                    uploadedAt: "2022-05-31",
                    updatedAt: "2022-06-05",
                    interact: 111,
                },
                {
                    id: 4,
                    title: "Winds of Winter",
                    revenue: 2472.61,
                    stars: 113,
                    likes: 146,
                    comments: 12,
                    followers: 56,
                    uploadedAt: "2022-10-14",
                    updatedAt: "2022-03-24",
                    interact: 111,
                },
                {
                    id: 5,
                    title: "Rise of the Phoenix",
                    revenue: 945.41,
                    stars: 132,
                    likes: 251,
                    comments: 40,
                    followers: 35,
                    uploadedAt: "2022-10-30",
                    updatedAt: "2022-08-04",
                    interact: 111,
                },
                {
                    id: 6,
                    title: "The Enchanted Forest",
                    revenue: 2610.65,
                    stars: 81,
                    likes: 96,
                    comments: 58,
                    followers: 80,
                    uploadedAt: "2022-03-08",
                    updatedAt: "2022-11-04",
                    interact: 111,
                },
                {
                    id: 7,
                    title: "The Silver Serpent",
                    revenue: 2730.69,
                    stars: 70,
                    likes: 163,
                    comments: 70,
                    followers: 25,
                    uploadedAt: "2022-01-18",
                    updatedAt: "2022-02-25",
                    interact: 111,
                },
                {
                    id: 8,
                    title: "The Last Kingdom",
                    revenue: 2248.51,
                    stars: 131,
                    likes: 257,
                    comments: 24,
                    followers: 80,
                    uploadedAt: "2022-02-20",
                    updatedAt: "2022-09-07",
                    interact: 111,
                },
                {
                    id: 9,
                    title: "Legends of the Sea",
                    revenue: 2072.98,
                    stars: 145,
                    likes: 175,
                    comments: 37,
                    followers: 24,
                    uploadedAt: "2022-04-14",
                    updatedAt: "2022-06-29",
                    interact: 111,
                },
                {
                    id: 10,
                    title: "Beneath the Stars",
                    revenue: 864.14,
                    stars: 59,
                    likes: 172,
                    comments: 18,
                    followers: 72,
                    uploadedAt: "2022-05-31",
                    updatedAt: "2022-08-23",
                    interact: 111,
                },
            ],
        };
    },
    computed: {
        // Computed property to get sorted novels based on sortKey and sortOrder
        sortedNovels() {
            if (!this.sortKey) return this.novels;

            return [...this.novels].sort((a, b) => {
                let modifier = this.sortOrder === "asc" ? 1 : -1;
                if (a[this.sortKey] < b[this.sortKey]) return -1 * modifier;
                if (a[this.sortKey] > b[this.sortKey]) return 1 * modifier;
                return 0;
            });
        },
    },
    methods: {
        toggleDropdown(novelId) {
            this.activeDropdown = this.activeDropdown === novelId ? null : novelId;
        },
        handleOption(option, novelId) {
            this.activeDropdown = null;
            alert(`Selected option: ${option} for Novel ID: ${novelId}`);
        },
        // Method to sort the table by the specified key
        sortTable(key) {
            // Toggle sort order if sorting by the same key, otherwise set to ascending
            if (this.sortKey === key) {
                this.sortOrder = this.sortOrder === "asc" ? "desc" : "asc";
            } else {
                this.sortKey = key;
                this.sortOrder = "asc";
            }
        },
    },
};
</script>

<style scoped>
/* Add styles if necessary */
</style>
