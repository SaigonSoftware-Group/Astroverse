<template>
    <div class="p-6">
        <!-- Bookshelf Container -->
        <div class="bg-gray-50 p-6 rounded-lg shadow-lg">
            <!-- Shelf 1: Your Loved Books -->
            <!-- List các thẻ truyện -->
            <section class="main-content py-10">
                <div class="px-5 pb-2">
                    <h2 class="text-2xl mb-2 text-left font-semibold">Tủ truyện của bạn</h2>
                    <div class="flex items-center">
                        <span class="text-red-600 font-bold">TẤT CẢ</span>
                        <hr class="flex-grow border-t border-gray-600 ml-4" />
                    </div>
                </div>
                <div class="container mx-auto px-4">
                    <!-- Grid layout cho các thẻ truyện -->
                    <div class="grid grid-cols-1 md:grid-cols-6 gap-8">
                        <!-- BookCard -->
                        <story-card v-for="book in lovedBooks" :key="book.id" :book="book" />
                    </div>
                </div>

                <PagePagination />
            </section>

            <!-- Shelf 2: Your Published Books -->
            <section class="main-content py-10">
                <div class="px-5 pb-2">
                    <h2 class="text-2xl mb-2 text-left font-semibold">Truyện bạn sáng tác</h2>
                    <div class="flex items-center">
                        <span class="text-red-600 font-bold">TẤT CẢ</span>
                        <hr class="flex-grow border-t border-gray-600 ml-4" />
                    </div>
                </div>
                <div class="container mx-auto px-4">
                    <!-- Grid layout cho các thẻ truyện -->
                    <div class="grid grid-cols-1 md:grid-cols-6 gap-8">
                        <!-- BookCard -->
                        <story-card v-for="book in publishedBooks" :key="book.id" :book="book" />
                    </div>
                </div>

                <PagePagination />
            </section>
        </div>
    </div>
</template>

<script>
import StoryCard from "../StoryCard.vue";
import PagePagination from "../PagePagination.vue";

