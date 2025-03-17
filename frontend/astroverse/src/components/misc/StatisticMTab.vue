<template>
    <div class="flex flex-col w-full gap-4">
        <!-- Summary Cards -->
        <div class="grid grid-cols-1 lg:grid-cols-10 gap-4 mb-2">
            <!-- Novels Read (2/3 width on the first row) -->
            <div class="lg:col-span-5 lg:row-span-2 p-4 rounded-lg shadow-md">
                <h3 class="text-lg font-semibold text-yellow-700">Số truyện đã đọc</h3>
                <div class="flex items-center gap-2">
                    <p class="text-2xl font-bold text-yellow-800">{{ novelsRead }}</p>
                    <i class="fa-solid fa-book-open text-xl text-yellow-800"></i>
                </div>

                <!-- Pie Chart for Novel Categories -->
                <div class="w-auto p-2">
                    <!-- Divider -->
                    <div class="flex items-center w-full mb-2">
                        <hr class="flex-grow border-gray-300" />
                        <hr class="flex-grow border-gray-300" />
                    </div>
                    <canvas id="novelPieChart"></canvas>
                </div>
            </div>

            <!-- Historical Access (2/3 width on the left of the second row) -->
            <div class="lg:col-span-5 lg:row-span-1 p-4 rounded-lg shadow-md">
                <h3 class="text-lg font-semibold text-green-700">Số lần truy cập</h3>
                <div class="flex items-center gap-2">
                    <p class="text-2xl font-bold text-green-800">{{ websiteAccessCount }}</p>
                    <i class="fa-solid fa-location-dot text-xl text-green-800 fa-xl"></i>
                </div>
                
                <!-- Divider -->
                <div class="flex items-center w-full my-2">
                    <hr class="flex-grow border-gray-300" />
                    <hr class="flex-grow border-gray-300" />
                </div>
                <!-- Line Chart for Access Data -->
                <canvas id="accessLineChart" class="mt-4"></canvas>
            </div>

            <!-- Artifacts Owned (1/3 width on the right of the second row) -->
            <div class="lg:col-span-5 lg:row-span-1 p-4 rounded-lg shadow-md">
                <h3 class="text-lg font-semibold text-purple-700">Số vật phẩm sở hữu</h3>
                <div class="flex items-center gap-2">
                    <p class="text-2xl font-bold text-purple-800">{{ artifactsCount }}</p>
                    <i class="fa-solid fa-trophy text-xl text-purple-800" ></i>
                </div>
                
                <div class="flex items-center w-full my-2">
                    <hr class="flex-grow border-gray-300" />
                    <hr class="flex-grow border-gray-300" />
                </div>
                <p class="text-lg text-purple-800">Total Value: {{ totalArtifactValue }} USD</p>
                <p class="text-lg text-purple-800">Most Valuable: {{ mostValuableArtifact.name }} ({{ mostValuableArtifact.value }} USD)</p>
            </div>
        </div>
    </div>
</template>

<script>
import { ref, onMounted } from "vue";
import { Chart } from "chart.js/auto"; // Import Chart.js

export default {
    setup() {
        // Statistics Data
        const websiteAccessCount = ref(12456); // Example data
        const novelsRead = ref(42); // Example data
        const artifactsCount = ref(15); // Example data

        // Data for the Pie Chart
        const novelCategories = {
            categories: ["Fantasy", "Romance", "Adventure", "Mystery", "Sci-Fi"],
            counts: [40, 25, 20, 10, 5],
        };

        // Data for the Line Chart
        const accessData = {
            days: Array.from({ length: 30 }, (_, i) => `Day ${i + 1}`), // Mock days of the month
            counts: [10, 14, 12, 20, 18, 16, 22, 28, 25, 30, 24, 20, 18, 22, 26, 30, 34, 29, 32, 28, 26, 30, 35, 40, 45, 38, 34, 36, 32, 28], // Example access counts per day
        };

        // Data for Artifacts Owned
        const totalArtifactValue = ref(10000); // Total value of all artifacts in USD
        const mostValuableArtifact = ref({
            name: "Golden Statue",
            value: 5000,
        }); // Example of the most valuable artifact

        // Function to initialize the Pie Chart
        const initPieChart = () => {
            const ctx = document.getElementById("novelPieChart").getContext("2d");
            new Chart(ctx, {
                type: "pie",
                data: {
                    labels: novelCategories.categories, // Data labels
                    datasets: [
                        {
                            data: novelCategories.counts, // Data values
                            backgroundColor: ["#FF6384", "#36A2EB", "#FFCE56", "#4BC0C0", "#9966FF"], // Colors
                        },
                    ],
                },
                options: {
                    responsive: true,
                    plugins: {
                        legend: {
                            // position: "right", // Set the position of the legend to the right
                            labels: {
                                usePointStyle: true, // Optional: use point style for better alignment
                                padding: 20, // Optional: add padding around the labels
                            },
                        },
                        tooltip: {
                            callbacks: {
                                label: function (tooltipItem) {
                                    return `${tooltipItem.label}: ${tooltipItem.raw} novels`;
                                },
                            },
                        },
                    },
                },
            });
        };

        // Function to initialize the Line Chart for access data
        const initLineChart = () => {
            const ctx = document.getElementById("accessLineChart").getContext("2d");
            new Chart(ctx, {
                type: "line",
                data: {
                    labels: accessData.days, // Days of the month
                    datasets: [
                        {
                            label: "Daily Access Count",
                            data: accessData.counts, // Access counts data
                            borderColor: "#36A2EB",
                            fill: false,
                        },
                    ],
                },
                options: {
                    responsive: true,
                    plugins: {
                        legend: {
                            display: true,
                        },
                    },
                    scales: {
                        x: {
                            title: {
                                display: true,
                                text: "Day of the Month",
                            },
                        },
                        y: {
                            title: {
                                display: true,
                                text: "Access Count",
                            },
                        },
                    },
                },
            });
        };

        // Mount the charts when the component is mounted
        onMounted(() => {
            initPieChart();
            initLineChart();
        });

        return {
            websiteAccessCount,
            novelsRead,
            artifactsCount,
            totalArtifactValue,
            mostValuableArtifact,
        };
    },
};
</script>

<style scoped>
/* Additional styles can be added here */
</style>
