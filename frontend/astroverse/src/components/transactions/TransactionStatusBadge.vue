<script setup lang="ts">
import { Badge } from '../../components/ui/badge';

defineProps<{
  status: String;
}>();

const getStatusConfig = (status: String) => {
  switch (status) {
    case 'SUCCESS':
      return {
        variant: 'default',
        className: 'bg-green-500 hover:bg-green-600',
        label: 'Thành công'
      };
    case 'FAILED':
      return {
        variant: 'default',
        className: 'bg-red-500 hover:bg-red-600',
        label: 'Thất bại'
      };
    default:
      return {
        variant: 'secondary',
        className: 'bg-yellow-200 hover:bg-yellow-300 whitespace-nowrap',
        label: 'Đang chờ'
      };
  }
};
</script>

<template>
  <Badge :variant="getStatusConfig(status).variant" :class="getStatusConfig(status).className">
    {{ getStatusConfig(status).label }}
  </Badge>
</template>