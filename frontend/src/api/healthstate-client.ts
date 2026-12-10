import type { HealthState } from "@/types/HealthState";

import { defaultResponseHandler, getConfig } from "@/api/fetch-utils";
import { API_ENDPOINTS } from "@/constants";

export function checkHealth(
  endpoint: string = API_ENDPOINTS.ACTUATOR_HEALTH
): Promise<HealthState> {
  return fetch(endpoint, getConfig())
    .then((response) => {
      defaultResponseHandler(response);
      return response.json();
    })
    .catch((err) => {
      defaultResponseHandler(err);
      throw err;
    });
}
