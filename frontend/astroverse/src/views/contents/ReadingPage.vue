<script>
import YStoryCard from "../../components/storycard/YStoryCard.vue";
import PagePagination from "../../components/PagePagination.vue";
export default {
    components: {
        YStoryCard,
        PagePagination,
    },
    props: ["bookId", "chapterId"],
    data() {
        return {
            bookTitle: "One Punch Man",
            chapterNumber: 1,
            chapterTitle: "Kẻ mà ai cũng biết là ai",
            chapterContent: `Mười vị yêu thần bắt đầu động thủ. Chỉ thấy yêu lực hùng hồn như sao trời vô tận bùng phát ra từ cơ thể họ. Ngay sau đó, bọn họ liền hiển hóa ra bản thể là mười con yêu thú có kích thước cực kỳ vĩ ngạn. Ngay cả con nhỏ nhất cũng phải có kích thước bằng cỡ một đại tinh hà.

Từ xa nhìn lại, mười yêu thần này trông còn to lớn hơn cả Cửu Thiên Thập Địa trong làn sương mù kia. Đặc biệt nhất, một trong số đó có một con thất trảo thần long, loại thể chất mà ở Thương Khung Nguyên Thủy hay cả Nghịch Thương Khung cũng chỉ có mình Đế Long là đạt được. Toàn thân thất trảo thần long rực sáng ánh bạc, mỗi cái vảy tựa như được đẽo gọt từ tinh tú, và đôi mắt của nó - hai hố sâu không đáy - dường như chất chứa cả dòng chảy thời gian, vượt qua mọi quy luật.

Có thể thấy rõ, trong những kỷ nguyên xa xưa về trước, có tồn tại những thứ mà kỷ nguyên cuối cùng này luôn tâm niệm rằng đó là “bất khả thi, không trùng lắp”. Nhưng sự tồn tại của mười yêu thần đã lật đổ mọi niềm tin đó. Chúng là chứng nhân của thời kỳ nguyên thủy, thời kỳ khi Thương Khung Nguyên Thủy chưa sụp đổ và khi các Đế Long vẫn còn cai trị vũ trụ.

Tại hoàng cung Nam Hoang, đại diện các tộc đàn đang đứng cùng Đường Nguyên, quan sát tình hình diễn ra bên ngoài tinh không thông qua một lăng kính. Lăng kính này, được biết đến như "Thiên Mục Kính," là bảo vật được truyền lại từ thời Đại Đế cuối cùng của Nam Hoang. Nó có khả năng quan sát bất kỳ biến động nào trong thiên địa, nhưng ngay lúc này, ánh sáng từ lăng kính cũng run rẩy như đang khiếp sợ trước uy lực của mười yêu thần.

"Bọn người kia không giống chung phe với Nghịch Thương Khung, mà thậm chí thân phận còn tôn quý hơn rất nhiều…" Đường Nguyên nói, giọng trầm ngâm. Ông nắm chặt tay, ánh mắt loé lên sự bất an mà suốt cả đời chưa từng có.

Lăng kính truyền đi hình ảnh một con thần hổ khổng lồ, mỗi bước đi của nó tạo thành những cơn sóng xung kích vô hình xé toạc không gian. "Mười yêu thần thì chín người khí tức có lẽ nằm ở ngưỡng Tổ Đế," Đường Nguyên tiếp tục, "còn một người bản thể thần hổ kia lại có tu vi còn cao hơn… Nếu mười kẻ này hiệp lực lại tấn công nhân giới, chắc chắn nhân giới sẽ tan vỡ."

Cả căn phòng lặng thinh. Những tộc trưởng và lãnh đạo của các thế lực đều cúi đầu, tránh ánh mắt nhau, bởi vì câu hỏi thực sự không phải là "chúng ta làm gì đây," mà là "chúng ta làm được gì?" Câu trả lời quá rõ ràng: không gì cả.

Thiên Huyễn thành, nơi được mệnh danh là trung tâm của trí tuệ nhân loại, lúc này cũng không yên ổn. Tam Sinh lão nhân - người đã từng vượt qua tám kỷ nguyên đại chiến - hiện đang đứng trên đỉnh Thần Phong Các. Ông nhìn về phía xa xăm, nơi ánh sáng từ mười yêu thần rực lên như ngọn đuốc phá tan bóng tối của không gian.

"Không thể để thế này được…" Tam Sinh lão nhân thì thầm, nhưng ánh mắt ông lại bất định. Ông nghiến răng ken két, hai nắm đấm siết chặt đến mức máu chảy ròng ròng. Ông biết rõ, không một ai, không một thế lực nào, kể cả Thiên Huyễn thành, có thể đối đầu trực tiếp với mười yêu thần. Nhưng ông cũng biết rằng, nếu nhân giới thất bại lần này, mọi thứ sẽ chấm dứt mãi mãi.

"Tam Sinh tiền bối," một giọng nói vang lên từ phía sau. Là Thiên Nguyệt, đệ tử duy nhất của ông, một thiếu nữ có đôi mắt sáng ngời như bầu trời sao. Cô nhìn ông, vẻ mặt nghiêm nghị nhưng không hề run sợ. "Nếu họ là những sinh vật bất khả chiến bại từ thời nguyên thủy, vậy chúng ta cũng phải sử dụng thứ sức mạnh mà thời đại này chưa từng có."

Tam Sinh lão nhân quay lại nhìn cô, ánh mắt phức tạp. "Ngươi không hiểu, Thiên Nguyệt. Đây không chỉ là sức mạnh. Đây là ý chí của cả một kỷ nguyên. Một kỷ nguyên đã mất, một kỷ nguyên không bao giờ nên quay lại."

"Nhưng," Thiên Nguyệt ngắt lời, "đôi khi, để tồn tại, ta phải hy sinh cả những gì đã mất."

Ở giữa bầu trời xa xôi, thất trảo thần long chầm chậm nâng cao đầu, mở miệng phát ra một tiếng rống vang vọng khắp Cửu Thiên Thập Địa. Tiếng rống của nó không chỉ mang theo sức mạnh hủy diệt, mà còn chứa đựng thông điệp. Thông điệp ấy vang lên trong tâm trí của tất cả những sinh vật đang sống:

"Thế giới này… thuộc về kỷ nguyên nguyên thủy. Những kẻ nhỏ bé, hãy chuẩn bị đón nhận sự kết thúc."

Khi những lời này vang lên, cả vũ trụ như đông cứng lại trong một khoảnh khắc. Sự im lặng này không phải là yên bình, mà là điềm báo của một cơn bão hủy diệt. Một cuộc chiến lớn hơn bất kỳ ai từng tưởng tượng đang chờ đợi ở phía trước.

`,
            books: [
                {
                    id: 1,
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
                    tags: ["Trinh thám", "Phiêu lưu"],
                    description: "Hành trình sinh tồn của một chiến binh kiên cường trong thế giới kiếm hiệp, nơi những âm mưu và hiểm họa luôn rình rập.",
                },
                {
                    id: 2,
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
                    rating: "5",
                    tags: ["Manhwa", "Học đường"],
                    description: "Câu chuyện về một người trẻ tuổi đầy tham vọng chinh phục ngai vàng trong thế giới chính trị phức tạp.",
                },
                {
                    id: 3,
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
                    rating: "5",
                    tags: ["Hành động", "Hài hước"],
                    description: "Một hành trình đầy kỳ thú trong thế giới ma thuật, nơi nhân vật chính khám phá sức mạnh phi thường của mình.",
                },
                {
                    id: 4,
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
                    rating: "5",
                    tags: ["Võ thuật", "Phiêu lưu"],
                    description: "Ngọn lửa thiêng sẽ dẫn dắt nhân vật chính vượt qua mọi thử thách và khám phá những bí mật cổ xưa.",
                },
                {
                    id: 5,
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
                    rating: "5",
                    tags: ["Drama", "Huyền bí"],
                    description: "Câu chuyện về một thợ săn tài ba đi tìm kiếm những sinh vật huyền thoại trong truyền thuyết.",
                },
                {
                    id: 6,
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
                    rating: "5",
                    tags: ["Tái sinh", "Vua chúa"],
                    description: "Một người hùng bí ẩn đứng lên từ bóng tối để bảo vệ thế giới khỏi những thế lực ác quỷ.",
                },
            ],
            comments: [
                { id: 1, user: "Người dùng 1", text: "Hay quá!" },
                { id: 2, user: "Người dùng 2", text: "Mong chương tiếp theo!" },
            ],
            newComment: "",
            previousChapterId: null,
            nextChapterId: 2,
        };
    },
    methods: {
        navigateToChapter(chapterId) {
            this.$router.push(`/book/${this.bookId}/reading/chapter/${chapterId}`);
        },
        addComment() {
            if (this.newComment.trim()) {
                this.comments.push({
                    id: this.comments.length + 1,
                    user: "Bạn",
                    text: this.newComment,
                });
                this.newComment = "";
            }
        },
    },
};
</script>

