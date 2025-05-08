<template>
    <div>
        <p class="text-sm font-medium text-gray-500">{{ label }}:</p>
        <div class="mt-1 text-sm font-medium text-gray-900">
            <slot>{{ value }}</slot>
        </div>
    </div>
</template>

<script>
export default {
    props: {
        label: String,
        value: String
    }
};
</script>
