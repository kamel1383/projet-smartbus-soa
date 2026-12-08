import {
  ChangeDetectionStrategy,
  Component,
  inject,
  signal,
} from "@angular/core";

import {
  RouterLink,
  RouterLinkActive,
  RouterOutlet,
} from "@angular/router";

import { KeycloakService } from "./core/keycloak.service";

@Component({
  selector: "app-root",
  standalone: true,
  changeDetection: ChangeDetectionStrategy.Eager,
  imports: [
    RouterLink,
    RouterLinkActive,
    RouterOutlet,
  ],
  templateUrl: "./app.component.html",
})
export class AppComponent {
  auth = inject(KeycloakService);
  error = signal("");

  async signOut(): Promise<void> {
    this.error.set("");

    try {
      await this.auth.logout();
    } catch {
      this.error.set("Unable to sign out. Please try again.");
    }
  }
}