<template>
    <div class="reading-page pb-20">
        <!-- Header -->

        <img src="../../assets/images/bg-chapter6.jpg" alt="" class="w-full h-64 object-cover" />

        <div class="flex justify-center header mt-4 py-4 px-6">
            <div class="xl:w-4/12 text-center rounded-lg border-2 border-black p-5">
                <h2 class="text-gray-500 text-xl font-semibold">Tác giả: duynguyen382</h2>
                <h1 class="text-3xl font-bold">{{ bookTitle }}</h1>
                <p class="text-gray-700 text-xl mt-1">Chương {{ chapterNumber }}: {{ chapterTitle }}</p>
                <div class="flex gap-4 mt-3">
                    <button class="w-1/3 flex items-center border-2 border-black px-4 py-1 rounded"><i class="fas fa-cog mr-2"></i> CÀI ĐẶT</button>
                    <button class="w-1/3 flex items-center border-2 border-black px-4 py-1 rounded"><i class="fas fa-list mr-2"></i> MỤC LỤC</button>
                    <button class="w-1/3 flex items-center border-2 border-black px-4 py-1 rounded"><i class="fa-regular fa-bookmark mr-2"></i> LƯU</button>
                </div>
            </div>
        </div>

        <!-- Nội dung chương -->
        <div class="content p-6 md:mx-20 lg:mx-40 border-t-2">
            <p class="text-gray-800 leading-relaxed whitespace-pre-line text-xl">{{ chapterContent }}</p>
        </div>

        <!-- Điều hướng chương -->
        <div class="flex m-auto w-4/5 items-center justify-between border border-black rounded-lg p-4">
            <!-- Nút "Trước" -->
            <button class="flex items-center space-x-2 text-black hover:text-blue-600">
                <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor" class="w-6 h-6">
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
            <button class="flex items-center space-x-2 text-black hover:text-blue-600">
                <span class="font-semibold max-sm:hidden">CHƯƠNG SAU</span>
                <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor" class="w-6 h-6">
                    <path stroke-linecap="round" stroke-linejoin="round" d="M9 5l7 7-7 7" />
                </svg>
            </button>
        </div>

        <!-- Recent Update Story Card -->
        <section class="main-content p-10">
            <div class="px-5 pb-2">
                <h2 class="text-2xl mb-2 text-left font-semibold">Có thể bạn sẽ thích</h2>
                <div class="flex items-center">
                    <span class="text-red-600 font-bold">TẤT CẢ</span>
                    <hr class="flex-grow border-t border-gray-600 ml-4" />
                </div>
            </div>
            <!-- Card -->
            <div class="container mx-auto px-2">
                <!-- Grid layout cho các thẻ truyện -->
                <div class="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 xl:grid-cols-6 gap-4">
                    <!-- BookCard -->
                    <router-link v-for="book in books" :to="{ name: 'ReviewPage', params: { bookID: book.id } }" @click.native="storeBook(book)" class="block">
                        <YStoryCard :book="book" />
                    </router-link>
                </div>
            </div>

            <PagePagination :currentPage="1" :totalPages="2" />
        </section>

        <!-- Bình luận -->
        <div class="mx-2 lg:mx-40 mb">
            <!-- Khung nhập bình luận -->
            <hr class="mb-6" />

            <div class="relative flex items-center mb-6">
                <!-- Input -->
                <input type="text" placeholder="Hãy nêu ý kiến của bạn về truyện đi nào..." class="flex-grow border border-gray-300 rounded-lg py-4 px-4 pr-12 focus:outline-none h-20" />
                <!-- Icon -->
                <button class="absolute right-4 text-blue-500 hover:text-blue-600">
                    <i class="fas fa-paper-plane text-2xl"></i>
                </button>
            </div>

            <!-- Bộ lọc -->
            <div class="flex justify-end mb-4">
                <select class="border border-gray-300 rounded-md py-2 px-3 focus:outline-none focus:ring focus:ring-blue-200">
                    <option>Mới nhất</option>
                    <option>Cũ nhất</option>
                </select>
            </div>

            <!-- Danh sách bình luận -->
            <div class="space-y-4">
                <!-- Một bình luận -->
                <div class="">
                    <div class="bg-white border border-black rounded-lg p-4">
                        <div class="flex items-start">
                            <!-- Avatar -->
                            <img src="https://via.placeholder.com/50" alt="Avatar" class="w-12 h-12 rounded-full" />
                            <!-- Nội dung bình luận -->
                            <div class="ml-4 flex-grow">
                                <div class="flex justify-between items-center">
                                    <h3 class="font-semibold text-lg">Hoá Cảnh Đại Năng</h3>
                                    <button class="text-gray-500 hover:text-gray-700">
                                        <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 12h12M6 6h12M6 18h12" />
                                        </svg>
                                    </button>
                                </div>
                                <p class="text-gray-600 mt-1">Truyện dở lắm đừng bấm vào phí cả thời gian.</p>
                                <p class="text-gray-400 text-sm mt-2">Chương 1: Kẻ mà ai cũng biết là ai</p>
                                <!-- Hành động -->
                                <div class="flex items-center mt-3 text-gray-500 space-x-4">
                                    <div class="flex items-center space-x-1">
                                        <i class="fa-sharp fa-regular fa-thumbs-up"></i>
                                        <span>20</span>
                                    </div>
                                    <div class="flex items-center space-x-1">
                                        <i class="fa-duotone fa-regular fa-comments"></i>
                                        <span>10</span>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>

                    <div class="relative flex items-center ml-6 mt-3 mb-6">
                        <!-- Input -->
                        <input type="text" placeholder="Trả lời bình luận..." class="flex-grow border border-gray-300 rounded-lg p-4 focus:outline h-15" />
                        <!-- Icon -->
                        <button class="absolute right-4 text-blue-500 hover:text-blue-600">
                            <i class="fas fa-paper-plane text-2xl"></i>
                        </button>
                    </div>
                </div>

                <!-- Lặp lại bình luận -->
                <!-- Một bình luận -->
                <div class="">
                    <div class="bg-white border border-black rounded-lg p-4">
                        <div class="flex items-start">
                            <!-- Avatar -->
                            <img src="https://via.placeholder.com/50" alt="Avatar" class="w-12 h-12 rounded-full" />
                            <!-- Nội dung bình luận -->
                            <div class="ml-4 flex-grow">
                                <div class="flex justify-between items-center">
                                    <h3 class="font-semibold text-lg">Hoá Cảnh Đại Năng</h3>
                                    <button class="text-gray-500 hover:text-gray-700">
                                        <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 12h12M6 6h12M6 18h12" />
                                        </svg>
                                    </button>
                                </div>
                                <p class="text-gray-600 mt-1">Truyện dở lắm đừng bấm vào phí cả thời gian.</p>
                                <p class="text-gray-400 text-sm mt-2">Chương 1: Kẻ mà ai cũng biết là ai</p>
                                <!-- Hành động -->
                                <div class="flex items-center mt-3 text-gray-500 space-x-4">
                                    <div class="flex items-center space-x-1">
                                        <i class="fa-sharp fa-regular fa-thumbs-up"></i>
                                        <span>20</span>
                                    </div>
                                    <div class="flex items-center space-x-1">
                                        <i class="fa-duotone fa-regular fa-comments"></i>
                                        <span>10</span>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>

                    <div class="bg-white border border-black rounded-lg p-4 mt-3 ml-6">
                        <div class="flex items-start">
                            <!-- Avatar -->
                            <img src="https://via.placeholder.com/50" alt="Avatar" class="w-12 h-12 rounded-full" />
                            <!-- Nội dung bình luận -->
                            <div class="ml-4 flex-grow">
                                <div class="flex justify-between items-center">
                                    <h3 class="font-semibold text-lg">Hoá Cảnh Đại Năng</h3>
                                    <button class="text-gray-500 hover:text-gray-700">
                                        <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 12h12M6 6h12M6 18h12" />
                                        </svg>
                                    </button>
                                </div>
                                <p class="text-gray-600 mt-1">Truyện dở lắm đừng bấm vào phí cả thời gian.</p>
                                <p class="text-gray-400 text-sm mt-2">Chương 1: Kẻ mà ai cũng biết là ai</p>
                                <!-- Hành động -->
                                <div class="flex items-center mt-3 text-gray-500 space-x-4">
                                    <div class="flex items-center space-x-1">
                                        <i class="fa-sharp fa-regular fa-thumbs-up"></i>
                                        <span>20</span>
                                    </div>
                                    <div class="flex items-center space-x-1">
                                        <i class="fa-duotone fa-regular fa-comments"></i>
                                        <span>10</span>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>

                    <div class="relative flex items-center ml-6 mt-3">
                        <!-- Input -->
                        <input type="text" placeholder="Trả lời bình luận..." class="flex-grow border border-gray-300 rounded-lg p-4 focus:outline h-15" />
                        <!-- Icon -->
                        <button class="absolute right-4 text-blue-500 hover:text-blue-600">
                            <i class="fas fa-paper-plane text-2xl"></i>
                        </button>
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>
<style scoped>
.reading-page {
    background-color: #fff8f8;
}

.content {
    line-height: 1.8;
}

.suggestions img {
    transition: transform 0.2s ease;
}
.suggestions img:hover {
    transform: scale(1.05);
}

.comment-item {
    border-top: 1px solid #ddd;
    padding-top: 8px;
}
</style>
