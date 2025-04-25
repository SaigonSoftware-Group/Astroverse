<template>
    <div class="flex m-auto w-4/5 items-center justify-between border border-black rounded-lg p-4">
        <!-- Nút "Trước" -->
        <button :style="{ visibility: chapterNumber === 1 ? 'hidden' : 'visible' }"
            class="flex items-center space-x-2 text-black hover:text-blue-600" @click="
                scrollToTop(),
                $router.push({
                    name: 'ReadingPage',
                    params: {
                        novelTitle,
                        chapterNumber: chapterNumber - 1,
                        chapterId: previousChapterId,
                    },
                    query: {
                        authorName: authorName,
                    }
                })
                ">
            <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="2"
                stroke="currentColor" class="w-6 h-6">
                <path stroke-linecap="round" stroke-linejoin="round" d="M15 19l-7-7 7-7" />
            </svg>
            <span class="font-semibold max-sm:hidden">CHƯƠNG TRƯỚC</span>
        </button>

        <!-- Báo cáo -->
        <div class="flex flex-col items-center justify-center border-l border-r px-4 text-orange-500">
            <i class="fa-sharp fa-solid fa-flag text-3xl mb-2"></i>
            <p class="font-semibold max-lg:hidden">BÁO CÁO</p>
        </div>
        <!-- Yêu thích -->
        <div class="flex flex-col items-center justify-center border-l border-r px-4 text-red-600">
            <i class="fa-solid fa-heart text-3xl mb-2"></i>
            <span class="font-semibold max-lg:hidden">YÊU THÍCH</span>
        </div>
        <!-- Ủng hộ -->
        <div class="flex flex-col items-center justify-center border-l border-r px-4 text-amber-400">
            <i class="fa-sharp fa-solid fa-circle-dollar-to-slot text-3xl mb-2"></i>
            <span class="font-semibold max-lg:hidden">ỦNG HỘ</span>
        </div>

        <!-- Nút "Sau" -->
        <button :style="{
            visibility:
                chapterNumber === chaptersLength ? 'hidden' : 'visible',
        }" class="flex items-center space-x-2 text-black hover:text-blue-600" @click="
            scrollToTop(),
            $router.push({
                name: 'ReadingPage',
                params: {
                    novelTitle,
                    chapterNumber: chapterNumber + 1,
                    chapterId: nextChapterId,
                },
                query: {
                    authorName: authorName,
                }
            })
            ">
            <span class="font-semibold max-sm:hidden">CHƯƠNG SAU</span>
            <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="2"
                stroke="currentColor" class="w-6 h-6">
                <path stroke-linecap="round" stroke-linejoin="round" d="M9 5l7 7-7 7" />
            </svg>
        </button>
    </div>

</template>

<script>
export default {
    props: {
        novelTitle: {
            type: String,
            required: true,
        },
        chapterNumber: {
            type: Number,
            required: true,
        },
        chaptersLength: {
            type: Number,
            required: true,
        },
        previousChapterId: {
            type: String,
            // required: true,
        },
        nextChapterId: {
            type: String,
            // required: true,
        },
        authorName: {
            type: String,
            required: true,
            default: "duynguyen38"
        },
    },

    methods: {
        scrollToTop() {
            window.scrollTo({
                top: 0,
                // behavior: 'smooth', // Smooth scrolling
            });
        },
    }
}
</script>