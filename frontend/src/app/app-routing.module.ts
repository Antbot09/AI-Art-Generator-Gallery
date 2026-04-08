import { Routes } from '@angular/router';
import { GalleryComponent } from './components/gallery/gallery.component';
import { GeneratorComponent } from './components/generator/generator.component';

export const routes: Routes = [
  { path: '', redirectTo: '/gallery', pathMatch: 'full' },
  { path: 'gallery', component: GalleryComponent },
  { path: 'generator', component: GeneratorComponent }
];