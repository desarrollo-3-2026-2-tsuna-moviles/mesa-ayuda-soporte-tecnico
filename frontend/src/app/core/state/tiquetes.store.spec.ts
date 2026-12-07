import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TiquetesStore } from './tiquetes.store';
import { Reporte } from '../api/reportes.service';

const REPORTE_1: Reporte = {
  numero: 1,
  titulo: 'Sin red',
  descripcion: 'No hay acceso a internet',
  categoria: 'RED',
  prioridad: 'ALTA',
  estado: 'ABIERTO',
  fechaCreacion: '2026-12-06T10:00:00',
  vencimiento: null,
  estadoPlazo: 'PENDIENTE',
  responsable: null,
  solicitante: 'solicitante1',
};

const REPORTE_2: Reporte = {
  ...REPORTE_1,
  numero: 2,
  titulo: 'Monitor apagado',
  estado: 'ASIGNADO',
  estadoPlazo: 'CALCULADO',
  vencimiento: '2026-12-07T10:00:00',
  responsable: 'agente1',
};

describe('TiquetesStore', () => {
  let store: TiquetesStore;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    store = TestBed.inject(TiquetesStore);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('carga reportes y calcula señales derivadas', () => {
    store.cargarReportes({ estado: 'ABIERTO', page: 0, size: 20 });

    const req = http.expectOne(
      'http://localhost:8081/api/tiquetes?estado=ABIERTO&page=0&size=20',
    );
    expect(req.request.method).toBe('GET');
    req.flush({
      content: [REPORTE_1, REPORTE_2],
      totalElements: 2,
      totalPages: 1,
      number: 0,
      size: 20,
      first: true,
      last: true,
    });

    expect(store.tieneReportes()).toBe(true);
    expect(store.hayFiltrosActivos()).toBe(true);
    expect(store.pendientesDePlazo()).toBe(1);
    expect(store.totalElementos()).toBe(2);
  });

  it('actualiza un reporte existente en la lista', () => {
    store.reportes.set([REPORTE_1, REPORTE_2]);
    store.actualizarReporteEnLista({ ...REPORTE_1, estado: 'CERRADO' });

    expect(store.reportes()[0].estado).toBe('CERRADO');
    expect(store.reportes()[1].estado).toBe('ASIGNADO');
  });

  it('carga el tablero de vencimientos y calcula totales', () => {
    store.cargarTablero();

    const req = http.expectOne('http://localhost:8082/api/tablero');
    expect(req.request.method).toBe('GET');
    req.flush({
      horaServidor: '2026-12-06T12:00:00',
      vencidos: [{ numeroTiquete: 10, vencimiento: '2026-12-06T10:00:00', minutosRestantes: -120, tiempoRestante: 'vencido hace 2 h 0 min' }],
      venceHoy: [{ numeroTiquete: 11, vencimiento: '2026-12-06T16:00:00', minutosRestantes: 240, tiempoRestante: '4 h 0 min' }],
      venceEstaSemana: [],
    });

    expect(store.totalVencidos()).toBe(1);
    expect(store.totalAlertasTablero()).toBe(2);
  });
});
