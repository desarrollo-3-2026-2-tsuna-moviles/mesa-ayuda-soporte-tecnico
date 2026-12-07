import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, Router, RouterStateSnapshot, UrlTree, provideRouter } from '@angular/router';
import { rolGuard } from './auth.guard';
import { AuthService } from './auth.service';
import { AuthServiceFalso } from './auth.service.fake';

describe('rolGuard', () => {
  let auth: AuthServiceFalso;

  function ejecutar(rol: string): Promise<boolean | UrlTree> {
    const ruta = { data: { rol } } as unknown as ActivatedRouteSnapshot;
    const estado = { url: '/agente/bandeja' } as RouterStateSnapshot;
    return TestBed.runInInjectionContext(() => rolGuard(ruta, estado)) as Promise<boolean | UrlTree>;
  }

  beforeEach(() => {
    auth = new AuthServiceFalso();
    TestBed.configureTestingModule({
      providers: [provideRouter([]), { provide: AuthService, useValue: auth }],
    });
  });

  it('sin sesión manda al login y no deja pasar', async () => {
    const resultado = await ejecutar('agente');
    expect(resultado).toBe(false);
    expect(auth.pidioLogin).toBe(true);
  });

  it('con el rol correcto deja pasar', async () => {
    auth.conSesion('agente1', ['agente']);
    expect(await ejecutar('agente')).toBe(true);
  });

  it('con otro rol manda a /sin-permiso', async () => {
    auth.conSesion('solicitante1', ['solicitante']);
    const resultado = await ejecutar('agente');
    const router = TestBed.inject(Router);
    expect(router.serializeUrl(resultado as UrlTree)).toBe('/sin-permiso');
  });
});
