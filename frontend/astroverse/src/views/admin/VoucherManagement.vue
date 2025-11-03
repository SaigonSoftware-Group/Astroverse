<script setup lang="ts">
import { ref, computed, defineAsyncComponent } from 'vue';
import { useRouter } from 'vue-router';
import { 
  Table, 
  TableBody, 
  TableCell, 
  TableHead, 
  TableHeader, 
  TableRow 
} from '../../components/ui/table';
import { 
  Card, 
  CardContent, 
  CardHeader, 
  CardTitle 
} from '../../components/ui/card';
import { Button } from '../../components/ui/button';
import { Input } from '../../components/ui/input';
import { 
  Plus, 
  Search, 
  Edit, 
  Trash2
} from 'lucide-vue-next';
import { 
  getVouchers, 
  deleteVoucher
} from '../../data/voucherData';
const VoucherStatusBadge = defineAsyncComponent(() => 
  import('../../components/vouchers/VoucherStatusBadge.vue')
);
import { 
  Pagination, 
  PaginationContent, 
  PaginationItem, 
  PaginationLink, 
  PaginationNext, 
  PaginationPrevious 
} from '../../components/ui/pagination';
import { 
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
  AlertDialogTrigger
} from '../../components/ui/alert';
import { useToast } from '../../components/ui/toast/use-toast';

const router = useRouter();
const toast = useToast();
const allVouchers = getVouchers();
const searchQuery = ref('');
const currentPage = ref(1);
const itemsPerPage = 5;

// Filter vouchers based on search query
const filteredVouchers = computed(() => allVouchers.filter(voucher => 
  voucher.code.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
  voucher.name.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
  voucher.condition.toLowerCase().includes(searchQuery.value.toLowerCase())
));

// Pagination logic
const totalPages = computed(() => Math.ceil(filteredVouchers.value.length / itemsPerPage));
const indexOfLastItem = computed(() => currentPage.value * itemsPerPage);
const indexOfFirstItem = computed(() => indexOfLastItem.value - itemsPerPage);
const currentVouchers = computed(() => 
  filteredVouchers.value.slice(indexOfFirstItem.value, indexOfLastItem.value)
);

const handlePageChange = (page: number) => {
  currentPage.value = page;
};

const handleAddVoucher = () => {
  router.push('VoucherManagement/add');
};

const handleEditVoucher = (id: number) => {
  router.push(`VoucherManagement/edit/${id}`);
};

const handleDeleteVoucher = (id: number) => {
  try {
    deleteVoucher(id);
    toast.toast({
      title: "Đã xóa voucher",
      description: "Voucher đã được xóa thành công"
    });
  } catch (error) {
    toast.toast({
      title: "Lỗi",
      description: "Không thể xóa voucher. Vui lòng thử lại sau.",
      variant: "destructive"
    });
  }
};
</script>

