<script setup lang="ts">
import { ref } from 'vue';
import ReportStatusBadge from './ReportStatusBadge.vue';
import { reportData } from '@/data/reportData';
</script>

<template>
  <div class="bg-white rounded-lg shadow overflow-hidden">
    <table class="min-w-full divide-y divide-gray-200">
      <thead class="bg-gray-50">
        <tr>
          <th scope="col" class="px-6 py-4 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
            STT
          </th>
          <th scope="col" class="px-6 py-4 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
            ID
          </th>
          <th scope="col" class="px-6 py-4 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
            Loại Báo Cáo
          </th>
          <th scope="col" class="px-6 py-4 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
            Đối Tượng
          </th>
          <th scope="col" class="px-6 py-4 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
            Ngày Thực Hiện
          </th>
          <th scope="col" class="px-6 py-4 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
            Trạng Thái
          </th>
          <th scope="col" class="px-6 py-4 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
            Người Xử Lý
          </th>
          <th scope="col" class="px-6 py-4 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
            Hành Động
          </th>
        </tr>
      </thead>
      <tbody class="bg-white divide-y divide-gray-200">
        <tr v-for="report in reportData" :key="report.id" class="table-row-hover">
          <td class="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">
            {{ report.stt }}
          </td>
          <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
            {{ report.id }}
          </td>
          <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
            {{ report.type }}
          </td>
          <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
            {{ report.target }}
          </td>
          <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
            {{ report.date }}
          </td>
          <td class="px-6 py-4 whitespace-nowrap">
            <ReportStatusBadge 
              :status="report.status === 'Đã xử lý' ? 'processed' : 'pending'" 
              :label="report.status"
            />
          </td>
          <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
            {{ report.processor || '-' }}
          </td>
          <td class="px-6 py-4 whitespace-nowrap text-sm flex gap-2">
            <button class="btn-detail" type="button">
              Chi tiết
            </button>
            <button class="btn-secondary" type="button">
              Xoá
            </button>
          </td>
        </tr>
      </tbody>
    </table>
    <div class="bg-white px-6 py-3 flex items-center justify-between border-t border-gray-200">
      <div class="text-sm text-gray-700">
        1 of 20
      </div>
      <div class="flex gap-2">
        <button class="px-3 py-1 border border-gray-300 rounded-md bg-white text-gray-700 hover:bg-gray-50 disabled:opacity-50 text-sm">
          &lt;
        </button>
        <button class="px-3 py-1 border border-gray-300 rounded-md bg-white text-gray-700 hover:bg-gray-50 disabled:opacity-50 text-sm">
          &gt;
        </button>
      </div>
    </div>
  </div>
</template>