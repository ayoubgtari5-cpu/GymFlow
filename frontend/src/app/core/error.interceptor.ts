import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import { catchError, throwError } from 'rxjs';

/** Affiche un message clair pour chaque erreur renvoyee par la Gateway ou un microservice. */
export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const snack = inject(MatSnackBar);
  return next(req).pipe(
    catchError((err: HttpErrorResponse) => {
      let msg: string;
      const body = err.error && typeof err.error === 'object' ? err.error : null;
      switch (err.status) {
        case 0:
          msg = 'Gateway injoignable (http://localhost:8087) : est-elle demarree ?';
          break;
        case 401:
          msg = '401 - Non authentifie : reconnectez-vous.';
          break;
        case 403:
          msg = '403 - Acces refuse : votre role ne permet pas cette action.';
          break;
        default: {
          const detail = body?.detail || body?.message || body?.title || err.statusText;
          const champs = body?.errors ? ' (' + JSON.stringify(body.errors) + ')' : '';
          msg = `${err.status} - ${detail}${champs}`;
        }
      }
      snack.open(msg, 'OK', { duration: 7000, panelClass: 'snack-error' });
      return throwError(() => err);
    }),
  );
};
