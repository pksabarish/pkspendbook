import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/auth.service';
import { PkspendbookApiService } from '../../core/pkspendbook-api.service';
import { PkspendbookHeaderComponent } from '../../layout/pkspendbook-header/pkspendbook-header';

@Component({
  selector: 'pkspendbook-settings',
  standalone: true,
  imports: [PkspendbookHeaderComponent, FormsModule],
  templateUrl: './settings.html',
  styleUrl: './settings.scss',
})
export class SettingsPageComponent {
  private readonly api = inject(PkspendbookApiService);
  readonly auth = inject(AuthService);

  whatsappNumber = '';
  message = signal('');
  error = signal('');

  linkWhatsapp(): void {
    this.message.set('');
    this.error.set('');
    this.api.linkWhatsapp(this.whatsappNumber).subscribe({
      next: (user) => {
        this.message.set(`Linked: ${user.whatsappNumber}`);
        void this.auth.refreshProfile();
      },
      error: (err) => this.error.set(err?.error?.error || 'Failed to link WhatsApp'),
    });
  }
}
