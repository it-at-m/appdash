import type { AppInfo } from "@/types/AppInfo";

import {
  defaultCatchHandler,
  defaultResponseHandler,
  getConfig,
} from "@/api/fetch-utils";
import { API_ENDPOINTS } from "@/constants";

export function getAppInfo(): Promise<AppInfo> {
  return fetch(API_ENDPOINTS.ACTUATOR_INFO, getConfig())
    .catch(defaultCatchHandler)
    .then((response) => {
      defaultResponseHandler(response);
      return response.json();
    });
}
