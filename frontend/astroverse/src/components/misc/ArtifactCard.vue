<template>
    <div class="relative  flex flex-col items-center bg-zinc-300 shadow-md rounded-3xl w-full sm:w-1/4 lg:w-1/5 group">
        <!-- Main Card Clickable for Details -->
        <div class="relative min-h-[300px] bg-slate-800 text-white rounded-3xl overflow-hidden shadow-md group cursor-pointer">
            <!-- Artifact Image -->
            <img :src="artifact.image" alt="Artifact Image" class="w-full h-60 object-cover transition-transform duration-300 group-hover:scale-105" />
            <!-- Artifact Name and Price -->
            <div class="p-3">
                <p class="text-center text-slate-300 font-medium truncate">
                    {{ artifact.name }}
                </p>
                <p class="text-center text-slate-400 text-sm">
                    Giá <span class="text-white font-semibold">{{ artifact.price }} USD</span>
                </p>
            </div>
        </div>

        <!-- Overlay with Blur and Eye Icon -->
        <div @click.stop="showDetail" class="absolute inset-0 bg-gray-700 bg-opacity-20 backdrop-blur-sm flex items-center justify-center opacity-0 group-hover:opacity-100 transition-opacity duration-300 rounded-3xl">
            <button  class="text-white text-2xl">
                <i class="fas fa-eye"></i>
            </button>
        </div>
    </div>
</template>

<script>
export default {
    props: {
        // Accept an artifact object as a prop
        artifact: {
            type: Object,
            required: true,
        },
    },
    methods: {
        // Emit an event to show the detail modal of the artifact
        showDetail() {
            this.$emit("show-detail", this.artifact); // Emit event to parent
        },
    },
};
</script>

<style scoped>
/* Add any component-specific styles here if needed */
</style>
