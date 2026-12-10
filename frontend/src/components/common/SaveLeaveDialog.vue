<template>
  <yes-no-dialog
    v-model="showDialog"
    :dialogtitle="title ?? t('common.unsavedChanges.title')"
    :dialogtext="text ?? t('common.unsavedChanges.text')"
    @yes="leave"
    @no="cancel"
  />
</template>

<script setup lang="ts">
import { useI18n } from "vue-i18n";

import YesNoDialog from "@/components/common/YesNoDialog.vue";
import { useSaveLeave } from "@/composables/useSaveLeave";

const {
  dirty,
  title = undefined,
  text = undefined,
} = defineProps<{
  dirty: boolean;
  title?: string;
  text?: string;
}>();

const { t } = useI18n();
const { showDialog, cancel, leave } = useSaveLeave(() => dirty);
</script>
