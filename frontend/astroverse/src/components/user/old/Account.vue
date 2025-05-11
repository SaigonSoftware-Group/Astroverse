<template>
    <div class="flex h-full">
        <!-- Sidebar for Navigation -->
        <div class="w-1/5 min-h-[500px] bg-slate-100 p-4 border-r border-gray-300">
            <h2 class="text-lg font-semibold mb-4">AstroVerse</h2>
            <ul class="space-y-2">
                <li>
                    <button
                        @click="setActiveTab('starManagement')"
                        :class="activeTab === 'starManagement' ? 'bg-blue-500 text-white' : 'text-gray-700 hover:bg-gray-200'"
                        class="w-full text-left py-2 px-3 rounded-lg"
                    >
                        Star
                    </button>
                </li>
                <li>
                    <button
                        @click="setActiveTab('publishedNovelManagement')"
                        :class="activeTab === 'publishedNovelManagement' ? 'bg-blue-500 text-white' : 'text-gray-700 hover:bg-gray-200'"
                        class="w-full text-left py-2 px-3 rounded-lg"
                    >
                        Studio
                    </button>
                </li>
                <li>
                    <button
                        @click="setActiveTab('statistics')"
                        :class="activeTab === 'statistics' ? 'bg-blue-500 text-white' : 'text-gray-700 hover:bg-gray-200'"
                        class="w-full text-left py-2 px-3 rounded-lg"
                    >
                        Thống Kê
                    </button>
                </li>
            </ul>
        </div>

        <!-- Main Content Area -->
        <div class="w-full p-6">
            <!-- Conditional Rendering of Tabs -->
            <StarMTab v-if="activeTab === 'starManagement'" />
            <StatisticMTab v-else-if="activeTab === 'statistics'" />
            <PublishedNovelMTab v-else-if="activeTab === 'publishedNovelManagement'" />
        </div>
    </div>
</template>

<script>
import StarMTab from "../../misc/StarMTab.vue"; // Import the Star Management Tab component
import StatisticMTab from "../../misc/StatisticMTab.vue";
import PublishedNovelMTab from "../../misc/PublishedMTab.vue";
export default {
    components: {
        StatisticMTab,
        PublishedNovelMTab,
        StarMTab, // Register the Star Management Tab component
    },
    data() {
        return {
            activeTab: "starManagement", // Default tab
        };
    },
    methods: {
        setActiveTab(tab) {
            this.activeTab = tab; // Set the active tab based on the clicked button
        },
    },
};
</script>

<style scoped>
/* Optional additional styles can be added here */
</style>
