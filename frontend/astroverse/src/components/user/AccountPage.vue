<template>
    <div class="flex bg-gray-100 min-h-screen">
        <!-- Sidebar -->
        <div class="py-48 w-1/5 bg-white shadow-md">
            <ul class="p-4 space-y-2 text-gray-700">
                <li @click="menuItems.forEach(item => item.active = false), item.active = true"
                    v-for="item in menuItems"
                    :key="item.text"
                    class="flex items-center space-x-3 px-4 py-2 rounded-2xl cursor-pointer hover:bg-gray-200"
                    :class="{ 'border border-black border-2': item.active }"
                >
                    <img :src="item.icon" alt="icon" class="h-6 w-6" />
                    <span class="font-medium text-lg">{{ item.text }}</span>
                </li>
            </ul>
        </div>

        <!-- Main Content -->
        <div class="py-14 mt-10 flex-1 p-8">
            <h1 class="text-2xl font-bold mb-6">Quản lí Tài Khoản</h1>

            <!-- Plan Levels -->
            <div class="flex space-x-4 gap-5 mb-6 items-center justify-center">
                <div v-for="planet in planets" :key="planet.name" class="flex flex-col gap-3 items-center">
                    <div :class="planet.level === 1 ? 'border border-black p-4 rounded-full' : ''">
                        <img :src="planet.icon" alt="planet icon" class="h-14 w-14" />
                    </div>

                    <!-- Dynamic font applied to planet name -->
                    <span :class="planet.font" class="text-xl">
                        {{ planet.name }}
                    </span>
                </div>
            </div>

            <!-- Description -->
            <div class="flex gap-2">
                <!-- Image for feather pen -->
                <img src="/src/assets/images/icons/feather-pen.png" alt="Feather Pen Icon" class="h-10 w-10 text-gray-500" />

                <!-- Description Text -->
                <p class="mb-6 text-gray-600 font-barlow text-xl">
                    Chúng tôi cung cấp hệ thống tài khoản theo cấp độ với 9 cấp bậc, mỗi cấp độ tương ứng với một hành tinh trong Hệ Mặt Trời. Các cấp độ này biểu trưng cho quyền lợi, đặc quyền và mức
                    độ ưu đãi tăng dần cho người dùng. Để xem thông tin chi tiết vui lòng ấn vào
                    <a href="#" class="text-blue-500 underline">đây</a>.
                </p>
            </div>

            <!-- Account Settings -->
            <div class="p-6 bg-white shadow-md rounded-md">
                <h2 class="text-lg font-semibold mb-4">Cài đặt mật khẩu</h2>

                <div class="mb-4">
                    <label class="block text-sm font-medium text-gray-700 mb-1">Email:</label>
                    <input type="email" class="w-full px-4 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:outline-none" value="lo*****07@gmail.com" readonly />
                </div>

                <div class="mb-4">
                    <label class="block text-sm font-medium text-gray-700 mb-1">Tên đăng nhập:</label>
                    <input type="text" class="w-full px-4 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:outline-none" value="lp*****71" readonly />
                </div>

                <div class="mb-4">
                    <label class="block text-sm font-medium text-gray-700 mb-1">Mật khẩu:</label>
                    <input type="password" class="w-full px-4 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:outline-none" value="**********" readonly />
                </div>

                <div class="flex space-x-4">
                    <button @click="showModal = 'resetPassword'" class="px-4 py-2 bg-blue-500 text-white rounded-md hover:bg-blue-600">Đặt lại Mật Khẩu</button>
                    <button class="px-4 py-2 bg-red-500 text-white rounded-md hover:bg-red-600">Quên Mật Khẩu</button>
                </div>
            </div>
        </div>
    </div>
    <div @click="showModal = null" v-if="showModal" class="fixed inset-0 flex items-center justify-center bg-gray-500 bg-opacity-50 z-50">
        <div @click.stop class="bg-white rounded-lg shadow-md w-1/3 p-6 relative">
            <!-- Close Button -->
            <button @click="showModal = null" class="absolute top-2 right-2 text-gray-500 hover:text-gray-800">X</button>

            <!-- Modal Content -->
            <h2 class="text-2xl font-bold text-center mb-4">Quản lí Tài Khoản</h2>
            <p v-if="showModal === 'resetPassword'" class="mb-4 text-center text-gray-600">Nhập email của bạn để đặt lại mật khẩu.</p>
            <!-- <p v-if="showModal === 'forgotPassword'" class="mb-4 text-center text-gray-600">Nhập email của bạn để khôi phục mật khẩu.</p> -->
            <p v-if="showModal === 'otp'" class="mb-4 text-center text-gray-600">Chúng tôi vừa gửi mã OTP cho bạn, hãy nhập vào đây</p>

            <input
                v-if="showModal === 'resetPassword'"
                type="email"
                placeholder="Nhập vào email của bạn"
                class="w-full px-4 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:outline-none mb-4"
            />
            <input
                v-if="showModal === 'otp'"
                type="email"
                placeholder="Nhập vào OTP chúng tôi vừa gửi cho bạn"
                class="w-full px-4 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:outline-none mb-4"
            />

            <button @click="handleSubmit" class="w-full py-2 bg-blue-500 text-white rounded-md hover:bg-blue-600">Xác nhận</button>
        </div>
    </div>
</template>

<script>
export default {
    data() {
        return {
            showModal: null,
            planets: [
                { name: "Mercury", icon: "src/assets/images/icons/mercury.png", font: "font-macondo", level: 1 },
                { name: "Venus", icon: "src/assets/images/icons/venus.png", font: "font-vampiro" },
                { name: "Earth", icon: "src/assets/images/icons/planet-earth.png", font: "font-barlow" },
                { name: "Mars", icon: "src/assets/images/icons/mars.png", font: "font-majorMono" },
                { name: "Jupiter", icon: "src/assets/images/icons/jupiter.png", font: "font-jimNightshade" },
                { name: "Saturn", icon: "src/assets/images/icons/saturn.png", font: "font-sail" },
                { name: "Uranus", icon: "src/assets/images/icons/uranus.png", font: "font-uncial" },
                { name: "Neptune", icon: "src/assets/images/icons/neptune.png", font: "font-newRocker" },
                { name: "Sun", icon: "src/assets/images/icons/sun.png", font: "font-sankofa" },
            ],
            menuItems: [
                {
                    text: "Quản lí tài khoản",
                    icon: "src/assets/images/icons/user-2.png",
                    active: true,
                },
                {
                    text: "Quản Lý Giao Dịch",
                    icon: "src/assets/images/icons/transaction.png",
                    active: false,
                },
                {
                    text: "Quản lý Báo Cáo",
                    icon: "src/assets/images/icons/report.png",
                    active: false,
                },
                {
                    text: "Quản lý voucher",
                    icon: "src/assets/images/icons/promo-code.png",
                    active: false,
                },
                {
                    text: "Tin nhắn",
                    icon: "src/assets/images/icons/messenger.png",
                    active: false,
                },
                {
                    text: "Quản lý thông báo",
                    icon: "src/assets/images/icons/notification.png",
                    active: false,
                },
                {
                    text: "Cài đặt hệ thống",
                    icon: "src/assets/images/icons/system.png",
                    active: false,
                },
            ],
        };
    },
    methods: {
        handleSubmit() {
            this.showModal = "otp";
        },
    },
};
</script>

<style scoped>
/* Add any specific styles here if needed */
</style>
