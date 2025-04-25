<script>
import { mapGetters } from "vuex";
import DateFormatMixin from "../../mixins/DateFormatMixin";
import RoleMixin from "../../mixins/UserAccount/RoleMixin";
import Switch from '../../../src/components/ui/switch/Switch.vue';

export default {
    components: {
        Switch,
    },
    mixins: [DateFormatMixin, RoleMixin],
    data() {
        return {
            avatarDefault: 'https://i.pinimg.com/736x/64/86/4a/64864aa02c87b309d484171413a5b3bd.jpg',

            // activeTab will still be used for styling the currently selected menu item
            // However, for navigation items, the style will only apply briefly before the page changes
            activeTab: "Hồ sơ",

            // 'tab' is for the internal tabs (Info/Settings) within the Profile section
            tab: "info",

            menu: [
                // 'Hồ sơ' will remain as an internal tab
                { text: 'Hồ sơ', icon: 'fa-solid fa-user' },
                // Add routePath for navigation items
                { text: 'Đang đọc', icon: 'fa-solid fa-book-open-reader', routePath: '/historys' }, // Path for history
                { text: 'Đã đọc', icon: 'fa-solid fa-book', routePath: '/historys' },    // Path for history
                { text: 'Yêu thích', icon: 'fa-solid fa-heart', routePath: '/follows' },  // Path for follows
            ],

            genres: ["Tiên Hiệp", "Kiếm Hiệp", "Ngôn Tình", "Đô Thị"],

            planets: [
                { name: "Mercury", icon: "src/assets/images/icons/mercury.png", font: "font-macondo" },
                { name: "Venus", icon: "src/assets/images/icons/venus.png", font: "font-vampiro" },
                { name: "Earth", icon: "src/assets/images/icons/planet-earth.png", font: "font-barlow" },
                { name: "Mars", icon: "src/assets/images/icons/mars.png", font: "font-majorMono" },
                { name: "Jupiter", icon: "src/assets/images/icons/jupiter.png", font: "font-jimNightshade" },
                { name: "Saturn", icon: "src/assets/images/icons/saturn.png", font: "font-sail" },
                { name: "Uranus", icon: "src/assets/images/icons/uranus.png", font: "font-uncial" },
                { name: "Neptune", icon: "src/assets/images/icons/neptune.png", font: "font-newRocker" },
                { name: "Sun", icon: "src/assets/images/icons/sun.png", font: "font-sankofa" },
            ],

            showEditModal: false,

            settings: {
                email: true,
                comment: false,
                system: true,
                darkMode: false,
                twoFactor: false,
            },
        };
    },

    computed: {
        ...mapGetters(["user"]),
        editForm() {
            return {
                alias: this.user.alias,
                username: this.user.username,
                email: this.user.email,
                phone: this.user.phone,
                address: this.user.city + ", " + this.user.country,
                gender: this.user.gender,
            };
        },
        // This computed property helps determine the active menu item based on the current route
        // This is an enhancement to keep the sidebar highlighting correct after navigation
         currentRouteText() {
            const path = this.$route.path;
            const username = this.user?.username; // Optional chaining in case user is null
            if (!username) return null;

            // Check against the defined menu routePaths
            if (path === `/historys/${username}`) {
                // We need to figure out if it's 'Đang đọc' or 'Đã đọc'.
                // Currently, both point to the same base path.
                // We might need route parameters or query params to distinguish.
                // For now, let's just match the base path.
                // A more robust solution would involve unique paths like /reading/:username and /read/:username
                // Or checking query parameters like /historys/:username?status=reading or /historys/:username?status=read
                 // Let's assume for simplicity that any path to /historys/:username matches both 'Đang đọc'/'Đã đọc' visually in the menu
                 // A better approach might be to set activeTab based on the specific *component* being rendered by the router
                 // For this implementation, let's just set it to 'Hồ sơ' if the base path doesn't match the others.
                 // A truly correct solution requires more specific routing setup or context.
                 // Let's revert to simpler logic: If the path matches the base routePath, mark the corresponding menu item active.
                 const foundItem = this.menu.find(item => item.routePath && path.startsWith(item.routePath));
                 return foundItem ? foundItem.text : 'Hồ sơ'; // Default to 'Hồ sơ' if no matching routePath found
            } else if (path === `/follows/${username}`) {
                 return 'Yêu thích';
            } else if (path.startsWith('/profile')) {
                 // If the current route is the profile page itself, default to 'Hồ sơ' or the currently selected tab
                 return this.activeTab; // Use the internal activeTab state
            }

             return 'Hồ sơ'; // Default state if route doesn't match
         }
    },

    methods: {
        saveChanges() {
            // Save changes logic here
            console.log("Changes saved:", this.editForm);
            // You would typically emit an event or dispatch a Vuex action here
            // Example: this.$store.dispatch('updateUserProfile', this.editForm);
            this.showEditModal = false;
        },

        getRoleIcon(roleName) {
            switch (roleName.toUpperCase()) {
                case 'ADMIN':
                    return 'fas fa-user-shield';
                case 'MODERATOR':
                    return 'fas fa-gavel';
                case 'AUTHOR':
                    return 'fas fa-pen-nib';
                case 'PREMIUM':
                    return 'fas fa-crown';
                case 'STANDARD':
                    return 'fas fa-star';
                case 'USER':
                default:
                    return 'fas fa-user';
            }
        },

        getRoleColor(roleName) {
            switch (roleName.toUpperCase()) {
                case 'ADMIN':
                    return 'bg-red-100 text-red-800';
                case 'MODERATOR':
                    return 'bg-yellow-100 text-yellow-800';
                case 'AUTHOR':
                    return 'bg-green-100 text-green-800';
                case 'PREMIUM':
                    return 'bg-blue-100 text-blue-800';
                case 'STANDARD':
                    return 'bg-purple-100 text-purple-800';
                case 'USER':
                default:
                    return 'bg-gray-100 text-gray-800';
            }
        },

        // New method to handle menu item clicks
        handleMenuItemClick(item) {
            // Update the active tab state for styling immediately
            this.activeTab = item.text;

            // Check if the item has a routePath and the user/username is available
            if (item.routePath && this.user && this.user.username) {
                const targetPath = `${item.routePath}/${this.user.username}`;
                // Navigate using Vue Router
                this.$router.push(targetPath);
            } else if (item.text === 'Hồ sơ') {
                 // Handle 'Hồ sơ' internally - no navigation, just change internal tabs
                 this.tab = 'info'; // Set the default sub-tab for 'Hồ sơ'
            }
             // Items without routePath and not 'Hồ sơ' will just update activeTab for styling
             // and potentially need their own logic if they manage internal content sections like 'Hồ sơ'
        },

        logout() {
            // Clear user-related data (e.g., tokens, Vuex state)
            this.$store.commit('LOGOUT'); // Clear user state in Vuex (if applicable)

            // Redirect to the home page
            this.$router.push('/home');
        },
    },

    watch: {
        user: {
            immediate: true, // Run the handler immediately when the component is mounted
            handler(newUser) {
                if (!newUser) {
                    // Redirect to the homepage if the user logs out
                    this.$router.push('/home');
                }
            },
        },
        // Watch the route to keep the sidebar highlighting correct when navigating programmatically
        // or by using browser back/forward buttons
        $route: {
            immediate: true,
            handler(newRoute) {
                const username = this.user?.username;
                if (!username) return;

                // Find the menu item that matches the current route path
                const matchedItem = this.menu.find(item =>
                     item.routePath && newRoute.path.startsWith(item.routePath)
                );

                if (matchedItem) {
                    this.activeTab = matchedItem.text;
                    // If navigating to /historys, you might want to set the internal tab state
                    // based on query parameters (e.g., ?status=reading or ?status=read) if implemented in the target component
                    // This is more complex and depends on the target component's implementation.
                } else if (newRoute.path.startsWith('/profile')) {
                    // If the current route is the profile page itself, assume 'Hồ sơ' is active
                     this.activeTab = 'Hồ sơ';
                     // You might also want to set the 'tab' (info/settings) based on route query params or hashes if you have them
                } else {
                     // If the route doesn't match any of the specific menu items (e.g., homepage, other pages)
                     // you might want to reset activeTab or highlight nothing, depending on design.
                     // Let's default to highlighting nothing if not on a relevant profile-related page.
                     // Or keep the last known activeTab? Let's stick to matching the route.
                      this.activeTab = 'Hồ sơ'; // Default to Hồ sơ if route doesn't match specific items
                }
            }
        }
    },

    mounted() {
        console.log("User data:", this.user);

        // Ensure user data is available before fetching roles
        if (this.user && this.user.roleIdList) {
            this.fetchRoleListById(this.user.roleIdList);
        } else {
             // Handle case where user or roles list is not available immediately
             console.warn("User or user roleIdList not available on mount.");
             // You might want to watch the 'user' getter for changes and fetch roles when it's populated
        }

         // Initialize activeTab based on the current route on mount
         // This logic is now handled by the $route watcher with immediate: true
    },
};
</script>

