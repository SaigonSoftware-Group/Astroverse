<template>
    <div class="item-center flex overflow-hidden flex-wrap py-11 pl-10 bg-white max-md:pl-5">
        <ProfileContent />
        <UserPosts />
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
