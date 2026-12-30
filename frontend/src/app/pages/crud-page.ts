import { Component, computed, inject, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule } from '@angular/material/menu';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatDialog } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ApiService } from '../core/api.service';
import { AuthService } from '../core/auth.service';
import { ActionDef, ColumnDef, EntityConfig, FieldDef, RefSource, Role } from '../core/model';
import { badgeClass, formatValue } from '../core/format';
import { ENTITIES } from './entities';
import { EntityFormDialog } from '../shared/entity-form-dialog';
import { ResultDialog } from '../shared/result-dialog';
import { ConfirmDialog } from '../shared/confirm-dialog';

/**
 * Ecran CRUD generique : liste (GET), ajout (POST), modification (PUT), suppression (DELETE)
 * et actions metier. Tout est decrit dans pages/entities.ts ; les boutons dependent du role.
 */
@Component({
  selector: 'app-crud-page',
  imports: [FormsModule, MatTableModule, MatButtonModule, MatIconModule, MatMenuModule, MatTooltipModule,
    MatFormFieldModule, MatInputModule, MatSelectModule, MatProgressBarModule],
  template: `
    @if (cfg(); as c) {
      <div class="page-header">
        <div>
          <h1><mat-icon>{{ c.icon }}</mat-icon> {{ c.title }}</h1>
          <p class="muted">{{ c.description }} <span class="chip">{{ c.service }}</span>
            <span class="chip">GET {{ c.endpoint }}</span></p>
        </div>
        <div class="header-actions">
          @for (a of visible(c.pageActions); track a.label) {
            <button mat-stroked-button (click)="runAction(a, null)">
              <mat-icon>{{ a.icon }}</mat-icon> {{ a.label }}
              @if (a.tag) { <span class="tag">{{ a.tag }}</span> }
            </button>
          }
          @if (can(c.createRoles)) {
            <button mat-flat-button (click)="openCreate()"><mat-icon>add</mat-icon> Ajouter</button>
          }
        </div>
      </div>

      @if (c.filters?.length) {
        <div class="filters">
          @for (f of c.filters; track f.key) {
            <mat-form-field appearance="outline" subscriptSizing="dynamic">
              <mat-label>{{ f.label }}</mat-label>
              @if (f.type === 'ref') {
                <mat-select [(ngModel)]="filterValues[f.key]" (selectionChange)="load()">
                  <mat-option [value]="null">Tous</mat-option>
                  @for (o of filterOptions()[f.key] ?? []; track o.value) { <mat-option [value]="o.value">{{ o.label }}</mat-option> }
                </mat-select>
              } @else if (f.type === 'select') {
                <mat-select [(ngModel)]="filterValues[f.key]" (selectionChange)="load()">
                  <mat-option [value]="null">Tous</mat-option>
                  @for (o of f.options; track o) { <mat-option [value]="o">{{ o }}</mat-option> }
                </mat-select>
              } @else {
                <input matInput [type]="f.type === 'date' ? 'date' : f.type === 'number' ? 'number' : 'text'"
                       [(ngModel)]="filterValues[f.key]" (keyup.enter)="load()" (change)="load()" />
              }
            </mat-form-field>
          }
          <button mat-button (click)="resetFilters()"><mat-icon>filter_alt_off</mat-icon> Effacer</button>
        </div>
      }

      <div class="card">
        @if (loading()) { <mat-progress-bar mode="indeterminate" /> }
        @if (rows().length === 0 && !loading()) {
          <p class="empty">Aucune donnee. {{ can(c.createRoles) ? 'Cliquez sur « Ajouter ».' : '' }}</p>
        } @else {
          <div class="table-scroll">
            <table mat-table [dataSource]="rows()">
              @for (col of c.columns; track col.key) {
                <ng-container [matColumnDef]="col.key">
                  <th mat-header-cell *matHeaderCellDef>{{ col.label }}</th>
                  <td mat-cell *matCellDef="let row">
                    @if (col.ref) {
                      {{ refLabel(col, row[col.key]) }}
                    } @else if (col.format === 'badge') {
                      <span [class]="badge(row[col.key])">{{ row[col.key] }}</span>
                    } @else {
                      {{ fmt(row[col.key], col.format) }}
                    }
                  </td>
                </ng-container>
              }
              <ng-container matColumnDef="_actions">
                <th mat-header-cell *matHeaderCellDef></th>
                <td mat-cell *matCellDef="let row" class="actions-cell">
                  @if (can(c.editRoles)) {
                    <button mat-icon-button matTooltip="Modifier" (click)="openEdit(row)"><mat-icon>edit</mat-icon></button>
                  }
                  @if (can(c.deleteRoles)) {
                    <button mat-icon-button matTooltip="Supprimer" class="danger" (click)="remove(row)"><mat-icon>delete</mat-icon></button>
                  }
                  @if (visible(c.rowActions).length) {
                    <button mat-icon-button [matMenuTriggerFor]="menu" matTooltip="Plus d'actions"><mat-icon>more_vert</mat-icon></button>
                    <mat-menu #menu="matMenu">
                      @for (a of visible(c.rowActions); track a.label) {
                        <button mat-menu-item (click)="runAction(a, row)">
                          <mat-icon>{{ a.icon }}</mat-icon><span>{{ a.label }}</span>
                          @if (a.tag) { <span class="tag">{{ a.tag }}</span> }
                        </button>
                      }
                    </mat-menu>
                  }
                </td>
              </ng-container>
              <tr mat-header-row *matHeaderRowDef="displayed()"></tr>
              <tr mat-row *matRowDef="let row; columns: displayed()"></tr>
            </table>
          </div>
        }
        <p class="count">{{ rows().length }} element(s)</p>
      </div>
    }
  `,
})
export class CrudPage {
  private readonly api = inject(ApiService);
  private readonly dialog = inject(MatDialog);
  private readonly snack = inject(MatSnackBar);
  readonly auth = inject(AuthService);

