<script>
import { reactive } from 'vue';
import { useRouter } from 'vue-router';
import { Card, CardContent } from '../../components/ui/card';
import { Button } from '../../components/ui/button';
import { Input } from '../../components/ui/input';
import { Label } from '../../components/ui/label';
import { Textarea } from '../../components/ui/textarea';
import { ArrowLeft, Save } from 'lucide-vue-next';
import { deleteGenreById, updateGenreById } from '../../services/contentService';
import { useToast } from '../../components/ui/toast/use-toast';
import {
    AlertDialog,
    AlertDialogAction,
    AlertDialogCancel,
    AlertDialogContent,
    AlertDialogDescription,
    AlertDialogFooter,
    AlertDialogHeader,
    AlertDialogTitle,
} from '../../components/ui/alert';
import AccountMixin from '../../mixins/UserAccount/AccountMixin';
import GenreMixin from '../../mixins/GenreMixin';
import NovelMixin from '../../mixins/NovelMixin';
export default {
    mixins: [AccountMixin, NovelMixin, GenreMixin],
    props: {
        novelId: {
            type: String,
            required: true,
        },
    },
    components: {
        Card,
        CardContent,
        Button,
        Input,
        Label,
        Textarea,
        ArrowLeft,
        Save,
        AlertDialog,
        AlertDialogAction,
        AlertDialogCancel,
        AlertDialogContent,
        AlertDialogDescription,
        AlertDialogFooter,
        AlertDialogHeader,
        AlertDialogTitle,
    },
    data() {
        return {
            formData: reactive({
                coverArt: null,
                title: '',
                altTitle: '',
                description: '',
                source: '',
                wordCount: 0,
                chapterCount: 0,
                genreList: [],
                tagList: [],
                language: 'Vietnamese',
                status: '',
                targetAudience: '',
                publisher: '',
                coverArt: '',
                publicationDate: '',
                authorId: '',
            }),

            novel: [],
            genres: [],

            // Modal & input genre
            showAddGenreModal: false,
            showEditGenreModal: false,
            openDeleteGenreDialog: false,

            newGenre: {
                name: '',
                description: '',
            },

            router: useRouter(),
            toast: useToast().toast,


        };
    },
    methods: {

        async fetchNovel() {
            this.novel = await this.fetchNovelById(this.novelId);

            this.formData = {
                ...this.formData,
                coverArt: this.novel.coverArt,
                title: this.novel.title,
                altTitle: this.novel.altTitle,
                description: this.novel.description,
                source: this.novel.source,
                wordCount: this.novel.wordCount,
                chapterCount: this.novel.chapterCount,
                genreList: this.novel.genreList,
                tagList: this.novel.tagList,
                status: this.novel.status,
                targetAudience: this.novel.targetAudience,
                authorId: this.novel.authorId,
                publisher: this.novel.publisher,
                publicationDate: this.novel.publicationDate
                    ? this.novel.publicationDate.split('T')[0]
                    : '',
            };

            console.log("current data is: ", this.formData);
        },



        // UPLOAD IMAGE FUNCTION
        async handleFileUpload(event) {
            const file = event.target.files[0];
            if (!file) return;
            const formData = new FormData();
            formData.append('file', file);
            try {
                const response = await this.uploadImage(formData);
                this.formData.coverArt = response;
                this.toast({
                    title: 'Thành công',
                    description: 'Ảnh bìa đã được tải lên thành công.',
                });
            } catch (error) {
                console.error('Error uploading file:', error);
                this.toast({
                    title: 'Lỗi',
                    description: 'Không thể tải lên ảnh bìa. Vui lòng thử lại sau.',
                    variant: 'destructive',
                });
            }
        },


        // CREATE NEW GENRE FUNCTION
        async submitNewGenre() {
            if (this.newGenre.name.trim() === '') {
                this.toast({
                    title: 'Lỗi',
                    description: 'Vui lòng nhập tên thể loại mới',
                    variant: 'destructive',
                });
                return;
            }
            try {
                const genreData = {
                    name: this.newGenre.name,
                    description: this.newGenre.description,
                };
                const response = await this.createNewGenre(genreData);
                if (response.status === 201) {
                    this.allGenres.push(response.data);
                    this.toast({
                        title: 'Thành công',
                        description: 'Thể loại đã được thêm thành công',
                    });
                    // Fetch all genres again to update the list
                    await this.fetchAllGenres();
                } else {
                    this.toast({
                        title: 'Lỗi',
                        description: 'Không thể thêm thể loại. Vui lòng thử lại sau.',
                        variant: 'destructive',
                    });
                }
                // Reset
                this.newGenre.name = '';
                this.newGenre.description = '';
                this.showAddGenreModal = false;
            } catch (error) {
                console.error('Error adding new genre:', error);
                this.toast({
                    title: 'Lỗi',
                    description: 'Không thể thêm thể loại. Vui lòng thử lại sau.',
                    variant: 'destructive',
                });
            }
        },

        // EDIT GENRE FUNCTION
        async confirmEditGenre(genre) {
            console.log('Editing genre:', genre);
            const genreData = {
                name: genre.name,
                description: genre.description,
                isActive: genre.active,
            }
            try {
                await updateGenreById(genre.genreId, genreData);
                this.toast({
                    title: 'Thành công',
                    description: `Đã cập nhật thể loại "${genre.name}"`,
                });
            } catch (error) {
                console.error('Error updating genre:', error);
                this.toast({
                    title: 'Lỗi',
                    description: 'Không thể cập nhật thể loại. Vui lòng thử lại sau.',
                    variant: 'destructive',
                });
            }
        },
        cancelEdit() {
            this.editingGenreId = null;
            this.editedGenreName = '';
        },

        // DELETE GENRE FUNCTION
        confirmDeleteGenre(genre) {
            this.genreToDelete = genre;
            this.openDeleteGenreDialog = true;
        },
        async deleteGenre() {
            try {
                await deleteGenreById(this.genreToDelete.genreId);
                this.toast({
                    title: 'Thành công',
                    description: `Đã xóa thể loại "${this.genreToDelete.name}"`,
                });
                // Fetch all genres again to update the list
                await this.fetchAllGenres();
            } catch (error) {
                console.error('Error deleting genre:', error);
                this.toast({
                    title: 'Lỗi',
                    description: 'Không thể xóa thể loại. Vui lòng thử lại sau.',
                    variant: 'destructive',
                });
            }
        },

        // EDIT NOVEL FORM FUNCTION
        async handleSubmit(event) {
            event.preventDefault();
            // Basic validation
            if (!this.formData.title || !this.formData.description || !this.formData.authorId) {
                this.toast({
                    title: 'Lỗi',
                    description: 'Vui lòng điền đầy đủ thông tin bắt buộc',
                    variant: 'destructive',
                });
                return;
            }
            try {
                console.log('Form data before submission edit:', this.formData);
                const response = await this.editNovel(this.novelId, this.formData);
                if (response.status === 200) {
                    this.toast({
                        title: 'Thành công',
                        description: 'Truyện đã được chỉnh sửa thành công',
                    });

                    this.$router.push(`/admin/StoriesManagement/${this.novelId}`);
                }   
            } catch (error) {
                this.toast({
                    title: 'Lỗi',
                    description: 'Không thể chỉnh sửa truyện. Vui lòng thử lại sau.',
                    variant: 'destructive',
                });
            }
        },


        handleInputChange(event) {
            const target = event.target;
            this.formData[target.name] = target.value;
        },
        handleNumberInputChange(event) {
            const target = event.target;
            this.formData[target.name] = parseInt(target.value, 10) || 0;
        },
    },

    async mounted() {
        this.fetchNovel();
        this.fetchAllGenres(); 
    },
};
</script>

