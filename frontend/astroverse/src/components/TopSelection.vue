<template>
    <!-- Top Selection -->
    <div class="h-min p-4 bg-white rounded-lg border border-gray-700">
        <!-- Top đề cử -->
        <router-link to="/ranking/topUpVotes" class="flex items-center mb-4 cursor-pointer"
            :class="{ 'red-custom': $route.path === '/ranking/topUpVotes' }">
            <!-- <div class="w-6 h-6 mr-3" :class="{ 'red-custom': $route.path === '/rating/de-cu', 'text-gray-500': $route.path !== '/rating/de-cu' }">
                        <i class="fas fa-thumbs-up"></i>
                    </div> -->

            <img src="../assets/images/ranking/recommend.png" alt="" class="w-8 h-8 mr-2" />

            <span class="font-medium">Top đề cử</span>
        </router-link>
        <hr class="border-gray-300" />

        <!-- Top lượt đọc -->
        <router-link to="/ranking/topViews" class="flex items-center my-4 cursor-pointer"
            :class="{ 'red-custom': $route.path === '/ranking/topViews' }">
            <!-- <div class="w-6 h-6 mr-3" :class="{ 'red-custom': $route.path === '/rating/luot-doc', 'text-gray-500': $route.path !== '/rating/luot-doc' }">
                        <i class="fas fa-eye"></i>
                    </div> -->
            <img src="../assets/images/ranking/top-view.png" alt="" class="w-8 h-8 mr-2" />

            <span class="font-medium">Top lượt đọc</span>
        </router-link>
        <hr class="border-gray-300" />

        <!-- Top lượt yêu thích -->
        <router-link to="/ranking/topLikes" class="flex items-center my-4 cursor-pointer"
            :class="{ 'red-custom': $route.path === '/ranking/topLikes' }">
            <!-- <div class="w-6 h-6 mr-3" :class="{ 'red-custom': $route.path === '/rating/yeu-thich', 'text-gray-500': $route.path !== '/rating/yeu-thich' }">
                        <i class="fas fa-heart"></i>
                    </div> -->
            <img src="../assets/images/ranking/top-like.png" alt="" class="w-8 h-8 mr-2" />

            <span class="font-medium">Top lượt yêu thích</span>
        </router-link>
        <hr class="border-gray-300" />

        <!-- Top theo dõi -->
        <router-link to="/ranking/topFollows" class="flex items-center mt-4 cursor-pointer"
            :class="{ 'red-custom': $route.path === '/ranking/topFollows' }">
            <!-- <div class="w-6 h-6 mr-3" :class="{ 'red-custom': $route.path === '/rating/theo-doi', 'text-gray-500': $route.path !== '/rating/theo-doi' }">
                        <i class="fas fa-users"></i>
                    </div> -->
            <img src="../assets/images/ranking/top-follow.png" alt="" class="w-8 h-8 mr-2" />

            <span class="font-medium">Top theo dõi</span>
        </router-link>
    </div>
</template>

<script>



</script>