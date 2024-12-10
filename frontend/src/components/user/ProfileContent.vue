<template>
    <main class="mt-5 w-full max-md:max-w-full flex flex-col justify-center items-center">
        <div class="flex gap-5 max-md:flex-col">
            <ProfileMainContent />
            <ProfileSidebar />
            <div class="shrink-0 w-px border border-black border-solid self-end h-[450px]"></div>
            <nav class="flex flex-col mt-28 mr-5 max-md:hidden max-md:mt-10" aria-label="Page navigation">
                <button aria-label="Navigate up" class="mb-24">
                    <img loading="lazy" src="../../assets/images/icons/user.png" alt="" class="object-contain w-7 aspect-square" />
                </button>
                <button aria-label="Navigate middle" class="mb-24">
                    <img loading="lazy" src="../../assets/images/icons/book.png" alt="" class="object-contain w-7 aspect-square" />
                </button>
                <button aria-label="Navigate down">
                    <img loading="lazy" src="../../assets/images/icons/image-gallery.png" alt="" class="object-contain w-7 aspect-square" />
                </button>
            </nav>
        </div>
        
        <div class="mt-4 mr-10 w-96 border border-black"></div>
    </main>
</template>

<script>
import ProfileMainContent from "./ProfileMainContent.vue";
import ProfileSidebar from "./ProfileSidebar.vue";

export default {
    name: "ProfileContent",
    components: {
        ProfileMainContent,
        ProfileSidebar,
    },
};
</script>
