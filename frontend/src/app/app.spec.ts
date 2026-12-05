import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { App } from './app';
import { routes } from './app.routes';
import { AuthService } from './core/auth/auth.service';
import { AuthServiceFalso } from './core/auth/auth.service.fake';
import { rolGuard } from './core/auth/auth.guard';

describe('App (layout)', () => {
  let auth: AuthServiceFalso;

  beforeEach(async () => {
    auth = new AuthServiceFalso();
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter(routes), { provide: AuthService, useValue: auth }],
    }).compileComponents();
  });

  function enlacesDelMenu(): (string | null)[] {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    const pagina = fixture.nativeElement as HTMLElement;
    return Array.from(pagina.querySelectorAll('.menu a')).map((a) => a.getAttribute('href'));
  }

  it('muestra el nombre de la aplicación en el encabezado', () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    const pagina = fixture.nativeElement as HTMLElement;
    expect(pagina.querySelector('.marca')?.textContent).toContain('Mesa de ayuda');
  });

  it('sin sesión muestra el botón de iniciar sesión y no muestra menú', () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    const pagina = fixture.nativeElement as HTMLElement;
    expect(pagina.querySelector('.sesion button')?.textContent).toContain('Iniciar sesión');
    expect(enlacesDelMenu().length).toBe(0);
  });

  it('el solicitante solo ve su menú', () => {
    auth.conSesion('solicitante1', ['solicitante']);
    const enlaces = enlacesDelMenu();
    expect(enlaces).toContain('/solicitante/mis-reportes');
    expect(enlaces).not.toContain('/agente/bandeja');
  });

  it('el agente ve la bandeja y el tablero', () => {
    auth.conSesion('agente1', ['agente']);
    const enlaces = enlacesDelMenu();
    expect(enlaces).toContain('/agente/bandeja');
    expect(enlaces).toContain('/agente/tablero');
    expect(enlaces).not.toContain('/solicitante/mis-reportes');
  });
});

describe('Rutas', () => {
  it('las vistas de solicitante y agente están protegidas por rol', () => {
    const solicitante = routes.find((r) => r.path === 'solicitante');
    const agente = routes.find((r) => r.path === 'agente');
    expect(solicitante?.canActivate).toContain(rolGuard);
    expect(solicitante?.data?.['rol']).toBe('solicitante');
    expect(agente?.canActivate).toContain(rolGuard);
    expect(agente?.data?.['rol']).toBe('agente');
  });
});
