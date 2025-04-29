<script>
import XStoryCard from "../../components/storycard/XStoryCard.vue";
import GenreCard from "../../components/storycard/GenreCard.vue";
import GenreCategoryCard from "../../components/storycard/GenreCategoryCard.vue";
import PagePagination from "../../components/PagePagination.vue";
import GenreMixin from "../../mixins/GenreMixin";
// import NovelMixin from "../../mixins/NovelMixin";
import PaginationBeMixin from "../../mixins/PaginationBeMixin";
import ScrollSmooth from "../../mixins/Behavior/ScrollSmooth";

export default {
    mixins: [GenreMixin, PaginationBeMixin, ScrollSmooth],
    props: {
        keyword: {
            type: String,
            required: true,
        },
        isCrollToTop: {
            type: Boolean,
            default: true
        }
    },

    components: {
        XStoryCard,
        GenreCard,
        GenreCategoryCard,
        PagePagination,
    },

    data() {
        return {
            genres: [
                {
                    name: "Hành Động",
                    slug: "hanh-dong",
                    description: "Những câu chuyện đầy kịch tính với các pha hành động gay cấn",
                    count: 120,
                    icon: "fa-solid fa-skull-crossbones",
                    color: "text-orange-500",
                    path: "/genre/hanh-dong",
                },
                {
                    name: "Tình Cảm",
                    description: "Những câu chuyện lãng mạn và đầy cảm xúc về tình yêu",
                    count: 145,
                    icon: "fa-solid fa-heart",
                    color: "text-pink-500",
                },
                {
                    name: "Huyền Huyễn",
                    description: "Thế giới kỳ ảo với phép thuật và sinh vật huyền bí",
                    count: 98,
                    icon: "fa-solid fa-wand-magic-sparkles",
                    color: "text-purple-500",
                },
                {
                    name: "Trinh Thám",
                    description: "Những vụ án bí ẩn cần được phá giải",
                    count: 76,
                    icon: "fa-solid fa-glasses",
                    color: "text-blue-600",
                },
                {
                    name: "Khoa Học Viễn Tưởng",
                    description: "Khám phá tương lai và công nghệ vượt thời đại",
                    count: 63,
                    icon: "fa-solid fa-file-alt",
                    color: "text-cyan-600",
                },
                {
                    name: "Kinh Dị",
                    description: "Những câu chuyện rùng rợn làm lạnh gáy người đọc",
                    count: 52,
                    icon: "fa-solid fa-book-open",
                    color: "text-red-500",
                },
                {
                    name: "Lịch Sử",
                    description: "Hồi ức về quá khứ và những sự kiện lịch sử quan trọng",
                    count: 84,
                    icon: "fa-solid fa-book",
                    color: "text-orange-600",
                },
                {
                    name: "Phiêu Lưu",
                    description: "Những cuộc phiêu lưu mạo hiểm đầy thử thách",
                    count: 93,
                    icon: "fa-solid fa-bookmark",
                    color: "text-green-500",
                },
            ],
            currentIndex: 0,
        };
    },

    computed: {
    },

    methods: {

        updateNumberOfList() {
            console.log("updateRecentList called", window.innerWidth);
            if (window.innerWidth < 1280) {
                this.pagination.searchNovels.numberOfItems = 12;
            } else {
                this.pagination.searchNovels.numberOfItems = 15;
            }
            this.fetchNovelsByKeyWord(this.keyword);
        },

    },

    watch: {
        '$route.params.keyword': {
            immediate: true,
            handler(newKeyword) {
                this.pagination.searchNovels.currentPage = 1; // Reset current page to 1 when keyword changes
                this.fetchNovelsByKeyWord(newKeyword);
            }
        }

    },

    mounted() {
        console.log("Mounted SearchPage with keyword:", this.keyword);
        this.fetchNovelsByKeyWord(this.keyword);


        // update items per page based on screen size
        this.updateNumberOfList();
        window.addEventListener("resize", this.updateNumberOfList);
    },
    beforeDestroy() {
        window.removeEventListener("resize", this.updateNumberOfList);
    },
};
</script>

<template>
    <div class="mt-20 background-img text-gray-800 p-2 sm:p-8 min-h-screen">

        <div class="lg:mx-8 py-6">
            <!-- Tiêu đề -->
            <h1 class="text-3xl font-bold text-blue-600">
                Từ khoá: "{{ keyword }}"
            </h1>
        </div>

        <!-- Header Section -->
        <div class="mt-2 flex flex-col lg:flex-row lg:mx-8 gap-4">
            <!-- History Section -->
            <div class="w-full h-full items-start px-2 sm:px-4 py-4 bg-white rounded-lg border-2 border-black">

                <div v-if="pagination['searchNovels'].items.length !== 0"
                    class="grid grid-cols-2 sm:grid-cols-4 xl:grid-cols-5 gap-2">
                    <GenreCard v-for="novel in pagination['searchNovels'].items" :key="novel.id" :novel="novel" />
                </div>

                <div v-else class="flex justify-center items-center h-full text-gray-500">
                    <p class="text-lg">Không có kết quả nào cho từ khoá "{{ keyword }}"</p>
                </div>
                <!-- <router-view :books="books" /> -->

                <PagePagination :currentPage="pagination['searchNovels'].currentPage"
                    :totalPages="pagination['searchNovels'].totalPages" @previousPage="previousPage('searchNovels')"
                    @nextPage="nextPage('searchNovels')" @goToPage="goToPage('searchNovels', $event)" />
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

.red-custom {
    color: #c66264;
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
