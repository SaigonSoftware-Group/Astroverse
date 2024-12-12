<template>
    <div class="items-center flex overflow-hidden flex-wrap py-14 bg-white">
        <ProfileContent />
        <div class="w-full flex flex-col items-center justity-center">
            <nav class="flex flex-row mt-2 mr-5 gap-16 max-md:mt-10 max-md:justify-center" aria-label="Page navigation">
                <button aria-label="Navigate up" class="mr-6 hover:scale-110 transition-transform">
                    <img loading="lazy" src="../../assets/images/icons/user.png" alt="User icon" class="object-contain w-7 aspect-square" />
                    <hr class="h-px mt-2 border border-neutral-200 w-full" />
                </button>
                <button aria-label="Navigate middle" class="mr-6 hover:scale-110 transition-transform">
                    <img loading="lazy" src="../../assets/images/icons/book.png" alt="Book icon" class="object-contain w-7 aspect-square" />
                </button>
                <button aria-label="Navigate down" class="hover:scale-110 transition-transform">
                    <img loading="lazy" src="../../assets/images/icons/image-gallery.png" alt="Gallery icon" class="object-contain w-7 aspect-square" />
                </button>
            </nav>
        </div>

        <!-- <UserPosts /> -->
    </div>
</template>

<script>
import ProfileContent from "./ProfileContent.vue";
import UserPosts from "./UserPosts.vue";

export default {
    name: "ProfilePage",
    components: {
        ProfileContent,
        UserPosts,
    },
};
</script>
