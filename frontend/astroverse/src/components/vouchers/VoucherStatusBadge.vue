<script setup lang="ts">
import { Badge } from '../../components/ui/badge';
import type { VoucherStatus } from '../../data/voucherData';

defineProps<{
  status: VoucherStatus;
}>();

const getStatusConfig = (status: VoucherStatus) => {
  switch (status) {
    case 'active':
      return {
        variant: 'default',
        className: 'bg-green-500 hover:bg-green-600',
        label: 'Còn hiệu lực'
      };
    case 'expired':
      return {
        variant: 'secondary',
        className: 'bg-gray-400 hover:bg-gray-500',
        label: 'Đã hết hạn'
      };
    case 'used':
      return {
        variant: 'default',
        className: 'bg-red-500 hover:bg-red-600',
        label: 'Đã dùng hết'
      };
    default:
      return {
        variant: 'secondary',
        className: '',
        label: 'Chưa xác định'
      };
  }
};
</script>

<template>
  <Badge :variant="getStatusConfig(status).variant" :class="getStatusConfig(status).className">
    {{ getStatusConfig(status).label }}
  </Badge>
</template>