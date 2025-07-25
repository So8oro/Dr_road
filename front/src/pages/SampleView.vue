<template>
  <div class="pa-6">
    <!-- Buttons -->
    <h2>v-btn</h2>
    <v-btn>Default</v-btn>
    <v-btn variant="outlined">Outlined</v-btn>
    <v-btn variant="tonal">Tonal</v-btn>
    <v-btn variant="text">Text</v-btn>
    <v-btn variant="plain">Plain</v-btn>

    <!-- Cards -->
    <h2>v-card</h2>
    <v-card variant="elevated" class="mb-2">Elevated Card</v-card>
    <v-card variant="outlined" class="mb-2">Outlined Card</v-card>
    <v-card variant="tonal" class="mb-2">Tonal Card</v-card>
    <v-card variant="plain" class="mb-2">Plain Card</v-card>

    <!-- Chips -->
    <h2>v-chip</h2>
    <v-chip>Default</v-chip>
    <v-chip variant="outlined">Outlined</v-chip>
    <v-chip variant="elevated">Elevated</v-chip>
    <v-chip variant="tonal">Tonal</v-chip>
    <v-chip variant="text">Text</v-chip>
    <v-chip variant="plain">Plain</v-chip>

    <!-- Dialogs -->
    <h2>v-dialog</h2>
    <v-dialog v-model="dialog" width="400">
      <template #activator="{ props }">
        <v-btn v-bind="props">Open Dialog</v-btn>
      </template>
      <v-card>
        <v-card-title>Dialog Title</v-card-title>
        <v-card-text>This is a dialog content.</v-card-text>
        <v-card-actions>
          <v-btn @click="dialog = false">Close</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>

    <!-- Dividers -->
    <h2>v-divider</h2>
    <v-divider class="my-4" />

    <!-- Expansion Panels -->
    <h2>v-expansion-panels</h2>
    <v-expansion-panels>
      <v-expansion-panel title="Panel 1" text="Content for panel 1" />
      <v-expansion-panel title="Panel 2" text="Content for panel 2" />
    </v-expansion-panels>

    <!-- Lists -->
    <h2>v-list</h2>
    <v-list variant="tonal">
      <v-list-item title="Item 1" subtitle="Subtitle 1" />
      <v-list-item title="Item 2" subtitle="Subtitle 2" />
    </v-list>

    <!-- Menus -->
    <h2>v-menu</h2>
    <v-menu>
      <template #activator="{ props }">
        <v-btn v-bind="props">Open Menu</v-btn>
      </template>
      <v-list>
        <v-list-item title="Menu Item 1" />
        <v-list-item title="Menu Item 2" />
      </v-list>
    </v-menu>

    <!-- Overlays -->
    <h2>v-overlay</h2>
    <v-overlay :model-value="true" opacity="0.05">
      <v-btn>Overlay Content</v-btn>
    </v-overlay>

    <!-- Sheets -->
    <h2>v-sheet</h2>
    <v-sheet elevation="1" class="pa-4 mb-2">Elevated Sheet</v-sheet>
    <v-sheet variant="outlined" class="pa-4 mb-2">Outlined Sheet</v-sheet>
    <v-sheet variant="tonal" class="pa-4 mb-2">Tonal Sheet</v-sheet>

    <!-- Toolbars -->
    <h2>v-toolbar</h2>
    <v-toolbar title="Toolbar Title" variant="flat">
      <template #append>
        <v-btn icon="$vuetify" />
      </template>
    </v-toolbar>

    <!-- Tooltips -->
    <h2>v-tooltip</h2>
    <v-tooltip text="Tooltip text">
      <template #activator="{ props }">
        <v-btn v-bind="props">Hover me</v-btn>
      </template>
    </v-tooltip>

    <!-- Floating Action Button -->
    <h2>Floating Action Button</h2>
    <v-btn icon="$vuetify" class="fab" color="primary" fab />

    <!-- Form Inputs & Controls -->
    <h2>Form Inputs & Controls</h2>

    <v-text-field label="Text Field" variant="outlined" />
    <v-text-field label="Text Field"/>
    <v-textarea label="Textarea" variant="outlined" />
    <v-select label="Select" :items="['California', 'Colorado', 'Florida', 'Georgia', 'Texas', 'Wyoming']"></v-select>
    <v-autocomplete :items="['Apple', 'Banana', 'Cherry']" label="Autocomplete" variant="outlined" />
    <v-combobox label="Combobox" :items="['California', 'Colorado', 'Florida', 'Georgia', 'Texas', 'Wyoming']"/>
    <v-checkbox label="Checkbox" v-model="checkbox" />
    <v-radio-group v-model="radio">
      <v-radio label="Radio 1" value="1" />
      <v-radio label="Radio 2" value="2" />
    </v-radio-group>
    <v-switch label="Switch" v-model="switchVal" />
    <v-slider v-model="slider" :max="100" label="Slider" />
    <v-range-slider v-model="range" :max="100" label="Range Slider" />
    <v-file-input label="File Input" variant="outlined" />
  </div>
</template>

<script setup>
import { ref } from 'vue'

const dialog = ref(false)
const checkbox = ref(false)
const radio = ref('1')
const switchVal = ref(true)
const slider = ref(50)
const range = ref([20, 80])
</script>

<style scoped>
.fab {
  position: fixed;
  bottom: 16px;
  right: 16px;
}
</style>