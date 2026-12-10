<template>
  <v-dialog
    v-model="model"
    persistent
    max-width="500"
  >
    <template #activator="{ props: open }">
      <v-btn
        v-if="buttontext"
        v-bind="open"
        :text="buttontext"
      />
      <v-btn
        v-else-if="icontext"
        icon
        :title="iconLabel || undefined"
        :aria-label="iconLabel || undefined"
        v-bind="open"
      >
        <v-icon :icon="icontext" />
      </v-btn>
    </template>

    <v-card
      :title="dialogtitle"
      :text="dialogtext"
    >
      <v-card-actions>
        <v-spacer />
        <v-btn @click="no">
          {{ t("common.actions.no") }}
        </v-btn>
        <v-btn
          variant="elevated"
          @click="yes"
        >
          {{ t("common.actions.yes") }}
        </v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>
</template>

<script setup lang="ts">
import { useI18n } from "vue-i18n";

defineProps<{
  buttontext?: string;
  icontext?: string;
  iconLabel?: string;
  dialogtitle: string;
  dialogtext: string;
}>();

const emit = defineEmits<{
  no: [];
  yes: [];
}>();

const model = defineModel<boolean>({ default: false });

const { t } = useI18n();

function no(): void {
  emit("no");
}

function yes(): void {
  emit("yes");
}
</script>
