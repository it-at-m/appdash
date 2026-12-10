<template>
  <div
    v-if="!isEditing"
    class="d-flex align-center ga-2"
  >
    <slot name="prepend" />

    <v-chip
      v-if="count && count > 0"
      variant="tonal"
      color="primary"
      rounded="lg"
      class="font-weight-bold"
    >
      {{ count }}
    </v-chip>

    <v-btn
      v-if="!readonly"
      icon
      :color="isAddMode ? 'primary' : undefined"
      :title="actionLabel"
      :aria-label="actionLabel"
      @click="isAddMode ? emit('add') : emit('edit')"
    >
      <v-icon
        :size="isAddMode ? undefined : 'small'"
        :icon="isAddMode ? mdiPlus : mdiPencil"
      />
    </v-btn>
  </div>

  <div
    v-else
    class="d-flex align-center ga-1"
  >
    <v-btn
      :icon="mdiCheck"
      :color="STATUS_INDICATORS.SUCCESS"
      :disabled="!canSave || loading"
      :loading="loading"
      :title="t('common.actions.save')"
      :aria-label="t('common.actions.save')"
      @click="emit('save')"
    />

    <v-btn
      :icon="mdiClose"
      :color="STATUS_INDICATORS.ERROR"
      :disabled="loading"
      :title="t('common.actions.cancel')"
      :aria-label="t('common.actions.cancel')"
      @click="emit('cancel')"
    />
  </div>
</template>

<script lang="ts">
export const HeaderActionMode = {
  ADD: "add",
  EDIT: "edit",
} as const;

export type HeaderActionMode =
  (typeof HeaderActionMode)[keyof typeof HeaderActionMode];
</script>

<script setup lang="ts">
import { mdiCheck, mdiClose, mdiPencil, mdiPlus } from "@mdi/js";
import { computed } from "vue";
import { useI18n } from "vue-i18n";

import { STATUS_INDICATORS } from "@/constants";

const {
  isEditing,
  mode = HeaderActionMode.ADD,
  canSave = true,
  loading = false,
  readonly = false,
  count = undefined,
} = defineProps<{
  isEditing: boolean;
  mode?: HeaderActionMode;
  canSave?: boolean;
  loading?: boolean;
  readonly?: boolean;
  count?: number;
}>();

const emit = defineEmits<{
  add: [];
  edit: [];
  save: [];
  cancel: [];
}>();

const { t } = useI18n();

const isAddMode = computed(() => mode === HeaderActionMode.ADD);

const actionLabel = computed(() =>
  isAddMode.value ? t("common.actions.add") : t("common.actions.edit")
);
</script>
