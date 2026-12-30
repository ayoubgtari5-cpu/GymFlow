import { Component, inject } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { badgeClass, formatValue, humanize } from '../core/format';

export interface ResultDialogData {
  title: string;
  subtitle?: string;
  result: any;
}

/** Affiche la reponse d'un endpoint : objet (cle / valeur) ou liste (tableau). */
@Component({
  selector: 'app-result-dialog',
  imports: [MatDialogModule, MatButtonModule],
  template: `
    <h2 mat-dialog-title>{{ data.title }}</h2>
    <mat-dialog-content>
      @if (data.subtitle) { <p class="muted">{{ data.subtitle }}</p> }
      @if (isList(data.result)) {
        @if (data.result.length === 0) {
          <p class="muted">Aucun resultat.</p>
        } @else {
          <div class="table-scroll">
            <table class="simple-table">
              <tr>@for (k of keys(data.result); track k) { <th>{{ label(k) }}</th> }</tr>
              @for (row of data.result; track $index) {
                <tr>@for (k of keys(data.result); track k) { <td [class]="cls(k, row[k])">{{ show(row[k]) }}</td> }</tr>
              }
            </table>
          </div>
        }
      } @else if (isObject(data.result)) {
        <table class="kv-table">
          @for (k of objKeys(data.result); track k) {
            <tr>
              <th>{{ label(k) }}</th>
              <td>
                @if (isList(data.result[k]) && data.result[k].length && isObject(data.result[k][0])) {
                  <table class="simple-table">
                    <tr>@for (kk of keys(data.result[k]); track kk) { <th>{{ label(kk) }}</th> }</tr>
                    @for (r of data.result[k]; track $index) {
                      <tr>@for (kk of keys(data.result[k]); track kk) { <td>{{ show(r[kk]) }}</td> }</tr>
                    }
                  </table>
                } @else {
                  <span [class]="cls(k, data.result[k])">{{ show(data.result[k]) }}</span>
                }
              </td>
            </tr>
          }
        </table>
      } @else {
        <p>{{ show(data.result) }}</p>
      }
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-flat-button mat-dialog-close>Fermer</button>
    </mat-dialog-actions>
  `,
})
export class ResultDialog {
  readonly data: ResultDialogData = inject(MAT_DIALOG_DATA);

  isList(v: any): v is any[] { return Array.isArray(v); }
  isObject(v: any): boolean { return v !== null && typeof v === 'object' && !Array.isArray(v); }
  /** Id techniques masques (on garde membreId / coachId, qui designent des personnes). */
  private hidden(k: string): boolean {
    return k === 'id' || /^(programme|exercice|equipement|cours|plan|formule|objectif|abonnement|seance|repas|maintenance|produit|commande)Id$/.test(k);
  }
  objKeys(o: any): string[] { return Object.keys(o).filter((k) => !this.hidden(k)); }
  keys(list: any[]): string[] {
    const set = new Set<string>();
    list.forEach((r) => (this.isObject(r) ? Object.keys(r).forEach((k) => set.add(k)) : null));
    return [...set].filter((k) => !this.hidden(k));
  }
  label(k: string): string { return humanize(k); }
  show(v: any): string {
    if (Array.isArray(v) && v.length && typeof v[0] !== 'object') return v.join(', ');
    return formatValue(v);
  }
  cls(k: string, v: any): string {
    return /statut|etat/i.test(k) && typeof v === 'string' ? badgeClass(v) : '';
  }
}
