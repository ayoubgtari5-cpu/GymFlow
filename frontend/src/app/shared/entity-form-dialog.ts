import { Component, computed, inject, signal } from '@angular/core';
import { FormBuilder, FormGroup, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { FieldDef } from '../core/model';
import { ApiService } from '../core/api.service';

export interface FormDialogData {
  title: string;
  fields: FieldDef[];
  values?: any;
  submitLabel?: string;
  /** Ligne concernee (pour les listes construites a partir de la ligne) */
  row?: any;
}

interface RefOption { value: any; label: string; disabled?: boolean; prix?: number; }

/** Ligne d'un panier (type 'lines') */
interface Ligne { produitId: any; quantite: number; }

/** Formulaire genere a partir d'une liste de FieldDef (creation, modification, actions). */
@Component({
  selector: 'app-entity-form-dialog',
  imports: [ReactiveFormsModule, MatDialogModule, MatButtonModule, MatFormFieldModule,
    MatInputModule, MatSelectModule, MatCheckboxModule, MatProgressBarModule, FormsModule, MatIconModule],
  template: `
    <h2 mat-dialog-title>{{ data.title }}</h2>
    <mat-dialog-content>
      <form [formGroup]="form" class="dialog-form" (ngSubmit)="submit()">
        @for (f of data.fields; track f.key) {
          @switch (f.type) {
            @case ('checkbox') {
              <mat-checkbox [formControlName]="f.key">{{ f.label }}</mat-checkbox>
            }
            @case ('select') {
              <mat-form-field appearance="outline">
                <mat-label>{{ f.label }}</mat-label>
                <mat-select [formControlName]="f.key">
                  @if (!f.required) { <mat-option [value]="null">—</mat-option> }
                  @for (o of f.options; track o) { <mat-option [value]="o">{{ o }}</mat-option> }
                </mat-select>
                @if (f.hint) { <mat-hint>{{ f.hint }}</mat-hint> }
              </mat-form-field>
            }
            @case ('ref') {
              <mat-form-field appearance="outline">
                <mat-label>{{ f.label }}</mat-label>
                <mat-select [formControlName]="f.key" [multiple]="!!f.multiple">
                  @if (!f.required && !f.multiple) { <mat-option [value]="null">—</mat-option> }
                  @for (o of options()[f.key] ?? []; track o.value) {
                    <mat-option [value]="o.value">{{ o.label }}</mat-option>
                  }
                </mat-select>
                @if (loading()[f.key]) {
                  <mat-hint>Chargement...</mat-hint>
                } @else if ((options()[f.key] ?? []).length === 0) {
                  <mat-hint class="hint-warn">{{ f.ref?.emptyHint ?? 'Liste vide' }}</mat-hint>
                } @else if (f.hint) {
                  <mat-hint>{{ f.hint }}</mat-hint>
                }
                @if (form.get(f.key)?.hasError('required')) { <mat-error>Obligatoire</mat-error> }
              </mat-form-field>
            }
            @case ('lines') {
              <div class="lines-field">
                <div class="lines-title">{{ f.label }}</div>
                @for (l of lignes(); track $index; let i = $index) {
                  <div class="line-row">
                    <mat-form-field appearance="outline" class="line-product" subscriptSizing="dynamic">
                      <mat-label>Produit</mat-label>
                      <mat-select [ngModel]="l.produitId" [ngModelOptions]="{ standalone: true }"
                                  (ngModelChange)="majLigne(i, 'produitId', $event)">
                        @for (o of options()[f.key] ?? []; track o.value) {
                          <mat-option [value]="o.value" [disabled]="o.disabled">{{ o.label }}</mat-option>
                        }
                      </mat-select>
                    </mat-form-field>
                    <mat-form-field appearance="outline" class="line-qty" subscriptSizing="dynamic">
                      <mat-label>Quantite</mat-label>
                      <input matInput type="number" min="1" [ngModel]="l.quantite" [ngModelOptions]="{ standalone: true }"
                             (ngModelChange)="majLigne(i, 'quantite', $event)" />
                    </mat-form-field>
                    <button mat-icon-button type="button" (click)="retirerLigne(i)" [disabled]="lignes().length === 1"
                            aria-label="Retirer"><mat-icon>remove_circle_outline</mat-icon></button>
                  </div>
                }
                <div class="lines-footer">
                  <button mat-stroked-button type="button" (click)="ajouterLigne()"><mat-icon>add</mat-icon> Ajouter un produit</button>
                  <span class="lines-total">Total : <b>{{ total().toFixed(2) }} DT</b></span>
                </div>
                @if (loading()[f.key]) { <div class="muted">Chargement des produits...</div> }
              </div>
            }
            @case ('textarea') {
              <mat-form-field appearance="outline">
                <mat-label>{{ f.label }}</mat-label>
                <textarea matInput rows="3" [formControlName]="f.key"></textarea>
              </mat-form-field>
            }
            @default {
              <mat-form-field appearance="outline">
                <mat-label>{{ f.label }}</mat-label>
                <input matInput [type]="inputType(f)" [formControlName]="f.key"
                       [attr.min]="f.min ?? null" [attr.max]="f.max ?? null" />
                @if (f.hint) { <mat-hint>{{ f.hint }}</mat-hint> }
                @if (form.get(f.key)?.hasError('required')) { <mat-error>Obligatoire</mat-error> }
                @if (form.get(f.key)?.hasError('min')) { <mat-error>Minimum {{ f.min }}</mat-error> }
                @if (form.get(f.key)?.hasError('max')) { <mat-error>Maximum {{ f.max }}</mat-error> }
              </mat-form-field>
            }
          }
        }
      </form>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button mat-dialog-close>Annuler</button>
      <button mat-flat-button [disabled]="form.invalid || !lignesValides()" (click)="submit()">
        {{ data.submitLabel ?? 'Enregistrer' }}
      </button>
    </mat-dialog-actions>
  `,
})
export class EntityFormDialog {
  readonly data: FormDialogData = inject(MAT_DIALOG_DATA);
  private readonly ref = inject(MatDialogRef<EntityFormDialog>);
  readonly form: FormGroup;
  private readonly api = inject(ApiService);
  /** Options des listes "reference", par nom de champ */
  readonly options = signal<Record<string, RefOption[] | undefined>>({});
  readonly loading = signal<Record<string, boolean>>({});

  /** Panier (champ de type 'lines') : produit + quantite par ligne */
  private readonly lignesKey = this.data.fields.find((f) => f.type === 'lines')?.key;
  readonly lignes = signal<Ligne[]>(this.lignesInitiales());
  readonly total = computed(() => {
    const opts = this.lignesKey ? this.options()[this.lignesKey] ?? [] : [];
    return this.lignes().reduce((s, l) => s + (opts.find((o) => o.value === l.produitId)?.prix ?? 0) * (Number(l.quantite) || 0), 0);
  });
  readonly lignesValides = computed(() =>
    !this.lignesKey || this.lignes().every((l) => l.produitId !== null && l.produitId !== undefined && Number(l.quantite) >= 1));

  constructor() {
    const group: Record<string, any> = {};
    for (const f of this.data.fields) {
      const v = [];
      if (f.required && f.type !== 'checkbox') v.push(Validators.required);
      if (f.min !== undefined) v.push(Validators.min(f.min));
      if (f.max !== undefined) v.push(Validators.max(f.max));
      group[f.key] = [this.initialValue(f), v];
    }
    this.form = inject(FormBuilder).group(group);
    this.data.fields.filter((f) => (f.type === 'ref' || f.type === 'lines') && f.ref).forEach((f) => this.loadRef(f));
  }

  /** Remplit une liste deroulante : GET sur le microservice proprietaire (via la Gateway) ou ligne courante. */
  private loadRef(f: FieldDef): void {
    const ref = f.ref!;
    const toOptions = (items: any[]): RefOption[] =>
      (items ?? []).map((x) => ({ value: x[ref.value ?? 'id'], label: ref.label(x), disabled: ref.disabled?.(x), prix: ref.prix?.(x) }));
    if (ref.fromRow) {
      this.setOptions(f.key, toOptions(ref.fromRow(this.data.row)));
      return;
    }
    this.loading.update((l) => ({ ...l, [f.key]: true }));
    this.api.list(ref.endpoint!, ref.query).subscribe({
      next: (items) => this.setOptions(f.key, toOptions(items)),
      error: () => this.setOptions(f.key, []),
    });
  }

  private lignesInitiales(): Ligne[] {
    const v = this.lignesKey ? this.data.values?.[this.lignesKey] : null;
    return Array.isArray(v) && v.length ? v.map((l: any) => ({ produitId: l.produitId, quantite: l.quantite })) : [{ produitId: null, quantite: 1 }];
  }

  ajouterLigne(): void {
    this.lignes.update((ls) => [...ls, { produitId: null, quantite: 1 }]);
  }

  retirerLigne(i: number): void {
    this.lignes.update((ls) => ls.filter((_, j) => j !== i));
  }

  majLigne(i: number, champ: keyof Ligne, valeur: any): void {
    this.lignes.update((ls) => ls.map((l, j) => (j === i ? { ...l, [champ]: champ === 'quantite' ? Number(valeur) : valeur } : l)));
  }

  private setOptions(key: string, opts: RefOption[]): void {
    this.options.update((o) => ({ ...o, [key]: opts }));
    this.loading.update((l) => ({ ...l, [key]: false }));
  }

  inputType(f: FieldDef): string {
    return f.type === 'number' ? 'number' : f.type === 'date' ? 'date'
      : f.type === 'datetime' ? 'datetime-local' : 'text';
  }

  private initialValue(f: FieldDef): any {
    let v = this.data.values?.[f.key];
    if (v === undefined || v === null) v = f.type === 'checkbox' ? false : null;
    if (f.type === 'datetime' && typeof v === 'string') v = v.slice(0, 16);
    if (f.type === 'date' && typeof v === 'string') v = v.slice(0, 10);
    if (f.type === 'numberList' && Array.isArray(v)) v = v.join(', ');
    if (f.type === 'ref' && f.multiple && !Array.isArray(v)) v = v === null ? [] : [v];
    return v;
  }

  submit(): void {
    if (this.form.invalid || !this.lignesValides()) return;
    const out: any = {};
    for (const f of this.data.fields) {
      let v = this.form.value[f.key];
      if (v === '') v = null;
      if (f.type === 'ref' && f.multiple && !Array.isArray(v)) v = [];
      if (f.type === 'number' && v !== null) v = Number(v);
      if (f.type === 'numberList') {
        v = String(v ?? '').split(/[,; ]+/).filter((x) => x).map(Number);
      }
      if (f.type === 'datetime' && v && v.length === 16) v = v + ':00';
      if (f.type === 'lines') v = this.lignes().map((l) => ({ produitId: l.produitId, quantite: Number(l.quantite) }));
      out[f.key] = v;
    }
    this.ref.close(out);
  }
}
