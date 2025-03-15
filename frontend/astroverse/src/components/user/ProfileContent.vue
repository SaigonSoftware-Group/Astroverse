<template>
    <main class="mt-5 w-full max-md:max-w-full flex flex-col justify-center items-center">
        <div class="flex  justify-center item-center gap-5 max-md:flex-col">
            <ProfileMainContent />
            <ProfileSidebar />
        </div>
        
        <div class="mt-4 max-w-[1000px] w-full border border-blue-200"></div>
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