  readonly cfg = signal<EntityConfig | null>(null);
  readonly rows = signal<any[]>([]);
  readonly loading = signal(false);
  filterValues: Record<string, any> = {};
  /** Libelles des colonnes "reference" : id -> nom (ex : coursId 3 -> "Yoga - 31/12 10:00") */
  readonly refLabels = signal<Record<string, Map<any, string> | undefined>>({});
  /** Options des filtres "reference" */
  readonly filterOptions = signal<Record<string, { value: any; label: string }[] | undefined>>({});

  readonly displayed = computed(() => {
    const c = this.cfg();
    if (!c) return [];
    const hasActions = this.can(c.editRoles) || this.can(c.deleteRoles)
      || this.visible(c.rowActions).length > 0;
    const cols = c.columns.map((x) => x.key);
    return hasActions ? [...cols, '_actions'] : cols;
  });

  constructor() {
    inject(ActivatedRoute).data.subscribe((d) => {
      this.cfg.set(ENTITIES[d['entity']]);
      this.filterValues = {};
      this.rows.set([]);
      this.loadRefs();
      this.load();
    });
  }

  /** Ajouter / Modifier / Supprimer : autorise seulement si un role de la liste est present (liste vide = personne). */
  can(roles?: Role[]): boolean {
    return !!roles?.length && this.auth.hasAnyRole(roles);
  }

  /** Actions visibles pour le role connecte (avec role vide = tout le monde). */
  visible(actions?: ActionDef[]): ActionDef[] {
    return (actions ?? []).filter((a) => this.auth.hasAnyRole(a.roles));
  }

  fmt = formatValue;
  badge = badgeClass;

  private get idKey(): string {
    return this.cfg()?.idKey ?? 'id';
  }

  load(): void {
    const c = this.cfg();
    if (!c) return;
    this.loading.set(true);
    this.api.list(c.endpoint, this.filterValues).subscribe({
      next: (r) => { this.rows.set(r ?? []); this.loading.set(false); },
      error: () => this.loading.set(false),
    });
  }

