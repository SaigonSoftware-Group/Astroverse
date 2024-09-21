<script>
export default {
  data() {
    return {
      chapters: [
        { id: 1, number: '#101', time: '13 phút trước' },
        { id: 2, number: '#100', time: '13 phút trước' },
        { id: 3, number: '#99', time: '13 phút trước' },
        { id: 4, number: '#98', time: '14 phút trước' },
        // Add more chapter entries here as needed
      ],
    };
  },
};
</script>

<template>
  <div class="bg-gray-900 text-white p-6 min-h-screen">
    <!-- Header Section -->
    <div class="flex items-start">
      <!-- Book Cover -->
      <div class="w-1/4">
        <img src="../assets/images/bookImages/avatar1.jfif" alt="Book Cover" class="w-full rounded-lg shadow-lg" />
      </div>
      <!-- Book Information -->
      <div class="ml-6 w-3/4">
        <h1 class="text-2xl font-bold">Sống Như Một Diễn Viên</h1>
        <div class="flex items-center mt-2">
          <span class="bg-gray-800 text-sm px-2 py-1 rounded mr-2">Drama</span>
          <span class="bg-gray-800 text-sm px-2 py-1 rounded mr-2">Hành Động</span>
          <span class="bg-gray-800 text-sm px-2 py-1 rounded mr-2">Huyền Bí</span>
          <span class="bg-gray-800 text-sm px-2 py-1 rounded">Manhwa</span>
        </div>
        <p class="mt-4 text-gray-400">
          Nam diễn viên 'Jang Young-guk', người đã đạt được thành công lớn với vai trò diễn viên phụ...
        </p>
        <div class="mt-4">
          <h2 class="font-semibold">Thông Tin</h2>
          <p><strong>Tên Khác:</strong> Be The Actor</p>
          <p><strong>Tác Giả:</strong> Gogwang, Kim Haema</p>
          <p><strong>Trạng Thái:</strong> Đang Thực Hiện</p>
        </div>
      </div>
    </div>
    <!-- Chapter List -->
    <div class="mt-8">
      <h2 class="text-xl font-bold mb-4">Danh Sách</h2>
      <div class="grid grid-cols-4 gap-4">
        <div v-for="chapter in chapters" :key="chapter.id" class="bg-gray-800 p-4 rounded shadow">
          <span class="text-red-500">{{ chapter.number }}</span>
          <span class="block text-gray-300 text-sm">{{ chapter.time }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* Add custom styles here if necessary */
</style>
