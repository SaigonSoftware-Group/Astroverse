<template>
    <div class="flex-grow flex items-center justify-center w-full mx-auto">
        <div class="w-full profile-page bg-white min-h-screen">
            <div>
                <!-- Header with Background and Profile Info -->
                <div class="bg-teal-100 h-96 flex items-center justify-center">
                    <div class="w-3/5 flex">
                        <div class="w-2/5 mt-10">
                            <div class="bg-white w-40 h-40 mt-10 ml-auto mr-12 rounded-full items-center justify-center">
                                <!-- Replace with user initials or image -->
                                <img class=" rounded-full" src="../../assets/images/logo.jpg" alt="" />
                            </div>
                        </div>

                        <div class="w-3/5 mt-10">
                                <h1 class="mr-auto ml-20 font-bold text-2xl mt-4">lộc lê</h1>
                                <p class="text-sm mr-auto ml-20 text-gray-500 ">@lc1869</p>
                                <div class="mr-auto ml-20 flex mt-3 space-x-4">
                                    <div class="">
                                        <span class="  font-bold">0</span>
                                        <p class="text-sm   ">Tác phẩm</p>
                                    </div>
                                    <div>
                                        <span class="  font-bold">1</span>
                                        <p class="text-sm   ">Danh sách đọc</p>
                                    </div>
                                    <div>
                                        <span class="  font-bold">0</span>
                                        <p class="text-sm   ">Người theo dõi</p>
                                    </div>
                            </div>

                        </div>
                    </div>
                </div>

                <div>
                    <!-- Tabs for Profile Info -->
                    <div class="mt-8">
                        <div class="text-center space-x-8 border-b-2">
                            <button
                                class="px-4 py-2 border-b-4 border-orange-600 text-orange-600 font-bold focus:outline-none">
                                Giới thiệu
                            </button>
                            <button class="px-4 py-2 text-gray-500 hover:text-black focus:outline-none">
                                Hội Thoại
                            </button>
                            <button class="px-4 py-2 text-gray-500 hover:text-black focus:outline-none">
                                Đang theo dõi
                            </button>
                            <button class="px-4 py-2 text-gray-500 hover:text-black focus:outline-none">
                                Tủ Truyện
                            </button>
                            <button class="px-4 py-2 text-gray-500 hover:text-black focus:outline-none">
                                Quản lí tài khoản
                            </button>
                            <button class="px-4 py-2 text-gray-500 hover:text-black focus:outline-none">
                                Cài đặt
                            </button>
                        </div>
                    </div>

                    <!-- Profile Description and Add Description Section -->
                    <div class="flex justify-center mt-8">
                        <div class="w-3/5 grid grid-cols-1 md:grid-cols-2 gap-8">
                            <!-- Left Panel for Adding Description -->
                            <div class="bg-gray-100 p-4 rounded-lg shadow-md text-center">
                                <p class="text-gray-600 mb-4">Giúp mọi người biết đến bạn</p>
                                <button class="bg-orange-600   px-4 py-2 rounded-full hover:bg-orange-700">
                                    Thêm Mô Tả
                                </button>
                                <p class="text-gray-500 mt-4">Đã tham gia tháng 2 4, 2020</p>
                                <div class="mt-4 flex justify-center space-x-4">
                                    <!-- Social Icons -->
                                    <a href="#" class="text-blue-600"><i class="fab fa-facebook"></i></a>
                                    <a href="#" class="text-blue-400"><i class="fab fa-twitter"></i></a>
                                    <a href="#" class="text-pink-600"><i class="fab fa-tumblr"></i></a>
                                    <a href="#" class="text-red-500"><i class="fas fa-envelope"></i></a>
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
                                <button class="bg-orange-600   px-4 py-2 rounded-full hover:bg-orange-700 mt-4">
                                    Tạo Danh sách Đọc
                                </button>
                            </div>
                        </div>
                    </div>
                </div>

            </div>

        </div>
    </div>

</template>

<script>
export default {
    data() {
        return {
            // Add any dynamic data here, such as profile information, works, etc.
        };
    },
    methods: {
        // Any methods related to editing or updating the profile can go here
    }
};
</script>

<style scoped>
.profile-navbar {
    background-color: #ffffff;
}

/* Custom styles can go here */
</style>