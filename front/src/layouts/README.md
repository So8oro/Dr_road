# Layouts

Layouts are reusable components that wrap around pages. They are used to provide a consistent look and feel across multiple pages.

## Usage

### Default Layout (`default.vue`)
- Applied to all pages automatically
- Contains SideBar and main content area
- Uses `<router-view />` to render page content

### Custom Layouts
- Create new layout files for different page types
- Use `<router-view />` to render page content
- Layouts can be nested and composed

## File Structure
```
layouts/
├── default.vue      # Default layout for all pages
├── admin.vue        # Admin-specific layout (example)
└── auth.vue         # Authentication layout (example)
```

## Page Layout Assignment
```vue
<!-- In page components -->
<template>
  <div>
    <!-- Page content -->
  </div>
</template>

<script setup>
// Layout is automatically applied based on file structure
// or can be explicitly set using defineOptions
defineOptions({
  layout: 'admin' // Use admin layout instead of default
})
</script>
```

Full documentation for this feature can be found in the Official [vite-plugin-vue-layouts-next](https://github.com/loicduong/vite-plugin-vue-layouts-next) repository.
