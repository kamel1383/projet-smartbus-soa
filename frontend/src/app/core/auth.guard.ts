import { inject } from "@angular/core";
import { CanActivateFn, Router } from "@angular/router";

import { KeycloakService } from "./keycloak.service";

export const authGuard: CanActivateFn = () => {
  const auth = inject(KeycloakService);
  const router = inject(Router);

  return auth.hasRole("ADMIN")
    ? true
    : router.createUrlTree(["/login"]);
};