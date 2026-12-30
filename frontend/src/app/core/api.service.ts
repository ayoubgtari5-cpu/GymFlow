import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { APP_CONFIG } from './config';

/** Appels HTTP generiques vers la Gateway (le jeton est ajoute par l'interceptor Keycloak). */
@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);
  private readonly base = APP_CONFIG.gatewayUrl;

  private params(query?: Record<string, any>): HttpParams {
    let p = new HttpParams();
    Object.entries(query ?? {}).forEach(([k, v]) => {
      if (v !== null && v !== undefined && v !== '') p = p.set(k, String(v));
    });
    return p;
  }

  list(endpoint: string, query?: Record<string, any>): Observable<any[]> {
    return this.http.get<any[]>(this.base + endpoint, { params: this.params(query) });
  }

  request(method: string, url: string, body?: any): Observable<any> {
    return this.http.request(method, this.base + url, { body });
  }

  create(endpoint: string, body: any): Observable<any> {
    return this.http.post(this.base + endpoint, body);
  }

  update(endpoint: string, id: any, body: any): Observable<any> {
    return this.http.put(`${this.base}${endpoint}/${id}`, body);
  }

  delete(endpoint: string, id: any): Observable<any> {
    return this.http.delete(`${this.base}${endpoint}/${id}`);
  }

  downloadPdf(url: string, filename: string): void {
    this.http.get(this.base + url, { responseType: 'blob' }).subscribe((blob) => {
      const a = document.createElement('a');
      a.href = URL.createObjectURL(blob);
      a.download = filename;
      a.click();
      URL.revokeObjectURL(a.href);
    });
  }

  welcome(port: number): Observable<string> {
    return this.http.get(`http://localhost:${port}/welcome`, { responseType: 'text' });
  }
}
