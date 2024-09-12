<script>
// import { ref } from "vue";
import Navbar from "../components/Navbar.vue";
import LoginNavbar from "../components/authentication/LoginNavbar.vue";
import Footer from "../components/Footer.vue";
import LoginO2uthForm from "../components/authentication/LoginO2uthForm.vue";
import LoginNormalForm from "../components/authentication/LoginNormalForm.vue";
import ForgotPasswordForm from "../components/authentication/ForgotPasswordForm.vue";
import RegisterForm from "../components/authentication/RegisterForm.vue";
import EmailRegisterForm from "../components/authentication/EmailRegisterForm.vue";
export default {
    components: {
        Navbar,
        Footer,
        LoginNavbar,
        LoginO2uthForm,
        LoginNormalForm,
        ForgotPasswordForm,
        RegisterForm,
        EmailRegisterForm,
    },
    data() {
        return {
            currentForm: 'oauth',
            images: [
                "https://r4.wallpaperflare.com/wallpaper/1000/269/216/naruto-shippuuden-masashi-kishimoto-uzumaki-naruto-haruno-sakura-wallpaper-66cff36f670b3d59d36c1341853565ad.jpg",
                "https://r4.wallpaperflare.com/wallpaper/337/871/597/naruto-shippuuden-anime-uzumaki-naruto-uchiha-sasuke-wallpaper-db96bc1db3214f591524cb392d6c0c70.jpg",
                "https://r4.wallpaperflare.com/wallpaper/590/506/446/dragon-ball-son-goku-ultra-instict-multiple-display-wallpaper-e1b47abae09e9572a0f2c344deae50bd.jpg",
                // new URL("../assets/images/slide/demo1.jfif", import.meta.url).href,
                // new URL("../assets/images/slide/demo2.jfif", import.meta.url).href,
                // new URL("../assets/images/slide/demo3.jfif", import.meta.url).href,
            ],
            currentIndex: 0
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
            this.currentIndex = (this.currentIndex - 1 + this.images.length) % this.images.length;
        },
        

    },
    mounted() {
        setInterval(() => {
            this.nextSlide();
        }, 5000);
        this.currentForm = 'oauth';
    }

};
</script>
<template>
    <div class="loginpage min-h-screen flex flex-col">
        <!-- Navbar -->
        <LoginNavbar />

        <!-- Main Content, centered between Navbar and Footer -->
        <div class="flex-grow flex items-center justify-center w-11/12 mx-auto">
            <!-- Left Side Slideshow (3/5 of the 80%) -->
            <!-- Carousel -->
            <div class="w-4/6 mx-auto">
                <!-- Carousel container -->
                <div id="carousel" class="relative w-full overflow-hidden rounded-lg shadow-lg">
                    <!-- Carousel items -->
                    <div class="carousel-images flex transition-transform duration-700"
                        :style="{ transform: `translateX(-${currentIndex * 100}%)` }">
                        <div v-for="(image, index) in images" :key="index" class="w-full flex-shrink-0">
                            <img :src="image" class="w-full object-cover h-full" alt="Carousel Image" />
                        </div>
                    </div>

                    <!-- Pagination dots -->
                    <div class="absolute bottom-2 left-1/2 transform -translate-x-1/2 flex space-x-2">
                        <button v-for="(image, index) in images" :key="index" class="w-3 h-3 rounded-full bg-gray-300"
                            :class="{ 'bg-gray-600': currentIndex === index }" @click="setCurrentIndex(index)"></button>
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

            <!-- Right Side Forms -->
            <div>
                <!-- Listen for 'switch-form' event and switch current form accordingly -->
                <LoginO2uthForm v-if="currentForm === 'oauth'" @switch-form="currentForm = $event" />
                <LoginNormalForm v-else-if="currentForm === 'normal'" @switch-form="currentForm = $event" />
                <ForgotPasswordForm v-else-if="currentForm === 'forgotPassword'" @switch-form="currentForm = $event" />
                <RegisterForm v-else-if="currentForm === 'register'" @switch-form="currentForm = $event" />
                <EmailRegisterForm v-else-if="currentForm === 'emailRegister'" @switch-form="currentForm = $event" />
            </div>
        </div>

        <!-- Footer -->
        <Footer />
    </div>
</template>



<style scoped>
.mySlides {
    display: none;
}

.fade {
    animation: fadeEffect 1.5s ease-in-out;
}

@keyframes fadeEffect {
    from {
        opacity: 0.4;
    }

    to {
        opacity: 1;
    }
}

.prev,
.next {
    padding: 16px;
    font-size: 18px;
    color: white;
    background-color: rgba(0, 0, 0, 0.5);
    border-radius: 3px;
}

.prev:hover,
.next:hover {
    background-color: rgba(0, 0, 0, 0.8);
}

.loginpage {
    background-color: #ffffff;
}
</style>
