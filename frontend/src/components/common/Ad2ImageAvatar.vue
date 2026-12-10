<template>
  <v-avatar
    :size="size"
    rounded="x-lg"
  >
    <v-img
      :src="avatarUrl"
      :alt="altText"
      cover
      @error="hasError = true"
    />
  </v-avatar>
</template>

<script setup lang="ts">
import { computed, ref } from "vue";
import { useI18n } from "vue-i18n";

import { getAvatarHref } from "@/api/ad2imageavatar-client";
import fallbackAvatar from "@/assets/account.min.svg";

const {
  username,
  avatarMode = "fallbackGeneric",
  avatarSize = "64",
  size = 36,
} = defineProps<{
  username: string;
  avatarMode?: string;
  avatarSize?: string;
  size?: number | string;
}>();

const { t } = useI18n();
const hasError = ref(false);

const avatarUrl = computed(() => {
  if (hasError.value || import.meta.env.DEV) {
    return fallbackAvatar;
  }
  return getAvatarHref(username, avatarMode, avatarSize);
});

const altText = computed(() => t("common.userAvatarAlt", { username }));
</script>
