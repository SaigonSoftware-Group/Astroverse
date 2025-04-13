<script>
import XStoryCard from "../../components/storycard/XStoryCard.vue";
import HistoryCard from "../../components/storycard/HistoryCard.vue";
import PagePagination from "../../components/PagePagination.vue";
import TopSelection from "../../components/TopSelection.vue";

export default {
    components: {
        XStoryCard,
        HistoryCard,
        PagePagination,
        TopSelection,
    },

    data() {
        return {

        };
    },

    computed: {

    },

    methods: {


    },
};
</script>

<template>
    <div class="background-img text-gray-800 p-2 sm:p-8 min-h-screen">
        <!-- Carousel -->
        <div class="w-full max-w-7xl mx-auto py-1 mt-20">

        </div>

        <!-- Header Section -->
        <div class="mt-2 flex flex-col lg:flex-row lg:mx-8 gap-4">
            <!-- History Section -->
            <div
                class="lg:w-9/12 h-full items-start px-2 sm:px-4 md:px-8 py-4 bg-white rounded-lg border-2 border-black">
                <div class="flex flex-col sm:flex-row items-center justify-between mb-4">
                    <div class="">
                        <h2 class="text-2xl font-bold text-red-700">
                            TRUYỆN BẠN ĐÃ ĐỌC {{ routeBasedTitle }}
                        </h2>
                    </div>
                    <!-- Bộ lọc -->
                    <div class="flex gap-2 max-sm:mt-2">
                        <!-- <span class="max-sm:hidden mt-1 font-semibold">Sắp xếp:</span> -->
                        <button
                            class="bg-yellow-400 hover:bg-yellow-500 text-black py-1 px-4 rounded shadow border border-black">
                            Gần đây nhất
                        </button>
                        <button
                            class="bg-yellow-400 hover:bg-yellow-500 text-black py-1 px-4 rounded shadow border border-black">
                            Đọc lâu nhất
                        </button>
                    </div>
                </div>

                <div class="grid container max-sm:grid-cols-2 gap-2">
                    <HistoryCard v-for="(novel, index) in novels" :key="novel.novelId" :novel="novel"
                        :rank="index + 1" />
                </div>
                <!-- <router-view :books="books" /> -->

                <PagePagination :currentPage="1" :totalPages="10" @previousPage="previousPage('recList')"
                    @nextPage="nextPage('recList')" />
            </div>

            <div class="max-sm:hidden lg:w-3/12">
                <!-- RecommendedStories -->
                <div class="mb-4 p-4 bg-white rounded-lg border border-gray-700">
                    <h2 class="text-xl font-fbold text-blue-600">
                        Truyện bạn có thể thích
                    </h2>

                    <hr class="border-t-2 border-gray-300 my-2" />

                    <div v-for="(story, index) in stories" :key="index" class="flex gap-3 py-2 border-b">
                        <img :src="story.image" :alt="story.title" loading="lazy"
                            class="object-contain shrink-0 aspect-[1.09] w-[47px]" />
                        <div class="self-start mt-2 text-lg overflow-hidden overflow-ellipsis whitespace-nowrap" :class="{
                            'flex-auto': story.longTitle,
                            'basis-auto': !story.longTitle,
                        }">
                            {{ story.title }}
                        </div>
                    </div>
                </div>

                <!-- Top Selection -->
                <TopSelection />
            </div>
        </div>
    </div>
</template>

<style scoped>
/* Custom styles for further customization if needed */
.color-custom {
    background-color: #f6b93b;
}

.color-custom:hover {
    background-color: rgb(238, 162, 54);
}

.background-img {
    background-image: url("../../assets/images/bg-1.png");
    background-size: cover;
    background-position: center;
}

@media screen and (min-width: 450px) and (max-width: 640px) {
    .container {
        display: grid;
        grid-template-columns: repeat(3, 1fr);
        gap: 1px;
    }
}
</style>
