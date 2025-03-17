<template>
    <div class="artifact-page mt-2 p-4">
        <!-- Year Navigation -->
        <div class="flex justify-center items-center mb-2 space-x-4">
            <button
                @click="previousYear"
                :disabled="!hasPreviousYear"
                class="w-1/12 min-w-[100px] px-4 py-2 bg-blue-500 text-slate-100 rounded-xl hover:bg-blue-600 disabled:bg-blue-200 disabled:text-gray-400"
            >
                Trước
            </button>
            <span class="text-xl font-semibold">{{ currentYear }}</span>
            <button
                @click="nextYear"
                :disabled="!hasNextYear"
                class="w-1/12 min-w-[100px] px-4 py-2 bg-blue-500 text-slate-100 rounded-xl hover:bg-blue-600 disabled:bg-blue-200 disabled:text-gray-400"
            >
                Sau
            </button>

            <!-- Icon to Open New Window, Art Gallery Function -->
            <!-- <div class="absolute right-10">
                <button @click="openAllArtifactsInNewWindow" class="text-gray-500 hover:text-blue-400 transition duration-300">
                    <i class="fas fa-eye text-xl"></i>
                </button>
            </div> -->
        </div>

        <!-- Frame Container (5/6 width and centered) -->
        <div class="relative p-6 overflow-hidden w-11/12 mx-auto">
            <!-- Flex Container to Equalize Heights -->
            <div class="flex flex-col justify-center min-h-[200px]">
                <!-- Have nothing to show div -->
                <div v-if="paginatedArtifacts.length === 0" class="text-center text-gray-500 flex items-center justify-center w-full">No artifacts to display for this year.</div>

                <!-- Artifact Grid -->
                <div v-else ref="artifactContainer" class="flex flex-wrap gap-4 justify-center overflow-x-auto scroll-smooth w-full">
                    <ArtifactCard v-for="artifact in paginatedArtifacts" :key="artifact.name" :artifact="artifact" @show-detail="showDetailModal" @open-new-window="openInNewWindow" />
                </div>
            </div>
        </div>

        <!-- Detail Modal of Artifact -->
        <transition name="fade">
            <div v-if="selectedArtifact" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50" @click="closeModal">
                <div @click.stop class="transform">
                    <ArtifactDetailCard :selectedArtifact="selectedArtifact" @click.stop @close="selectedArtifact = null" />
                </div>
            </div>
        </transition>
    </div>
</template>

<script>
import ArtifactCard from "../../misc/ArtifactCard.vue";
import ArtifactDetailCard from "../../misc/ArtifactDetailCard.vue";

export default {
    components: {
        ArtifactCard,
        ArtifactDetailCard,
    },
    data() {
        return {
            artifacts: [
                {
                    year: 2023,
                    name: "Artifact 1",
                    image: new URL("../../../assets//artifacts/img1.webp", import.meta.url).href,
                    price: "12,023.22",
                    desc: "An ancient artifact with historical value.",
                },
                {
                    year: 2022,
                    name: "Artifact 1",
                    image: new URL("../../../assets//artifacts/img2.webp", import.meta.url).href,
                    price: "12,023.22",
                    desc: "An ancient artifact with historical value.",
                },
                {
                    year: 2022,
                    name: "Artifact 1",
                    image: new URL("../../../assets//artifacts/img3.webp", import.meta.url).href,
                    price: "12,023.22",
                    desc: "An ancient artifact with historical value.",
                },
                {
                    year: 2021,
                    name: "Artifact 1",
                    image: new URL("../../../assets//artifacts/img4.webp", import.meta.url).href,
                    price: "12,023.22",
                    desc: "An ancient artifact with historical value.",
                },
                {
                    year: 2020,
                    name: "Artifact 1",
                    image: new URL("../../../assets//artifacts/img5.webp", import.meta.url).href,
                    price: "12,023.22",
                    desc: "An ancient artifact with historical value.",
                },
                {
                    year: 2018,
                    name: "Artifact 1",
                    image: new URL("../../../assets//artifacts/img6.webp", import.meta.url).href,
                    price: "12,023.22",
                    desc: "An ancient artifact with historical value.",
                },
                {
                    year: 2018,
                    name: "Artifact 1",
                    image: new URL("../../../assets//artifacts/img7.webp", import.meta.url).href,
                    price: "12,023.22",
                    desc: "An ancient artifact with historical value.",
                },
                // Add more artifacts as needed
            ],
            years: [],
            currentYear: null,
            selectedArtifact: null, // State to hold the selected artifact
        };
    },
    computed: {
        paginatedArtifacts() {
            return this.artifacts.filter((artifact) => artifact.year === this.currentYear);
        },
        hasPreviousYear() {
            return this.years.indexOf(this.currentYear) > 0;
        },
        hasNextYear() {
            return this.years.indexOf(this.currentYear) < this.years.length - 1;
        },
    },
    methods: {
        previousYear() {
            const index = this.years.indexOf(this.currentYear);
            if (index > 0) {
                this.currentYear = this.years[index - 1];
            }
        },
        nextYear() {
            const index = this.years.indexOf(this.currentYear);
            if (index < this.years.length - 1) {
                this.currentYear = this.years[index + 1];
            }
        },
        showDetailModal(artifact) {
            this.selectedArtifact = artifact;
        },
        closeModal() {
            this.selectedArtifact = null;
        },
    },
    created() {
        const artifactYears = [...new Set(this.artifacts.map((artifact) => artifact.year))].sort((a, b) => a - b);
        const startYear = Math.min(...artifactYears);
        const endYear = Math.max(...artifactYears);
        this.years = Array.from({ length: endYear - startYear + 1 }, (_, i) => startYear + i).sort((a, b) => b - a);
        this.currentYear = this.years[0];
    },
};
</script>

<style scoped>
.fade-enter-active,
.fade-leave-active {
    transition: opacity 0.3s;
}
.fade-enter-from,
.fade-leave-to {
    opacity: 0;
}
</style>
