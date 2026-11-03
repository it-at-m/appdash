<template>
  <div
    v-if="!isEditing"
    class="d-flex align-center ga-2"
  >
    <slot name="prepend" />

    <v-chip
      v-if="count !== undefined && count > 0"
      variant="tonal"
      color="primary"
      rounded="lg"
      class="font-weight-bold"
    >
      {{ count }}
    </v-chip>

    <v-btn
      icon
      :color="mode === 'add' ? 'primary' : undefined"
      :title="
        mode === 'add' ? t('common.actions.add') : t('common.actions.edit')
      "
      :aria-label="
        mode === 'add' ? t('common.actions.add') : t('common.actions.edit')
      "
      @click="mode === 'add' ? emit('add') : emit('edit')"
    >
      <v-icon
        :size="mode === 'add' ? undefined : 'small'"
        :icon="mode === 'add' ? mdiPlus : mdiPencil"
      />
    </v-btn>
  </div>

  <div
    v-else
    class="d-flex align-center ga-1"
  >
    <v-btn
      icon
      color="success"
      :disabled="!canSave || loading"
      :loading="loading"
      :title="t('common.actions.save')"
      :aria-label="t('common.actions.save')"
      @click="emit('save')"
    >
      <v-icon :icon="mdiCheck" />
    </v-btn>

    <v-btn
      icon
      color="error"
      :disabled="loading"
      :title="t('common.actions.cancel')"
      :aria-label="t('common.actions.cancel')"
      @click="emit('cancel')"
    >
      <v-icon :icon="mdiClose" />
    </v-btn>
  </div>
</template>

<script setup lang="ts">
import { mdiCheck, mdiClose, mdiPencil, mdiPlus } from "@mdi/js";
import { useI18n } from "vue-i18n";

interface Props {
  isEditing: boolean;
  mode?: "add" | "edit";
  canSave?: boolean;
  loading?: boolean;
  count?: number;
}

withDefaults(defineProps<Props>(), {
  mode: "add",
  canSave: true,
  loading: false,
  count: undefined,
});

const emit = defineEmits<{
  add: [];
  edit: [];
  save: [];
  cancel: [];
}>();

const { t } = useI18n();
</script>
