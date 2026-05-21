import { Injectable, signal, computed } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { environment } from '../../environments/environment';
import { AuthResponse, UserProfile } from './models';

const TOKEN_KEY = 'pkspendbook_token';
const USER_KEY = 'pkspendbook_user';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly userSignal = signal<UserProfile | null>(this.loadUser());
  readonly user = this.userSignal.asReadonly();
  readonly isLoggedIn = computed(() => !!this.getToken());

  constructor(
    private readonly http: HttpClient,
    private readonly router: Router,
  ) {}

  getToken(): string | null {
    return localStorage.getItem(TOKEN_KEY);
  }

  getAuthHeader(): Record<string, string> {
    const token = this.getToken();
    return token ? { Authorization: `Bearer ${token}` } : {};
  }

  async loginWithGoogleCredential(idToken: string): Promise<void> {
    const response = await firstValueFrom(
      this.http.post<AuthResponse>(
        `${environment.apiBaseUrl}/api/auth/pkspendbook/google`,
        { idToken },
      ),
    );
    localStorage.setItem(TOKEN_KEY, response.token);
    localStorage.setItem(USER_KEY, JSON.stringify(response.user));
    this.userSignal.set(response.user);
    await this.router.navigateByUrl('/dashboard', { replaceUrl: true });
  }

  async refreshProfile(): Promise<UserProfile | null> {
    const token = this.getToken();
    if (!token) {
      return null;
    }
    try {
      const profile = await firstValueFrom(
        this.http.get<UserProfile>(`${environment.apiBaseUrl}/api/pkspendbook/users/me`, {
          headers: this.getAuthHeader(),
        }),
      );
      localStorage.setItem(USER_KEY, JSON.stringify(profile));
      this.userSignal.set(profile);
      return profile;
    } catch {
      this.logout();
      return null;
    }
  }

  logout(): void {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
    this.userSignal.set(null);
    if (typeof google !== 'undefined' && google.accounts?.id) {
      google.accounts.id.disableAutoSelect();
    }
    this.router.navigate(['/login']);
  }

  private loadUser(): UserProfile | null {
    const raw = localStorage.getItem(USER_KEY);
    if (!raw) {
      return null;
    }
    try {
      return JSON.parse(raw) as UserProfile;
    } catch {
      return null;
    }
  }
}

declare const google: {
  accounts: {
    id: {
      initialize: (config: Record<string, unknown>) => void;
      renderButton: (element: HTMLElement, config: Record<string, unknown>) => void;
      disableAutoSelect: () => void;
    };
  };
};
