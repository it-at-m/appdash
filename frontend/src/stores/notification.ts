import {
  mdiAlertCircleOutline,
  mdiAlertOutline,
  mdiCheckCircleOutline,
  mdiInformationOutline,
} from "@mdi/js";
import { defineStore } from "pinia";
import { ref } from "vue";

export type NotificationType = "error" | "success" | "warning" | "info";

export interface NotificationItem {
  id: number;
  text: string;
  title?: string;
  type: NotificationType;
  icon: string;
  timeout: number;
  timeoutId?: ReturnType<typeof setTimeout>;
}

export interface PushOptions {
  text: string;
  title?: string;
  color?: string;
  type?: NotificationType;
  icon?: string;
  timeout?: number;
}

const DEFAULT_ICONS: Record<NotificationType, string> = {
  success: mdiCheckCircleOutline,
  error: mdiAlertCircleOutline,
  warning: mdiAlertOutline,
  info: mdiInformationOutline,
};

function resolveNotificationType(options: PushOptions): NotificationType {
  if (options.type) {
    return options.type;
  }

  const color = options.color?.toLowerCase() ?? "";

  if (color.includes("error")) {
    return "error";
  }
  if (color.includes("success")) {
    return "success";
  }
  if (color.includes("warning")) {
    return "warning";
  }

  return "info";
}

export const useNotificationStore = defineStore("notification", () => {
  const notifications = ref<NotificationItem[]>([]);
  let counter = 0;

  function remove(id: number) {
    const index = notifications.value.findIndex((n) => n.id === id);
    if (index !== -1) {
      const item = notifications.value[index];
      if (item) {
        if (item.timeoutId) {
          clearTimeout(item.timeoutId);
        }
        notifications.value.splice(index, 1);
      }
    }
  }

  function notify(
    text: string,
    type: NotificationType = "info",
    title?: string,
    timeout?: number
  ) {
    const id = ++counter;

    const duration = timeout ?? (type === "error" ? -1 : 4000);

    let timeoutId: ReturnType<typeof setTimeout> | undefined;
    if (duration > 0) {
      timeoutId = setTimeout(() => {
        remove(id);
      }, duration);
    }

    notifications.value.push({
      id,
      text,
      title,
      type,
      icon: DEFAULT_ICONS[type],
      timeout: duration,
      timeoutId,
    });

    if (notifications.value.length > 4) {
      const oldestItem = notifications.value[0];
      if (oldestItem) {
        remove(oldestItem.id);
      }
    }
  }

  function push(options: PushOptions) {
    const resolvedType = resolveNotificationType(options);
    notify(options.text, resolvedType, options.title, options.timeout);
  }

  return {
    notifications,
    notify,
    push,
    remove,
    success: (msg: string, title?: string) => notify(msg, "success", title),
    error: (msg: string, title?: string) => notify(msg, "error", title),
    warning: (msg: string, title?: string) => notify(msg, "warning", title),
    info: (msg: string, title?: string) => notify(msg, "info", title),
  };
});
