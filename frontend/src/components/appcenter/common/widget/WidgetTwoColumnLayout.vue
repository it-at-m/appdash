<template>
  <div
    class="d-flex flex-column flex-md-row fill-height align-stretch ga-2 ga-md-4 overflow-hidden"
  >
    <div class="flex-grow-1 w-100 w-md-50 d-flex flex-column overflow-y-auto">
      <slot name="left" />
    </div>

    <v-divider
      vertical
      class="d-none d-md-block my-1 align-self-stretch"
    />
    <v-divider class="d-md-none my-1" />

    <div class="flex-grow-1 w-100 w-md-50 d-flex flex-column overflow-y-auto">
      <slot name="right" />
    </div>
  </div>
</template>
