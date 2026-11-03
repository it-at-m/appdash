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

import { getAvatarHref } from "@/api/ad2imageavatar-client";
import fallbackAvatar from "@/assets/logo.min.svg";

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

const hasError = ref(false);

const avatarUrl = computed(() => {
  if (hasError.value || import.meta.env.DEV) {
    return fallbackAvatar;
  }
  return getAvatarHref(username, avatarMode, avatarSize);
});

const altText = computed(() => `Bild von ${username}`);
</script>
