import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Compromisos } from './compromisos';

const API = 'http://localhost:8082/api/compromisos';

describe('Compromisos', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [Compromisos],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('lista los compromisos y guarda nuevas horas por PUT', () => {
    const fixture = TestBed.createComponent(Compromisos);
    fixture.detectChanges();

    const fila = { id: 1, categoria: 'RED', prioridad: 'ALTA', horasRespuesta: 8 };
    http.expectOne(`${API}/todos`).flush([fila]);
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain('RED');

    const comp = fixture.componentInstance as unknown as {
      horasEditadas: Record<number, number>;
      guardar(c: typeof fila): void;
    };
    comp.horasEditadas[1] = 16;
    comp.guardar(fila);

    const put = http.expectOne(`${API}/1`);
    expect(put.request.method).toBe('PUT');
    expect(put.request.body).toEqual({ horasRespuesta: 16 });
    put.flush({ ...fila, horasRespuesta: 16 });
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain('16 h');
  });
});
