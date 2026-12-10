<template>
  <div class="two-col-layout fill-height align-stretch overflow-hidden">
    <div class="two-col-pane d-flex flex-column overflow-y-auto">
      <slot name="left" />
    </div>

    <v-divider class="two-col-divider--horizontal my-1" />
    <v-divider
      vertical
      class="two-col-divider--vertical my-1 align-self-stretch"
    />

    <div class="two-col-pane d-flex flex-column overflow-y-auto">
      <slot name="right" />
    </div>
  </div>
</template>

<style scoped>
.two-col-layout {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.two-col-pane {
  flex: 1 1 auto;
  width: 100%;
  min-width: 0;
}

.two-col-divider--vertical {
  display: none;
}

@container widget-card (min-width: 480px) {
  .two-col-layout {
    flex-direction: row;
    gap: 16px;
  }

  .two-col-pane {
    width: 50%;
  }

  .two-col-divider--horizontal {
    display: none;
  }

  .two-col-divider--vertical {
    display: block;
  }
}
</style>
