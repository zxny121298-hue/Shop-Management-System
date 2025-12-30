<template>
  <div class="data-table-container">
    <el-table
      v-loading="loading"
      :data="data"
      :height="height"
      :max-height="maxHeight"
      :stripe="stripe"
      :border="border"
      :row-key="rowKey"
      style="width: 100%"
      @selection-change="handleSelectionChange"
      @sort-change="handleSortChange"
    >
      <el-table-column v-if="selection" type="selection" width="55" />
      <el-table-column v-if="index" type="index" width="60" label="序号" />
      
      <el-table-column
        v-for="column in columns"
        :key="column.prop"
        :prop="column.prop"
        :label="column.label"
        :width="column.width"
        :min-width="column.minWidth"
        :sortable="column.sortable"
        :fixed="column.fixed"
        :align="column.align || 'left'"
        :formatter="column.formatter"
      >
        <template v-if="column.slot" #default="scope">
          <slot :name="column.slot" v-bind="scope" />
        </template>
      </el-table-column>
      
      <el-table-column
        v-if="$slots.actions"
        label="操作"
        :width="actionsWidth"
        fixed="right"
        align="center"
      >
        <template #default="scope">
          <slot name="actions" v-bind="scope" />
        </template>
      </el-table-column>
    </el-table>
    
    <div v-if="pagination" class="pagination-wrapper">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="currentPageSize"
        :page-sizes="pageSizes"
        :total="total"
        :layout="paginationLayout"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
  import { ref, watch } from 'vue'
  import type { TableColumn } from '@/types'

  // Props
  interface Props {
    data: any[]
    columns: TableColumn[]
    loading?: boolean
    height?: string | number
    maxHeight?: string | number
    stripe?: boolean
    border?: boolean
    rowKey?: string
    selection?: boolean
    index?: boolean
    actionsWidth?: string | number
    pagination?: boolean
    page?: number
    pageSize?: number
    total?: number
    pageSizes?: number[]
    paginationLayout?: string
  }

  const props = withDefaults(defineProps<Props>(), {
    loading: false,
    stripe: true,
    border: false,
    rowKey: 'id',
    selection: false,
    index: false,
    actionsWidth: 150,
    pagination: true,
    page: 1,
    pageSize: 10,
    total: 0,
    pageSizes: () => [10, 20, 50, 100],
    paginationLayout: 'total, sizes, prev, pager, next, jumper',
  })

  // Emits
  const emit = defineEmits<{
    (e: 'update:page', page: number): void
    (e: 'update:pageSize', pageSize: number): void
    (e: 'selection-change', selection: any[]): void
    (e: 'sort-change', sort: { prop: string; order: string | null }): void
    (e: 'page-change', params: { page: number; pageSize: number }): void
  }>()

  // 本地分页状态
  const currentPage = ref(props.page)
  const currentPageSize = ref(props.pageSize)

  // 监听 props 变化
  watch(
    () => props.page,
    (val: number) => {
      currentPage.value = val
    }
  )

  watch(
    () => props.pageSize,
    (val: number) => {
      currentPageSize.value = val
    }
  )

  // 选择变化
  const handleSelectionChange = (selection: any[]) => {
    emit('selection-change', selection)
  }

  // 排序变化
  const handleSortChange = ({ prop, order }: { prop: string; order: string | null }) => {
    emit('sort-change', { prop, order })
  }

  // 页码变化
  const handleCurrentChange = (page: number) => {
    emit('update:page', page)
    emit('page-change', { page, pageSize: currentPageSize.value })
  }

  // 每页数量变化
  const handleSizeChange = (pageSize: number) => {
    emit('update:pageSize', pageSize)
    emit('page-change', { page: 1, pageSize })
  }
</script>

<style lang="scss" scoped>
  .data-table-container {
    background: #fff;
    border-radius: 12px;
    overflow: hidden;

    :deep(.el-table) {
      --el-table-header-bg-color: #fafafa;
      --el-table-row-hover-bg-color: #f4f4f5;

      th.el-table__cell {
        font-weight: 600;
        color: #52525b;
      }
    }
  }

  .pagination-wrapper {
    display: flex;
    justify-content: flex-end;
    padding: 16px 20px;
    border-top: 1px solid #f4f4f5;
  }
</style>

