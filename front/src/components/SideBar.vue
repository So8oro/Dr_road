<template>
    <div>
        <v-navigation-drawer
            class="pt-4"
            color="grey-lighten-3"
            expand-on-hover
            permanent
            rail>
            <v-list density="compact" nav>
                <v-list-item
                    prepend-icon="mdi-monitor-dashboard"
                    title="Dashboard"
                    value="dashboard"
                    to="/"
                ></v-list-item>
                <v-list-item
                    prepend-icon="mdi-map"
                    title="Map"
                    value="map"
                    to="/map"
                ></v-list-item>
                <v-list-item
                    prepend-icon="mdi-star"
                    title="Sample"
                    value="sample"
                    to="/sample"
                ></v-list-item>
            </v-list>
        </v-navigation-drawer>
    </div>
</template>

<script setup>

</script>

<style lang="scss" scoped>

</style>