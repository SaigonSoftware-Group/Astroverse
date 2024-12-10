<template>
    <div class="flex flex-col items-center justify-center bg-white min-h-screen p-6 pt-24">
        <!-- Header with Banner -->
        <div class="flex justify-center items-center w-full mb-6">
            <img src="https://static.cdnno.com/storage/topbox/3e949d53bfafee926386730a86435cc8.webp" alt="Banner" class="w-3/4 max-h-[300px] rounded-lg shadow-md" />
        </div>

        <!-- Title and Author Section -->
        <div class="text-center mb-6">
            <h1 class="text-3xl font-bold">Đế Cường</h1>
            <p class="text-gray-400 text-sm">Tiểu Longggg</p>
        </div>

        <!-- Chapter Information -->
        <div class="flex justify-center items-center text-2xl space-x-4 mb-4">
            <p class="text-xl flex items-center"><i class="fas fa-clock text-red-500 mr-2"></i> Chương 1784: Quyết định của Bạch Hoàng!</p>
        </div>

        <!-- Action Buttons -->
        <div class="flex justify-center space-x-4 mb-6">
            <button class="hover:bg-blue-700 py-2 bg-blue-500 px-4 rounded flex items-center"><i class="fas fa-cog mr-2"></i> Cấu hình</button>
            <button class="hover:bg-blue-700 py-2 bg-blue-500 px-4 rounded flex items-center"><i class="fas fa-list mr-2"></i> Mục lục</button>
            <button class="hover:bg-blue-700 py-2 bg-blue-500 px-4 rounded flex items-center"><i class="fas fa-bookmark mr-2"></i> Đánh dấu</button>
            <button class="hover:bg-blue-700 py-2 bg-blue-500 px-4 rounded flex items-center"><i class="fas fa-bookmark mr-2"></i> Edit</button>
        </div>

        <!-- Chapter Content -->
        <div class="w-3/4 bg-white p-6 rounded-lg shadow-md mb-6">
            <h2 class="text-xl font-semibold mb-4">Chương 1784: Quyết định của Bạch Hoàng!</h2>
            <!-- Dynamic Content Loaded Here -->
            <div v-html="chapterContent"></div>
        </div>


        <!-- Advertisement Content -->
        <div class="w-3/4 bg-gray-200 p-4 rounded-lg shadow-md mb-6">
            <p class="text-center text-gray-500">[Advertisement]</p>
        </div>

        <!-- Navigation Content -->
        <div class="flex w-3/4 justify-between items-center mb-6">
            <button class="bg-gray-800 hover:bg-gray-700 text-white py-2 px-4 rounded"><i class="fas fa-arrow-left mr-2"></i> Previous Chapter</button>
            <button class="bg-gray-800 hover:bg-gray-700 text-white py-2 px-4 rounded">Next Chapter <i class="fas fa-arrow-right ml-2"></i></button>
        </div>

        <!-- Comment Editor -->
        <div class="w-3/4 mb-6">
            <textarea class="w-full p-4 border rounded-lg shadow-md focus:outline-none focus:ring-2 focus:ring-blue-500" placeholder="Leave a comment..." rows="4"></textarea>
            <button class="mt-2 bg-blue-500 hover:bg-blue-700 text-white py-2 px-4 rounded">Submit Comment</button>
        </div>
        <!-- Others Comments Section -->
        <div class="w-3/4 bg-white p-6 rounded-lg shadow-md">
            <h3 class="text-lg font-semibold mb-4">Comments</h3>
            <div class="mb-4">
                <p class="font-semibold">User123:</p>
                <p class="text-gray-700">This chapter was amazing!</p>
            </div>
            <div class="mb-4">
                <p class="font-semibold">AnotherUser:</p>
                <p class="text-gray-700">Can't wait for the next update!</p>
            </div>
            <!-- Add more comments as needed -->
        </div>
        <div class="flex flex-col items-center justify-center w-full p-6 mt-20">
            <h2 class="text-2xl font-bold mb-4">Chapter Editor</h2>
            <!-- Quill Editor -->
            <div ref="editor" class="w-full max-w-3xl h-64 bg-white rounded shadow-md mb-4"></div>
            <button @click="saveContent" class="bg-blue-500 hover:bg-blue-700 text-white px-4 py-2 rounded">Save Content</button>
        </div>
    </div>
</template>

<script>
import Quill from "quill";
import "quill/dist/quill.snow.css"; // Import Quill's CSS for proper styling

export default {
    data() {
        return {
            chapterContent: "", // Initialize the content as empty
            quill: null,
        };
    },
    mounted() {
        // Load the saved content from local storage
        this.chapterContent = localStorage.getItem("chapterContent") || "No content available.";
        // Initialize Quill Editor
        this.quill = new Quill(this.$refs.editor, {
            theme: "snow",
            placeholder: "Write your chapter here...",
            modules: {
                toolbar: [
                    ["bold", "italic", "underline"], // Basic text formatting options
                    [{ list: "ordered" }, { list: "bullet" }], // List options
                    ["link"], // Insert link
                    ["clean"], // Remove formatting
                ],
            },
        });
    },
    methods: {
        saveContent() {
            const content = this.quill.root.innerHTML; // Get the content from the editor
            localStorage.setItem("chapterContent", content); // Save content to local storage
            alert("Content saved successfully!");
        },
    },
};
</script>

export default { data() { return { quill: null, }; }, };

<!-- <style scoped>
/* Additional styles for customization */
</style>
<script setup>
</script>

<template>
    <h2>Reading Page</h2>
</template>

<style scoped>

</style> -->
