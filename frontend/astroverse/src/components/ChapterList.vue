<template>
    <div class="border rounded-lg p-4 bg-white">
        <div class="flex justify-between items-center mb-2">
            <h2 class="font-semibold">Danh sách chương</h2>
            <button @click="$emit('add')" class="btn-sm">+ Thêm chương</button>
        </div>
        <ul>
            <li v-for="ch in chapters" :key="ch.id"
                class="flex justify-between items-center py-1 hover:bg-gray-50 rounded px-2"
                @click="$emit('select', ch)">
                <span>{{ ch.title || 'Chưa đặt tên' }}</span>
                <button @click.stop="$emit('delete', ch)" class="text-red-500 text-sm">Xóa</button>
            </li>
        </ul>
    </div>
</template>

<script>
export default {
    name: 'ChapterList',
    props: { chapters: Array }
}
</script>