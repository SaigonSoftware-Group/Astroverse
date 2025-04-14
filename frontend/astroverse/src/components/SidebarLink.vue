<template>
    <router-link :to="{ name: routeName, params: { rankingType: routeParam } }"
        class="flex items-center gap-3 py-2 px-3 rounded-lg hover:bg-blue-50 transition cursor-pointer mb-2"
        :class="{ 'bg-blue-100 text-blue-700 font-semibold': isActive }">
        <!-- Icon -->
        <i :class="[iconClass, 'text-lg w-5 text-blue-600']"></i>

        <!-- Label -->
        <span>{{ label }}</span>
    </router-link>
</template>

<script>
export default {
    props: {
        iconClass: String,
        label: String,
        routeName: String,
        routeParam: String,
        isActive: Boolean,
    },
};
</script>
