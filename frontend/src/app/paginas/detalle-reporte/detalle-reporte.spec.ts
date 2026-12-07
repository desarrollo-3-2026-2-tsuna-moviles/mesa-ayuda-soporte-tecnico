import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ActivatedRoute, convertToParamMap, provideRouter } from '@angular/router';
import { DetalleReporte } from './detalle-reporte';
import { AuthService } from '../../core/auth/auth.service';
import { AuthServiceFalso } from '../../core/auth/auth.service.fake';

const API = 'http://localhost:8081/api/tiquetes/7';

const REPORTE = {
  numero: 7,
  titulo: 'Impresora atascada',
  descripcion: 'No saca hojas',
  categoria: 'HARDWARE',
  prioridad: 'BAJA',
  estado: 'ASIGNADO',
  fechaCreacion: '2026-12-05T10:00:00',
  vencimiento: '2026-12-07T10:00:00',
  estadoPlazo: 'CALCULADO',
  responsable: 'agente1',
  solicitante: 'solicitante1',
};

describe('DetalleReporte', () => {
  let auth: AuthServiceFalso;
  let servidor: HttpTestingController;

  function crear() {
    const fixture = TestBed.createComponent(DetalleReporte);
    fixture.detectChanges();
    return fixture;
  }

  beforeEach(() => {
    auth = new AuthServiceFalso();
    TestBed.configureTestingModule({
      imports: [DetalleReporte],
      providers: [
        provideRouter([]),
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: AuthService, useValue: auth },
        { provide: ActivatedRoute, useValue: { snapshot: { paramMap: convertToParamMap({ numero: '7' }) } } },
      ],
    });
    servidor = TestBed.inject(HttpTestingController);
  });

  afterEach(() => servidor.verify());

  it('el agente ve datos, historial, capturas y comentarios', () => {
    auth.conSesion('agente1', ['agente']);
    const fixture = crear();

    servidor.expectOne(API).flush(REPORTE);
    servidor.expectOne(API + '/historial').flush([
      { realizadoPor: 'agente1', responsableAnterior: null, responsableNuevo: 'agente1', estadoAnterior: 'ABIERTO', fecha: '2026-12-05T10:05:00', motivo: null },
      { realizadoPor: 'solicitante1', responsableAnterior: 'agente1', responsableNuevo: 'agente1', estadoAnterior: 'CERRADO', fecha: '2026-12-06T09:00:00', motivo: 'Volvió a fallar' },
    ]);
    servidor.expectOne(API + '/capturas').flush([
      { id: 1, nombreArchivo: 'error.png', tipoContenido: 'image/png', tamano: 2048, fecha: '2026-12-05T10:01:00', urlDescarga: '/api/tiquetes/7/capturas/1' },
    ]);
    servidor.expectOne(API + '/comentarios').flush([
      { id: 1, autor: 'agente1', contenido: 'Ya voy en camino', fechaCreacion: '2026-12-05T10:10:00' },
    ]);
    fixture.detectChanges();

    const pagina = fixture.nativeElement as HTMLElement;
    expect(pagina.querySelector('h1')?.textContent).toContain('Impresora atascada');
    expect(pagina.querySelector('.historial')?.textContent).toContain('agente1');
    // SCRUM-50: la reapertura se muestra con su motivo
    expect(pagina.querySelector('.historial')?.textContent).toContain('reabrió');
    expect(pagina.querySelector('.historial')?.textContent).toContain('Volvió a fallar');
    expect(pagina.querySelector('.capturas')?.textContent).toContain('error.png');
    expect(pagina.querySelector('.capturas')?.textContent).toContain('2 KB');
    expect(pagina.querySelector('.comentario')?.textContent).toContain('Ya voy en camino');
  });

  it('el solicitante no pide ni ve el historial', () => {
    auth.conSesion('solicitante1', ['solicitante']);
    const fixture = crear();

    servidor.expectOne(API).flush(REPORTE);
    servidor.expectNone(API + '/historial');
    servidor.expectOne(API + '/capturas').flush([]);
    servidor.expectOne(API + '/comentarios').flush([]);
    fixture.detectChanges();

    const pagina = fixture.nativeElement as HTMLElement;
    expect(pagina.querySelector('.historial')).toBeNull();
    expect(pagina.textContent).toContain('Este reporte no tiene capturas');
  });

  it('si el reporte es de otro muestra el aviso de permiso', () => {
    auth.conSesion('solicitante2', ['solicitante']);
    const fixture = crear();

    servidor.expectOne(API).flush({}, { status: 403, statusText: 'Forbidden' });
    fixture.detectChanges();

    const pagina = fixture.nativeElement as HTMLElement;
    expect(pagina.querySelector('.error')?.textContent).toContain('No tienes permiso');
  });

  it('si los comentarios no están disponibles lo avisa', () => {
    auth.conSesion('agente1', ['agente']);
    const fixture = crear();

    servidor.expectOne(API).flush(REPORTE);
    servidor.expectOne(API + '/historial').flush([]);
    servidor.expectOne(API + '/capturas').flush([]);
    servidor.expectOne(API + '/comentarios').flush({}, { status: 404, statusText: 'Not Found' });
    fixture.detectChanges();

    const pagina = fixture.nativeElement as HTMLElement;
    expect(pagina.textContent).toContain('Los comentarios no están disponibles');
  });

  it('enviar un comentario lo agrega a la lista', () => {
    auth.conSesion('agente1', ['agente']);
    const fixture = crear();
    servidor.expectOne(API).flush(REPORTE);
    servidor.expectOne(API + '/historial').flush([]);
    servidor.expectOne(API + '/capturas').flush([]);
    servidor.expectOne(API + '/comentarios').flush([]);

    const componente = fixture.componentInstance as unknown as { nuevoComentario: string; comentar(): void };
    componente.nuevoComentario = 'Revisado';
    componente.comentar();

    const peticion = servidor.expectOne(API + '/comentarios');
    expect(peticion.request.method).toBe('POST');
    expect(peticion.request.body).toEqual({ autor: 'agente1', contenido: 'Revisado' });
    peticion.flush({ id: 2, autor: 'agente1', contenido: 'Revisado', fechaCreacion: '2026-12-05T11:00:00' });
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Revisado');
  });

  it('el solicitante puede cerrar un reporte resuelto y reabrir uno cerrado con motivo', () => {
    auth.conSesion('solicitante1', ['solicitante']);
    const fixture = crear();
    servidor.expectOne(API).flush({ ...REPORTE, estado: 'RESUELTO' });
    servidor.expectOne(API + '/capturas').flush([]);
    servidor.expectOne(API + '/comentarios').flush([]);
    fixture.detectChanges();

    const comp = fixture.componentInstance as unknown as {
      cerrarReporte(): void;
      motivoReapertura: string;
      reabrirReporte(): void;
    };
    comp.cerrarReporte();

    const putEstado = servidor.expectOne(API + '/estado');
    expect(putEstado.request.method).toBe('PUT');
    expect(putEstado.request.body).toEqual({ estado: 'CERRADO' });
    putEstado.flush({ ...REPORTE, estado: 'CERRADO' });
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Reabrir reporte');

    comp.motivoReapertura = 'Volvió a fallar hoy';
    comp.reabrirReporte();

    const putReabrir = servidor.expectOne(API + '/reapertura');
    expect(putReabrir.request.method).toBe('PUT');
    expect(putReabrir.request.body).toEqual({ motivo: 'Volvió a fallar hoy' });
    putReabrir.flush({ ...REPORTE, estado: 'ASIGNADO' });
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain('reabierto');
  });
});
