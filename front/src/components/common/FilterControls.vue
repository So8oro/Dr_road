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
    <v-row align="center" :class="['g-4', { 'no-wrap-desktop': forceSingleRow }]" no-gutters>
      <v-col
        v-for="filter in filterList"
        :key="filter.key"
        class="filter-col"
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
          class="filter-select"
          :disabled="loading || filter.disabled"
          hide-details="auto"
          :item-title="filter.itemTitle || 'label'"
          :item-value="filter.itemValue || 'value'"
          :items="getItems(filter)"
          :label="filter.label"
          :menu-props="{ maxHeight: 360 }"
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
    forceSingleRow: {
      type: Boolean,
      default: false,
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
  padding: 12px 14px; /* reduce vertical, slightly increase horizontal */
  transition: all 0.3s ease;
}
/* Force single-row on desktop for screens that request it */
@media (min-width: 960px) {
  .no-wrap-desktop {
    flex-wrap: nowrap;
  }
  .no-wrap-desktop > :deep(.v-col),
  .no-wrap-desktop > .filter-col {
    flex: 1 1 0;
    min-width: 0; /* allow inputs to shrink and stay within the card */
    max-width: none;
  }
  /* Ensure inputs shrink within their columns and never force overflow */
  .no-wrap-desktop :deep(.v-input),
  .no-wrap-desktop :deep(.v-field),
  .no-wrap-desktop :deep(.v-select) {
    min-width: 0;
    width: 100%;
    max-width: 100%;
  }
  .no-wrap-desktop :deep(.v-field__input) {
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }
}

/* Ensure select input text doesn't clip and has enough width */
.filter-select :deep(.v-field__input) {
  min-height: 40px;
}

.filter-select :deep(.v-select__selection-text) {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* prevent long labels from pushing outside card */
.filter-select :deep(.v-field) {
  width: 100%;
  max-width: 100%;
}

.filter-select :deep(.v-select) {
  width: 100%;
}

/* Tighten column padding to fit three selects in a card */
.filter-col { padding: 2px 10px; }

/* vertical breathing room for each select */
.filter-select { margin-bottom: 0; }

/* Control row/column gaps globally for dropdown grids */
.filter-controls :deep(.v-row) {
  row-gap: 6px !important; /* smaller vertical spacing */
  column-gap: 20px !important; /* roomier horizontal spacing */
}

/* Wider selects on large screens */
@media (min-width: 1280px) {
  [data-filter-key="status"],
  [data-filter-key="unit"],
  [data-filter-key="value"] {
    flex: 0 0 auto;
    max-width: 100%;
  }
}

/* Remove hover shadows to reduce visual noise */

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
