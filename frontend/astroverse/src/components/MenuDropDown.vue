<template>
    <Menu as="div" class="relative">
        <MenuButton class="inline-flex items-center px-4 py-2 bg-blue-500 text-white rounded-md hover:bg-blue-600 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500">
            Thể Loại
        </MenuButton>

        <transition
            enter-active-class="transition ease-out duration-100"
            enter-from-class="transform opacity-0 scale-95"
            enter-to-class="transform opacity-100 scale-100"
            leave-active-class="transition ease-in duration-75"
            leave-from-class="transform opacity-100 scale-100"
            leave-to-class="transform opacity-0 scale-95"
        >
            <MenuItems class="absolute right-0 z-10 mt-2 w-48 origin-top-right rounded-md bg-white py-1 shadow-lg ring-1 ring-black ring-opacity-5 focus:outline-none">
                <MenuItem v-for="(item, index) in menuItems" :key="index" v-slot="{ active }">
                    <a :href="item.href" :class="[active ? 'bg-gray-100' : '', 'flex items-center gap-2 px-4 py-2 text-sm text-gray-700 hover:text-gray-900 transition']">
                        {{ item.name }}
                    </a>
                </MenuItem>
            </MenuItems>
        </transition>
    </Menu>
</template>

<script>
import { Menu, MenuItems, MenuItem ,MenuButton} from "@headlessui/vue";

export default {
    components: {
        Menu,
        MenuItems,
        MenuItem,
        MenuButton,
    },
    props: {
        menuItems: {
            type: Array,
            default: () => [],
        },
    },
    emits: ["close"],
};
</script>

<style scoped>
/* Add any specific styles if needed */
</style>
