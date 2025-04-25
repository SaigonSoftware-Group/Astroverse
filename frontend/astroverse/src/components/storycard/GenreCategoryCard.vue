<template>
    <div
        @click="this.$router.push('/genre/' + genre.slug)"
        class="flex flex-col items-start gap-2 p-5 rounded-xl border shadow-sm hover:shadow-md hover:-translate-y-1 transition duration-200 bg-white cursor-pointer">
        <!-- Icon + Title -->
        <div class="flex items-center gap-2">
            <i :class="[genre.icon, genre.color, 'text-2xl']"></i>
            <h3 class="text-lg font-bold text-gray-800">{{ genre.name }}</h3>
        </div>

        <!-- Description -->
        <p class="text-sm text-gray-600">
            {{ genre.description }}
        </p>

        <!-- Total Novels -->
        <span class="text-sm text-gray-500">{{ genre.count }} truyện</span>
    </div>
</template>

<script>
import ImageFallbackMixin from '../../mixins/ImageFallbackMixin';

export default {
    name: "GenreCategoryCard",
    mixins: [ImageFallbackMixin],
    props: {
        genre: {
            type: Object,
            required: true,
        },
    },
};
</script>
