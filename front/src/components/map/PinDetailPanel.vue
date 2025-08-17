<template>
  <v-navigation-drawer
    v-model="open"
    color="transparent"
    elevation="0"
    location="right"
    :scrim="false"
    width="380"
  >
    <v-card class="drawer-card" color="transparent" flat>
      <div class="drawer-content">
        <div class="header">
          <div class="title-wrap">
            <v-icon class="mr-1" color="primary" size="20">mdi-map-marker</v-icon>
            <h3>핀 상세</h3>
          </div>
          <v-btn icon="mdi-close" variant="text" @click="$emit('close')" />
        </div>

        <div v-if="detailLoading" class="py-8">
          <v-skeleton-loader class="hero-img" type="image" />
        </div>

        <template v-else-if="detail">
          <template v-if="detail.imageUrl && !imgError">
            <v-img
              aspect-ratio="16/9"
              class="hero-img"
              cover
              :src="detail.imageUrl"
              @error="imgError = true"
            >
              <template #placeholder>
                <v-skeleton-loader class="hero-img" type="image" />
              </template>
            </v-img>
          </template>
          <div v-else class="no-image">이미지를 불러올 수 없습니다</div>

          <v-divider class="my-3" />

          <div class="meta-grid">
            <div class="meta-item">
              <span class="label">carline_id</span>
              <span class="value">{{ detail.carlineId }}</span>
            </div>
            <div class="meta-item">
              <span class="label">section_id</span>
              <span class="value">{{ detail.sectionId }}</span>
            </div>
            <div class="meta-item">
              <span class="label">위도</span>
              <span class="value">{{ detail.latitude }}</span>
            </div>
            <div class="meta-item">
              <span class="label">경도</span>
              <span class="value">{{ detail.longitude }}</span>
            </div>
          </div>

          <div class="actions">
            <v-btn
              v-if="detail.imageUrl"
              color="primary"
              :href="detail.imageUrl"
              rel="noopener"
              rounded="lg"
              size="small"
              target="_blank"
              variant="flat"
            >원본 이미지 열기</v-btn>
          </div>
        </template>

        <div v-else class="empty">
          <v-icon class="mb-2" color="grey">mdi-information-outline</v-icon>
          <div>핀을 선택해주세요.</div>
        </div>
      </div>
    </v-card>
  </v-navigation-drawer>
</template>

<script setup>
  import { computed, ref } from 'vue'
  import { useMapStore } from '@/stores/map'

  const emit = defineEmits(['close'])
  const store = useMapStore()

  const open = computed({
    get: () => !!store.selectedPin,
    set: v => {
      if (!v) emit('close')
    },
  })

  const detail = computed(() => store.detail)
  const detailLoading = computed(() => store.detailLoading)
  const imgError = ref(false)
</script>

<style scoped>
.drawer-card {
  height: 100%;
  background: linear-gradient(135deg, rgba(255,255,255,0.65), rgba(255,255,255,0.35));
  border: 1px solid rgba(255,255,255,0.55);
  box-shadow: 0 10px 30px rgba(0,0,0,0.15);
  backdrop-filter: saturate(160%) blur(14px);
  -webkit-backdrop-filter: saturate(160%) blur(14px);
}
.drawer-content { padding: 16px; display: flex; flex-direction: column; gap: 12px; height: 100%; overflow: auto; }
.header { display: flex; align-items: center; justify-content: space-between; }
.title-wrap { display: inline-flex; align-items: center; gap: 6px; }
.hero-img { width: 100%; max-height: 260px; border-radius: 12px; }
.meta-grid {
  display: grid; grid-template-columns: 1fr; gap: 8px;
}
.meta-item { display: flex; justify-content: space-between; align-items: center; padding: 12px 14px; border-radius: 12px; background: rgba(255,255,255,0.98); border: 1px solid rgba(0,0,0,0.06); }
.label { color: rgba(0,0,0,0.72); font-size: 12px; font-weight: 600; }
.value { color: rgba(0,0,0,0.9); font-weight: 700; letter-spacing: .2px; }
.no-image { width: 100%; height: 160px; border-radius: 12px; background: #f3f4f6; display: flex; align-items: center; justify-content: center; color: #6b7280; }
.actions { margin-top: 8px; }
.empty { color: #6b7280; display: flex; flex-direction: column; align-items: center; justify-content: center; height: 100%; }
</style>
