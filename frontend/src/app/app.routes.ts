import { Routes } from '@angular/router';
import { Dashboard } from './pages/dashboard';
import { CrudPage } from './pages/crud-page';
import { ENTITIES } from './pages/entities';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
  { path: 'dashboard', component: Dashboard, title: 'GymFlow - Tableau de bord' },
  ...Object.keys(ENTITIES).map((k) => ({
    path: k, component: CrudPage, data: { entity: k }, title: `GymFlow - ${ENTITIES[k].title}`,
  })),
  { path: '**', redirectTo: 'dashboard' },
];
