<template>
    <div class="border rounded-lg p-4 bg-white">
        <input v-model="local.title" placeholder="Tiêu đề chương" class="w-full border-b mb-3 p-1" />
        <quill-editor v-model="local.content" :options="{ /* cấu hình toolbar… */ }" @blur="emitUpdate" />
    </div>
</template>

<script>
import { QuillEditor } from '@vueup/vue-quill'
export default {
    name: 'ChapterEditor',
    components: { QuillEditor },
    props: { chapter: Object },
    data() {
        return { local: { ...this.chapter } }
    },
    methods: {
        emitUpdate() {
            this.$emit('update', { title: this.local.title, content: this.local.content })
        }
    }
}
</script>