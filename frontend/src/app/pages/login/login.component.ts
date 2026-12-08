import {
  ChangeDetectionStrategy,
  Component,
  inject,
  signal,
} from "@angular/core";

import { RouterLink } from "@angular/router";
import { KeycloakService } from "../../core/keycloak.service";

@Component({
  standalone: true,
  changeDetection: ChangeDetectionStrategy.Eager,
  imports: [RouterLink],
  templateUrl: "./login.component.html",
})
export class LoginComponent {
  auth = inject(KeycloakService);

  busy = signal(false);
  error = signal("");

  async signIn(): Promise<void> {
    this.busy.set(true);
    this.error.set("");

    try {
      await this.auth.login();
    } catch {
      this.error.set("Unable to open the sign-in page.");
    } finally {
      this.busy.set(false);
    }
  }
}