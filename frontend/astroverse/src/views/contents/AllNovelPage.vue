<script>
import XStoryCard from "../../components/storycard/XStoryCard.vue";
import GenreCard from "../../components/storycard/GenreCard.vue";
import GenreCategoryCard from "../../components/storycard/GenreCategoryCard.vue";
import PagePagination from "../../components/PagePagination.vue";
import GenreMixin from "../../mixins/GenreMixin";
// import NovelMixin from "../../mixins/NovelMixin";
import PaginationBeMixin from "../../mixins/PaginationBeMixin";

export default {
    mixins: [GenreMixin, PaginationBeMixin],
    props: {
        type: {
            type: String,
            required: true,
        },
    },

    components: {
        XStoryCard,
        GenreCard,
        GenreCategoryCard,
        PagePagination,
    },

    data() {
        return {
            genres: [
                {
                    name: "Hành Động",
                    slug: "hanh-dong",
                    description: "Những câu chuyện đầy kịch tính với các pha hành động gay cấn",
                    count: 120,
                    icon: "fa-solid fa-skull-crossbones",
                    color: "text-orange-500",
                },
                {
                    name: "Tình Cảm",
                    slug: "tinh-cam",
                    description: "Những câu chuyện lãng mạn và đầy cảm xúc về tình yêu",
                    count: 145,
                    icon: "fa-solid fa-heart",
                    color: "text-pink-500",
                },
                {
                    name: "Huyền Huyễn",
                    slug: "huyen-huyen",
                    description: "Thế giới kỳ ảo với phép thuật và sinh vật huyền bí",
                    count: 98,
                    icon: "fa-solid fa-wand-magic-sparkles",
                    color: "text-purple-500",
                },
                {
                    name: "Trinh Thám",
                    slug: "trinh-tham",
                    description: "Những vụ án bí ẩn cần được phá giải",
                    count: 76,
                    icon: "fa-solid fa-glasses",
                    color: "text-blue-600",
                },
                {
                    name: "Khoa Học Viễn Tưởng",
                    slug: "khoa-hoc-vien-tuong",
                    description: "Khám phá tương lai và công nghệ vượt thời đại",
                    count: 63,
                    icon: "fa-solid fa-file-alt",
                    color: "text-cyan-600",
                },
                {
                    name: "Kinh Dị",
                    slug: "kinh-di",
                    description: "Những câu chuyện rùng rợn làm lạnh gáy người đọc",
                    count: 52,
                    icon: "fa-solid fa-book-open",
                    color: "text-red-500",
                },
                {
                    name: "Lịch Sử",
                    slug: "lich-su",
                    description: "Hồi ức về quá khứ và những sự kiện lịch sử quan trọng",
                    count: 84,
                    icon: "fa-solid fa-book",
                    color: "text-orange-600",
                },
                {
                    name: "Phiêu Lưu",
                    slug: "phieu-luu",
                    description: "Những cuộc phiêu lưu mạo hiểm đầy thử thách",
                    count: 93,
                    icon: "fa-solid fa-bookmark",
                    color: "text-green-500",
                },
            ],
            currentIndex: 0,
        };
    },

    computed: {
        getTypeName() {
            switch (this.type) {
                case "recentAllList":
                    return "Cập nhật gần đây";
                case "recommendAllList":
                    return "Truyện đề cử";
            }
        },
        getDescription() {
            switch (this.type) {
                case "recentAllList":
                    return "Danh sách truyện vừa được cập nhật gần đây nhất, bao gồm các chương mới nhất từ những bộ truyện đang được nhiều độc giả theo dõi. Cập nhật liên tục để bạn không bỏ lỡ bất kỳ diễn biến hấp dẫn nào.";
                case "recommendAllList":
                    return "Tuyển chọn những bộ truyện nổi bật được đề cử bởi hệ thống hoặc cộng đồng người dùng, dựa trên độ yêu thích, chất lượng nội dung và đánh giá tích cực. Đừng bỏ qua những cái tên đáng đọc nhất!";
                default:
                    return "";
            }
        }

    },

    methods: {
    },

    watch: {

    },

    async mounted() {
        if (this.type === "recentAllList") {
            this.fetchNovelsPaginated('recentAllList');
        } else if (this.type === "recommendAllList") {
            this.fetchNovelsPaginated('recommendAllList');
        }
    },
};
</script>

<template>
    <div class="mt-20 background-img text-gray-800 p-2 sm:p-8 min-h-screen">

        <div class="lg:mx-8 py-6">
            <!-- Tiêu đề -->
            <h1 class="text-3xl font-bold text-blue-600">
                Tất cả truyện: {{ getTypeName }}
            </h1>

            <!-- Mô tả -->
            <div class="mt-4 bg-blue-50 text-gray-700 p-4 text-xl rounded-lg shadow-sm">
                <p>
                    {{ getDescription }}
                </p>
            </div>
        </div>

        <!-- Header Section -->
        <div class="mt-2 flex flex-col lg:flex-row lg:mx-8 gap-4">
            <!-- History Section -->
            <div class="lg:w-9/12 h-full items-start px-2 sm:px-4 py-4 bg-white rounded-lg border-2 border-black">

                <div class="grid grid-cols-1 sm:grid-cols-3 xl:grid-cols-4 gap-2">
                    <GenreCard v-for="novel in pagination[type].items" :key="novel.id" :novel="novel" />
                </div>
                <!-- <router-view :books="books" /> -->

                <PagePagination :currentPage="pagination[type].currentPage"
                    :totalPages="pagination[type].totalPages" 
                    @previousPage="previousPage(type)"
                    @nextPage="nextPage(type)"
                    @goToPage="goToPage(type, $event)" />
            </div>

            <div class="max-sm:hidden lg:w-3/12">
                <div class="">
                    <div class="grid grid-cols-1 gap-3">
                        <GenreCategoryCard v-for="genre in genres" :key="genre.name" :genre="genre" />
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<style scoped>
/* Custom styles for further customization if needed */
.color-custom {
    background-color: #f6b93b;
}

.color-custom:hover {
    background-color: rgb(238, 162, 54);
}

.red-custom {
    color: #c66264;
}

.background-img {
    background-image: url("../../assets/images/bg-1.png");
    background-size: cover;
    background-position: center;
}

@media screen and (min-width: 450px) and (max-width: 640px) {
    .container {
        display: grid;
        grid-template-columns: repeat(3, 1fr);
        gap: 1px;
    }
}
</style>
