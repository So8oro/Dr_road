<template>
  <div class="page-wrap">
    <KakaoMap
      :auto-radius="true"
      :bubbles="bubbles"
      :center="center"
      :level="9"
      :markers="markers"
      :show-radius="false"
      @center-changed="onCenterChanged"
      @map-click="onMapClick"
      @marker-click="onMarkerClick"
      @radius-changed="onRadiusChanged"
    >
      <template #controls>
        <v-card class="panel-card" elevation="2" rounded="lg">
          <v-card-text class="pa-3">
            <div class="row">
              <label>반경(m)</label>
              <input
                v-model.number="radius"
                disabled
                min="100"
                step="100"
                type="number"
              >
            </div>
            <div class="row subtle">
              <v-chip class="mode-chip" size="small" variant="flat">{{ modeLabel }}</v-chip>
            </div>
          </v-card-text>
        </v-card>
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

  /** 임계값: 이 반경(m) 이상이면 버블, 미만이면 핀 */
  const MODE_RADIUS_THRESHOLD = 4000
  /** 디바운스(ms): 드래그/줌 종료 후 N ms 뒤에 조회 */
  const RELOAD_DEBOUNCE = 250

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

  const modeLabel = computed(() =>
    radius.value >= MODE_RADIUS_THRESHOLD ? '버블(집계)' : '핀(상세)',
  )

  function onMapClick () {
    // 선택 해제 → 패널 닫힘
    mapStore.setSelectedPin(null)
    mapStore.clearDetail()
  // 필요시 포커스/하이라이트도 해제
  }

  function onCenterChanged (next) {
    center.value = next
    scheduleReload()
  }

  function onRadiusChanged (next) {
    radius.value = next
    scheduleReload()
  }

  /** 최신 요청만 반영을 위한 Abort/시퀀스 관리 */
  let reloadAbort, detailAbort, debounceTimer
  let lastSeq = 0
  /** 소폭 이동/줌시 중복 호출 방지 (간단 캐시 키) */
  let lastFetchKey = ''

  function buildKey () {
    // 중심 4자리 반올림(≈11m), 반경 100m 단위
    const q = (n, p) => Math.round(n * 10 ** p) / 10 ** p
    const qLat = q(center.value.lat, 4)
    const qLng = q(center.value.lng, 4)
    const qR = Math.round(radius.value / 100) * 100
    const mode = radius.value >= MODE_RADIUS_THRESHOLD ? 'bubble' : 'pin'
    return `${mode}:${qLat},${qLng},r=${qR}`
  }

  function scheduleReload () {
    clearTimeout(debounceTimer)
    debounceTimer = setTimeout(() => {
      reload()
    }, RELOAD_DEBOUNCE)
  }

  async function reload () {
    const key = buildKey()
    if (key === lastFetchKey) return // 유사 범위 재요청 방지
    lastFetchKey = key

    try {
      // 이전 조회 취소
      reloadAbort?.abort()
      reloadAbort = new AbortController()

      loading.value = true
      const seq = ++lastSeq

      if (radius.value >= MODE_RADIUS_THRESHOLD) {
        // === 버블 조회 ===
        const res = await fetchBubbles(
          center.value.lat, center.value.lng, radius.value,
          { signal: reloadAbort.signal },
        )
        if (seq !== lastSeq) return // 최신요청만 반영
        bubbles.value = res.data || []
        markers.value = [] // 버블 모드에서는 마커 숨김
      } else {
        // === 핀(상세 좌표) 조회 ===
        const res = await fetchDamagedLanes(
          center.value.lat, center.value.lng, radius.value,
          { signal: reloadAbort.signal }, // ← opts 지원 (아래 mapService 수정)
        )
        if (seq !== lastSeq) return
        markers.value = normalizeMarkers(res)
        bubbles.value = [] // 핀 모드에서는 버블 숨김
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
      detailAbort?.abort()
      detailAbort = new AbortController()

      mapStore.setDetailLoading(true)
      const detail = await fetchPinDetail(point.carlineId, { signal: detailAbort.signal })
      mapStore.setDetail(detail)
    } catch (error) {
      if (error?.name !== 'AbortError') {
        console.error(error)
        mapStore.setDetailError(error?.message || '상세 조회 실패')
      }
    } finally {
      mapStore.setDetailLoading(false)
    }
  }

  // 첫 로드 시 1회 조회
  reload()
</script>

<style scoped>
.page-wrap { height: 100vh; position: relative; }
.panel-card {
  background: linear-gradient(135deg, rgba(255,255,255,0.65), rgba(255,255,255,0.35));
  border: 1px solid rgba(255,255,255,0.55);
  box-shadow: 0 10px 30px rgba(0,0,0,0.15);
  backdrop-filter: saturate(160%) blur(14px);
  -webkit-backdrop-filter: saturate(160%) blur(14px);
}
.row { display: flex; gap: 10px; align-items: center; justify-content: space-between; }
.row.subtle { margin-top: 6px; font-size: 12px; opacity: .9; }
label { color: rgba(0,0,0,0.72); font-weight: 600; }
input[type="number"] {
  width: 110px; text-align: right;
  background: transparent; border: none; outline: none; padding: 0;
  color: rgba(0,0,0,0.9); font-weight: 700; font-size: 16px;
  font-variant-numeric: tabular-nums; letter-spacing: .2px;
}
/* Remove native number spinners */
input[type="number"]::-webkit-outer-spin-button,
input[type="number"]::-webkit-inner-spin-button { -webkit-appearance: none; margin: 0; }
input[type="number"] { -moz-appearance: textfield; }
.mode-chip {
  background: rgba(25,118,210,0.16) !important;
  color: #0b5cad !important;
  border: 1px solid rgba(25,118,210,0.35);
  backdrop-filter: blur(6px);
  -webkit-backdrop-filter: blur(6px);
  font-weight: 600;
}
.loading-overlay {
  position: absolute; inset: 0; display: flex;
  align-items: center; justify-content: center; pointer-events: none;
}
.overlay-spinner {
  width: 48px; height: 48px; border: 4px solid rgba(25,118,210,0.25);
  border-top-color: #1976d2; border-radius: 50%; animation: spin 1s linear infinite;
}
@keyframes spin { to { transform: rotate(360deg); } }
</style>
