<script>
export default {
    props: {
        currentPage: {
            type: Number,
            required: true,
        },
        totalPages: {
            type: Number,
            required: true,
        },
    },

    data() {
        return {};
    },

    computed: {},

    methods: {},
};
</script>

<template>
    <!-- Pagination -->
    <nav class="flex justify-center items-center gap-2" aria-label="Pagination">
        <!-- Previous Button -->
        <button type="button" @click="$emit('previousPage')" :disabled="currentPage === 1"
            class="w-10 h-10 flex items-center justify-center rounded-xl border border-gray-300 bg-white text-gray-600 hover:bg-gray-100 disabled:opacity-40 disabled:pointer-events-none"
            aria-label="Previous">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"
                stroke-linecap="round" stroke-linejoin="round">
                <path d="M15 18L9 12l6-6" />
            </svg>
        </button>

        <!-- Current Page -->
        <div class="flex items-center space-x-1">
            <span
                class="min-w-[42px] h-10 flex items-center justify-center border border-gray-300 text-gray-800 bg-white text-sm rounded-xl">
                {{ currentPage }}
            </span>
            <span class="text-gray-500 text-sm">of</span>
            <span class="min-w-[42px] h-10 flex items-center justify-center text-gray-500 text-sm">{{ totalPages }}</span>
        </div>

        <!-- Next Button -->
        <button type="button" @click="$emit('nextPage')" :disabled="currentPage === totalPages"
            class="w-10 h-10 flex items-center justify-center rounded-xl border border-gray-300 bg-white text-gray-600 hover:bg-gray-100 disabled:opacity-40 disabled:pointer-events-none"
            aria-label="Next">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"
                stroke-linecap="round" stroke-linejoin="round">
                <path d="M9 18l6-6-6-6" />
            </svg>
        </button>
    </nav>
</template>



<style scope></style>
