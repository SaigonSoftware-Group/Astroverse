<script setup lang="ts">
import { ref, computed, defineAsyncComponent } from 'vue';
import { Search, Eye, Check, X } from 'lucide-vue-next';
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
import { reportData } from '../../data/reportData';
const ReportStatusBadge = defineAsyncComponent(() => 
  import('../../components/reports/ReportStatusBadge.vue')
);
import { useToast } from '../../components/ui/toast/use-toast';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
  DialogFooter,
  DialogClose,
} from '../../components/ui/dialog';
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
} from '../../components/ui/alert';

// State management with Vue refs
const { toast } = useToast();
const searchQuery = ref('');
const currentPage = ref(1);
const selectedReport = ref<any>(null);
const openDialog = ref(false);
const openProcessDialog = ref(false);
const openDeleteDialog = ref(false);
const reportToProcess = ref<string | null>(null);
const reportToDelete = ref<string | null>(null);
const itemsPerPage = 5;

// Filter reports based on search query
const filteredReports = computed(() => reportData.filter(report => 
  report.id.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
  report.type.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
  report.target.toLowerCase().includes(searchQuery.value.toLowerCase())
));

// Pagination logic
const totalPages = computed(() => Math.ceil(filteredReports.value.length / itemsPerPage));
const indexOfLastItem = computed(() => currentPage.value * itemsPerPage);
const indexOfFirstItem = computed(() => indexOfLastItem.value - itemsPerPage);
const currentReports = computed(() => 
  filteredReports.value.slice(indexOfFirstItem.value, indexOfLastItem.value)
);

// Count of pending reports
const pendingReportsCount = computed(() => 
  filteredReports.value.filter(report => report.status === "Chờ xử lý").length
);

// Event handlers
const handlePageChange = (page: number) => {
  currentPage.value = page;
};

const handleViewReport = (report: any) => {
  selectedReport.value = report;
  openDialog.value = true;
};

const handleProcessRequest = (id: string) => {
  reportToProcess.value = id;
  openProcessDialog.value = true;
};

const handleDeleteRequest = (id: string) => {
  reportToDelete.value = id;
  openDeleteDialog.value = true;
};

const handleProcessReport = () => {
  if (reportToProcess.value) {
    toast({
      title: "Báo cáo đã được xử lý",
      description: `Báo cáo ID: ${reportToProcess.value} đã được xử lý thành công.`,
    });
    openProcessDialog.value = false;
    
    // Close the detail dialog if it's the same report
    if (selectedReport.value && selectedReport.value.id === reportToProcess.value) {
      openDialog.value = false;
    }
  }
};

const handleDeleteReport = () => {
  if (reportToDelete.value) {
    toast({
      title: "Báo cáo đã được xóa",
      description: `Báo cáo ID: ${reportToDelete.value} đã được xóa thành công.`,
    });
    openDeleteDialog.value = false;
    
    // Close the detail dialog if it's the same report
    if (selectedReport.value && selectedReport.value.id === reportToDelete.value) {
      openDialog.value = false;
    }
  }
};
</script>