<template>
    <div class="flex bg-sky -50 min-h-screen mt-28">

        <!-- Sidebar -->
        <aside class="mt-8 w-64 h-fit bg-white rounded-xl shadow-md p-6">
            <h2 class="text-lg font-semibold mb-6">Quản lý tài khoản</h2>

            <ul class="space-y-2">
                <li v-for="item in menu" :key="item.text">
                    <!-- Call the new handler method -->
                    <button @click="handleMenuItemClick(item)"
                        class="flex items-center w-full px-4 py-2 rounded-lg transition duration-200"
                         :class="activeTab === item.text
                            ? 'bg-blue-600 text-white font-medium'
                            : 'text-gray-700 hover:bg-gray-100'">
                        <i :class="item.icon" class="w-5"></i>
                        <span class="ml-3">{{ item.text }}</span>
                    </button>
                </li>
            </ul>

            <hr class="my-6 border-gray-200" />

            <!-- Logout button -->
            <button @click="logout"
                class="flex items-center gap-2 text-red-500 hover:text-red-600 px-4 py-2 rounded-md w-full hover:bg-red-100 transition">
                <i class="fa-solid fa-arrow-right-from-bracket"></i>
                <span>Đăng xuất</span>
            </button>
        </aside>


        <!-- Profile Content (This section is only displayed when activeTab is 'Hồ sơ') -->
        <!-- You might need to wrap this main content area in a conditional based on the route -->
        <!-- Or, if this component *is* the profile page at /profile/:username, then only the internal tabs change -->
        <!-- Let's assume this component is primarily for the /profile/:username route -->
        <!-- And the history/follows pages are separate components loaded by the router -->
        <!-- In that case, the content below should only show when the *route* is /profile/:username -->
        <!-- For simplicity for *this* request, we'll keep the content structure as is,
             but understand that navigating away means this content is replaced by the router view. -->
        <main class="flex-1 p-8">
             <!-- Display content only if on the profile base route or activeTab is 'Hồ sơ' -->
            <div v-if="$route.path.startsWith('/profile') || activeTab === 'Hồ sơ'" class="content-container">

                <!-- Plan Levels -->
                <div class="flex space-x-4 gap-5 mb-6 items-center justify-center">
                    <div v-for="planet in planets" :key="planet.name" class="flex flex-col gap-3 items-center">
                        <div
                            :class="user && user.level && user.level.toLowerCase() === planet.name.toLowerCase() ? 'border border-black p-4 rounded-full' : ''">
                            <img :src="planet.icon" alt="planet icon" class="h-14 w-14" />
                        </div>
                        <span :class="planet.font" class="text-xl">{{ planet.name }}</span>
                    </div>
                </div>

                <!-- Description -->
                <div class="flex gap-2">
                    <!-- Image for feather pen -->
                    <img src="/src/assets/images/icons/feather-pen.png" alt="Feather Pen Icon"
                        class="h-10 w-10 text-gray-500" />

                    <!-- Description Text -->
                    <p class="mb-6 text-gray-600 font-barlow text-xl">
                        Chúng tôi cung cấp hệ thống tài khoản theo cấp độ với 9 cấp bậc, mỗi cấp độ tương ứng với một hành
                        tinh trong Hệ Mặt Trời. Các cấp độ này biểu trưng cho quyền lợi, đặc quyền và mức
                        độ ưu đãi tăng dần cho người dùng. Để xem thông tin chi tiết vui lòng ấn vào
                        <a href="#" class="text-blue-500 underline">đây</a>.
                    </p>
                </div>


                <div class="bg-white rounded-xl shadow-md p-6">
                    <!-- Header -->
                    <!-- Check if user is available before accessing properties -->
                     <div v-if="user" class="flex items-center justify-between bg-white p-3 rounded-xl shadow-sm">
                        <!-- Left: Avatar + Info -->
                        <div class="flex items-center gap-4">
                            <!-- Avatar Circle with Initials -->
                            <div
                                class="w-20 h-20 flex items-center justify-center rounded-full bg-purple-50 border-2 border-purple-400">
                                <img :src="user.avatarPath ? user.avatarPath : avatarDefault " alt="User Avatar"
                                    class="w-20 h-20 rounded-full object-cover" />
                            </div>

                            <!-- Name and Bio -->
                            <div>
                                <h1 class="text-2xl font-bold text-gray-800">{{ user.alias }}</h1>
                                <p class="text-gray-500">@{{ user.username }}</p>
                                <p class="text-sm text-gray-600 mt-1"></p>
                            </div>
                        </div>

                        <!-- Right: Edit Button -->
                        <div>
                            <!-- Nút chỉnh sửa -->
                            <button @click="showEditModal = true"
                                class="flex items-center gap-2 px-4 py-2 bg-gray-100 text-gray-800 border border-gray-300 rounded-md hover:bg-gray-200 transition">
                                <i class="fa-solid fa-pen-to-square"></i>
                                <span class="font-medium">Chỉnh sửa</span>
                            </button>

                            <!-- Modal chỉnh sửa -->
                            <div v-if="showEditModal"
                                class="fixed inset-0 z-50 flex items-center justify-center bg-black bg-opacity-50 backdrop-blur-sm">
                                <div class="bg-white rounded-lg shadow-lg w-full max-w-xl p-6 relative animate-fade-in">
                                    <!-- Close -->
                                    <button @click="showEditModal = false"
                                        class="absolute top-3 right-3 text-gray-500 hover:text-gray-800">
                                        <i class="fa-solid fa-xmark text-xl"></i>
                                    </button>

                                    <h2 class="text-2xl font-bold mb-1">Chỉnh sửa thông tin cá nhân</h2>
                                    <p class="text-sm text-gray-500 mb-6">Cập nhật thông tin cá nhân của bạn ở đây. Nhấn lưu
                                        khi hoàn thành.</p>

                                    <div class="space-y-4">
                                        <div>
                                            <label class="block font-medium mb-1">Họ và tên</label>
                                            <input type="text" v-model="editForm.alias"
                                                class="w-full px-4 py-2 border rounded-md focus:ring-2 focus:ring-blue-500 focus:outline-none" />
                                        </div>
                                        <div>
                                            <label class="block font-medium mb-1">Tên người dùng</label>
                                            <input type="text" v-model="editForm.username"
                                                class="w-full px-4 py-2 border rounded-md focus:ring-2 focus:ring-blue-500 focus:outline-none" />
                                        </div>
                                        <div>
                                            <label class="block font-medium mb-1">Email</label>
                                            <input type="email" v-model="editForm.email" disabled
                                                class="w-full px-4 py-2 border rounded-md bg-gray-100 text-gray-600 cursor-not-allowed" />
                                        </div>
                                        <div>
                                            <label class="block font-medium mb-1">Số điện thoại</label>
                                            <input type="text" placeholder="Nhập số điện thoại của bạn"
                                                v-model="editForm.phone"
                                                class="w-full px-4 py-2 border rounded-md focus:ring-2 focus:ring-blue-500 focus:outline-none" />
                                        </div>
                                        <div>
                                            <label class="block font-medium mb-1">Địa chỉ</label>
                                            <input type="text" v-model="editForm.address"
                                                class="w-full px-4 py-2 border rounded-md focus:ring-2 focus:ring-blue-500 focus:outline-none" />
                                        </div>
                                        <div class="">
                                            <label class="block font-medium mb-1">Giới tính</label>
                                            <div class="flex items-center space-x-6">
                                                <label class="flex items-center space-x-2">
                                                    <input type="radio" value="Nam" v-model="editForm.gender"
                                                        class="text-blue-600 focus:ring-blue-500" />
                                                    <span class="text-gray-700">Nam</span>
                                                </label>
                                                <label class="flex items-center space-x-2">
                                                    <input type="radio" value="Nữ" v-model="editForm.gender"
                                                        class="text-blue-600 focus:ring-blue-500" />
                                                    <span class="text-gray-700">Nữ</span>
                                                </label> <label class="flex items-center space-x-2">
                                                    <input type="radio" value="UNIDENTIFIED" v-model="editForm.gender"
                                                        class="text-blue-600 focus:ring-blue-500" />
                                                    <span class="text-gray-700">None</span>
                                                </label>
                                            </div>
                                        </div>

                                    </div>

                                    <!-- Action buttons -->
                                    <div class="flex justify-end mt-6 space-x-3">
                                        <button @click="showEditModal = false"
                                            class="px-4 py-2 bg-gray-100 rounded-md hover:bg-gray-200 text-gray-700 font-medium">
                                            Hủy
                                        </button>
                                        <button @click="saveChanges"
                                            class="px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700 font-medium">
                                            Lưu thay đổi
                                        </button>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>


                    <div class="p-3 bg-white rounded-2xl shadow-sm">
                        <div class="relative mb-6">
                            <!-- Tabs Container -->
                            <div class="flex w-full border border-gray-200 rounded-xl overflow-hidden relative bg-gray-100">
                                <button @click="tab = 'info'" class="flex-1 text-center py-3 text-sm font-semibold z-10">
                                    Thông tin cá nhân
                                </button>
                                <button @click="tab = 'settings'"
                                    class="flex-1 text-center py-3 text-sm font-semibold z-10">
                                    Cài đặt tài khoản
                                </button>

                                <!-- Underline indicator -->
                                <div class="absolute bottom-0 h-1 bg-blue-600 transition-all duration-300 ease-in-out"
                                    :class="{
                                        'left-0': tab === 'info',
                                        'left-1/2': tab === 'settings'
                                    }" style="width: 50%;"></div>
                            </div>
                        </div>

                        <!-- Tab Content -->
                        <div v-if="tab === 'info'" class="grid grid-cols-1 md:grid-cols-2 gap-6">
                            <!-- Personal Info -->
                            <!-- Check if user is available -->
                            <div v-if="user" class="bg-white p-6 rounded-xl border">
                                <h3 class="font-semibold text-xl text-gray-800 mb-6 flex items-center gap-2">
                                    <i class="fas fa-user text-blue-600"></i> Thông tin cá nhân
                                </h3>

                                <div class="space-y-4 text-gray-700 text-base">
                                    <!-- Email -->
                                    <div class="flex items-start gap-3">
                                        <i class="fas fa-envelope text-blue-500 w-5 mt-1"></i>
                                        <div>
                                            <p class="text-sm font-semibold text-gray-500">Email</p>
                                            <p>{{ user.email }}</p>
                                        </div>
                                    </div>

                                    <!-- Phone -->
                                    <div class="flex items-start gap-3">
                                        <i class="fas fa-phone text-blue-500 w-5 mt-1"></i>
                                        <div>
                                            <p class="text-sm font-semibold text-gray-500">Số điện thoại</p>
                                            <p>{{ user.phone ? user.phone : 'Chưa thiết lập' }}</p>
                                        </div>
                                    </div>

                                    <!-- Address -->
                                    <div class="flex items-start gap-3">
                                        <i class="fas fa-map-marker-alt text-blue-500 w-5 mt-1"></i>
                                        <div>
                                            <p class="text-sm font-semibold text-gray-500">Địa chỉ</p>
                                            <p>
                                                {{ user.city && user.country ? user.city + ', ' + user.country :
                                                'Chưa thiết lập' }}</p>
                                        </div>
                                    </div>


                                    <!-- Join Date -->
                                    <div class="flex items-start gap-3">
                                        <i class="fas fa-calendar-alt text-blue-500 w-5 mt-1"></i>
                                        <div>
                                            <p class="text-sm font-semibold text-gray-500">Ngày tham gia</p>
                                            <p>{{ formatedDate(user.created) }}</p>
                                        </div>
                                    </div>

                                    <!-- Gender -->
                                    <div class="flex items-start gap-3">
                                        <i class="fa-solid fa-venus-mars text-blue-500 w-5 mt-1"></i>
                                        <div>
                                            <p class="text-sm font-semibold text-gray-500">Giới tính</p>
                                            <p>{{ user.gender !== 'UNIDENTIFIED' ? user.gender : 'Chưa thiết lập' }}</p>
                                        </div>
                                    </div>
                                </div>

                                <!-- Roles -->
                                 <!-- Check if roles are available -->
                                <div v-if="roles && roles.length > 0" class="mt-5">
                                    <p class="font-semibold mb-1"><i class="fas fa-gavel text-blue-500 mr-2"></i>Vai trò:
                                    </p>
                                    <div class="flex flex-wrap gap-2 mt-2">
                                        <span v-for="role in roles" :key="role"
                                            class="bg-blue-100 px-3 py-1 rounded-full text-sm" :class="getRoleColor(role.roleName)">
                                            <i :class="getRoleIcon(role.roleName)"></i>
                                            {{ role.roleName }}
                                        </span>
                                    </div>
                                </div>
                            </div>

                            <!-- Reading Stats -->

                            <!-- Thống kê đọc truyện -->
                            <div class="bg-white p-6 rounded-xl border">
                                <h3 class="font-semibold text-xl text-gray-800 mb-4 flex items-center gap-2">
                                    <i class="fa-solid fa-book-open-reader text-blue-600"></i>
                                    Thống kê đọc truyện
                                </h3>

                                <div class="grid grid-cols-2 gap-4 text-center">
                                    <!-- Đã đọc -->
                                    <div class="bg-blue-50 p-4 rounded-xl">
                                        <i class="fa-solid fa-book text-blue-500 text-xl mb-2"></i>
                                        <p class="text-xl font-bold text-blue-800">127</p>
                                        <p class="text-sm text-gray-600 mt-1">Đã đọc</p>
                                    </div>

                                    <!-- Đang đọc -->
                                    <div class="bg-blue-50 p-4 rounded-xl">
                                        <i class="fa-solid fa-book-open text-blue-500 text-xl mb-2"></i>
                                        <p class="text-xl font-bold text-blue-800">3</p>
                                        <p class="text-sm text-gray-600 mt-1">Đang đọc</p>
                                    </div>

                                    <!-- Yêu thích -->
                                    <div class="bg-blue-50 p-4 rounded-xl">
                                        <i class="fa-solid fa-heart text-blue-500 text-xl mb-2"></i>
                                        <p class="text-xl font-bold text-blue-800">45</p>
                                        <p class="text-sm text-gray-600 mt-1">Yêu thích</p>
                                    </div>

                                    <!-- Thời gian đọc -->
                                    <div class="bg-blue-50 p-4 rounded-xl">
                                        <i class="fa-solid fa-clock text-blue-500 text-xl mb-2"></i>
                                        <p class="text-xl font-bold text-blue-800">320h</p>
                                        <p class="text-sm text-gray-600 mt-1">Thời gian đọc</p>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <!-- Settings tab -->
                        <div v-if="tab === 'settings'" class="p-6 bg-white rounded-xl border text-gray-700 space-y-6">
                            <!-- Thay đổi mật khẩu -->
                            <div>
                                <h2 class="text-xl font-semibold mb-4 flex items-center gap-2">
                                    <i class="fas fa-lock text-blue-500"></i> Thay đổi mật khẩu
                                </h2>
                                <div class="space-y-4">
                                    <input type="password" placeholder="Mật khẩu hiện tại" class="input" />
                                    <input type="password" placeholder="Mật khẩu mới" class="input" />
                                    <input type="password" placeholder="Xác nhận mật khẩu" class="input" />
                                    <button class="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700">Cập nhật mật
                                        khẩu</button>
                                </div>
                            </div>

                            <!-- Cài đặt thông báo -->
                            <div>
                                <h2 class="text-xl font-semibold mb-4 mt-6 flex items-center gap-2">
                                    <i class="fas fa-bell text-blue-500"></i> Cài đặt thông báo
                                </h2>

                                <div class="flex justify-between items-center mb-3">
                                    <div>
                                        <p class="font-medium">Thông báo qua email</p>
                                        <p class="text-sm text-gray-500">Nhận thông báo về cập nhật truyện mới</p>
                                    </div>
                                    <Switch v-model="settings.email" />
                                </div>

                                <div class="flex justify-between items-center mb-3">
                                    <div>
                                        <p class="font-medium">Thông báo bình luận</p>
                                        <p class="text-sm text-gray-500">Nhận thông báo khi có bình luận mới</p>
                                    </div>
                                    <Switch v-model="settings.comment" />
                                </div>

                                <div class="flex justify-between items-center mb-3">
                                    <div>
                                        <p class="font-medium">Cập nhật hệ thống</p>
                                        <p class="text-sm text-gray-500">Nhận thông báo về cập nhật hệ thống</p>
                                    </div>
                                    <Switch v-model="settings.system" />
                                </div>
                            </div>

                            <!-- Hiển thị & Bảo mật -->
                            <div>
                                <h2 class="text-xl font-semibold mb-4 mt-6 flex items-center gap-2">
                                    <i class="fas fa-eye text-blue-500"></i> Chế độ hiển thị
                                </h2>
                                <div class="flex justify-between items-center mb-3">
                                    <p class="font-medium">Chế độ tối</p>
                                    <Switch v-model="settings.darkMode" />
                                </div>

                                <h2 class="text-xl font-semibold mb-4 mt-6 flex items-center gap-2">
                                    <i class="fas fa-shield-alt text-blue-500"></i> Bảo mật
                                </h2>
                                <div class="flex justify-between items-center">
                                    <p class="font-medium">Xác thực hai yếu tố</p>
                                    <Switch v-model="settings.twoFactor" />
                                </div>
                            </div>
                        </div>

                    </div>
                </div>
            </div>
             <!-- Optional: Add a router view here if historys/follows components are loaded within this layout -->
             <!-- <router-view v-else></router-view> -->
        </main>
    </div>

</template>
<style scoped>
.input {
    @apply w-full px-4 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:outline-none;
}

</style>