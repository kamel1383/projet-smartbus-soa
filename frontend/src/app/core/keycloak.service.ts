import { Injectable, signal } from "@angular/core";
import Keycloak from "keycloak-js";

@Injectable({ providedIn: "root" })
export class KeycloakService {
  private client = new Keycloak({
    url: "http://localhost:9080",
    realm: "smartbus",
    clientId: "smartbus-angular",
  });

  authenticated = signal(false);
  userName = signal("");
  roles = signal<string[]>([]);

  async initialize(): Promise<void> {
    this.client.onAuthSuccess = () => this.updateSession();
    this.client.onAuthRefreshSuccess = () => this.updateSession();
    this.client.onAuthLogout = () => this.clearSession();

    await this.client.init({
      onLoad: "check-sso",
      pkceMethod: "S256",
      checkLoginIframe: false,
    });

    this.updateSession();
  }

  login(): Promise<void> {
    return this.client.login({
      redirectUri: window.location.origin + "/admin",
    });
  }

  logout(): Promise<void> {
    return this.client.logout({
      redirectUri: window.location.origin,
    });
  }

  hasRole(role: string): boolean {
    return this.authenticated() && this.roles().includes(role);
  }

  async getToken(): Promise<string | undefined> {
    if (!this.client.authenticated) {
      return undefined;
    }

    try {
      await this.client.updateToken(30);
      this.updateSession();
      return this.client.token;
    } catch {
      this.client.clearToken();
      this.clearSession();
      throw new Error("Session expired. Please sign in again.");
    }
  }

  private updateSession(): void {
    const connected = this.client.authenticated === true;
    const token = this.client.tokenParsed;

    this.authenticated.set(connected);

    this.userName.set(
      connected
        ? String(token?.name ?? token?.preferred_username ?? "")
        : "",
    );

    this.roles.set(
      connected ? [...(token?.realm_access?.roles ?? [])] : [],
    );
  }

  private clearSession(): void {
    this.authenticated.set(false);
    this.userName.set("");
    this.roles.set([]);
  }
}