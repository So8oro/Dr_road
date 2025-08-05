<template>
  <div>
    <v-navigation-drawer
      class="pt-4"
      color="grey-lighten-3"
      expand-on-hover
      permanent
      rail
    >
      <v-list density="compact" nav>
        <v-list-item
          prepend-icon="mdi-monitor-dashboard"
          title="Dashboard"
          to="/"
          value="dashboard"
        />
        <v-list-item
          prepend-icon="mdi-map"
          title="Map"
          to="/map"
          value="map"
        />
        <v-list-item
          prepend-icon="mdi-star"
          title="Sample"
          to="/sample"
          value="sample"
        />
      </v-list>
    </v-navigation-drawer>
  </div>
</template>

<script setup>

</script>

<style lang="scss" scoped>

</style>
