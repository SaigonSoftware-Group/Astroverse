<<<<<<< HEAD:frontend/astroverse/src/components/user/old/BookShelf.vue
<template>
    <div class="flex flex-col justify-center items-center w-full mt-4 mb-4">
        <!-- Bookshelf Container -->
        <div class="w-3/4 p-4">
            <!-- Bookshelf Header -->
            <div class="flex items-center justify-between mb-4">
                <h2 class="text-xl font-bold">Danh Sách Đọc</h2>
                <!-- Trigger button for modal -->
                <button @click="showModal = true" class="bg-blue-500 text-white px-4 py-2 rounded-lg flex items-center hover:bg-blue-700">Danh Sách Đọc Mới +</button>
            </div>
            <!-- New Bookshelf Modal -->
            <transition name="modal-fade">
                <div v-if="showModal" ref="addNewBookshelf" @click="closeModal" class="fixed inset-0 z-50 flex items-center justify-center bg-black bg-opacity-50">
                    <div @click.stop class="relative p-4 w-full max-w-md max-h-full">
                        <!-- Modal content -->
                        <div class="relative bg-white rounded-lg shadow">
                            <!-- Modal header -->
                            <div class="flex items-center justify-between p-4 md:p-5 border-b rounded-t">
                                <h3 class="text-xl font-semibold text-gray-900">Tạo một danh sách đọc mới</h3>
                                <button
                                    @click="showModal = false"
                                    type="button"
                                    class="text-gray-400 bg-transparent hover:bg-gray-200 hover:text-gray-900 rounded-lg text-sm w-8 h-8 ms-auto inline-flex justify-center items-center"
                                >
                                    <svg class="w-3 h-3" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 14 14">
                                        <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M1 1l6 6m0 0l6 6M7 7l6-6M7 7l-6 6" />
                                    </svg>
                                </button>
                            </div>

                            <!-- Modal body -->
                            <div class="p-4 md:p-5">
                                <form class="space-y-4" action="#">
                                    <div>
                                        <label for="bookshelf-name" class="block mb-2 text-sm font-medium text-gray-900">Tên Danh Sách Đọc</label>
                                        <input
                                            type="text"
                                            id="bookshelf-name"
                                            class="bg-gray-50 border border-gray-300 text-gray-900 text-sm rounded-lg focus:ring-blue-500 focus:border-blue-500 block w-full p-2.5"
                                            placeholder="vd: Truyện yêu thích của tôi"
                                            required
                                        />
                                    </div>

                                    <button
                                        type="submit"
                                        class="w-full text-white bg-blue-500 hover:bg-blue-700 focus:ring-4 focus:outline-none focus:ring-blue-300 font-medium rounded-lg text-sm px-5 py-2.5 text-center"
                                    >
                                        Tạo Danh Sách
                                    </button>
                                </form>
                            </div>
                        </div>
                    </div>
                </div>
            </transition>

            <!-- Loved Books Section (Draggable) -->
            <div class="bg-white shadow rounded-lg mb-6" draggable="true" @dragstart="dragStart($event, 'lovedBooks')" @dragover.prevent @drop="drop($event)">
                <!-- Toggle visibility by clicking the title -->
                <h3 @click="toggleLovedBooks" class="text-lg font-bold p-4 cursor-pointer flex items-center justify-between">
                    <!-- Icon before the title -->
                    <div>
                        <i class="fas fa-bars mr-4 ml-2"></i>
                        Truyện yêu thích
                    </div>
                    <span :class="showLovedBooks ? 'rotate-180' : 'rotate-0'" class="transition-transform duration-300">
                        {{ showLovedBooks ? "-" : "+" }}
                    </span>
                </h3>

                <!-- Books are shown or hidden based on showLovedBooks -->
                <div ref="lovedBooks" class="overflow-hidden" :style="lovedBooksStyles">
                    <div class="grid grid-cols-1 md:grid-cols-2 gap-4 p-4">
                        <XStoryCard v-for="(book, index) in lovedBooks" :key="index" :book="book" />
                    </div>
                </div>
            </div>

            <!-- Published Books Section (Draggable) -->
            <div class="bg-white shadow rounded-lg mb-6" draggable="true" @dragstart="dragStart($event, 'publishedBooks')" @dragover.prevent @drop="drop($event)">
                <!-- Toggle visibility by clicking the title -->
                <h3 @click="togglePublishedBooks" class="text-lg font-bold p-4 cursor-pointer flex items-center justify-between">
                    <!-- Icon before the title -->
                    <div>
                        <i class="fas fa-bars mr-4 ml-2"></i>
                        Truyện sáng tác của tôi
                    </div>
                    <span :class="showPublishedBooks ? 'rotate-180' : 'rotate-0'" class="transition-transform duration-300">
                        {{ showPublishedBooks ? "-" : "+" }}
                    </span>
                </h3>

                <!-- Books are shown or hidden based on showPublishedBooks -->
                <div ref="publishedBooks" class="overflow-hidden" :style="publishedBooksStyles">
                    <div class="grid grid-cols-1 md:grid-cols-2 gap-4 p-4">
                        <XStoryCard v-for="(book, index) in publishedBooks" :key="index" :book="book" />
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<script>
import PagePagination from '../../PagePagination.vue';
import XStoryCard from "../../storycard/XStoryCard.vue";
export default {
    components: {
        XStoryCard,
        PagePagination,
    },
    data() {
        return {
            showModal: false,
            showLovedBooks: false,
            showPublishedBooks: false,
            draggedItem: null,
            lovedBooksStyles: {
                maxHeight: "0px",
                transition: "max-height 0.5s ease",
            },
            publishedBooksStyles: {
                maxHeight: "0px",
                transition: "max-height 0.5s ease",
            },
            lovedBooks: [
                {
                    id: 1,
                    avatar: new URL("../../../assets//images/bookImages/avatar1.jfif", import.meta.url).href,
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
                    id: 2,
                    avatar: new URL("../../../assets//images/bookImages/avatar2.jfif", import.meta.url).href,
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
                    id: 3,
                    avatar: new URL("../../../assets//images/bookImages/avatar3.jfif", import.meta.url).href,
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
                    id: 4,
                    avatar: new URL("../../../assets//images/bookImages/avatar4.jfif", import.meta.url).href,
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
                    id: 5,
                    avatar: new URL("../../../assets//images/bookImages/avatar5.jfif", import.meta.url).href,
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
                    id: 6,
                    avatar: new URL("../../../assets//images/bookImages/avatar6.jfif", import.meta.url).href,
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
                    id: 1,
                    avatar: new URL("../../../assets//images/bookImages/avatar1.jfif", import.meta.url).href,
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
                    id: 2,
                    avatar: new URL("../../../assets//images/bookImages/avatar2.jfif", import.meta.url).href,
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
                    id: 3,
                    avatar: new URL("../../../assets//images/bookImages/avatar3.jfif", import.meta.url).href,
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
                    id: 3,
                    avatar: new URL("../../../assets//images/bookImages/avatar4.jfif", import.meta.url).href,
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
                    id: 4,
                    avatar: new URL("../../../assets//images/bookImages/avatar5.jfif", import.meta.url).href,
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
                    id: 5,
                    avatar: new URL("../../../assets//images/bookImages/avatar6.jfif", import.meta.url).href,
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
    methods: {
        closeModal(event) {
            // Check if the clicked element is the background (outer div)
            if (event.target === this.$refs.addNewBookshelf) {
                this.showModal = false;
            }
        },
        toggleLovedBooks() {
            this.showLovedBooks = !this.showLovedBooks;
            const lovedBooksHeight = this.$refs.lovedBooks.scrollHeight + "px";
            this.lovedBooksStyles.maxHeight = this.showLovedBooks ? lovedBooksHeight : "0px";
        },
        togglePublishedBooks() {
            this.showPublishedBooks = !this.showPublishedBooks;
            const publishedBooksHeight = this.$refs.publishedBooks.scrollHeight + "px";
            this.publishedBooksStyles.maxHeight = this.showPublishedBooks ? publishedBooksHeight : "0px";
        },
        dragStart(event, section) {
            this.draggedItem = section;
            event.dataTransfer.effectAllowed = "move";
        },
        drop(event) {
            event.preventDefault();

            const draggedElement = this.$refs[this.draggedItem].parentNode;
            const targetElement = event.target.closest('[draggable="true"]');

            if (draggedElement !== targetElement) {
                // Get the container (w-3/4)
                const container = this.$el.querySelector(".w-3/4");

                // Reorder the DOM elements
                container.insertBefore(draggedElement, targetElement.nextSibling);
            }

            this.draggedItem = null;
        },
    },
};
</script>

<style scoped>
.modal-fade-enter-active,
.modal-fade-leave-active {
    @apply transition-opacity duration-150 ease-out transform;
}

.modal-fade-enter-from,
.modal-fade-leave-to {
    @apply opacity-0 scale-100;
}

.cursor-pointer {
    cursor: pointer;
}

.transition-transform {
    transition: transform 0.3s;
}

.rotate-0 {
    transform: rotate(0deg);
}

.rotate-180 {
    transform: rotate(180deg);
}
</style>
=======
<template>
    <div class="flex flex-col justify-center items-center w-full mt-4 mb-4">
        <!-- Bookshelf Container -->
        <div class="w-3/4 p-4">
            <!-- Bookshelf Header -->
            <div class="flex items-center justify-between mb-4">
                <h2 class="text-xl font-bold">Danh Sách Đọc</h2>
                <!-- Trigger button for modal -->
                <button @click="showModal = true" class="bg-blue-500 text-white px-4 py-2 rounded-lg flex items-center hover:bg-blue-700">Danh Sách Đọc Mới +</button>
            </div>
            <!-- New Bookshelf Modal -->
            <transition name="modal-fade">
                <div v-if="showModal" ref="addNewBookshelf" @click="closeModal" class="fixed inset-0 z-50 flex items-center justify-center bg-black bg-opacity-50">
                    <div @click.stop class="relative p-4 w-full max-w-md max-h-full">
                        <!-- Modal content -->
                        <div class="relative bg-white rounded-lg shadow">
                            <!-- Modal header -->
                            <div class="flex items-center justify-between p-4 md:p-5 border-b rounded-t">
                                <h3 class="text-xl font-semibold text-gray-900">Tạo một danh sách đọc mới</h3>
                                <button
                                    @click="showModal = false"
                                    type="button"
                                    class="text-gray-400 bg-transparent hover:bg-gray-200 hover:text-gray-900 rounded-lg text-sm w-8 h-8 ms-auto inline-flex justify-center items-center"
                                >
                                    <svg class="w-3 h-3" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 14 14">
                                        <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M1 1l6 6m0 0l6 6M7 7l6-6M7 7l-6 6" />
                                    </svg>
                                </button>
                            </div>

                            <!-- Modal body -->
                            <div class="p-4 md:p-5">
                                <form class="space-y-4" action="#">
                                    <div>
                                        <label for="bookshelf-name" class="block mb-2 text-sm font-medium text-gray-900">Tên Danh Sách Đọc</label>
                                        <input
                                            type="text"
                                            id="bookshelf-name"
                                            class="bg-gray-50 border border-gray-300 text-gray-900 text-sm rounded-lg focus:ring-blue-500 focus:border-blue-500 block w-full p-2.5"
                                            placeholder="vd: Truyện yêu thích của tôi"
                                            required
                                        />
                                    </div>

                                    <button
                                        type="submit"
                                        class="w-full text-white bg-blue-500 hover:bg-blue-700 focus:ring-4 focus:outline-none focus:ring-blue-300 font-medium rounded-lg text-sm px-5 py-2.5 text-center"
                                    >
                                        Tạo Danh Sách
                                    </button>
                                </form>
                            </div>
                        </div>
                    </div>
                </div>
            </transition>

            <!-- Loved Books Section (Draggable) -->
            <div class="bg-white shadow rounded-lg mb-6" draggable="true" @dragstart="dragStart($event, 'lovedBooks')" @dragover.prevent @drop="drop($event)">
                <!-- Toggle visibility by clicking the title -->
                <h3 @click="toggleLovedBooks" class="text-lg font-bold p-4 cursor-pointer flex items-center justify-between">
                    <!-- Icon before the title -->
                    <div>
                        <i class="fas fa-bars mr-4 ml-2"></i>
                        Truyện yêu thích
                    </div>
                    <span :class="showLovedBooks ? 'rotate-180' : 'rotate-0'" class="transition-transform duration-300">
                        {{ showLovedBooks ? "-" : "+" }}
                    </span>
                </h3>

                <!-- Books are shown or hidden based on showLovedBooks -->
                <div ref="lovedBooks" class="overflow-hidden" :style="lovedBooksStyles">
                    <div class="grid grid-cols-1 md:grid-cols-2 gap-4 p-4">
                        <XStoryCard v-for="(book, index) in lovedBooks" :key="index" :book="book" />
                    </div>
                </div>
            </div>

            <!-- Published Books Section (Draggable) -->
            <div class="bg-white shadow rounded-lg mb-6" draggable="true" @dragstart="dragStart($event, 'publishedBooks')" @dragover.prevent @drop="drop($event)">
                <!-- Toggle visibility by clicking the title -->
                <h3 @click="togglePublishedBooks" class="text-lg font-bold p-4 cursor-pointer flex items-center justify-between">
                    <!-- Icon before the title -->
                    <div>
                        <i class="fas fa-bars mr-4 ml-2"></i>
                        Truyện sáng tác của tôi
                    </div>
                    <span :class="showPublishedBooks ? 'rotate-180' : 'rotate-0'" class="transition-transform duration-300">
                        {{ showPublishedBooks ? "-" : "+" }}
                    </span>
                </h3>

                <!-- Books are shown or hidden based on showPublishedBooks -->
                <div ref="publishedBooks" class="overflow-hidden" :style="publishedBooksStyles">
                    <div class="grid grid-cols-1 md:grid-cols-2 gap-4 p-4">
                        <XStoryCard v-for="(book, index) in publishedBooks" :key="index" :book="book" />
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<script>
import PagePagination from '../PagePagination.vue';
import XStoryCard from "../storycard/XStoryCard.vue";
export default {
    components: {
        XStoryCard,
        PagePagination,
    },
    data() {
        return {
            showModal: false,
            showLovedBooks: false,
            showPublishedBooks: false,
            draggedItem: null,
            lovedBooksStyles: {
                maxHeight: "0px",
                transition: "max-height 0.5s ease",
            },
            publishedBooksStyles: {
                maxHeight: "0px",
                transition: "max-height 0.5s ease",
            },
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
    methods: {
        closeModal(event) {
            // Check if the clicked element is the background (outer div)
            if (event.target === this.$refs.addNewBookshelf) {
                this.showModal = false;
            }
        },
        toggleLovedBooks() {
            this.showLovedBooks = !this.showLovedBooks;
            const lovedBooksHeight = this.$refs.lovedBooks.scrollHeight + "px";
            this.lovedBooksStyles.maxHeight = this.showLovedBooks ? lovedBooksHeight : "0px";
        },
        togglePublishedBooks() {
            this.showPublishedBooks = !this.showPublishedBooks;
            const publishedBooksHeight = this.$refs.publishedBooks.scrollHeight + "px";
            this.publishedBooksStyles.maxHeight = this.showPublishedBooks ? publishedBooksHeight : "0px";
        },
        dragStart(event, section) {
            this.draggedItem = section;
            event.dataTransfer.effectAllowed = "move";
        },
        drop(event) {
            event.preventDefault();

            const draggedElement = this.$refs[this.draggedItem].parentNode;
            const targetElement = event.target.closest('[draggable="true"]');

            if (draggedElement !== targetElement) {
                // Get the container (w-3/4)
                const container = this.$el.querySelector(".w-3/4");

                // Reorder the DOM elements
                container.insertBefore(draggedElement, targetElement.nextSibling);
            }

            this.draggedItem = null;
        },
    },
};
</script>

<style scoped>
.modal-fade-enter-active,
.modal-fade-leave-active {
    @apply transition-opacity duration-150 ease-out transform;
}

.modal-fade-enter-from,
.modal-fade-leave-to {
    @apply opacity-0 scale-100;
}

.cursor-pointer {
    cursor: pointer;
}

.transition-transform {
    transition: transform 0.3s;
}

.rotate-0 {
    transform: rotate(0deg);
}

.rotate-180 {
    transform: rotate(180deg);
}
</style>
>>>>>>> 710e538 ((add): add artifact function in profile page):frontend/src/components/user/BookShelf.vue
