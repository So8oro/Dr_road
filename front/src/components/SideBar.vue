<template>
  <v-navigation-drawer
    v-model="drawer"
    class="pt-4"
    color="grey-lighten-3"
    expand-on-hover
    permanent
    rail
    width="280"
  >
    <v-list v-model="selectedItem" density="compact" nav>
      <v-list-item
        :active="currentRoute === '/'"
        prepend-icon="mdi-monitor-dashboard"
        title="Dashboard"
        to="/"
        value="dashboard"
      />
      <v-list-item
        :active="currentRoute === '/map'"
        prepend-icon="mdi-map"
        title="Map"
        to="/map"
        value="map"
      />
      <v-list-item
        :active="currentRoute === '/sample'"
        prepend-icon="mdi-star"
        title="Sample"
        to="/sample"
        value="sample"
      />
    </v-list>
  </v-navigation-drawer>
</template>

<script setup>
  import { computed, ref } from 'vue'
  import { useRoute } from 'vue-router'

  // Navigation drawer state
  const drawer = ref(true)

  // Router
  const route = useRoute()

  // Current route path
  const currentRoute = computed(() => route.path)

  // Selected item based on current route
  const selectedItem = computed(() => {
    switch (route.path) {
      case '/': {
        return 'dashboard'
      }
      case '/map': {
        return 'map'
      }
      case '/sample': {
        return 'sample'
      }
      default: {
        return null
      }
    }
  })
</script>

<style lang="scss" scoped>
/* 사이드바 스타일 */
.v-navigation-drawer {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}
</style>
