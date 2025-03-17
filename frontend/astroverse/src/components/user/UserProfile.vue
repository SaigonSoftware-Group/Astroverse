<template>
    <div class="items-center flex overflow-hidden flex-wrap py-14 bg-white">
        <ProfileContent />
        <div class="w-full flex flex-col items-center justify-center">
            <nav class="flex flex-row mr-5 gap-16 max-md:mt-10 max-md:justify-center" aria-label="Page navigation">
                <button aria-label="Navigate up" class="flex flex-col items-center mr-6 transition-transform">
                    <hr v-if="status === 'profile'" class="border-2 border-blue-200 w-full" />
                    <div @click="switchStatus('profile')" class="flex hover:scale-110 gap-2 mt-2 items-center">
                        <img loading="lazy" src="../../assets/images/icons/user.png" alt="User icon" class="object-contain w-5 aspect-square" />
                        Cá nhân
                    </div>
                </button>
                <button aria-label="Navigate middle" class="flex flex-col items-center mr-6 transition-transform">
                    <hr v-if="status === 'stories'" class="border-2 border-blue-200 w-full" />
                    <div @click="switchStatus('stories')" class="flex hover:scale-110 gap-2 mt-2 items-center">
                        <img loading="lazy" src="../../assets/images/icons/book.png" alt="Book icon" class="object-contain w-5 aspect-square" />
                        Truyện
                    </div>
                </button>
                <button aria-label="Navigate down" class="flex flex-col items-center transition-transform">
                    <hr v-if="status === 'pics'" class="border-2 border-blue-200 w-full" />
                    <div @click="switchStatus('pics')" class="flex hover:scale-110 gap-2 mt-2 items-center">
                        <img loading="lazy" src="../../assets/images/icons/image-gallery.png" alt="Gallery icon" class="object-contain w-5 aspect-square" />
                        Ảnh
                    </div>
                </button>
            </nav>
        </div>

        <UserPosts />
    </div>
</template>

<script>
import ProfileContent from "./ProfileContent.vue";
import UserPosts from "./UserPosts.vue";

export default {
    name: "ProfilePage",
    data() {
        return {
            status: "profile", // Default active section
        };
    },
    components: {
        ProfileContent,
        UserPosts,
    },
    methods: {
        // Set the active section when a button is clicked
        switchStatus(section) {
            this.status = section;
        },
    },
};
</script>
