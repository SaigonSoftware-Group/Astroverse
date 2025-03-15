<template>
    <div class="bg-white rounded-xl p-6 max-w-4xl w-full shadow-lg flex relative">
        <!-- Artifact Details Section -->
        <div class="w-2/3 pr-4">
            <!-- Close Button -->
            <button @click="close" class="absolute top-1 right-2 text-gray-500 hover:text-gray-700">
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

        <!-- Divider -->
        <div class="border-l border-gray-300 mx-4"></div>

        <!-- Comments Section -->
        <div class="w-1/3 p-4 overflow-y-auto">
            <h3 class="text-lg font-semibold text-gray-800 mb-3">Comments</h3>

            <!-- Comment Input -->
            <div class="mb-4">
                <textarea
                    v-model="newComment"
                    placeholder="Add a comment..."
                    class="w-full p-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                    rows="3"
                ></textarea>
                <button @click="addComment" class="ml-auto bg-blue-500 text-slate-100 py-1 px-4 rounded-lg mt-2 hover:bg-blue-700">Post Comment</button>
            </div>

            <!-- List of Comments -->
            <div v-if="comments.length" class="space-y-3">
                <div v-for="(comment, index) in comments" :key="index" class="p-2 bg-white rounded-lg shadow-sm border">
                    <p class="text-gray-700">{{ comment }}</p>
                </div>
            </div>

            <!-- No Comments Message -->
            <div v-else class="text-center text-gray-500">No comments yet. Be the first to comment!</div>
        </div>
    </div>
</template>

<script>
export default {
    props: {
        selectedArtifact: {
            type: Object,
            required: true,
        },
    },
    data() {
        return {
            newComment: "", // State for the new comment input
            comments: [], // State to hold the list of comments
        };
    },
    methods: {
        close() {
            this.$emit("close"); // Emits the close event to parent
        },
        addComment() {
            if (this.newComment.trim()) {
                this.comments.push(this.newComment.trim());
                this.newComment = ""; // Clear the input after adding the comment
            }
        },
    },
};
</script>

<style scoped>
/* Additional styles can be added here */
</style>
