import { TestBed } from '@angular/core/testing';
import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { firstValueFrom } from 'rxjs';
import { tokenInterceptor } from './token.interceptor';
import { AuthService } from './auth.service';
import { AuthServiceFalso } from './auth.service.fake';

describe('tokenInterceptor', () => {
  let auth: AuthServiceFalso;
  let http: HttpClient;
  let servidor: HttpTestingController;

  beforeEach(() => {
    auth = new AuthServiceFalso();
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([tokenInterceptor])),
        provideHttpClientTesting(),
        { provide: AuthService, useValue: auth },
      ],
    });
    http = TestBed.inject(HttpClient);
    servidor = TestBed.inject(HttpTestingController);
  });

  afterEach(() => servidor.verify());

  /** Espera a que el interceptor termine de pedir el token. */
  const esperar = () => new Promise((listo) => setTimeout(listo));

  it('agrega el token a las peticiones hacia tiquetes-service', async () => {
    auth.conSesion('agente1', ['agente'], 'abc123');
    const respuesta = firstValueFrom(http.get('http://localhost:8081/api/sesion'));
    await esperar();

    const peticion = servidor.expectOne('http://localhost:8081/api/sesion');
    expect(peticion.request.headers.get('Authorization')).toBe('Bearer abc123');
    peticion.flush({});
    await respuesta;
  });

  it('no agrega el token a otras direcciones', async () => {
    auth.conSesion('agente1', ['agente'], 'abc123');
    const respuesta = firstValueFrom(http.get('https://otra-pagina.com/datos'));
    await esperar();

    const peticion = servidor.expectOne('https://otra-pagina.com/datos');
    expect(peticion.request.headers.has('Authorization')).toBe(false);
    peticion.flush({});
    await respuesta;
  });

  it('sin sesión la petición sale sin token', async () => {
    const respuesta = firstValueFrom(http.get('http://localhost:8082/api/tablero'));
    await esperar();

    const peticion = servidor.expectOne('http://localhost:8082/api/tablero');
    expect(peticion.request.headers.has('Authorization')).toBe(false);
    peticion.flush({});
    await respuesta;
  });
});
