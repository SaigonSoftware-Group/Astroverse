<template>
    <div>
        <!-- Nút cuộn lên đầu -->
        <button @click="scrollToTop"
            class="fixed bottom-5 right-5 bg-slate-100 p-3 rounded-full shadow-lg hover:bg-blue-700 hover:text-white transition">
            ↑
        </button>
    </div>
</template>


<script>
import ScrollSmooth from '../mixins/Behavior/ScrollSmooth';

export default {
    mixins: [ScrollSmooth],
    name: 'ScrollBehavior',

    mounted() {
    },
    methods: {
    },
}

</script>