<template>
    <div class="space-y-6 animate-fadeIn">
        <div class="flex items-center gap-4">
            <Button variant="outline" size="icon" @click="router.push(`/admin/StoriesManagement/${novelId}`)">
                <ArrowLeft :size="16" />
            </Button>
            <div>
                <h1 class="text-3xl font-bold tracking-tight">Chỉnh sửa truyện</h1>
                <p class="text-muted-foreground">Quản lý truyện</p>
            </div>
        </div>

        <Card>
            <CardContent class="p-6">
                <form @submit="handleSubmit" class="space-y-6">
                    <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                        <div class="space-y-4">


                            <div>
                                <Label for="novelId">ID truyện</Label>
                                <Input id="novelId" type="text" v-model="this.novelId" disabled />
                            </div>

                            <div>
                                <Label for="coverArt">Ảnh bìa</Label>
                                <Input id="coverArt" type="file" @change="handleFileUpload" accept="image/*" />
                                <div v-if="formData.coverArt" class="mt-2">
                                    <img :src="formData.coverArt" alt="Ảnh bìa"
                                        class="w-32 h-32 object-cover rounded-md" />
                                </div>
                            </div>

                            <div>
                                <Label for="title">Tiêu đề</Label>
                                <Input id="title" name="title" placeholder="Nhập tiêu đề truyện"
                                    v-model="formData.title" @input="handleInputChange" required />
                            </div>

                            <div>
                                <Label for="altTitle">Tiêu đề thay thế</Label>
                                <Input id="altTitle" name="altTitle" placeholder="Nhập tiêu đề thay thế"
                                    v-model="formData.altTitle" @input="handleInputChange" />
                            </div>

                            <div>
                                <Label for="description">Mô tả</Label>
                                <Textarea id="description" name="description"
                                    placeholder="Nhập mô tả chi tiết về truyện" v-model="formData.description"
                                    @input="handleInputChange" rows="5" required />
                            </div>

                            <!-- <div>
                <Label for="wordCount">Số từ</Label>
                <Input id="wordCount" name="wordCount" type="number" placeholder="Nhập số từ"
                  v-model="formData.wordCount" @input="handleNumberInputChange" />
              </div> -->

                        </div>

                        <div class="space-y-4">

                            <!-- <div>
                <Label for="language">Ngôn ngữ</Label>
                <Input id="language" name="language" placeholder="Nhập ngôn ngữ" v-model="formData.language"
                  @input="handleInputChange" />
              </div> -->

                            <div>
                                <Label for="status">Trạng thái</Label>
                                <select id="status" name="status" v-model="formData.status" @change="handleInputChange"
                                    class="border border-gray-300 rounded-md p-2 w-full focus:outline-none focus:ring focus:ring-blue-400">
                                    <option disabled value="">-- Chọn trạng thái --</option>
                                    <option value="ongoing">Đang tiến hành</option>
                                    <option value="completed">Hoàn thành</option>
                                    <option value="hidden">Ẩn truyện</option>
                                </select>
                            </div>


                            <div>
                                <Label for="targetAudience">Đối tượng</Label>
                                <select id="targetAudience" name="targetAudience" v-model="formData.targetAudience"
                                    @change="handleInputChange"
                                    class="border border-gray-300 rounded-md p-2 w-full focus:outline-none focus:ring focus:ring-blue-400">
                                    <option disabled value="">-- Chọn đối tượng --</option>
                                    <option value="18+">18+</option>
                                    <option value="16+">16+</option>
                                    <option value="all">Mọi lứa tuổi</option>
                                </select>
                            </div>

                            <div>
                                <Label for="publisher">Nhà xuất bản</Label>
                                <Input id="publisher" name="publisher" placeholder="Nhập nhà xuất bản"
                                    v-model="formData.publisher" @input="handleInputChange" />
                            </div>

                            <div>
                                <Label for="publicationDate">Ngày xuất bản</Label>
                                <Input id="publicationDate" name="publicationDate" type="date"
                                    v-model="formData.publicationDate" @input="handleInputChange" />
                            </div>

                            <div>
                                <Label for="authorId">ID Tác giả</Label>
                                <Input id="authorId" name="authorId" placeholder="Nhập ID tác giả"
                                    v-model="formData.authorId" @input="handleInputChange" required />
                            </div>

                            <div>
                                <Label for="chapterCount">Số chương</Label>
                                <Input id="chapterCount" name="chapterCount" type="number" placeholder="Nhập số chương"
                                    v-model="formData.chapterCount" @input="handleNumberInputChange" />
                            </div>

                            <div>
                                <Label for="source">Nguồn</Label>
                                <Input id="source" name="source" placeholder="Nhập nguồn truyện"
                                    v-model="formData.source" @input="handleInputChange" />
                            </div>
                        </div>
                    </div>

                    <div class="">
                        <!-- Thể loại -->
                        <div class="mb-6">
                            <Label>Thể loại</Label>

                            <!-- Danh sách checkbox chọn thể loại -->
                            <div class="grid grid-cols-4 gap-2 mt-2">
                                <label v-for="genre in allGenres" :key="genre.genreId" class="flex items-center gap-2">
                                    <input type="checkbox" :value="genre.genreId" v-model="formData.genreList"
                                        class="accent-blue-600 w-4 h-4" />
                                    <span class="text-sm">{{ genre.name }}</span>
                                </label>
                            </div>

                            <!-- Nút Thêm và Chỉnh sửa -->
                            <div class="flex justify-start mt-4 gap-2">
                                <button type="button" @click="showEditGenreModal = true"
                                    class="px-4 py-2 bg-yellow-500 text-white rounded-md hover:bg-yellow-600">
                                    Chỉnh sửa
                                </button>
                                <button type="button" @click="showAddGenreModal = true"
                                    class="px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700">
                                    + Thêm thể loại
                                </button>
                            </div>

                            <!-- Modal Thêm Thể loại -->
                            <transition name="fade">
                                <div v-if="showAddGenreModal"
                                    class="fixed inset-0 bg-black bg-opacity-40 z-40 flex items-center justify-center">
                                    <div class="bg-white rounded-lg shadow-xl w-full max-w-md p-6 z-50">
                                        <h3 class="text-xl font-semibold mb-4 text-center">Thêm thể loại mới</h3>

                                        <label class="block text-sm font-medium mb-1">Tên thể loại</label>
                                        <input v-model="newGenre.name" type="text" placeholder="Nhập tên thể loại"
                                            class="w-full p-2 border border-gray-300 rounded mb-3" />

                                        <label class="block text-sm font-medium mb-1">Mô tả</label>
                                        <textarea v-model="newGenre.description" rows="3" placeholder="Mô tả thể loại"
                                            class="w-full p-2 border border-gray-300 rounded mb-4"></textarea>

                                        <div class="flex justify-end gap-2">
                                            <button type="button" @click="showAddGenreModal = false"
                                                class="px-3 py-1 bg-gray-400 text-white rounded hover:bg-gray-500">
                                                Hủy
                                            </button>
                                            <button type="button" @click="submitNewGenre"
                                                class="px-3 py-1 bg-green-600 text-white rounded hover:bg-green-700">
                                                Lưu
                                            </button>
                                        </div>
                                    </div>
                                </div>
                            </transition>
                        </div>

                        <!-- Modal Chỉnh sửa Thể loại -->
                        <transition name="fade">
                            <div v-if="showEditGenreModal"
                                class="fixed inset-0 bg-black bg-opacity-40 z-40 flex items-center justify-center">
                                <div class="bg-white rounded-lg shadow-xl w-full max-w-md p-6 z-50">
                                    <h3 class="text-xl font-semibold mb-4 text-center">Chỉnh sửa thể loại</h3>

                                    <div class="max-h-96 overflow-y-auto flex justify-center px-4 py-4">
                                        <ul class="w-[60vw] space-y-6">
                                            <li v-for="genre in allGenres" :key="genre.id"
                                                class="p-4 bg-gray-50 rounded-lg border border-gray-200 shadow-sm">
                                                <!-- Title -->
                                                <input v-model="genre.name" type="text" placeholder="Tên thể loại"
                                                    class="w-full p-2 mb-2 border border-gray-300 rounded focus:outline-none focus:ring-2 focus:ring-blue-400" />

                                                <!-- Description -->
                                                <input v-model="genre.description" type="text" placeholder="Mô tả"
                                                    class="w-full p-2 mb-4 border border-gray-300 rounded focus:outline-none focus:ring-2 focus:ring-blue-400" />

                                                <!-- Action buttons -->
                                                <div class="flex justify-end gap-3">
                                                    <button type="button" @click="confirmDeleteGenre(genre)"
                                                        class="px-4 py-2 bg-red-500 text-white text-sm rounded hover:bg-red-600 transition duration-200">
                                                        Xóa
                                                    </button>
                                                    <button type="button" @click="confirmEditGenre(genre)"
                                                        class="px-4 py-2 bg-green-500 text-white text-sm rounded hover:bg-green-600 transition duration-200">
                                                        Lưu
                                                    </button>
                                                </div>
                                            </li>
                                        </ul>
                                    </div>


                                    <div class="flex justify-end mt-4">
                                        <button type="button" @click="showEditGenreModal = false"
                                            class="px-3 py-1 bg-gray-400 text-white rounded hover:bg-gray-500">
                                            Đóng
                                        </button>
                                    </div>
                                </div>
                            </div>
                        </transition>

                        <!-- Pop-up xác nhận xóa -->
                        <AlertDialog :open="openDeleteGenreDialog" @update:open="openDeleteGenreDialog = $event">
                            <AlertDialogContent>
                                <AlertDialogHeader>
                                    <AlertDialogTitle>Xác nhận xóa thể loại</AlertDialogTitle>
                                    <AlertDialogDescription>
                                        Bạn có chắc chắn muốn xóa thể loại "{{ genreToDelete?.name }}"? Hành động này
                                        không thể hoàn tác.
                                    </AlertDialogDescription>
                                </AlertDialogHeader>
                                <AlertDialogFooter>
                                    <AlertDialogCancel @click="openDeleteGenreDialog = false">Hủy</AlertDialogCancel>
                                    <AlertDialogAction class="bg-red-600 hover:bg-red-700" @click="deleteGenre">
                                        Xác nhận xóa
                                    </AlertDialogAction>
                                </AlertDialogFooter>
                            </AlertDialogContent>
                        </AlertDialog>
                    </div>


                    <div class="flex justify-end gap-4">
                        <Button type="button" variant="outline"
                            @click="router.push(`/admin/StoriesManagement/${novelId}`)">
                            Hủy
                        </Button>
                        <Button type="submit" class="bg-green-500 hover:bg-green-600 gap-2">
                            <Save :size="16" />
                            Lưu
                        </Button>
                    </div>
                </form>
            </CardContent>
        </Card>
    </div>
</template>

<style scoped>
.animate-fadeIn {
    animation: fadeIn 0.5s ease-in-out;
}

@keyframes fadeIn {
    from {
        opacity: 0;
    }

    to {
        opacity: 1;
    }
}

/* Giới hạn chiều cao của modal */
.max-h-96 {
    max-height: 24rem;
    /* Tương đương 384px */
    overflow-y: auto;
    /* Thêm cuộn dọc */
}

/* Tùy chỉnh thanh cuộn (nếu cần) */
.max-h-96::-webkit-scrollbar {

    width: 8px;
}

.max-h-96::-webkit-scrollbar-thumb {
    background-color: #cbd5e0;
    /* Màu thanh cuộn */
    border-radius: 4px;
}

.max-h-96::-webkit-scrollbar-thumb:hover {
    background-color: #a0aec0;
    /* Màu khi hover */
}
</style>