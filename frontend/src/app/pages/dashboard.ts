import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { forkJoin, of, catchError, map } from 'rxjs';
import { ApiService } from '../core/api.service';
import { AuthService } from '../core/auth.service';
import { ENTITIES, MENU } from './entities';

interface Card { key: string; title: string; icon: string; group: string; count: number | null; }

/** Tableau de bord : nombre d'elements par entite (un GET par microservice via la Gateway). */
@Component({
  selector: 'app-dashboard',
  imports: [RouterLink, MatIconModule, MatButtonModule],
  template: `
    <div class="page-header">
      <div>
        <h1>Bonjour {{ auth.fullName }}</h1>
        <p class="muted">Connecte via Keycloak avec le role
          @for (r of auth.roles; track r) { <span class="role role-{{ r }}">{{ r }}</span> }.
          {{ roleText() }}</p>
      </div>
      <button mat-stroked-button (click)="load()"><mat-icon>refresh</mat-icon> Actualiser</button>
    </div>

    <div class="cards">
      @for (c of cards(); track c.key) {
        <a class="stat-card" [routerLink]="'/' + c.key">
          <mat-icon>{{ c.icon }}</mat-icon>
          <div>
            <div class="stat-value">{{ c.count === null ? '…' : c.count < 0 ? '!' : c.count }}</div>
            <div class="stat-label">{{ c.title }}</div>
            <div class="stat-group">{{ c.group }}</div>
          </div>
        </a>
      }
    </div>

    <div class="card arch">
      <h2>Architecture</h2>
      <p>Angular (4200) &rarr; <b>Gateway</b> (8087, verifie le jeton JWT) &rarr; Eureka (8761) &rarr; 6 microservices.
        Configuration centralisee : Config Server (8888). Authentification : Keycloak (8180, realm GymFlow).</p>
      <p class="muted">Les actions marquees <span class="tag">OpenFeign</span> montrent la communication synchrone ;
        celles marquees <span class="tag">RabbitMQ</span> publient un evenement (visible dans la console du service consommateur).</p>
    </div>
  `,
})
export class Dashboard {
  readonly auth = inject(AuthService);
  private readonly api = inject(ApiService);
  readonly cards = signal<Card[]>([]);

  constructor() { this.load(); }

  roleText(): string {
    const r = this.auth.roles;
    if (r.includes('admin')) return 'Vous avez acces a toutes les operations.';
    if (r.includes('coach')) return 'Vous pouvez gerer les cours, programmes, exercices, plans nutritionnels et maintenances.';
    if (r.includes('membre')) return 'Vous pouvez consulter, vous inscrire aux cours et saisir vos mesures et objectifs.';
    return '';
  }

  load(): void {
    const keys = MENU.flatMap((g) => g.items.map((k) => ({ k, group: g.group })));
    this.cards.set(keys.map(({ k, group }) => ({ key: k, title: ENTITIES[k].title, icon: ENTITIES[k].icon, group, count: null })));
    forkJoin(keys.map(({ k }) =>
      this.api.list(ENTITIES[k].endpoint).pipe(map((r) => r.length), catchError(() => of(-1))),
    )).subscribe((counts) => this.cards.update((cs) => cs.map((c, i) => ({ ...c, count: counts[i] }))));
  }
}
