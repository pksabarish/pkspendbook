import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'pkspendbook-header',
  standalone: true,
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './pkspendbook-header.html',
  styleUrl: './pkspendbook-header.scss',
})
export class PkspendbookHeaderComponent {
  readonly auth = inject(AuthService);

  logout(): void {
    this.auth.logout();
  }
}