export default {
    components: {
        StoryCard,
        PagePagination,
    },
    data() {
        return {
            // Example data for loved and published books
            lovedBooks: [
                {
                    avatar: new URL("../../assets/images/bookImages/avatar1.jfif", import.meta.url).href,
                    title: "Kẻ Sống Sót Vua Kiếm",
                    views: "292,168",
                    votes: "1,733",
                    latestChapter: {
                        number: "122",
                        time: "39 phút trước",
                    },
                    secondLatestChapter: {
                        number: "121",
                        time: "3 giờ trước",
                    },
                    rating: "5",
                    description: "(Nano Machine) Tân binh mới trong làng truyện tranh Võ hiệp Hàn Quốc...",
                },
                {
                    avatar: new URL("../../assets/images/bookImages/avatar2.jfif", import.meta.url).href,
                    title: "Đường Tới Vương Vị",
                    views: "100,200",
                    votes: "900",
                    latestChapter: {
                        number: "80",
                        time: "1 giờ trước",
                    },
                    secondLatestChapter: {
                        number: "79",
                        time: "5 giờ trước",
                    },
                    description: "(Nano Machine) Tân binh mới trong làng truyện tranh Võ hiệp Hàn Quốc...",
                    rating: "5",
                },

                {
                    avatar: new URL("../../assets/images/bookImages/avatar3.jfif", import.meta.url).href,
                    title: "Thế Giới Ma Thuật",
                    views: "450,300",
                    votes: "2,250",
                    latestChapter: {
                        number: "150",
                        time: "30 phút trước",
                    },
                    secondLatestChapter: {
                        number: "149",
                        time: "2 giờ trước",
                    },
                    description: "(Nano Machine) Tân binh mới trong làng truyện tranh Võ hiệp Hàn Quốc...",
                    rating: "5",
                },
                {
                    avatar: new URL("../../assets/images/bookImages/avatar4.jfif", import.meta.url).href,
                    title: "Lửa Thiêng Trời Cao",
                    views: "315,999",
                    votes: "1,500",
                    latestChapter: {
                        number: "200",
                        time: "10 phút trước",
                    },
                    secondLatestChapter: {
                        number: "199",
                        time: "1 giờ trước",
                    },
                    description: "(Nano Machine) Tân binh mới trong làng truyện tranh Võ hiệp Hàn Quốc...",
                    rating: "5",
                },
                {
                    avatar: new URL("../../assets/images/bookImages/avatar5.jfif", import.meta.url).href,
                    title: "Thợ Săn Huyền Thoại",
                    views: "220,110",
                    votes: "1,030",
                    latestChapter: {
                        number: "98",
                        time: "50 phút trước",
                    },
                    secondLatestChapter: {
                        number: "97",
                        time: "4 giờ trước",
                    },
                    description: "(Nano Machine) Tân binh mới trong làng truyện tranh Võ hiệp Hàn Quốc...",
                    rating: "5",
                },
                {
                    avatar: new URL("../../assets/images/bookImages/avatar6.jfif", import.meta.url).href,
                    title: "Người Hùng Bóng Tối",
                    views: "180,450",
                    votes: "870",
                    latestChapter: {
                        number: "75",
                        time: "15 phút trước",
                    },
                    secondLatestChapter: {
                        number: "74",
                        time: "3 giờ trước",
                    },
                    description: "(Nano Machine) Tân binh mới trong làng truyện tranh Võ hiệp Hàn Quốc...",
                    rating: "5",
                },
            ],
            publishedBooks: [
                {
                    avatar: new URL("../../assets/images/bookImages/avatar1.jfif", import.meta.url).href,
                    title: "Kẻ Sống Sót Vua Kiếm",
                    views: "292,168",
                    votes: "1,733",
                    latestChapter: {
                        number: "122",
                        time: "39 phút trước",
                    },
                    secondLatestChapter: {
                        number: "121",
                        time: "3 giờ trước",
                    },
                    rating: "5",
                    description: "(Nano Machine) Tân binh mới trong làng truyện tranh Võ hiệp Hàn Quốc...",
                },
                {
                    avatar: new URL("../../assets/images/bookImages/avatar2.jfif", import.meta.url).href,
                    title: "Đường Tới Vương Vị",
                    views: "100,200",
                    votes: "900",
                    latestChapter: {
                        number: "80",
                        time: "1 giờ trước",
                    },
                    secondLatestChapter: {
                        number: "79",
                        time: "5 giờ trước",
                    },
                    description: "(Nano Machine) Tân binh mới trong làng truyện tranh Võ hiệp Hàn Quốc...",
                    rating: "5",
                },

                {
                    avatar: new URL("../../assets/images/bookImages/avatar3.jfif", import.meta.url).href,
                    title: "Thế Giới Ma Thuật",
                    views: "450,300",
                    votes: "2,250",
                    latestChapter: {
                        number: "150",
                        time: "30 phút trước",
                    },
                    secondLatestChapter: {
                        number: "149",
                        time: "2 giờ trước",
                    },
                    description: "(Nano Machine) Tân binh mới trong làng truyện tranh Võ hiệp Hàn Quốc...",
                    rating: "5",
                },
                {
                    avatar: new URL("../../assets/images/bookImages/avatar4.jfif", import.meta.url).href,
                    title: "Lửa Thiêng Trời Cao",
                    views: "315,999",
                    votes: "1,500",
                    latestChapter: {
                        number: "200",
                        time: "10 phút trước",
                    },
                    secondLatestChapter: {
                        number: "199",
                        time: "1 giờ trước",
                    },
                    description: "(Nano Machine) Tân binh mới trong làng truyện tranh Võ hiệp Hàn Quốc...",
                    rating: "5",
                },
                {
                    avatar: new URL("../../assets/images/bookImages/avatar5.jfif", import.meta.url).href,
                    title: "Thợ Săn Huyền Thoại",
                    views: "220,110",
                    votes: "1,030",
                    latestChapter: {
                        number: "98",
                        time: "50 phút trước",
                    },
                    secondLatestChapter: {
                        number: "97",
                        time: "4 giờ trước",
                    },
                    description: "(Nano Machine) Tân binh mới trong làng truyện tranh Võ hiệp Hàn Quốc...",
                    rating: "5",
                },
                {
                    avatar: new URL("../../assets/images/bookImages/avatar6.jfif", import.meta.url).href,
                    title: "Người Hùng Bóng Tối",
                    views: "180,450",
                    votes: "870",
                    latestChapter: {
                        number: "75",
                        time: "15 phút trước",
                    },
                    secondLatestChapter: {
                        number: "74",
                        time: "3 giờ trước",
                    },
                    description: "(Nano Machine) Tân binh mới trong làng truyện tranh Võ hiệp Hàn Quốc...",
                    rating: "5",
                },
            ],
        };
    },
};
</script>

<style scoped>
/* Tailwind handles most of the styling */
</style>
