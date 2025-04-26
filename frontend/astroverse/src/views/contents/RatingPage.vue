<script>
import XStoryCard from "../../components/storycard/XStoryCard.vue";
import RatingCard from "../../components/storycard/RatingCard.vue";
import PagePagination from "../../components/PagePagination.vue";
import PaginationBeMixin from "../../mixins/PaginationBeMixin";
import Carousel from "../../components/Carousel.vue";
import SidebarLink from "../../components/SidebarLink.vue";
import TopSelection from "../../components/TopSelection.vue";

export default {
    mixins: [PaginationBeMixin],
    components: {
        XStoryCard,
        RatingCard,
        PagePagination,
        Carousel,
        SidebarLink,
        TopSelection
    },
    props: {
        rankingType: {
            type: String,
            required: true
        },
        isCrollToTop: {
            type: Boolean,
            default: true
        }
    },
    data() {
        return {
            imagesCarousel: [
                "https://r4.wallpaperflare.com/wallpaper/1000/269/216/naruto-shippuuden-masashi-kishimoto-uzumaki-naruto-haruno-sakura-wallpaper-66cff36f670b3d59d36c1341853565ad.jpg",
                "https://r4.wallpaperflare.com/wallpaper/337/871/597/naruto-shippuuden-anime-uzumaki-naruto-uchiha-sasuke-wallpaper-db96bc1db3214f591524cb392d6c0c70.jpg",
                "https://r4.wallpaperflare.com/wallpaper/590/506/446/dragon-ball-son-goku-ultra-instict-multiple-display-wallpaper-e1b47abae09e9572a0f2c344deae50bd.jpg",
            ],

            selectedType: this.rankingType,
            currentIndex: 0,
        };
    },

    computed: {
        selectedTopName() {
            console.log("rankingType is: ", this.rankingType);
            switch (this.selectedType) {
                case "topUpVotes":
                    return "ĐỀ CỬ";
                case "topViews":
                    return "LƯỢT ĐỌC";
                case "topLikes":
                    return "YÊU THÍCH";
                case "topFollows":
                    return "THEO DÕI";
            }
        },

        startIndex() {
            const currentPage = this.pagination.rankingNovels.currentPage;
            const numberOfItems = this.pagination.rankingNovels.numberOfItems;
            return (currentPage - 1) * numberOfItems;
        },

    },

    methods: {

        typeRankingNovels(type) {
            return this.$store.getters.getRanking(type);
        },


        setCurrentIndex(index) {
            this.currentIndex = index;
        },
        nextSlide() {
            this.currentIndex = (this.currentIndex + 1) % this.images.length;
        },
        prevSlide() {
            this.currentIndex = (this.currentIndex - 1 + this.images.length) % this.images.length;
        },
    },

    watch: {
        $route(to, from) {
            console.log("Route changed from: ", from.params.rankingType, "to: ", to.params.rankingType);
            this.selectedType = to.params.rankingType;
            this.fetchNovelByTop(this.selectedType);
        }
    },

    mounted() {
        console.log("Mounted with selectedType: ", this.selectedType);
        this.fetchNovelByTop(this.selectedType);
    },

};
</script>

<template>
    <div class="background-img text-gray-800 p-6 sm:p-10 min-h-screen">
        <!-- Carousel -->
        <div class="mt-16 sm:mt-20 sm:mx-12">
            <Carousel />
        </div>

        <!-- Main Content -->
        <div class="mt-10 sm:mx-12 flex flex-col lg:flex-row gap-6">

            <!-- Ranking Section -->
            <div class="w-full lg:w-9/12 bg-white border border-gray-300 rounded-2xl px-6 py-5 shadow-md">
                <h2 class="text-2xl font-bold mb-6 text-red-700 uppercase tracking-wide">Bảng Xếp Hạng "{{
                    selectedTopName }}"</h2>

                <div v-for="(novel, index) in pagination.rankingNovels.items" :key="novel.novelId" class="mb-4">
                    <RatingCard :novel="novel" :rank="startIndex + index + 1" />
                </div>

                <PagePagination :currentPage="pagination.rankingNovels.currentPage"
                    :totalPages="pagination.rankingNovels.totalPages" @previousPage="previousPage('rankingNovels')"
                    @nextPage="nextPage('rankingNovels')" @goToPage="goToPage('rankingNovels', $event) " />
            </div>

            <!-- Sidebar - Top Selection -->
            <TopSelection class="lg:w-3/12" />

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
</style>
