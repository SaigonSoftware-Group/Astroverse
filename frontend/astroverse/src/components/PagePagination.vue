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
        return {
            inputPage: this.currentPage,
        };
    },

    watch: {
        currentPage(newPage) {
            this.inputPage = newPage;
        },
    },
    methods: {
        goToPage() {
            if (this.inputPage >= 1 && this.inputPage <= this.totalPages) {
                this.$emit('goToPage', this.inputPage);
            } else {
                this.inputPage = this.currentPage; // Reset to current page if invalid
            }
        },

        goToFirstPage() {
            this.$emit('goToPage', 1); // Emit event to go to the first page
        },
        goToLastPage() {
            this.$emit('goToPage', this.totalPages); // Emit event to go to the last page
        },

    },
};
</script>

<template>
    <!-- Pagination -->
    <nav class="flex justify-center items-center gap-2 mt-4" aria-label="Pagination">

        <!-- First Button -->
        <button type="button" @click="goToFirstPage" :disabled="currentPage === 1"
            class="w-10 h-10 flex items-center justify-center rounded-xl border border-gray-300 bg-white text-gray-600 hover:bg-gray-100 disabled:opacity-40 disabled:pointer-events-none"
            aria-label="First">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"
                stroke-linecap="round" stroke-linejoin="round">
                <path d="M11 19L2 12l9-7" />
                <path d="M22 19L13 12l9-7" />
            </svg>
        </button>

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
            <label for="page-input" class="sr-only">Go to page</label>
            <input 
                id="page-input"
                type="number" 
                v-model.number="inputPage" 
                @keyup.enter="goToPage" 
                :min="1" 
                :max="totalPages"
                aria-label="Go to page number" 
                aria-describedby="page-range"
                class="min-w-[42px] h-10 text-center border border-gray-300 text-gray-800 bg-white text-sm rounded-xl" />
            <span class="text-gray-500 text-sm">of</span>
            <span id="page-range" class="min-w-[42px] h-10 flex items-center justify-center text-gray-500 text-sm">{{ totalPages }}</span>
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

        <!-- Last Button -->
        <button type="button" @click="goToLastPage" :disabled="currentPage === totalPages"
            class="w-10 h-10 flex items-center justify-center rounded-xl border border-gray-300 bg-white text-gray-600 hover:bg-gray-100 disabled:opacity-40 disabled:pointer-events-none"
            aria-label="Last">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"
                stroke-linecap="round" stroke-linejoin="round">
                <path d="M13 5l9 7-9 7" />
                <path d="M2 5l9 7-9 7" />
            </svg>
        </button>
    </nav>
</template>



<style scope></style>
