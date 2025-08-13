<template>
  <div class="kakao-map-root">
    <div ref="mapContainer" class="map-container" />

    <div class="map-controls">
      <slot name="controls" />
    </div>

    <div v-if="errorMessage" class="map-error">
      {{ errorMessage }}
    </div>
  </div>

</template>

<script setup>
  import { onBeforeUnmount, onMounted, ref, watch } from 'vue'

  const props = defineProps({
    center: {
      type: Object,
      default: () => ({ lat: 37.421_521, lng: 126.978_012 }),
    },
    level: {
      type: Number,
      default: 5,
    },
    markers: {
      // Array<{ lat:number, lng:number, sectionId?: number }>
      type: Array,
      default: () => [],
    },
    bubbles: {
      // Array<{ city: string, latitude: number, longitude: number, count: number }>
      type: Array,
      default: () => [],
    },
    // 반경 원 표시 여부
    showRadius: {
      type: Boolean,
      default: true,
    },
    // 맵 뷰(중심/줌)에 따라 반경을 자동 계산할지 여부
    autoRadius: {
      type: Boolean,
      default: true,
    },
    // autoRadius=false일 때 사용할 반경(m)
    radius: {
      type: Number,
      default: 500,
    },
  })

  const emit = defineEmits(['map-ready', 'center-changed', 'radius-changed', 'marker-click', 'map-click'])

  const mapContainer = ref(null)
  let mapInstance = null
  let markerObjects = []
  let bubbleObjects = [] // New: Store bubble overlays
  const errorMessage = ref('')
  let radiusCircle = null
  let suppressNextMapClick = false
  let currentRadius = props.radius // New: Track current radius

  function loadKakaoScript () {
    return new Promise((resolve, reject) => {
      if (window.kakao?.maps) {
        resolve()
        return
      }
      const script = document.createElement('script')
      const appKey = import.meta.env.VITE_KAKAO_MAP_APP_KEY
      if (!appKey) {
        errorMessage.value = '카카오 맵 APP KEY가 설정되지 않았습니다. .env에 VITE_KAKAO_MAP_APP_KEY를 설정하고 서버를 재시작하세요.'
        reject(new Error('APP KEY missing'))
        return
      }
      script.src = `https://dapi.kakao.com/v2/maps/sdk.js?appkey=${appKey}&autoload=false`
      script.async = true
      script.onerror = () => {
        errorMessage.value = 'Kakao Maps SDK 로드 실패 (네트워크 또는 도메인 허용 설정 확인)'
        reject(new Error('Kakao Maps SDK 로드 실패'))
      }
      document.head.append(script)
      script.addEventListener('load', () => {
        window.kakao.maps.load(() => resolve())
      })
    })
  }

  function createMap () {
    const centerLatLng = new window.kakao.maps.LatLng(props.center.lat, props.center.lng)
    mapInstance = new window.kakao.maps.Map(mapContainer.value, {
      center: centerLatLng,
      level: props.level,
    })
    window.kakao.maps.event.addListener(mapInstance, 'click', mouseEvent => {
      if (suppressNextMapClick) return
      const ll = mouseEvent.latLng
      emit('map-click', { lat: ll.getLat(), lng: ll.getLng() })
    })

    window.kakao.maps.event.addListener(mapInstance, 'center_changed', () => {
      const center = mapInstance.getCenter()
      emit('center-changed', { lat: center.getLat(), lng: center.getLng() })
      if (props.autoRadius) updateAutoRadius()
      updateMapDisplay() // New: Call to update map display
    })

    window.kakao.maps.event.addListener(mapInstance, 'zoom_changed', () => {
      if (props.autoRadius) updateAutoRadius()
      updateMapDisplay() // New: Call to update map display
    })

    emit('map-ready', mapInstance)
  }

  function clearMarkers () {
    for (const m of markerObjects) m.setMap(null)
    markerObjects = []
  }

  function renderMarkers (markers) {
    if (!mapInstance || !window.kakao?.maps) return
    clearMarkers()
    for (const point of markers) {
      const position = new window.kakao.maps.LatLng(point.lat, point.lng)
      const marker = new window.kakao.maps.Marker({ position })
      marker.setMap(mapInstance)
      // 클릭 이벤트 → 부모로 point 정보 전달
      window.kakao.maps.event.addListener(marker, 'click', () => {
        suppressNextMapClick = true
        emit('marker-click', point)
        // 다음 틱에 해제 (중복 맵클릭 방지)
        setTimeout(() => {
          suppressNextMapClick = false
        }, 0)
      })
      markerObjects.push(marker)
    }
  }

  function clearBubbles () {
    for (const b of bubbleObjects) b.setMap(null)
    bubbleObjects = []
  }

  function renderBubbles (bubbles) {
    if (!mapInstance || !window.kakao?.maps) return
    clearBubbles()
    for (const bubble of bubbles) {
      const position = new window.kakao.maps.LatLng(bubble.latitude, bubble.longitude)
      const content = `<div class="custom-bubble" style="padding: 8px; background-color: #007bff; color: white; border-radius: 20px; text-align: center; font-weight: bold; white-space: nowrap; box-shadow: 0 2px 4px rgba(0,0,0,0.2);">
                        <div style="font-size: 14px;">${bubble.city}</div>
                        <div style="font-size: 18px;">${bubble.count}</div>
                      </div>`
      const customOverlay = new window.kakao.maps.CustomOverlay({
        position: position,
        content: content,
        yAnchor: 1, // To position the overlay correctly
      })
      customOverlay.setMap(mapInstance)
      bubbleObjects.push(customOverlay)
    }
  }

  function updateMapDisplay () {
    // 4km = 4000m
    if (currentRadius >= 4000) {
      clearMarkers()
      renderBubbles(props.bubbles)
    } else {
      clearBubbles()
      renderMarkers(props.markers)
    }
  }

  function toRadians (deg) {
    return (deg * Math.PI) / 180
  }

  function haversineMeters (lat1, lng1, lat2, lng2) {
    const R = 6_371_000
    const dLat = toRadians(lat2 - lat1)
    const dLng = toRadians(lng2 - lng1)
    const a
      = Math.sin(dLat / 2) * Math.sin(dLat / 2)
        + Math.cos(toRadians(lat1)) * Math.cos(toRadians(lat2))
        * Math.sin(dLng / 2) * Math.sin(dLng / 2)
    const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
    return R * c
  }

  function computeRadiusFromMap () {
    if (!mapInstance) return props.radius
    const center = mapInstance.getCenter()
    const bounds = mapInstance.getBounds()
    const ne = bounds.getNorthEast()
    // 중심에서 화면 **오른쪽 경계(동쪽)**까지의 **수평 거리** ≈ 반경
    const meters = haversineMeters(center.getLat(), center.getLng(), center.getLat(), ne.getLng())
    return Math.max(1, Math.round(meters))
  }

  function drawRadiusCircle (radiusMeters) {
    if (!props.showRadius || !mapInstance) return
    const center = mapInstance.getCenter()
    const options = {
      center,
      radius: radiusMeters,
      strokeWeight: 2,
      strokeColor: '#1E88E5',
      strokeOpacity: 0.9,
      strokeStyle: 'solid',
      fillColor: '#1E88E5',
      fillOpacity: 0.15,
    }
    if (radiusCircle) {
      radiusCircle.setOptions(options)
    } else {
      radiusCircle = new window.kakao.maps.Circle(options)
      radiusCircle.setMap(mapInstance)
    }
  }

  function updateAutoRadius () {
    const r = computeRadiusFromMap()
    currentRadius = r // New: Update currentRadius
    emit('radius-changed', r)
    drawRadiusCircle(r)
    updateMapDisplay() // New: Call to update map display
  }

  onMounted(async () => {
    try {
      await loadKakaoScript()
      createMap()
      renderMarkers(props.markers)
      if (props.autoRadius) updateAutoRadius()
      else {
        drawRadiusCircle(props.radius)
        currentRadius = props.radius // New: Initialize currentRadius
      }
      updateMapDisplay() // New: Initial call to update map display
    } catch (error) {
      // errorMessage already set in loader
      console.error(error)
    }
  })

  onBeforeUnmount(() => {
    clearMarkers()
    mapInstance = null
  })

  watch(() => props.markers, next => {
    // Only render markers if the radius is less than 4km
    if (currentRadius < 4000) {
      renderMarkers(next || [])
    }
  }, { deep: true })

  watch(() => props.bubbles, next => {
    // Only render bubbles if the radius is 4km or more
    if (currentRadius >= 4000) {
      renderBubbles(next || [])
    }
  }, { deep: true })

  watch(() => props.center, next => {
    if (!mapInstance || !next) return
    const center = new window.kakao.maps.LatLng(next.lat, next.lng)
    mapInstance.setCenter(center)
    if (props.autoRadius) updateAutoRadius()
    else drawRadiusCircle(props.radius)
    updateMapDisplay() // New: Call to update map display
  })

  watch(() => props.radius, next => {
    if (!mapInstance || props.autoRadius) return
    drawRadiusCircle(next)
    currentRadius = next // New: Update currentRadius
    updateMapDisplay() // New: Call to update map display
  })
</script>

<style scoped>
.kakao-map-root {
  position: relative;
  width: 100%;
  height: 100%;
}
.map-container {
  width: 100%;
  height: 100%;
  min-height: 520px;
}
.map-controls {
  position: absolute;
  top: 12px;
  left: 12px;
  z-index: 5;
}
.map-error {
  position: absolute;
  bottom: 10px;
  left: 10px;
  background: rgba(255, 255, 255, 0.95);
  color: #d32f2f;
  padding: 6px 10px;
  border-radius: 6px;
  box-shadow: 0 2px 6px rgba(0,0,0,0.15);
}
</style>
