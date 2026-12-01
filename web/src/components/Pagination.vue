<template>
  <div class="pagination">
    <button 
      class="page-btn" 
      :disabled="modelValue === 1"
      @click="handlePageChange(modelValue - 1)"
    >
      上一页
    </button>
    
    <div class="page-numbers">
      <button 
        v-for="page in displayedPages" 
        :key="page"
        class="page-number"
        :class="{ active: page === modelValue }"
        @click="handlePageChange(page)"
      >
        {{ page }}
      </button>
    </div>

    <button 
      class="page-btn" 
      :disabled="modelValue === totalPages"
      @click="handlePageChange(modelValue + 1)"
    >
      下一页
    </button>

    <div class="page-info">
      共 {{ total }} 条，每页 {{ pageSize }} 条
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  total: {
    type: Number,
    required: true
  },
  pageSize: {
    type: Number,
    default: 10
  },
  modelValue: {
    type: Number,
    default: 1
  }
})

const emit = defineEmits(['update:modelValue'])

const totalPages = computed(() => Math.ceil(props.total / props.pageSize))

const displayedPages = computed(() => {
  const pages = []
  const maxVisiblePages = 5
  let start = Math.max(1, props.modelValue - Math.floor(maxVisiblePages / 2))
  let end = Math.min(totalPages.value, start + maxVisiblePages - 1)
  
  if (end - start + 1 < maxVisiblePages) {
    start = Math.max(1, end - maxVisiblePages + 1)
  }
  
  for (let i = start; i <= end; i++) {
    pages.push(i)
  }
  
  return pages
})

const handlePageChange = (page) => {
  if (page >= 1 && page <= totalPages.value) {
    emit('update:modelValue', page)
  }
}
</script>

<style scoped>
.pagination {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin: 20px 0;
}

.page-btn {
  padding: 6px 12px;
  border: 1px solid #e0e0e0;
  background: #fff;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.page-btn:hover:not(:disabled) {
  background: #e6f7f9;
  border-color: #67c3cd;
}

.page-btn:disabled {
  cursor: not-allowed;
  opacity: 0.5;
}

.page-numbers {
  display: flex;
  gap: 4px;
}

.page-number {
  min-width: 32px;
  height: 32px;
  padding: 0 8px;
  border: 1px solid #e0e0e0;
  background: #fff;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.page-number:hover {
  background: #e6f7f9;
  border-color: #67c3cd;
}

.page-number.active {
  background: #67c3cd;
  border-color: #67c3cd;
  color: #fff;
}

.page-info {
  margin-left: 16px;
  color: #666;
  font-size: 14px;
}
</style> 