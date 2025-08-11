<!--
  Component: FilterControls (Common)
  Description: 재사용 가능한 필터 컨트롤 컴포넌트
  Props:
    - filters: Object - 필터 설정 객체
    - loading: Boolean - 로딩 상태
  Events:
    - filter-change: 필터 변경 시 발생

  Usage:
    <FilterControls
      :filters="filterConfig"
      :loading="isLoading"
      @filter-change="handleFilterChange"
    />
-->

<template>
  <div class="filter-controls">
    <v-row>
      <v-col
        v-for="filter in filterList"
        :key="filter.key"
        :cols="filter.cols || 12"
        :data-filter-key="filter.key"
        :lg="filter.lg"
        :md="filter.md"
        :sm="filter.sm || 4"
      >
        <!-- 일간 선택시 날짜 선택기 -->
        <v-text-field
          v-if="filter.customComponent === 'date-picker'"
          :density="filter.density || 'compact'"
          :disabled="loading || filter.disabled"
          :label="filter.label"
          :max="getCurrentDate()"
          :model-value="props.modelValue[filter.key]"
          type="date"
          :variant="filter.variant || 'outlined'"
          @update:model-value="handleFilterChange(filter.key, $event)"
        >
          <template v-if="filter.prependIcon" #prepend-inner>
            <v-icon :icon="filter.prependIcon" />
          </template>
        </v-text-field>

        <!-- 일반 드롭다운 -->
        <v-select
          v-else
          :ref="el => setFilterRef(filter.key, el)"
          :chips="filter.chips"
          :clearable="filter.clearable"
          :density="filter.density || 'compact'"
          :disabled="loading || filter.disabled"
          :item-title="filter.itemTitle || 'label'"
          :item-value="filter.itemValue || 'value'"
          :items="getItems(filter)"
          :label="filter.label"
          :model-value="props.modelValue[filter.key]"
          :multiple="filter.multiple"
          :placeholder="filter.placeholder"
          :variant="filter.variant || 'outlined'"
          @update:model-value="handleFilterChange(filter.key, $event)"
        >
          <!-- Custom prepend icon slot -->
          <template v-if="filter.prependIcon" #prepend-inner>
            <v-icon :icon="filter.prependIcon" />
          </template>

          <!-- Custom item slot for complex items -->
          <template v-if="filter.customItem" #item="{ props: itemProps, item }">
            <v-list-item v-bind="itemProps">
              <template #prepend>
                <v-icon v-if="item.raw.icon" :icon="item.raw.icon" />
              </template>
              <v-list-item-title>{{ item.raw.label }}</v-list-item-title>
              <v-list-item-subtitle v-if="item.raw.subtitle">
                {{ item.raw.subtitle }}
              </v-list-item-subtitle>
            </v-list-item>
          </template>
        </v-select>
      </v-col>
    </v-row>
  </div>
</template>

<script setup>
  import { computed, ref } from 'vue'
  import { getCurrentDate } from '@/utils/dateFilterOptions'

  // Filter refs for cascade functionality
  const filterRefs = ref({})

  // Props
  const props = defineProps({
    filters: {
      type: Object,
      required: true,
      validator: value => {
        return value && typeof value === 'object'
      },
    },
    loading: {
      type: Boolean,
      default: false,
    },
    modelValue: {
      type: Object,
      default: () => ({}),
    },
  })

  // Emits
  const emit = defineEmits(['update:modelValue', 'filter-change'])

  // 필터 목록을 배열로 변환 (순서 보장)
  const filterList = computed(() => {
    const filters = props.filters

    if (Array.isArray(filters)) {
      return filters
    }

    if (typeof filters === 'object') {
      return Object.entries(filters).map(([key, config]) => ({
        key,
        ...config,
      }))
    }

    return []
  })

  // 아이템 목록 가져오기 (동적 생성 지원)
  const getItems = filter => {
    if (typeof filter.items === 'function') {
      return filter.items()
    }
    return filter.items || []
  }

  // 필터 변경 핸들러 - 순수 이벤트 발생만
  const handleFilterChange = (key, value) => {
    const updatedFilters = { ...props.modelValue, [key]: value }
    emit('update:modelValue', updatedFilters)

    // filter-change 이벤트 추가 emit (cascade 기능용)
    emit('filter-change', {
      key,
      value,
      allFilters: updatedFilters,
    })
  }

  // Filter ref 설정
  const setFilterRef = (key, el) => {
    if (el) {
      filterRefs.value[key] = el
    }
  }

  // Cascade 기능: 특정 필터의 드롭다운을 열기
  const openFilterDropdown = key => {
    const filterEl = filterRefs.value[key]
    if (filterEl && filterEl.activateMenu) {
      filterEl.activateMenu()
    }
  }

  // 외부에서 접근 가능하도록 expose
  defineExpose({
    openFilterDropdown,
  })
</script>

<style scoped>
.filter-controls {
  background: rgb(var(--v-theme-surface-variant));
  border-radius: 12px;
  padding: 16px;
  transition: all 0.3s ease;
}

.filter-controls:hover {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

/* 로딩 상태 스타일 */
.v-select:disabled {
  opacity: 0.6;
}

/* 반응형 조정 */
@media (max-width: 960px) {
  .filter-controls {
    padding: 12px;
  }
}

@media (max-width: 600px) {
  .filter-controls {
    padding: 8px;
  }
}
</style>
