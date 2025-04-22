<template>
    <div class="flex items-center gap-3">
        <div :class="`bg-${color}-100`" class="rounded-full p-2">
            <component :is="icon" class="h-5 w-5" :class="`text-${color}-600`" />
        </div>
        <div>
            <p class="text-xs text-gray-500">{{ label }}</p>
            <p class="text-sm font-medium">{{ value }}</p>
        </div>
    </div>
</template>

<script>
import { Mail, Phone } from 'lucide-vue-next';

export default {
    props: {
        icon: String,
        label: String,
        value: String,
        color: String
    },
    components: { Mail, Phone }
};
</script>
