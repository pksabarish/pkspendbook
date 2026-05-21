import { AfterViewInit, Component, ElementRef, inject, viewChild } from '@angular/core';
import { Router } from '@angular/router';
import { environment } from '../../../environments/environment';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'pkspendbook-login',
  standalone: true,
  templateUrl: './login.html',
  styleUrl: './login.scss',
})
export class LoginPageComponent implements AfterViewInit {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  readonly googleButton = viewChild.required<ElementRef<HTMLDivElement>>('googleButton');

  error = '';

  ngAfterViewInit(): void {
    if (this.auth.isLoggedIn()) {
      void this.router.navigate(['/dashboard']);
      return;
    }
    this.initGoogleSignIn();
  }

  private initGoogleSignIn(): void {
    if (typeof google === 'undefined' || !google.accounts?.id) {
      this.error = 'Google Sign-In failed to load. Check your network.';
      return;
    }
    google.accounts.id.initialize({
      client_id: environment.googleClientId,
      callback: (response: { credential: string }) => {
        this.error = '';
        this.auth.loginWithGoogleCredential(response.credential).catch((err) => {
          this.error = err?.error?.error || 'Login failed. Check Google Client ID and backend.';
        });
      },
    });
    google.accounts.id.renderButton(this.googleButton().nativeElement, {
      theme: 'outline',
      size: 'large',
      text: 'signin_with',
      shape: 'pill',
    });
  }
}

declare const google: {
  accounts: {
    id: {
      initialize: (config: Record<string, unknown>) => void;
      renderButton: (element: HTMLElement, config: Record<string, unknown>) => void;
    };
  };
};
