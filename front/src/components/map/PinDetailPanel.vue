<template>
  <v-navigation-drawer
    v-model="open"
    location="right"
    width="360"
    :scrim="false"
  >
    <div class="drawer-content">
      <div class="header">
        <h3>핀 상세</h3>
        <v-btn icon="mdi-close" variant="text" @click="$emit('close')" />
      </div>

      <div v-if="detailLoading" class="py-8">
        <v-skeleton-loader type="image" class="hero-img" />
      </div>

      <template v-else-if="detail">
        <!-- ✅ 최상단 이미지 -->
        <template v-if="detail.imageUrl && !imgError">
          <v-img
            :src="detail.imageUrl"
            class="hero-img"
            cover
            aspect-ratio="16/9"
            @error="imgError = true"
          >
            <template #placeholder>
              <v-skeleton-loader type="image" class="hero-img" />
            </template>
          </v-img>
        </template>
        <div v-else class="no-image">이미지를 불러올 수 없습니다</div>

        <!-- 메타 정보 -->
        <div class="meta">
          <div><strong>carline_id:</strong> {{ detail.carlineId }}</div>
          <div><strong>section_id:</strong> {{ detail.sectionId }}</div>
          <div><strong>위도:</strong> {{ detail.latitude }}</div>
          <div><strong>경도:</strong> {{ detail.longitude }}</div>
          <div class="mt-2">
            <a :href="detail.imageUrl" target="_blank" rel="noopener" v-if="detail.imageUrl">원본 열기</a>
          </div>
        </div>
      </template>

      <div v-else class="py-8 text-gray-500">핀을 선택해주세요.</div>
    </div>
  </v-navigation-drawer>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useMapStore } from '@/stores/map'

const emit = defineEmits(['close'])
const store = useMapStore()

const open = computed({
  get: () => !!store.selectedPin,
  set: (v) => { if (!v) emit('close') }
})

const detail = computed(() => store.detail)
const detailLoading = computed(() => store.detailLoading)
const detailError = computed(() => store.detailError) // 필요시 표시
const imgError = ref(false)
</script>

<style scoped>
.drawer-content { padding: 16px; display: flex; flex-direction: column; gap: 12px; height: 100%; overflow: auto; }
.header { display: flex; align-items: center; justify-content: space-between; }
.hero-img { width: 100%; max-height: 260px; border-radius: 12px; }
.meta > * + * { margin-top: 8px; }
.no-image { width: 100%; height: 160px; border-radius: 12px; background: #f3f4f6; display: flex; align-items: center; justify-content: center; color: #6b7280; }
</style>
