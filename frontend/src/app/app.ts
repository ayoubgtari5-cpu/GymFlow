import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { BreakpointObserver } from '@angular/cdk/layout';
import { toSignal } from '@angular/core/rxjs-interop';
import { map } from 'rxjs';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatListModule } from '@angular/material/list';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatTooltipModule } from '@angular/material/tooltip';
import { AuthService } from './core/auth.service';
import { ENTITIES, MENU } from './pages/entities';

const STORAGE_KEY = 'gymflow.sidebar.reduite';

/**
 * Mise en page responsive :
 *  - ordinateur (>= 1024 px) : menu lateral ouvert ou reduit aux icones (bouton ☰, choix memorise)
 *  - tablette (600-1023 px)  : menu reduit aux icones par defaut
 *  - telephone (< 600 px)    : menu cache, il s'ouvre par-dessus la page avec ☰
 */
@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, MatToolbarModule, MatSidenavModule,
    MatListModule, MatIconModule, MatButtonModule, MatTooltipModule],
  template: `
    <mat-toolbar class="topbar">
      <button mat-icon-button class="menu-btn" (click)="toggleMenu()"
              [matTooltip]="isMobile() ? 'Menu' : collapsed() ? 'Agrandir le menu' : 'Reduire le menu'">
        <mat-icon>menu</mat-icon>
      </button>
      <mat-icon class="logo">fitness_center</mat-icon>
      <span class="brand">GymFlow</span>
      <span class="spacer"></span>
      <span class="user">
        <mat-icon>account_circle</mat-icon>
        <span class="user-name">{{ auth.fullName }}</span>
        @for (r of auth.roles; track r) { <span class="role role-{{ r }}">{{ r }}</span> }
      </span>
      <button mat-icon-button matTooltip="Se deconnecter" (click)="auth.logout()"><mat-icon>logout</mat-icon></button>
    </mat-toolbar>

    <mat-sidenav-container class="shell" autosize>
      <mat-sidenav class="sidenav" [class.collapsed]="collapsed()"
                   [mode]="isMobile() ? 'over' : 'side'"
                   [opened]="isMobile() ? mobileOpen() : true"
                   (closedStart)="mobileOpen.set(false)">
        <mat-nav-list>
          <a mat-list-item routerLink="/dashboard" routerLinkActive="active" (click)="afterNavigate()"
             [matTooltip]="collapsed() ? 'Tableau de bord' : ''" matTooltipPosition="right">
            <mat-icon matListItemIcon>dashboard</mat-icon>
            @if (!collapsed()) { <span matListItemTitle>Tableau de bord</span> }
          </a>
          @for (g of menu; track g.group) {
            @if (collapsed()) {
              <div class="menu-divider" [title]="g.group"></div>
            } @else {
              <div class="menu-group">{{ g.group }} <small>:{{ g.port }}</small></div>
            }
            @for (k of g.items; track k) {
              <a mat-list-item [routerLink]="'/' + k" routerLinkActive="active" (click)="afterNavigate()"
                 [matTooltip]="collapsed() ? entities[k].title : ''" matTooltipPosition="right">
                <mat-icon matListItemIcon>{{ entities[k].icon }}</mat-icon>
                @if (!collapsed()) { <span matListItemTitle>{{ entities[k].title }}</span> }
              </a>
            }
          }
        </mat-nav-list>
      </mat-sidenav>
      <mat-sidenav-content class="content">
        <router-outlet />
      </mat-sidenav-content>
    </mat-sidenav-container>
  `,
})
export class App {
  readonly auth = inject(AuthService);
  readonly menu = MENU;
  readonly entities = ENTITIES;

  private readonly bp = inject(BreakpointObserver);
  readonly isMobile = toSignal(this.bp.observe('(max-width: 599.98px)').pipe(map((r) => r.matches)), { initialValue: false });
  readonly isTablet = toSignal(this.bp.observe('(min-width: 600px) and (max-width: 1023.98px)').pipe(map((r) => r.matches)), { initialValue: false });

  /** Choix de l'utilisateur sur ordinateur (memorise dans le navigateur) */
  private readonly reduiteDesktop = signal(this.lire());
  /** Sur tablette : reduit par defaut, le bouton ☰ l'agrandit */
  private readonly agrandieTablette = signal(false);
  /** Sur telephone : menu ouvert par-dessus la page */
  readonly mobileOpen = signal(false);

  readonly collapsed = computed(() => {
    if (this.isMobile()) return false;
    if (this.isTablet()) return !this.agrandieTablette();
    return this.reduiteDesktop();
  });

  toggleMenu(): void {
    if (this.isMobile()) {
      this.mobileOpen.update((v) => !v);
    } else if (this.isTablet()) {
      this.agrandieTablette.update((v) => !v);
    } else {
      this.reduiteDesktop.update((v) => !v);
      try { localStorage.setItem(STORAGE_KEY, String(this.reduiteDesktop())); } catch { /* stockage indisponible */ }
    }
  }

  /** Sur telephone, le menu se ferme des qu'on choisit une page. */
  afterNavigate(): void {
    if (this.isMobile()) this.mobileOpen.set(false);
  }

  private lire(): boolean {
    try { return localStorage.getItem(STORAGE_KEY) === 'true'; } catch { return false; }
  }
}
