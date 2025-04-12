<template>
    <div class="background-img text-gray-800 p-8 min-h-screen">
        <!-- Carousel -->
        <div class="w-full max-w-7xl mx-auto py-1 mt-20">
            <!-- Carousel container -->
            <div id="carousel" class="relative w-full overflow-hidden rounded-lg shadow-lg">
                <!-- Carousel items -->
                <div class="carousel-images flex transition-transform duration-700"
                    :style="{ transform: `translateX(-${currentIndex * 100}%)` }">
                    <div v-for="(image, index) in imagesCarousel" :key="index" class="w-full flex-shrink-0">
                        <img :src="image" class="w-full object-cover h-64 md:h-80" alt="Carousel Image" />
                    </div>
                </div>

                <!-- Pagination dots -->
                <div class="absolute bottom-2 left-1/2 transform -translate-x-1/2 flex space-x-2">
                    <button v-for="(image, index) in imagesCarousel" :key="index"
                        class="w-3 h-3 rounded-full bg-gray-300" :class="{ 'bg-gray-600': currentIndex === index }"
                        @click="setCurrentIndex(index)"></button>
                </div>

                <!-- Navigation controls -->
                <button class="absolute top-1/2 left-0 transform -translate-y-1/2 bg-gray-100 p-2 rounded-full"
                    @click="prevSlide">
                    <span class="sr-only">Previous</span>
                    <svg class="h-5 w-5 text-gray-800" fill="none" xmlns="http://www.w3.org/2000/svg"
                        viewBox="0 0 24 24" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7" />
                    </svg>
                </button>
                <button class="absolute top-1/2 right-0 transform -translate-y-1/2 bg-gray-100 p-2 rounded-full"
                    @click="nextSlide">
                    <span class="sr-only">Next</span>
                    <svg class="h-5 w-5 text-gray-800" fill="none" xmlns="http://www.w3.org/2000/svg"
                        viewBox="0 0 24 24" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7" />
                    </svg>
                </button>
            </div>
        </div>

        <!-- Header Section -->
        <div class="mt-10 mx-12 flex flex-row gap-4">
            <!-- Ranking Section -->
            <div class="w-9/12 h-full items-start px-8 py-4 bg-white rounded-lg border-2 border-black">
                <div class="">
                    <h2 class="text-2xl font-bold mb-4 red-custom">BẢNG XẾP HẠNG {{ selectedTopName }}</h2>
                </div>

                <div>
                    <div v-for="(novel, index) in rankingNovels" :key="novel.novelId">
                        <RatingCard :novel="novel" :rank="index + 1" />
                    </div>
                </div>

                <!-- <PagePagination :currentPage="1" :totalPages="10" @previousPage="previousPage('recList')"
                    @nextPage="nextPage('recList')" /> -->
            </div>

            <!-- Top Selection -->
            <div class="w-3/12 h-min bg-white rounded-lg p-4 border border-gray-700">

                <!-- Top đề cử -->
                <router-link :to="{ name: 'RatingPage', params: { rankingType: 'top-recommended' } }"
                    class="flex items-center mb-4 cursor-pointer"
                    :class="{ 'red-custom': $route.path === '/ranking/top-recommended' }">

                    <img src="../../assets/images/ranking/recommend.png" alt="" class="w-8 h-8 mr-2" />

                    <span class="font-medium">Top đề cử</span>
                </router-link>

                <hr class="border-gray-300" />

                <!-- Top lượt đọc -->
                <router-link :to="{ name: 'RatingPage', params: { rankingType: 'top-views' } }"
                    class="flex items-center my-4 cursor-pointer"
                    :class="{ 'red-custom': $route.path === '/ranking/top-views' }">

                    <img src="../../assets/images/ranking/top-view.png" alt="" class="w-8 h-8 mr-2" />

                    <span class="font-medium">Top lượt đọc</span>
                </router-link>
                <hr class="border-gray-300" />

                <!-- Top lượt yêu thích -->
                <router-link :to="{ name: 'RatingPage', params: { rankingType: 'top-likes' } }"
                    class="flex items-center my-4 cursor-pointer"
                    :class="{ 'red-custom': $route.path === '/ranking/top-likes' }">

                    <img src="../../assets/images/ranking/top-like.png" alt="" class="w-8 h-8 mr-2" />

                    <span class="font-medium">Top lượt yêu thích</span>
                </router-link>
                <hr class="border-gray-300" />

                <!-- Top theo dõi -->
                <router-link :to="{ name: 'RatingPage', params: { rankingType: 'top-follows' } }"
                    class="flex items-center mt-4 cursor-pointer"
                    :class="{ 'red-custom': $route.path === '/ranking/top-follows' }">

                    <img src="../../assets/images/ranking/top-follow.png" alt="" class="w-8 h-8 mr-2" />

                    <span class="font-medium">Top theo dõi</span>
                </router-link>
            </div>
        </div>
    </div>
</template>

<script>
import XStoryCard from "../../components/storycard/XStoryCard.vue";
import RatingCard from "../../components/storycard/RatingCard.vue";
import PagePagination from "../../components/PagePagination.vue";

export default {
    components: {
        XStoryCard,
        RatingCard,
        PagePagination,
    },
    props: {
        rankingType: {
            type: String,
            required: true
        }
    },
    data() {
        return {
            imagesCarousel: [
                "https://r4.wallpaperflare.com/wallpaper/1000/269/216/naruto-shippuuden-masashi-kishimoto-uzumaki-naruto-haruno-sakura-wallpaper-66cff36f670b3d59d36c1341853565ad.jpg",
                "https://r4.wallpaperflare.com/wallpaper/337/871/597/naruto-shippuuden-anime-uzumaki-naruto-uchiha-sasuke-wallpaper-db96bc1db3214f591524cb392d6c0c70.jpg",
                "https://r4.wallpaperflare.com/wallpaper/590/506/446/dragon-ball-son-goku-ultra-instict-multiple-display-wallpaper-e1b47abae09e9572a0f2c344deae50bd.jpg",
            ],

            rankingNovels: [],
            selectedType: this.rankingType,
            currentIndex: 0,
        };
    },

    computed: {
        selectedTopName() {
            console.log("rankingType is: ", this.rankingType);
            switch (this.selectedType) {
                case "top-recommended":
                    return "ĐỀ CỬ";
                case "top-views":
                    return "LƯỢT ĐỌC";
                case "top-likes":
                    return "YÊU THÍCH";
                case "top-follows":
                    return "THEO DÕI";
            }
        },



    },

    methods: {

        typeRankingNovels(type) {
            return this.$store.getters.getRanking(type);
        },

        filterNovels() {
            switch (this.selectedType) {
                case "top-recommends":
                    this.rankingNovels = this.typeRankingNovels("recommends");
                    break;
                case "top-views":
                    this.rankingNovels = this.typeRankingNovels("views");
                    break;
                case "top-likes":
                    this.rankingNovels = this.typeRankingNovels("likes");
                    break;
                case "top-follows":
                    this.rankingNovels = this.typeRankingNovels("follows");
                    break;
            }

            console.log("Novels is: ", this.rankingNovels);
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
            this.filterNovels();
        }
    },

    mounted() {
        this.filterNovels();
    },

};
</script>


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