<template>
  <div class="space-y-6 animate-fadeIn">
    <div class="flex flex-col space-y-1">
      <h1 class="text-3xl font-bold tracking-tight">Quản lý Báo Cáo</h1>
      <div class="flex items-center space-x-6 text-gray-500 mt-2">
        <div class="flex items-center space-x-1">
          <span class="text-lg">Số lượng báo cáo:</span>
          <span class="text-lg font-semibold text-gray-800">{{ filteredReports.length }}</span>
        </div>
        <div class="flex items-center space-x-1">
          <span class="text-lg">Số lượng báo cáo chưa xử lý:</span>
          <span class="text-lg font-semibold text-gray-800">{{ pendingReportsCount }}</span>
        </div>
      </div>
    </div>
    
    <Card>
      <CardHeader>
        <div class="flex flex-col sm:flex-row sm:items-center justify-between space-y-2 sm:space-y-0">
          <CardTitle>DANH SÁCH CÁC BÁO CÁO</CardTitle>
          <div class="relative w-full sm:w-64">
            <Search class="absolute left-2 top-2.5 h-4 w-4 text-muted-foreground" />
            <Input
              placeholder="Tìm kiếm báo cáo..."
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
                <TableHead>ID</TableHead>
                <TableHead>Loại Báo Cáo</TableHead>
                <TableHead>Đối Tượng</TableHead>
                <TableHead>Ngày Thực Hiện</TableHead>
                <TableHead>Trạng Thái</TableHead>
                <TableHead>Người Xử Lý</TableHead>
                <TableHead class="text-right">Thao tác</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              <TableRow v-for="(report, index) in currentReports" :key="report.id" class="hover:bg-muted/50">
                <TableCell>{{ indexOfFirstItem + index + 1 }}</TableCell>
                <TableCell>{{ report.id }}</TableCell>
                <TableCell>{{ report.type }}</TableCell>
                <TableCell>{{ report.target }}</TableCell>
                <TableCell>{{ report.date }}</TableCell>
                <TableCell>
                  <ReportStatusBadge 
                    :status="report.status === 'Đã xử lý' ? 'processed' : 'pending'" 
                    :label="report.status"
                  />
                </TableCell>
                <TableCell>{{ report.processor || '-' }}</TableCell>
                <TableCell class="text-right">
                  <div class="flex justify-end gap-2">
                    <Button
                      v-if="report.status !== 'Đã xử lý'"
                      variant="outline"
                      size="icon"
                      class="text-green-600 hover:text-green-700 hover:bg-green-50"
                      @click="handleProcessRequest(report.id)"
                    >
                      <Check :size="16" />
                    </Button>
                    <Button
                      variant="outline"
                      size="icon"
                      class="text-red-500 hover:text-red-700 hover:bg-red-50"
                      @click="handleDeleteRequest(report.id)"
                    >
                      <X :size="16" />
                    </Button>
                    <Button
                      variant="outline"
                      size="icon"
                      @click="handleViewReport(report)"
                    >
                      <Eye :size="16" />
                    </Button>
                  </div>
                </TableCell>
              </TableRow>
              
              <TableRow v-if="currentReports.length === 0">
                <TableCell :colspan="8" class="text-center py-10 text-gray-500">
                  Không tìm thấy báo cáo nào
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

    <!-- Report Detail Dialog -->
    <Dialog 
      :open="openDialog"
      @update:open="openDialog = $event"
    >
      <DialogContent class="max-w-3xl">
        <DialogHeader>
          <DialogTitle>Chi tiết báo cáo: {{ selectedReport?.id }}</DialogTitle>
          <DialogDescription>
            Được báo cáo vào: {{ selectedReport?.date }}
          </DialogDescription>
        </DialogHeader>
        
        <div v-if="selectedReport" class="space-y-4 mt-2">
          <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <p class="text-sm font-medium text-gray-500">Loại báo cáo</p>
              <p class="text-base">{{ selectedReport.type }}</p>
            </div>
            <div>
              <p class="text-sm font-medium text-gray-500">Đối tượng</p>
              <p class="text-base">{{ selectedReport.target }}</p>
            </div>
            <div>
              <p class="text-sm font-medium text-gray-500">Trạng thái</p>
              <ReportStatusBadge 
                :status="selectedReport.status === 'Đã xử lý' ? 'processed' : 'pending'" 
                :label="selectedReport.status"
              />
            </div>
            <div>
              <p class="text-sm font-medium text-gray-500">Người xử lý</p>
              <p class="text-base">{{ selectedReport.processor || 'Chưa có' }}</p>
            </div>
          </div>
          
          <div>
            <p class="text-sm font-medium text-gray-500">Nội dung báo cáo</p>
            <p class="text-base p-3 bg-gray-50 rounded-md mt-1">
              Nội dung chi tiết của báo cáo sẽ được hiển thị ở đây. Hiện tại thông tin này chưa có trong dữ liệu mẫu.
            </p>
          </div>
        </div>
        
        <div class="mt-6 flex justify-end gap-2">
          <Button 
            v-if="selectedReport?.status !== 'Đã xử lý'"
            variant="default" 
            class="bg-green-600 hover:bg-green-700"
            @click="handleProcessRequest(selectedReport?.id || '')"
          >
            <Check class="mr-2 h-4 w-4" />
            Xử lý báo cáo
          </Button>
          <Button 
            variant="destructive"
            @click="handleDeleteRequest(selectedReport?.id || '')"
          >
            <X class="mr-2 h-4 w-4" />
            Xóa báo cáo
          </Button>
          <DialogClose as-child>
            <Button variant="outline">Đóng</Button>
          </DialogClose>
        </div>
      </DialogContent>
    </Dialog>

    <!-- Process Confirmation Dialog -->
    <AlertDialog :open="openProcessDialog" @update:open="openProcessDialog = $event">
      <AlertDialogContent>
        <AlertDialogHeader>
          <AlertDialogTitle>Xác nhận xử lý báo cáo</AlertDialogTitle>
          <AlertDialogDescription>
            Bạn có chắc chắn muốn xử lý báo cáo này? Hành động này không thể hoàn tác.
          </AlertDialogDescription>
        </AlertDialogHeader>
        <AlertDialogFooter>
          <AlertDialogCancel>Hủy</AlertDialogCancel>
          <AlertDialogAction 
            class="bg-green-600 hover:bg-green-700"
            @click="handleProcessReport"
          >
            <Check class="mr-2 h-4 w-4" />
            Xác nhận xử lý
          </AlertDialogAction>
        </AlertDialogFooter>
      </AlertDialogContent>
    </AlertDialog>

    <!-- Delete Confirmation Dialog -->
    <AlertDialog :open="openDeleteDialog" @update:open="openDeleteDialog = $event">
      <AlertDialogContent>
        <AlertDialogHeader>
          <AlertDialogTitle>Xác nhận xóa báo cáo</AlertDialogTitle>
          <AlertDialogDescription>
            Bạn có chắc chắn muốn xóa báo cáo này? Hành động này không thể hoàn tác.
          </AlertDialogDescription>
        </AlertDialogHeader>
        <AlertDialogFooter>
          <AlertDialogCancel>Hủy</AlertDialogCancel>
          <AlertDialogAction 
            class="bg-red-600 hover:bg-red-700"
            @click="handleDeleteReport"
          >
            <X class="mr-2 h-4 w-4" />
            Xác nhận xóa
          </AlertDialogAction>
        </AlertDialogFooter>
      </AlertDialogContent>
    </AlertDialog>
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