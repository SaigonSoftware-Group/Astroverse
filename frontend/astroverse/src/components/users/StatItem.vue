<template>
    <div class="flex items-center gap-3">
        <div :class="`bg-${color}-100`" class="rounded-full p-3">
            <component :is="icon" class="h-6 w-6" :class="`text-${color}-600`" />
        </div>
        <div>
            <p class="text-sm font-medium">{{ label }}</p>
            <p class="text-2xl font-bold">{{ value }}</p>
        </div>
    </div>
</template>

<script>
import { BookOpen, Heart, Bell } from 'lucide-vue-next';

export default {
    props: {
        icon: String,
        label: String,
        value: Number,
        color: String
    },
    components: { BookOpen, Heart, Bell }
};
</script>
