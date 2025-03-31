<script setup lang="ts">
// No setup needed
</script>

<template>
  <div class="flex items-center justify-center min-h-screen bg-gray-100">
    <div class="text-center px-4">
      <h1 class="text-6xl font-bold text-gray-800">404</h1>
      <p class="text-xl mt-4 mb-8 text-gray-600">Trang không tồn tại</p>
      <router-link 
        to="/" 
        class="px-6 py-3 bg-blue-600 text-white font-medium rounded-md hover:bg-blue-700 transition-colors"
      >
        Trở về Trang chính
      </router-link>
    </div>
  </div>
</template>