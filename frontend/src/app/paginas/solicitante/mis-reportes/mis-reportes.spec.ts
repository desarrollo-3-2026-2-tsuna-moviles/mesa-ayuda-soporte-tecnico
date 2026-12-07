import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { MisReportes } from './mis-reportes';

const API = 'http://localhost:8081/api/tiquetes';

const PAGINA_VACIA = {
  content: [],
  totalElements: 0,
  totalPages: 0,
  number: 0,
  size: 20,
  first: true,
  last: true,
};

describe('MisReportes', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [MisReportes],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('carga los reportes del solicitante al iniciar', () => {
    const fixture = TestBed.createComponent(MisReportes);
    fixture.detectChanges();

    const req = http.expectOne(`${API}?page=0&size=20`);
    req.flush({
      content: [
        {
          numero: 15,
          titulo: 'Correo caído',
          descripcion: 'No envía mensajes',
          categoria: 'SOFTWARE',
          prioridad: 'ALTA',
          estado: 'RESUELTO',
          fechaCreacion: '2026-12-06T09:00:00',
          vencimiento: '2026-12-06T17:00:00',
          estadoPlazo: 'CALCULADO',
          responsable: 'agente1',
          solicitante: 'solicitante1',
        },
      ],
      totalElements: 1,
      totalPages: 1,
      number: 0,
      size: 20,
      first: true,
      last: true,
    });
    fixture.detectChanges();

    const html = fixture.nativeElement as HTMLElement;
    expect(html.textContent).toContain('Correo caído');
    expect(html.textContent).toContain('Cerrar reporte');
  });

  it('registra un reporte y muestra aviso de plazo pendiente si plazos-service está caído', () => {
    const fixture = TestBed.createComponent(MisReportes);
    fixture.detectChanges();
    http.expectOne(`${API}?page=0&size=20`).flush(PAGINA_VACIA);

    const comp = fixture.componentInstance as unknown as {
      titulo: string;
      descripcion: string;
      registrar(): void;
    };
    comp.titulo = 'Sin red';
    comp.descripcion = 'Cable desconectado';
    comp.registrar();

    const post = http.expectOne(API);
    expect(post.request.method).toBe('POST');
    post.flush({
      numero: 42,
      titulo: 'Sin red',
      descripcion: 'Cable desconectado',
      categoria: 'HARDWARE',
      prioridad: 'MEDIA',
      estado: 'ABIERTO',
      fechaCreacion: '2026-12-06T12:00:00',
      vencimiento: null,
      estadoPlazo: 'PENDIENTE',
      responsable: null,
      solicitante: 'solicitante1',
    });

    http.expectOne(`${API}?page=0&size=20`).flush(PAGINA_VACIA);
    fixture.detectChanges();

    const html = fixture.nativeElement as HTMLElement;
    expect(html.textContent).toContain('Reporte #42 registrado');
    expect(html.textContent).toContain('Plazo pendiente de calcular');
  });

  it('limpia el banner de último reporte creado al actualizar la lista', () => {
    const fixture = TestBed.createComponent(MisReportes);
    fixture.detectChanges();
    http.expectOne(`${API}?page=0&size=20`).flush(PAGINA_VACIA);

    const comp = fixture.componentInstance as unknown as {
      titulo: string;
      descripcion: string;
      registrar(): void;
      actualizarLista(): void;
    };
    comp.titulo = 'Sin red';
    comp.descripcion = 'Cable desconectado';
    comp.registrar();

    http.expectOne(API).flush({
      numero: 42,
      titulo: 'Sin red',
      descripcion: 'Cable desconectado',
      categoria: 'HARDWARE',
      prioridad: 'MEDIA',
      estado: 'ABIERTO',
      fechaCreacion: '2026-12-06T12:00:00',
      vencimiento: null,
      estadoPlazo: 'PENDIENTE',
      responsable: null,
      solicitante: 'solicitante1',
    });
    http.expectOne(`${API}?page=0&size=20`).flush(PAGINA_VACIA);
    fixture.detectChanges();

    const html = fixture.nativeElement as HTMLElement;
    expect(html.textContent).toContain('Reporte #42 registrado');

    comp.actualizarLista();
    http.expectOne(`${API}?page=0&size=20`).flush(PAGINA_VACIA);
    fixture.detectChanges();

    expect(html.textContent).not.toContain('Reporte #42 registrado');
    expect(html.textContent).not.toContain('Plazo pendiente de calcular');
  });

  it('limpia el selector de archivos si se rechaza un archivo y permite cerrar el banner', () => {
    const fixture = TestBed.createComponent(MisReportes);
    fixture.detectChanges();
    http.expectOne(`${API}?page=0&size=20`).flush(PAGINA_VACIA);

    const grande = new File([new Uint8Array(5 * 1024 * 1024 + 1)], 'grande.png', {
      type: 'image/png',
    });
    const inputFalso = {
      files: [grande] as unknown as FileList,
      value: 'C:\\fakepath\\grande.png',
    } as unknown as HTMLInputElement;

    const comp = fixture.componentInstance as unknown as {
      titulo: string;
      descripcion: string;
      archivosSeleccionados: File[];
      seleccionarArchivos(e: Event): void;
      registrar(): void;
    };
    comp.seleccionarArchivos({ target: inputFalso } as unknown as Event);
    fixture.detectChanges();

    const html = fixture.nativeElement as HTMLElement;
    expect(html.textContent).toContain('supera el límite de 5 MB');
    expect(comp.archivosSeleccionados).toEqual([]);
    expect(inputFalso.value).toBe('');

    comp.titulo = 'Sin red';
    comp.descripcion = 'Cable desconectado';
    comp.registrar();
    http.expectOne(API).flush({
      numero: 43,
      titulo: 'Sin red',
      descripcion: 'Cable desconectado',
      categoria: 'HARDWARE',
      prioridad: 'MEDIA',
      estado: 'ABIERTO',
      fechaCreacion: '2026-12-06T12:00:00',
      vencimiento: '2026-12-06T16:00:00',
      estadoPlazo: 'CALCULADO',
      responsable: null,
      solicitante: 'solicitante1',
    });
    http.expectOne(`${API}?page=0&size=20`).flush(PAGINA_VACIA);
    fixture.detectChanges();

    expect(html.textContent).toContain('Reporte #43 registrado');
    const btnCerrar = html.querySelector('.btn-cerrar-aviso') as HTMLButtonElement | null;
    expect(btnCerrar).not.toBeNull();
    btnCerrar!.click();
    fixture.detectChanges();
    expect(html.textContent).not.toContain('Reporte #43 registrado');
  });

  it('permite cerrar un reporte resuelto', () => {
    const fixture = TestBed.createComponent(MisReportes);
    fixture.detectChanges();
    const resuelto = {
      numero: 10,
      titulo: 'Falla resuelta',
      descripcion: 'Detalle',
      categoria: 'RED',
      prioridad: 'BAJA',
      estado: 'RESUELTO',
      fechaCreacion: '2026-12-06T09:00:00',
      vencimiento: '2026-12-07T09:00:00',
      estadoPlazo: 'CALCULADO',
      responsable: 'agente1',
      solicitante: 'solicitante1',
    };
    http.expectOne(`${API}?page=0&size=20`).flush({
      content: [resuelto],
      totalElements: 1,
      totalPages: 1,
      number: 0,
      size: 20,
      first: true,
      last: true,
    });
    fixture.detectChanges();

    const comp = fixture.componentInstance as unknown as { cerrarReporte(r: unknown): void };
    comp.cerrarReporte(resuelto);

    const put = http.expectOne(`${API}/10/estado`);
    expect(put.request.method).toBe('PUT');
    expect(put.request.body).toEqual({ estado: 'CERRADO' });
    put.flush({ ...resuelto, estado: 'CERRADO' });
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain('CERRADO');
  });
});
