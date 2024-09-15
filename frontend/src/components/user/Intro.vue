<template>
    <!-- Profile Description and Add Description Section -->
    <div class="flex justify-center mt-8">
        <div class="w-3/5 grid grid-cols-1 md:grid-cols-2 gap-8">
            <!-- Left Panel for Adding Description -->
            <div class="bg-gray-100 p-4 rounded-lg shadow-md text-center">
                <p class="text-gray-600 mb-4">Giúp mọi người biết đến bạn</p>
                <button class="bg-blue-500 text-slate-50 px-4 py-2 rounded-full hover:bg-blue-700 text">Thêm Mô Tả</button>
                <p class="text-gray-500 mt-4">Đã tham gia tháng 2 4, 2020</p>
                <div class="mt-4 flex justify-center space-x-4">
                    <!-- Social Icons using Font Awesome -->
                    <a href="https://facebook.com" class="text-blue-600">
                        <i class="fab fa-facebook-f"></i>
                    </a>
                    <a href="https://twitter.com" class="text-blue-400">
                        <i class="fab fa-twitter"></i>
                    </a>
                    <a href="https://tumblr.com" class="text-pink-600">
                        <i class="fab fa-tumblr"></i>
                    </a>
                    <a href="mailto:your-email@example.com" class="text-red-500">
                        <i class="fas fa-envelope"></i>
                    </a>
                </div>
            </div>

            <!-- Right Panel for Works -->
            <div class="bg-white p-4 rounded-lg shadow-md">
                <h2 class="text-lg font-bold text-gray-700">Truyện của lộc lê</h2>
                <div class="mt-4">
                    <!-- Work Card -->
                    <div class="bg-gray-100 p-4 rounded-lg shadow-md flex items-center justify-between">
                        <div>
                            <p class="text-gray-700">Truyện Chưa Có Tiêu Đề</p>
                            <span class="text-gray-500 text-sm">Bản thảo (chỉ hiển thị với bạn)</span>
                        </div>
                        <button class="text-gray-400 hover:text-black">
                            <i class="fas fa-cog"></i>
                        </button>
                    </div>
                </div>
                <button class="bg-blue-500 text-slate-50 px-4 py-2 rounded-full hover:bg-blue-700 mt-4">Tạo Danh sách Đọc</button>
            </div>
        </div>
    </div>
</template>
