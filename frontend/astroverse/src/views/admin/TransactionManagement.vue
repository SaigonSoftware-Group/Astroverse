<script setup lang="ts">
import { ref, computed, defineAsyncComponent } from 'vue';
import { Search, Eye } from 'lucide-vue-next';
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
import { Input } from '../../components/ui/input';
import { Button } from '../../components/ui/button';
import { 
  Pagination, 
  PaginationContent, 
  PaginationItem, 
  PaginationLink, 
  PaginationNext, 
  PaginationPrevious 
} from '../../components/ui/pagination';
import { transactionData } from '../../data/transactionData';
const TransactionStatusBadge = defineAsyncComponent(() => 
  import('../../components/transactions/TransactionStatusBadge.vue')
);
import { useToast } from '../../components/ui/toast';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
  DialogClose,
} from '../../components/ui/dialog';

// State management with Vue reactivity
const { toast } = useToast();
const searchQuery = ref('');
const currentPage = ref(1);
const selectedTransaction = ref<any>(null);
const openDialog = ref(false);
const transactionsPerPage = 6;

// Filter transactions based on search query
const filteredTransactions = computed(() => transactionData.filter(transaction => 
  transaction.username.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
  transaction.transactionId.includes(searchQuery.value) ||
  transaction.type.toLowerCase().includes(searchQuery.value.toLowerCase())
));

// Pagination logic
const totalPages = computed(() => Math.ceil(filteredTransactions.value.length / transactionsPerPage));
const indexOfLastTransaction = computed(() => currentPage.value * transactionsPerPage);
const indexOfFirstTransaction = computed(() => indexOfLastTransaction.value - transactionsPerPage);
const currentTransactions = computed(() => 
  filteredTransactions.value.slice(indexOfFirstTransaction.value, indexOfLastTransaction.value)
);

// Event handlers
const handlePageChange = (page: number) => {
  currentPage.value = page;
};

const handleViewTransaction = (transaction: any) => {
  selectedTransaction.value = transaction;
  openDialog.value = true;
};

// Dialog control
const setOpenDialog = (value: boolean) => {
  openDialog.value = value;
};
</script>

<template>
  <div class="space-y-6 animate-fadeIn">
    <div>
      <h1 class="text-3xl font-bold tracking-tight">Quản lý Giao Dịch</h1>
      <p class="text-muted-foreground">Số giao dịch đã thực hiện: {{ transactionData.length }}</p>
    </div>

    <Card>
      <CardHeader>
        <div class="flex flex-col sm:flex-row sm:items-center justify-between space-y-2 sm:space-y-0">
          <CardTitle>DANH SÁCH CÁC GIAO DỊCH</CardTitle>
          <div class="relative w-full sm:w-64">
            <Search class="absolute left-2 top-2.5 h-4 w-4 text-muted-foreground" />
            <Input
              placeholder="Tìm kiếm giao dịch..."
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
                <TableHead>Mã GD</TableHead>
                <TableHead>Username</TableHead>
                <TableHead>Loại Giao Dịch</TableHead>
                <TableHead>Số Tiền</TableHead>
                <TableHead>Đơn Vị</TableHead>
                <TableHead>Phương Thức</TableHead>
                <TableHead>Trạng Thái</TableHead>
                <TableHead>Ngày Thực Hiện</TableHead>
                <TableHead class="text-right">Thao Tác</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              <TableRow 
                v-for="(transaction, index) in currentTransactions" 
                :key="transaction.id" 
                class="hover:bg-muted/50"
              >
                <TableCell>{{ indexOfFirstTransaction + index + 1 }}</TableCell>
                <TableCell class="font-medium">{{ transaction.transactionId }}</TableCell>
                <TableCell>{{ transaction.username }}</TableCell>
                <TableCell>{{ transaction.type }}</TableCell>
                <TableCell>{{ transaction.amount.toLocaleString() }}</TableCell>
                <TableCell>{{ transaction.currency }}</TableCell>
                <TableCell>{{ transaction.paymentMethod }}</TableCell>
                <TableCell>
                  <TransactionStatusBadge :status="transaction.status" />
                </TableCell>
                <TableCell>{{ transaction.date }}</TableCell>
                <TableCell class="text-right">
                  <Button 
                    size="icon" 
                    variant="outline"
                    @click="handleViewTransaction(transaction)"
                    class="h-8 w-8"
                  >
                    <Eye :size="16" />
                    <!-- <Eye class="h-4 w-4" /> -->
                  </Button>
                </TableCell>
              </TableRow>
              
              <TableRow v-if="currentTransactions.length === 0">
                <TableCell :colspan="10" class="text-center py-10 text-gray-500">
                  Không tìm thấy giao dịch nào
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

    <!-- Dialog for transaction details -->
    <Dialog 
      :open="openDialog"
      @update:open="setOpenDialog"
    >
      <DialogContent class="max-w-3xl">
        <DialogHeader>
          <DialogTitle>Chi tiết giao dịch: {{ selectedTransaction?.transactionId }}</DialogTitle>
          <DialogDescription>
            Thực hiện vào: {{ selectedTransaction?.date }}
          </DialogDescription>
        </DialogHeader>
        
        <div v-if="selectedTransaction" class="space-y-4 mt-2">
          <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <p class="text-sm font-medium text-gray-500">Loại giao dịch</p>
              <p class="text-base">{{ selectedTransaction.type }}</p>
            </div>
            <div>
              <p class="text-sm font-medium text-gray-500">Người dùng</p>
              <p class="text-base">{{ selectedTransaction.username }}</p>
            </div>
            <div>
              <p class="text-sm font-medium text-gray-500">Số tiền</p>
              <p class="text-base">{{ selectedTransaction.amount.toLocaleString() }} {{ selectedTransaction.currency }}</p>
            </div>
            <div>
              <p class="text-sm font-medium text-gray-500">Phương thức</p>
              <p class="text-base">{{ selectedTransaction.paymentMethod }}</p>
            </div>
            <div>
              <p class="text-sm font-medium text-gray-500">Trạng thái</p>
              <TransactionStatusBadge :status="selectedTransaction.status" />
            </div>
          </div>
          
          <div>
            <p class="text-sm font-medium text-gray-500">Nội dung giao dịch</p>
            <p class="text-base p-3 bg-gray-50 rounded-md mt-1">
              Nội dung chi tiết của giao dịch sẽ được hiển thị ở đây. Hiện tại thông tin này chưa có trong dữ liệu mẫu.
            </p>
          </div>
        </div>
        
        <div class="mt-6 flex justify-end gap-2">
          <DialogClose as-child>
            <Button variant="outline">Đóng</Button>
          </DialogClose>
        </div>
      </DialogContent>
    </Dialog>
  </div>
</template>

<style scoped>
.animate-fadeIn {
  animation: fadeIn 0.5s ease-in-out;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}
</style>