<script setup>
import { ref, onMounted, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';

const route = useRoute();
const router = useRouter();

onMounted(() => {
  console.error(
    "404 Error: User attempted to access non-existent route:",
    route.path
  );
});

watch(
  () => route.path,
  (newPath) => {
    console.error(
      "404 Error: User attempted to access non-existent route:",
      newPath
    );
  }
);
</script>

<template>
  <div class="min-h-screen flex items-center justify-center bg-gray-100">
    <div class="text-center">
      <h1 class="text-4xl font-bold mb-4">404</h1>
      <p class="text-xl text-gray-600 mb-4">Oops! Page not found</p>
      <router-link to="/" class="text-blue-500 hover:text-blue-700 underline">
        Return to Home
      </router-link>
      </div>
  </div>
</template>

<style scoped>
/* You can add component-specific styles here if needed */
</style>