<template>
  <div class="space-y-6 animate-fadeIn">
    <div class="flex items-center justify-between">
      <div>
        <h1 class="text-3xl font-bold tracking-tight">Quản lý Voucher</h1>
        <p class="text-muted-foreground">
          Số Voucher đã phát hành: {{ allVouchers.length }}
        </p>
      </div>
      <Button @click="handleAddVoucher" class="flex items-center gap-2">
        <Plus :size="16" />
        <span>Thêm Voucher</span>
      </Button>
    </div>

    <Card>
      <CardHeader>
        <div class="flex flex-col sm:flex-row sm:items-center justify-between space-y-2 sm:space-y-0">
          <CardTitle>DANH SÁCH CÁC VOUCHER</CardTitle>
          <div class="relative w-full sm:w-64">
            <Search class="absolute left-2 top-2.5 h-4 w-4 text-muted-foreground" />
            <Input
              placeholder="Tìm kiếm voucher..."
              class="pl-8"
              v-model="searchQuery"
            />
          </div>
        </div>
      </CardHeader>
      <CardContent>
        <div class="rounded-md border overflow-hidden">
          <Table>
            <TableHeader>
              <TableRow>
                <TableHead class="w-16">STT</TableHead>
                <TableHead>Mã Giảm giá</TableHead>
                <TableHead>Tên Voucher</TableHead>
                <TableHead>Giá trị giảm</TableHead>
                <TableHead>Điều kiện</TableHead>
                <TableHead>Số lượng</TableHead>
                <TableHead>Ngày Bắt Đầu</TableHead>
                <TableHead>Ngày Kết Thúc</TableHead>
                <TableHead>Trạng Thái</TableHead>
                <TableHead class="text-right">Thao tác</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              <TableRow 
                v-for="(voucher, index) in currentVouchers" 
                :key="voucher.id" 
                class="table-row-hover"
              >
                <TableCell>{{ indexOfFirstItem + index + 1 }}</TableCell>
                <TableCell class="font-medium">{{ voucher.code }}</TableCell>
                <TableCell>{{ voucher.name }}</TableCell>
                <TableCell>
                  {{ voucher.discountType === 'percentage' 
                    ? `${voucher.discountValue}%` 
                    : `${voucher.discountValue.toLocaleString()}đ` }}
                </TableCell>
                <TableCell>{{ voucher.condition }}</TableCell>
                <TableCell>{{ voucher.quantity }}</TableCell>
                <TableCell>{{ voucher.startDate }}</TableCell>
                <TableCell>{{ voucher.endDate }}</TableCell>
                <TableCell>
                  <VoucherStatusBadge :status="voucher.status" />
                </TableCell>
                <TableCell class="text-right">
                  <div class="flex justify-end gap-2">
                    <Button 
                      variant="outline" 
                      size="sm" 
                      @click="handleEditVoucher(voucher.id)"
                    >
                      <Edit :size="16" />
                    </Button>
                    <AlertDialog>
                      <AlertDialogTrigger as-child>
                        <Button variant="outline" size="sm" class="text-red-500 hover:text-red-700">
                          <Trash2 :size="16" />
                        </Button>
                      </AlertDialogTrigger>
                      <AlertDialogContent>
                        <AlertDialogHeader>
                          <AlertDialogTitle>Xác nhận xóa voucher</AlertDialogTitle>
                          <AlertDialogDescription>
                            Bạn có chắc chắn muốn xóa voucher "{{ voucher.code }}" không? Hành động này không thể hoàn tác.
                          </AlertDialogDescription>
                        </AlertDialogHeader>
                        <AlertDialogFooter>
                          <AlertDialogCancel>Hủy</AlertDialogCancel>
                          <AlertDialogAction @click="handleDeleteVoucher(voucher.id)" class="bg-red-500 hover:bg-red-600">
                            Xóa
                          </AlertDialogAction>
                        </AlertDialogFooter>
                      </AlertDialogContent>
                    </AlertDialog>
                  </div>
                </TableCell>
              </TableRow>
              
              <TableRow v-if="currentVouchers.length === 0">
                <TableCell :colspan="10" class="text-center py-10 text-gray-500">
                  Không tìm thấy voucher nào
                </TableCell>
              </TableRow>
            </TableBody>
          </Table>
        </div>
        
        <div v-if="totalPages > 1" class="mt-4 flex justify-end">
          <Pagination>
            <PaginationContent>
              <PaginationItem>
                <PaginationPrevious 
                  @click="handlePageChange(Math.max(1, currentPage - 1))"
                  :class="currentPage === 1 ? 'pointer-events-none opacity-50' : 'cursor-pointer'"
                />
              </PaginationItem>
              
              <PaginationItem v-for="i in totalPages" :key="i">
                <PaginationLink
                  @click="handlePageChange(i)"
                  :is-active="currentPage === i"
                >
                  {{ i }}
                </PaginationLink>
              </PaginationItem>
              
              <PaginationItem>
                <PaginationNext 
                  @click="handlePageChange(Math.min(totalPages, currentPage + 1))"
                  :class="currentPage === totalPages ? 'pointer-events-none opacity-50' : 'cursor-pointer'"
                />
              </PaginationItem>
            </PaginationContent>
          </Pagination>
        </div>
      </CardContent>
    </Card>
  </div>
</template>