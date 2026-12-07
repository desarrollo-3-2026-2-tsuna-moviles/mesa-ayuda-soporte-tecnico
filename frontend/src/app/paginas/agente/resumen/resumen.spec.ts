import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Resumen } from './resumen';

const API = 'http://localhost:8081/api/tiquetes/resumen';

describe('Resumen', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [Resumen],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('muestra el resumen por categoría y calcula los totales generales', () => {
    const fixture = TestBed.createComponent(Resumen);
    fixture.detectChanges();

    http.expectOne(API).flush([
      { categoria: 'RED', abierto: 2, asignado: 1, enProgreso: 0, resuelto: 1, cerrado: 0, vencidos: 1, total: 4 },
      { categoria: 'HARDWARE', abierto: 1, asignado: 0, enProgreso: 1, resuelto: 0, cerrado: 1, vencidos: 0, total: 3 },
    ]);
    fixture.detectChanges();

    const html = fixture.nativeElement as HTMLElement;
    expect(html.textContent).toContain('RED');
    expect(html.textContent).toContain('HARDWARE');
    expect(html.querySelector('tfoot')?.textContent).toContain('7');
  });
});
