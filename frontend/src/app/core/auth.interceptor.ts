import { inject } from "@angular/core";
import { HttpInterceptorFn } from "@angular/common/http";
import { from, switchMap } from "rxjs";

import { KeycloakService } from "./keycloak.service";

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const auth = inject(KeycloakService);

  const ownApi =
    request.url === "/api/v1" ||
    request.url.startsWith("/api/v1/") ||
    request.url === "/catalog" ||
    request.url.startsWith("/catalog/");

  if (!ownApi) {
    return next(request);
  }

  return from(auth.getToken()).pipe(
    switchMap((token) => {
      if (!token) {
        return next(request);
      }

      return next(
        request.clone({
          setHeaders: {
            Authorization: "Bearer " + token,
          },
        }),
      );
    }),
  );
};