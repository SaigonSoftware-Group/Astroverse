<template>
    <div class="bg-white rounded-xl p-6 max-w-lg w-full shadow-lg relative">
        <!-- Close Button -->
        <button @click="close" class="absolute top-2 right-3 text-gray-500 hover:text-gray-700">
            <i class="fas fa-times"></i>
        </button>
        <!-- Modal Content -->
        <div>
            <!-- Artifact Title -->
            <h2 class="text-xl font-bold text-center mb-4">{{ selectedArtifact.name }}</h2>

            <!-- Artifact Image -->
            <img :src="selectedArtifact.image" alt="Artifact Image" class="w-full h-96 object-cover rounded mb-4" />

            <!-- Price Information -->
            <p class="text-center text-gray-700 text-lg">
                Price: <span class="font-semibold">{{ selectedArtifact.price }} USD</span>
            </p>

            <!-- Additional Information Section -->
            <div class="text-gray-500 mt-4 space-y-2">
                <!-- Artifact Category -->
                <p><span class="font-semibold text-gray-700">Category:</span> {{ selectedArtifact.category ?? "Not specified" }}</p>

                <!-- Creator Information -->
                <p><span class="font-semibold text-gray-700">Creator:</span> {{ selectedArtifact.creator ?? "Unknown" }}</p>

                <!-- Date of Creation -->
                <p><span class="font-semibold text-gray-700">Date of Creation:</span> {{ selectedArtifact.creationDate ?? "Not available" }}</p>

                <!-- Artifact Description -->
                <p>{{ selectedArtifact.desc ?? "Detailed information about the artifact goes here. You can customize this part with more information as needed." }}</p>
            </div>

           
        </div>
    </div>
</template>

<script>
export default {
    props: {
        // Accept an artifact object as a prop
        selectedArtifact: {
            type: Object,
            required: true,
        },
    },
    methods: {
        // Emit an event to close the detail modal
        close() {
            this.$emit("close"); // Emit event to parent
        },
    },
};
</script>
