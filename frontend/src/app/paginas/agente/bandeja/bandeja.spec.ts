import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { Bandeja } from './bandeja';
import { AuthService } from '../../../core/auth/auth.service';
import { AuthServiceFalso } from '../../../core/auth/auth.service.fake';

const API = 'http://localhost:8081/api/tiquetes';

const REPORTE = {
  numero: 5,
  titulo: 'VPN no conecta',
  descripcion: 'Error 691',
  categoria: 'RED',
  prioridad: 'ALTA',
  estado: 'ABIERTO',
  fechaCreacion: '2026-12-06T08:00:00',
  vencimiento: '2026-12-06T16:00:00',
  estadoPlazo: 'CALCULADO',
  responsable: null,
  solicitante: 'solicitante1',
};

describe('Bandeja', () => {
  let auth: AuthServiceFalso;
  let http: HttpTestingController;

  beforeEach(() => {
    auth = new AuthServiceFalso();
    auth.conSesion('agente1', ['agente']);
    TestBed.configureTestingModule({
      imports: [Bandeja],
      providers: [
        provideRouter([]),
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: AuthService, useValue: auth },
      ],
    });
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('carga la bandeja paginada y aplica filtros combinados', () => {
    const fixture = TestBed.createComponent(Bandeja);
    fixture.detectChanges();

    http.expectOne(`${API}?page=0&size=20`).flush({
      content: [REPORTE],
      totalElements: 1,
      totalPages: 1,
      number: 0,
      size: 20,
      first: true,
      last: true,
    });
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain('VPN no conecta');

    const comp = fixture.componentInstance as unknown as {
      filtroEstado: string;
      filtroPrioridad: string;
      aplicarFiltros(): void;
    };
    comp.filtroEstado = 'ABIERTO';
    comp.filtroPrioridad = 'ALTA';
    comp.aplicarFiltros();

    const req = http.expectOne(`${API}?estado=ABIERTO&prioridad=ALTA&page=0&size=20`);
    expect(req.request.method).toBe('GET');
    req.flush({
      content: [REPORTE],
      totalElements: 1,
      totalPages: 1,
      number: 0,
      size: 20,
      first: true,
      last: true,
    });
  });

  it('asigna un reporte y cambia su estado', () => {
    const fixture = TestBed.createComponent(Bandeja);
    fixture.detectChanges();
    http.expectOne(`${API}?page=0&size=20`).flush({
      content: [REPORTE],
      totalElements: 1,
      totalPages: 1,
      number: 0,
      size: 20,
      first: true,
      last: true,
    });

    const comp = fixture.componentInstance as unknown as {
      asignar(r: unknown): void;
      cambiarEstado(r: unknown, estado: string): void;
    };
    comp.asignar(REPORTE);

    const putAsig = http.expectOne(`${API}/5/asignacion`);
    expect(putAsig.request.method).toBe('PUT');
    expect(putAsig.request.body).toEqual({ agente: 'agente1', realizadoPor: 'agente1' });
    const asignado = { ...REPORTE, estado: 'ASIGNADO', responsable: 'agente1' };
    putAsig.flush(asignado);
    fixture.detectChanges();

    comp.cambiarEstado(asignado, 'EN_PROGRESO');
    const putEstado = http.expectOne(`${API}/5/estado`);
    expect(putEstado.request.method).toBe('PUT');
    expect(putEstado.request.body).toEqual({ estado: 'EN_PROGRESO' });
    putEstado.flush({ ...asignado, estado: 'EN_PROGRESO' });
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain('EN_PROGRESO');
  });
});
