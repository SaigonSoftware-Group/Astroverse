<template>
  <nav class="w-full flex items-center justify-between px-8 py-4 bg-white shadow-lg relative">
    <!-- Left side (Logo) -->
    <div class="flex items-center">
      <img src="../../assets/images/hcmut.png" alt="Logo" class="h-8 mr-2" />
      <span class="text-orange-500 text-xl font-bold">YourApp</span>
    </div>

    <!-- Right side (Language selector and Register button) -->
    <div class="flex items-center space-x-6">
      <!-- Language selector -->
      <div class="flex items-center space-x-1 text-gray-600">
        <span>Tiếng Việt</span>
        <svg
          xmlns="http://www.w3.org/2000/svg"
          fill="none"
          viewBox="0 0 24 24"
          stroke="currentColor"
          class="w-4 h-4"
        >
          <path
            stroke-linecap="round"
            stroke-linejoin="round"
            stroke-width="2"
            d="M19 9l-7 7-7-7"
          />
        </svg>
      </div>
      

      <!-- Register Button -->
      <button
        class="bg-orange-500 text-white py-2 px-4 rounded-full hover:bg-orange-600 transition"
      >
        Đăng ký
      </button>
    </div>

    <!-- Decorative rounded corner (Right) -->
    <div class="absolute right-0 top-0 h-full w-32 bg-orange-500 rounded-l-full"></div>
  </nav>
</template>
