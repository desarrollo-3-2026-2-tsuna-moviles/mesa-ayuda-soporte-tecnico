import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { App } from './app';
import { routes } from './app.routes';

describe('App (layout)', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter(routes)],
    }).compileComponents();
  });

  it('se crea la aplicación', () => {
    const fixture = TestBed.createComponent(App);
    expect(fixture.componentInstance).toBeTruthy();
  });

  it('muestra el nombre de la aplicación en el encabezado', () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    const pagina = fixture.nativeElement as HTMLElement;
    expect(pagina.querySelector('.marca')?.textContent).toContain('Mesa de ayuda');
  });

  it('el menú tiene enlaces a la vista de solicitante y a la de agente', () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    const pagina = fixture.nativeElement as HTMLElement;
    const enlaces = Array.from(pagina.querySelectorAll('.menu a')).map((a) => a.getAttribute('href'));
    expect(enlaces).toContain('/solicitante/mis-reportes');
    expect(enlaces).toContain('/agente/bandeja');
    expect(enlaces).toContain('/agente/tablero');
  });
});

describe('Rutas', () => {
  it('tiene una ruta para el solicitante y otra para el agente', () => {
    const caminos = routes.map((r) => r.path);
    expect(caminos).toContain('solicitante');
    expect(caminos).toContain('agente');
    expect(caminos).toContain('**');
  });
});
