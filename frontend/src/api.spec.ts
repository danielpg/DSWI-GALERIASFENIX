import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ApiService, Usuario } from './api';

const owner:Usuario={usuarioId:7,nombreUsuario:'socio7',rol:'PROPIETARIO',estado:'ACTIVO'};

describe('Contrato HTTP de Galerías Fénix',()=>{
  let api:ApiService;
  let http:HttpTestingController;

  beforeEach(()=>{
    sessionStorage.clear();
    TestBed.configureTestingModule({providers:[provideHttpClient(),provideHttpClientTesting()]});
    api=TestBed.inject(ApiService);
    http=TestBed.inject(HttpTestingController);
  });
  afterEach(()=>{http.verify();sessionStorage.clear();});

  async function signIn(){
    const promise=api.login('socio7','clave de prueba');
    const req=http.expectOne('/api/v1/auth/login');
    expect(req.request.method).toBe('POST');
    expect(req.request.headers.has('Authorization')).toBe(false);
    expect(req.request.body).toEqual({nombreUsuario:'socio7',password:'clave de prueba'});
    req.flush({accessToken:'fake-jwt',tokenType:'Bearer',expiresIn:120,usuario:owner});
    await promise;
  }

  it('inicia sesión y consulta los cargos de la cuenta sin pasar un ID de propietario',async()=>{
    await signIn();
    expect(api.usuario()).toEqual(owner);
    expect(api.esAdmin()).toBe(false);
    const pending=api.get('/portal/mis-cargos',{estado:'PENDIENTE'});
    const req=http.expectOne('/api/v1/portal/mis-cargos?estado=PENDIENTE');
    expect(req.request.headers.get('Authorization')).toBe('Bearer fake-jwt');
    expect(req.request.params.has('usuarioId')).toBe(false);
    req.flush([{cargoId:17,monto:42}]);
    await expect(pending).resolves.toEqual([{cargoId:17,monto:42}]);
  });

  it('consulta el comprobante como HTML autenticado',async()=>{
    await signIn();
    const pending=api.html('/pagos/5/comprobante');
    const req=http.expectOne('/api/v1/pagos/5/comprobante');
    expect(req.request.responseType).toBe('text');
    expect(req.request.headers.get('Accept')).toBe('text/html');
    expect(req.request.headers.get('Authorization')).toBe('Bearer fake-jwt');
    req.flush('<h1>Recibo de prueba</h1>');
    await expect(pending).resolves.toBe('<h1>Recibo de prueba</h1>');
  });

  it('elimina la sesión local si el token deja de ser válido',async()=>{
    await signIn();
    const pending=api.get('/portal/mis-puestos');
    http.expectOne('/api/v1/portal/mis-puestos').flush({}, {status:401,statusText:'Unauthorized'});
    await expect(pending).rejects.toThrow('La sesión terminó.');
    expect(api.usuario()).toBeNull();
    expect(sessionStorage.getItem('gf-token')).toBeNull();
  });
});
