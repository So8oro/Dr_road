<template>
  <div class="page-wrap">
    <KakaoMap
      :auto-radius="true"
      :bubbles="bubbles"
      :center="center"
      :level="5"
      :markers="markers"
      :show-radius="false"
      @center-changed="onCenterChanged"
      @map-click="onMapClick"
      @marker-click="onMarkerClick"
      @radius-changed="onRadiusChanged"
    >
      <template #controls>
        <div class="panel">
          <div class="row">
            <label>반경(m)</label>
            <input
              v-model.number="radius"
              disabled
              min="100"
              step="100"
              type="number"
            >
            <button class="reload-btn" :disabled="loading" @click="reload">
              <span v-if="loading" class="btn-spinner" />
              <span>{{ loading ? '조회 중...' : '현재 반경으로 조회' }}</span>
            </button>
          </div>
        </div>
      </template>
    </KakaoMap>
    <div v-if="loading" class="loading-overlay">
      <div class="overlay-spinner" />
    </div>
    <PinDetailPanel @close="selectedPin = null" />
  </div>
</template>

<script setup>
  import { computed, ref } from 'vue'
  import KakaoMap from '@/components/map/KakaoMap.vue'
  import PinDetailPanel from '@/components/map/PinDetailPanel.vue'
  import { fetchBubbles, fetchDamagedLanes, fetchPinDetail, normalizeMarkers } from '@/services/mapService'
  import { useMapStore } from '@/stores/map'

  const center = ref({ lat: 37.5665, lng: 126.978 })
  const radius = ref(500)
  const markers = ref([])
  const bubbles = ref([])
  const loading = ref(false)
  const mapStore = useMapStore()
  const selectedPin = computed({
    get: () => mapStore.selectedPin,
    set: v => mapStore.setSelectedPin(v),
  })

  function onMapClick () {
    // 선택 해제 → 패널 닫힘
    mapStore.setSelectedPin(null)
    mapStore.clearDetail()
  // 필요시 포커스/하이라이트도 해제
  }

  function onCenterChanged (next) {
    center.value = next
  }

  function onRadiusChanged (next) {
    radius.value = next
  }

  let reloadAbort, detailAbort

  async function reload () {
    try {
      reloadAbort?.abort()
      reloadAbort = new AbortController()

      loading.value = true

      if (radius.value >= 4000) {
        // Fetch bubbles
        const res = await fetchBubbles(
          center.value.lat, center.value.lng, radius.value,
          { signal: reloadAbort.signal },
        )
        bubbles.value = res.data || []
        markers.value = [] // Clear markers when showing bubbles
      } else {
        // Fetch markers
        const res = await fetchDamagedLanes(
          center.value.lat, center.value.lng, radius.value,
          { signal: reloadAbort.signal }, // <- 서비스에서 지원하도록 옵션 추가 권장
        )
        markers.value = normalizeMarkers(res)
        bubbles.value = [] // Clear bubbles when showing markers
      }
    } catch (error) {
      if (error?.name !== 'AbortError') {
        console.error(error)
        alert(error.message || '조회 실패')
      }
    } finally {
      loading.value = false
    }
  }

  async function onMarkerClick (point) {
    if (!point?.carlineId) return
    mapStore.setSelectedPin(point)
    mapStore.clearDetail()

    try {
      mapStore.setDetailLoading(true)
      const detail = await fetchPinDetail(point.carlineId) // ✅ {carlineId, sectionId, imageUrl}
      mapStore.setDetail(detail)
    } catch (error) {
      console.error(error)
      mapStore.setDetailError(error?.message || '상세 조회 실패')
    } finally {
      mapStore.setDetailLoading(false)
    }
  }

  // 첫 로드 시 조회
  reload()
</script>

<style scoped>
.page-wrap {
  height: calc(100vh - 64px);
}
.panel {
  background: rgba(255,255,255,0.95);
  padding: 8px 10px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.15);
}
.row {
  display: flex;
  gap: 8px;
  align-items: center;
}
input[type="number"] {
  width: 110px;
}
.reload-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  border: 1px solid #1976d2;
  background: #1976d2;
  color: #fff;
  border-radius: 6px;
}
.reload-btn:disabled { opacity: 0.7; cursor: not-allowed; }
.btn-spinner {
  width: 16px; height: 16px;
  border: 2px solid rgba(255,255,255,0.5);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

.loading-overlay {
  position: absolute;
  inset: 64px 0 0 256px; /* approximate to account for layout sidebar/header; adjust if needed */
  display: flex;
  align-items: center;
  justify-content: center;
  pointer-events: none;
}
.overlay-spinner {
  width: 48px; height: 48px;
  border: 4px solid rgba(25,118,210,0.25);
  border-top-color: #1976d2;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin { to { transform: rotate(360deg); } }

/* 임시: 사이드 상세 패널을 layout의 drawer 오른쪽에 오버레이로 표시 */
.detail-panel {
  position: fixed;
  top: 64px;
  right: 0;
  width: 320px;
  height: calc(100vh - 64px);
  background: #fff;
  box-shadow: -2px 0 8px rgba(0,0,0,0.15);
  padding: 12px;
}
</style>
