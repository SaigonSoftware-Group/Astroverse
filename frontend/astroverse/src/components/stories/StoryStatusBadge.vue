<script>
export default {
  props: {
    status: {
      type: String,
      required: true,
      default: 'hidden',
    },
    label: {
      type: String,
      required: true,
      default: 'Đã ẩn',
    },
  },
  methods: {
    getStyles(status) {
      switch (status) {
        case 'completed':
          return 'bg-green-100 text-green-800';
        case 'ongoing':
          return 'bg-yellow-100 text-yellow-800';
        case 'hidden':
          return 'bg-gray-100 text-gray-800';
        default:
          return 'bg-gray-100 text-gray-800';
      }
    },
  },
};
</script>

<template>
  <span 
    class="inline-flex items-center rounded-full px-3 py-1 text-xs font-medium"
    :class="getStyles(status)"
  >
    {{ label }}
  </span>
</template>