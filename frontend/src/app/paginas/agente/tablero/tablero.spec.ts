import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { Tablero } from './tablero';

const API_TABLERO = 'http://localhost:8082/api/tablero';

describe('Tablero', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [Tablero],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('muestra las tres listas del tablero de vencimientos', () => {
    const fixture = TestBed.createComponent(Tablero);
    fixture.detectChanges();

    const req = http.expectOne(API_TABLERO);
    req.flush({
      horaServidor: '2026-12-06T14:00:00',
      vencidos: [
        { numeroTiquete: 1, vencimiento: '2026-12-06T12:00:00', minutosRestantes: -120, tiempoRestante: 'vencido hace 2 h 0 min' },
      ],
      venceHoy: [
        { numeroTiquete: 2, vencimiento: '2026-12-06T18:00:00', minutosRestantes: 240, tiempoRestante: '4 h 0 min' },
      ],
      venceEstaSemana: [
        { numeroTiquete: 3, vencimiento: '2026-12-08T10:00:00', minutosRestantes: 2640, tiempoRestante: '44 h 0 min' },
      ],
    });
    fixture.detectChanges();

    const html = fixture.nativeElement as HTMLElement;
    expect(html.textContent).toContain('Reporte #1');
    expect(html.textContent).toContain('vencido hace 2 h 0 min');
    expect(html.textContent).toContain('Reporte #2');
    expect(html.textContent).toContain('Reporte #3');
    expect(html.textContent).toContain('3 reporte(s) activos (1 vencidos)');
  });

  it('muestra aviso si falla la consulta al tablero', () => {
    const fixture = TestBed.createComponent(Tablero);
    fixture.detectChanges();

    http.expectOne(API_TABLERO).flush({}, { status: 503, statusText: 'Service Unavailable' });
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain(
      'No se pudo cargar el tablero de vencimientos',
    );
  });
});
