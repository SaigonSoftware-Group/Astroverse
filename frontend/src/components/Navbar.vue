<template>
    <Disclosure as="nav" class="shadow-lg rounded-lg backdrop-blur-xl backdrop-brightness-150 bg-white/45 fixed top-0 left-0 right-0 z-30 mx-20 mt-5" v-slot="{ open }">
        <div class="mx-auto max-w-7xl px-2 sm:px-6 lg:px-8">
            <div class="relative flex h-16 items-center justify-between">
                <div class="absolute inset-y-0 left-0 flex items-center sm:hidden">
                    <!-- Mobile menu button-->
                    <DisclosureButton
                        class="relative inline-flex items-center justify-center rounded-md p-2 text-gray-400 hover:bg-gray-700 hover:text-white focus:outline-none focus:ring-2 focus:ring-inset focus:ring-white"
                    >
                        <span class="absolute -inset-0.5" />
                        <span class="sr-only">Open main menu</span>
                        <Bars3Icon v-if="!open" class="block h-6 w-6" aria-hidden="true" />
                        <XMarkIcon v-else class="block h-6 w-6" aria-hidden="true" />
                    </DisclosureButton>
                </div>

                <div class="flex flex-1 items-center justify-start sm:items-stretch sm:justify-start">
                    <div class="flex-shrink-0">
                        <a href="/home">
                            <img class="h-8 w-auto" src="../assets/images/hcmut.png" alt="Your Company" />
                        </a>
                    </div>
                    <div class="hidden sm:block sm:ml-6">
                        <div class="flex space-x-4">
                            <a
                                v-for="item in navigation"
                                :key="item.name"
                                :href="item.href"
                                :class="[item.current ? 'bg-gray-900 text-white' : 'text-gray-700 hover:bg-blue-6f00 hover:text-white', 'rounded-md px-3 py-2 text-sm font-medium']"
                                :aria-current="item.current ? 'page' : undefined"
                            >
                                {{ item.name }}
                            </a>
                        </div>
                    </div>
                </div>

                <!-- Search Box -->
                <div class="flex-grow max-w-md mx-4">
                    <form class="flex items-center max-w-sm mx-auto">
                        <label for="simple-search" class="sr-only">Search</label>
                        <div class="relative w-full">
                            <div class="absolute inset-y-0 start-0 flex items-center ps-3 pointer-events-none">
                                <svg class="w-4 h-4 text-gray-500 dark:text-gray-400" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 20 20">
                                    <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="m19 19-4-4m0-7A7 7 0 1 1 1 8a7 7 0 0 1 14 0Z" />
                                </svg>
                            </div>
                            <input
                                type="text"
                                id="simple-search"
                                class="bg-gray-50 border border-gray-300 text-gray-900 text-sm rounded-lg focus:ring-blue-500 focus:border-blue-500 block w-full ps-10 p-2.5 dark:bg-gray-700 dark:border-gray-600 dark:placeholder-gray-400 dark:text-white dark:focus:ring-blue-500 dark:focus:border-blue-500"
                                placeholder="Tìm kiếm truyện..."
                                required
                            />
                        </div>
                        <button
                            type="submit"
                            class="p-2.5 ms-2 text-sm font-medium text-white bg-blue-700 rounded-lg border border-blue-700 hover:bg-blue-800 focus:ring-4 focus:outline-none focus:ring-blue-300 dark:bg-blue-600 dark:hover:bg-blue-700 dark:focus:ring-blue-800"
                        >
                            <svg class="w-4 h-4" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 20 20">
                                <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="m19 19-4-4m0-7A7 7 0 1 1 1 8a7 7 0 0 1 14 0Z" />
                            </svg>
                            <span class="sr-only">Search</span>
                        </button>
                    </form>
                </div>

                <div class="flex items-center space-x-4">
                    <Menu as="div" class="relative">
                        <div>
                            <!-- Notification Button with Badge -->
                            <MenuButton
                                class="relative rounded-full bg-gray-100 p-1 text-gray-700 hover:text-black focus:outline-none focus:ring-2 focus:ring-white focus:ring-offset-2 focus:ring-offset-gray-800"
                            >
                                <span class="sr-only">View notifications</span>
                                <BellIcon class="h-6 w-6" aria-hidden="true" />
                                <!-- Notification Badge -->
                                <span class="absolute top-0 right-0 inline-block w-2.5 h-2.5 bg-red-500 rounded-full ring-2 ring-white"></span>
                            </MenuButton>
                        </div>

                        <!-- Transition for Notification Menu -->
                        <transition
                            enter-active-class="transition ease-out duration-100"
                            enter-from-class="transform opacity-0 scale-95"
                            enter-to-class="transform opacity-100 scale-100"
                            leave-active-class="transition ease-in duration-75"
                            leave-from-class="transform opacity-100 scale-100"
                            leave-to-class="transform opacity-0 scale-95"
                        >
                            <!-- Notification Dropdown -->
                            <MenuItems class="absolute right-0 z-10 mt-2 w-80 origin-top-right rounded-md bg-white py-1 shadow-lg ring-1 ring-black ring-opacity-5 focus:outline-none">
                                <!-- Sample Notification Item -->
                                <MenuItem v-slot="{ active }">
                                    <a href="#" :class="[active ? 'bg-gray-100' : '', 'flex items-center gap-2 px-4 py-2 text-sm text-gray-700 hover:text-gray-900 transition']">
                                        <i class="fa-solid fa-paper-plane"></i>
                                        <!-- Icon -->
                                        Thông báo số 1
                                        <button class="ml-auto text-xs text-blue-500 hover:underline">Đánh dấu đã đọc</button>
                                    </a>
                                </MenuItem>

                                <!-- Empty State Example -->
                                <MenuItem v-slot="{ active }">
                                    <p :class="[active ? 'bg-gray-100' : '', 'flex items-center gap-2 px-4 py-2 text-sm text-gray-500']">
                                        <i class="fa-solid fa-bell-slash text-gray-400"></i>
                                        <!-- No Notifications Icon -->
                                        Không có thông báo mới
                                    </p>
                                </MenuItem>
                            </MenuItems>
                        </transition>
                    </Menu>

                    <!-- User -->
                    <div v-if="isLoggedIn">
                        <!-- Profile dropdown -->
                        <Menu as="div" class="relative">
                            <div>
                                <MenuButton class="flex rounded-full bg-gray-800 text-sm focus:outline-none focus:ring-2 focus:ring-white focus:ring-offset-2 focus:ring-offset-gray-800">
                                    <span class="sr-only">Open user menu</span>
                                    <img class="h-8 w-8 rounded-full" src="../assets/images/logo.jpg" alt="" />
                                </MenuButton>
                            </div>
                            <transition
                                enter-active-class="transition ease-out duration-100"
                                enter-from-class="transform opacity-0 scale-95"
                                enter-to-class="transform opacity-100 scale-100"
                                leave-active-class="transition ease-in duration-75"
                                leave-from-class="transform opacity-100 scale-100"
                                leave-to-class="transform opacity-0 scale-95"
                            >
                                <MenuItems class="absolute right-0 z-10 mt-2 w-48 origin-top-right rounded-md bg-white py-1 shadow-lg ring-1 ring-black ring-opacity-5 focus:outline-none">
                                    <!-- Profile Menu Item -->
                                    <MenuItem v-slot="{ active }">
                                        <a href="/profile" :class="[active ? 'bg-gray-100' : '', 'flex items-center gap-2 block px-4 py-2 text-sm text-gray-700 hover:text-gray-900 transition']">
                                            <i class="fa-solid fa-user text-gray-500"></i>
                                            <!-- User Icon -->
                                            Tài khoản của bạn
                                        </a>
                                    </MenuItem>

                                    <!-- Settings Menu Item -->
                                    <MenuItem v-slot="{ active }">
                                        <a href="#" :class="[active ? 'bg-gray-100' : '', 'flex items-center gap-2 block px-4 py-2 text-sm text-gray-700 hover:text-gray-900 transition']">
                                            <i class="fa-solid fa-cog text-gray-500"></i>
                                            <!-- Settings Icon -->
                                            Cài đặt
                                        </a>
                                    </MenuItem>

                                    <!-- Logout Menu Item -->
                                    <MenuItem v-slot="{ active }">
                                        <a href="#" :class="[active ? 'bg-gray-100' : '', 'flex items-center gap-2 block px-4 py-2 text-sm text-gray-700 hover:text-gray-900 transition']">
                                            <i class="fa-solid fa-sign-out-alt text-gray-500"></i>
                                            <!-- Logout Icon -->
                                            Đăng xuất
                                        </a>
                                    </MenuItem>
                                </MenuItems>
                            </transition>
                        </Menu>
                    </div>
                    <div v-else class="mt-2 flex items-center">
                        <!-- Nút "Log in" -->
                        <button
                            @click="$emit('open', 'login')"
                            class="relative inline-flex items-center justify-center p-0.5 pr-0 mb-2 me-0 overflow-hidden text-sm font-medium text-gray-900 rounded-l-lg group bg-gradient-to-br from-cyan-500 to-blue-500 group-hover:from-cyan-500 group-hover:to-blue-500 hover:text-white dark:text-white focus:ring-4 focus:outline-none focus:ring-cyan-200 dark:focus:ring-cyan-800"
                            style="border-top-right-radius: 0; border-bottom-right-radius: 0"
                        >
                            <span class="relative px-5 py-1.5 transition-all ease-in duration-75 bg-white dark:bg-gray-900 rounded-l-md group-hover:bg-opacity-0">Đăng nhập</span>
                        </button>

                        <!-- Nút "Sign up" -->
                        <button
                            @click="$emit('open', 'signup')"
                            class="relative inline-flex items-center justify-center p-0.5 mb-2 ms-0 overflow-hidden text-sm font-medium text-gray-900 rounded-r-lg group bg-gradient-to-br from-cyan-500 to-blue-500 group-hover:from-cyan-500 group-hover:to-blue-500 hover:text-white dark:text-white focus:ring-4 focus:outline-none focus:ring-cyan-200 dark:focus:ring-cyan-800"
                            style="border-top-left-radius: 0; border-bottom-left-radius: 0"
                        >
                            <span class="relative px-5 py-1.5 transition-all ease-in duration-75 bg-white dark:bg-gray-900 rounded-r-md group-hover:bg-opacity-0">Đăng ký</span>
                        </button>
                    </div>
                </div>
            </div>
        </div>

        <DisclosurePanel class="sm:hidden">
            <div class="space-y-1 px-2 pb-3 pt-2">
                <DisclosureButton
                    v-for="item in navigation"
                    :key="item.name"
                    as="a"
                    :href="item.href"
                    :class="[item.current ? 'bg-gray-900 text-white' : 'text-gray-300 hover:bg-gray-700 hover:text-white', 'block rounded-md px-3 py-2 text-base font-medium']"
                    :aria-current="item.current ? 'page' : undefined"
                >
                    {{ item.name }}
                </DisclosureButton>
            </div>
        </DisclosurePanel>
    </Disclosure>
</template>

<script setup>
import { ref } from "vue";
import { useRouter } from "vue-router";
import { defineEmits } from "vue";
import { Disclosure, DisclosureButton, DisclosurePanel, Menu, MenuButton, MenuItem, MenuItems } from "@headlessui/vue";
import { Bars3Icon, BellIcon, XMarkIcon } from "@heroicons/vue/24/outline";

const navigation = [
    { name: "THỂ LOẠI", href: "#", current: false },
    { name: "XẾP HẠNG", href: "#", current: false },
];
const emit = defineEmits(["open"]);
const isLoggedIn = ref(true);
</script>
