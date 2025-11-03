<template>
    <!-- Carousel container -->
    <div id="carousel" class="relative w-full overflow-hidden rounded-2xl shadow-md bg-white">
        <!-- Carousel images -->
        <div class="carousel-images flex transition-transform duration-700 ease-in-out"
            :style="{ transform: `translateX(-${currentIndex * 100}%)` }">
            <div v-for="(image, index) in images" :key="index" class="w-full flex-shrink-0">
                <img :src="image" class="w-full object-cover h-64 md:h-80 rounded-2xl" alt="Carousel Image" />
            </div>
        </div>

        <!-- Pagination dots -->
        <div class="absolute bottom-3 left-1/2 transform -translate-x-1/2 flex space-x-4">
            <button v-for="(image, index) in images" :key="index" @click="setCurrentIndex(index)"
                :aria-label="`Go to slide ${index + 1}${currentIndex === index ? ' (current slide)' : ''}`"
                class="w-3 h-3 rounded-full transition-all duration-300" :class="{
                    'bg-blue-600 scale-125 shadow-md': currentIndex === index,
                    'bg-gray-300': currentIndex !== index
                }"></button>
        </div>

        <!-- Prev button -->
        <button
            class="absolute top-1/2 left-3 transform -translate-y-1/2 bg-white/80 hover:bg-white text-gray-600 hover:text-blue-600 rounded-full p-2 shadow transition"
            @click="prevSlide"
            aria-label="Previous slide">
            <svg class="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7" />
            </svg>
        </button>

        <!-- Next button -->
        <button
            class="absolute top-1/2 right-3 transform -translate-y-1/2 bg-white/80 hover:bg-white text-gray-600 hover:text-blue-600 rounded-full p-2 shadow transition"
            @click="nextSlide"
            aria-label="Next slide">
            <svg class="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7" />
            </svg>
        </button>
    </div>

</template>

<script>
export default {

    name: "Carousel",
    props: {
    },
    data() {
        return {

            images: [
                "https://r4.wallpaperflare.com/wallpaper/1000/269/216/naruto-shippuuden-masashi-kishimoto-uzumaki-naruto-haruno-sakura-wallpaper-66cff36f670b3d59d36c1341853565ad.jpg",
                "https://r4.wallpaperflare.com/wallpaper/337/871/597/naruto-shippuuden-anime-uzumaki-naruto-uchiha-sasuke-wallpaper-db96bc1db3214f591524cb392d6c0c70.jpg",
                "https://r4.wallpaperflare.com/wallpaper/590/506/446/dragon-ball-son-goku-ultra-instict-multiple-display-wallpaper-e1b47abae09e9572a0f2c344deae50bd.jpg",
            ],

            currentIndex: 0,
        };
    },

    methods: {
        setCurrentIndex(index) {
            this.currentIndex = index;
        },
        nextSlide() {
            this.currentIndex = (this.currentIndex + 1) % this.images.length;
        },
        prevSlide() {
            this.currentIndex =
                (this.currentIndex - 1 + this.images.length) % this.images.length;
        },
    },

    mounted() {
        // Optional: Auto-slide every 5 seconds
        setInterval(() => {
            this.nextSlide();
        }, 5000);
    },
}


</script>