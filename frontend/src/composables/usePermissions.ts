import { storeToRefs } from "pinia";

import { useUserInfoStore } from "@/stores/userinfo";

export function usePermissions() {
  const store = useUserInfoStore();
  const { isAdmin, isBetrieb, isPrivileged, currentRoles } = storeToRefs(store);

  return {
    isAdmin,
    isBetrieb,
    isPrivileged,
    currentRoles,
  };
}
