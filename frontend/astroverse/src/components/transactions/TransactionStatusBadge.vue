<script setup lang="ts">
import { Badge } from '../../components/ui/badge';
import type { TransactionStatus } from '../../data/transactionData';

defineProps<{
  status: TransactionStatus;
}>();

const getStatusConfig = (status: TransactionStatus) => {
  switch (status) {
    case 'success':
      return {
        variant: 'default',
        className: 'bg-green-500 hover:bg-green-600',
        label: 'Thành công'
      };
    case 'failed':
      return {
        variant: 'default',
        className: 'bg-red-500 hover:bg-red-600',
        label: 'Thất bại'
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