  /** Charge les listes de reference (colonnes et filtres) aupres des microservices, via la Gateway. */
  private loadRefs(): void {
    const c = this.cfg();
    this.refLabels.set({});
    this.filterOptions.set({});
    if (!c) return;
    const fetch = (ref: RefSource, done: (items: any[]) => void) =>
      this.api.list(ref.endpoint!, ref.query).subscribe({ next: done, error: () => done([]) });
    c.columns.filter((col) => col.ref?.endpoint).forEach((col) =>
      fetch(col.ref!, (items) => {
        const map = new Map<any, string>(items.map((x) => [x[col.ref!.value ?? 'id'], col.ref!.label(x)]));
        this.refLabels.update((r) => ({ ...r, [col.key]: map }));
      }));
    (c.filters ?? []).filter((f) => f.type === 'ref' && f.ref?.endpoint).forEach((f) =>
      fetch(f.ref!, (items) => {
        const opts = items.map((x) => ({ value: x[f.ref!.value ?? 'id'], label: f.ref!.label(x) }));
        this.filterOptions.update((o) => ({ ...o, [f.key]: opts }));
      }));
  }

  refLabel(col: ColumnDef, id: any): string {
    if (id === null || id === undefined) return '—';
    const map = this.refLabels()[col.key];
    if (!map) return '…';
    return map.get(id) ?? '(supprime)';
  }

  /** Nom lisible d'une ligne (pour les titres et confirmations, sans afficher l'id). */
  private nameOf(row: any): string {
    const v = row?.titre ?? row?.nom ?? row?.formuleNom ?? row?.equipementNom ?? row?.description ?? row?.membreId;
    return v ? `« ${v} »` : 'cet element';
  }

  resetFilters(): void {
    this.filterValues = {};
    this.load();
  }

  private defaults(fields: FieldDef[], row?: any): any {
    const v: any = {};
    fields.forEach((f) => { if (f.default) v[f.key] = f.default({ username: this.auth.username, row }); });
    return v;
  }

  openCreate(): void {
    const c = this.cfg()!;
    this.dialog.open(EntityFormDialog, {
      width: '560px',
      data: { title: `Ajouter - ${c.title}`, fields: c.fields, values: this.defaults(c.fields) },
    }).afterClosed().subscribe((body) => {
      if (!body) return;
      this.api.create(c.endpoint, body).subscribe(() => { this.ok('Ajout effectue'); this.load(); });
    });
  }

  openEdit(row: any): void {
    const c = this.cfg()!;
    const fields = c.editFields ?? c.fields;
    this.dialog.open(EntityFormDialog, {
      width: '560px',
      data: { title: `Modifier - ${c.title} : ${this.nameOf(row)}`, fields, values: c.toForm ? c.toForm(row) : row, row },
    }).afterClosed().subscribe((body) => {
      if (!body) return;
      this.api.update(c.endpoint, row[this.idKey], body).subscribe(() => { this.ok('Modification enregistree'); this.load(); });
    });
  }

  remove(row: any): void {
    const c = this.cfg()!;
    this.dialog.open(ConfirmDialog, { data: `Supprimer ${this.nameOf(row)} ? Cette action est definitive.` })
      .afterClosed().subscribe((yes) => {
        if (!yes) return;
        this.api.delete(c.endpoint, row[this.idKey]).subscribe(() => { this.ok('Suppression effectuee'); this.load(); });
      });
  }

  /** Action metier : petit formulaire (optionnel) puis appel ; GET = affichage du resultat. */
  runAction(a: ActionDef, row: any): void {
    if (a.fields?.length) {
      this.dialog.open(EntityFormDialog, {
        width: '480px',
        data: { title: a.label, fields: a.fields, values: this.defaults(a.fields, row), submitLabel: 'Valider', row },
      }).afterClosed().subscribe((form) => form && this.execute(a, row, form));
    } else {
      this.execute(a, row, {});
    }
  }

  private execute(a: ActionDef, row: any, form: any): void {
    const url = a.url(row, form);
    if (a.pdf) {
      this.api.downloadPdf(url, a.pdf.replace('{id}', row?.[this.idKey]));
      return;
    }
    const body = a.method === 'GET' || a.method === 'DELETE' ? undefined : (a.body ? a.body(form, row) : form);
    this.api.request(a.method, url, body).subscribe((res) => {
      if (a.method === 'GET') {
        this.dialog.open(ResultDialog, {
          width: '820px', maxWidth: '95vw',
          data: { title: a.label, subtitle: a.tag ? `Communication : ${a.tag}` : undefined, result: res },
        });
      } else {
        this.ok(`${a.label} : OK`);
        this.load();
      }
    });
  }

  private ok(msg: string): void {
    this.snack.open(msg, undefined, { duration: 2500, panelClass: 'snack-ok' });
  }
}
