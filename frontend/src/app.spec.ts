import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { ApiService, Cargo, Usuario } from './api';
import { AppComponent } from './app';

describe('Flujos Angular de Galerías Fénix',()=>{
  const admin:Usuario={usuarioId:1,nombreUsuario:'admin',rol:'ADMINISTRADOR',estado:'ACTIVO'};
  let api:{usuario:ReturnType<typeof signal<Usuario|null>>;esAdmin:()=>boolean;get:ReturnType<typeof vi.fn>;send:ReturnType<typeof vi.fn>;restore:ReturnType<typeof vi.fn>};

  beforeEach(()=>{
    api={usuario:signal(admin),esAdmin:()=>api.usuario()?.rol==='ADMINISTRADOR',
      get:vi.fn().mockResolvedValue({items:[],total:0,page:1,pageSize:20}),send:vi.fn(),restore:vi.fn()};
    TestBed.configureTestingModule({providers:[{provide:ApiService,useValue:api}]});
  });

  it('ofrece la navegación del propietario sin opciones de administración',()=>{
    api.usuario.set({usuarioId:7,nombreUsuario:'socio7',rol:'PROPIETARIO',estado:'ACTIVO'});
    const app=TestBed.createComponent(AppComponent).componentInstance;
    expect(app.nav.map(x=>x.id)).toEqual(['portal/mis-deudas/resumen','portal/mis-puestos','portal/mis-cargos','portal/mis-pagos']);
  });

  it('permite al propietario registrar un cargo propio sin elegir otro usuario',async()=>{
    api.usuario.set({usuarioId:7,nombreUsuario:'socio7',rol:'PROPIETARIO',estado:'ACTIVO'});
    api.get.mockResolvedValue([{cargoId:8,codigoPuesto:'A001',motivo:'Mantenimiento',estado:'PENDIENTE',monto:85}]);
    api.send.mockResolvedValue({pagoId:1,numeroComprobante:'GF-TEST',montoTotal:85});
    const fixture=TestBed.createComponent(AppComponent);
    const app=fixture.componentInstance;
    fixture.detectChanges();
    await fixture.whenStable();
    app.open('portal/mis-cargos');
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('.heading button').textContent.trim()).toBe('Registrar pago');
    await app.newRecord();
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('select[name="usuarioId"]')).toBeNull();
    expect(app.methods.map(m=>m.value)).toEqual(['TRANSFERENCIA','DEPOSITO']);
    expect(api.get).toHaveBeenCalledWith('/portal/mis-cargos',{estado:'PENDIENTE'});
    app.toggle(8,true);
    await app.submitPayment();
    expect(api.send).not.toHaveBeenCalled();
    app.payment['numeroOperacion']='OPE-85';
    await app.submitPayment();
    expect(api.send).toHaveBeenCalledWith('POST','/pagos',expect.objectContaining({
      usuarioId:7,metodoPago:'TRANSFERENCIA',numeroOperacion:'OPE-85',cargoIds:[8],
    }));
    expect(app.registered()?.numeroComprobante).toBe('GF-TEST');
  });

  it('selecciona y desmarca todos los puestos desde el formulario de cargos',async()=>{
    const fixture=TestBed.createComponent(AppComponent);
    fixture.detectChanges();
    await fixture.whenStable();
    const app=fixture.componentInstance;
    app.tab.set('cargos');
    app.wizard.set('cargo');
    app.charge={motivoCobroId:3,monto:12.25};
    app.chargePlaces.set([
      {puestoId:5,codigo:'A001',estado:'OCUPADO'},
      {puestoId:6,codigo:'A002',estado:'OCUPADO'},
    ]);
    fixture.detectChanges();
    const host:HTMLElement=fixture.nativeElement;
    const master=host.querySelector<HTMLInputElement>('fieldset.choices + label input')!;
    const first=host.querySelector<HTMLInputElement>('fieldset.choices input')!;
    expect(master.checked).toBe(false);
    master.click();
    fixture.detectChanges();
    expect(app.selectedIds()).toEqual([5,6]);
    expect(first.checked).toBe(true);
    expect(app.cargoTotal).toBe(24.5);
    first.click();
    fixture.detectChanges();
    expect(master.checked).toBe(false);
    expect(master.indeterminate).toBe(true);
    expect(app.cargoTotal).toBe(12.25);
    master.click();
    fixture.detectChanges();
    expect(master.checked).toBe(true);
    master.click();
    fixture.detectChanges();
    expect(app.selectedIds()).toEqual([]);
    expect(first.checked).toBe(false);
    expect(app.cargoTotal).toBe(0);
    expect(api.send).not.toHaveBeenCalled();
  });

  it('utiliza los contratos de cargo individual y cargo masivo',async()=>{
    const app=TestBed.createComponent(AppComponent).componentInstance;
    app.tab.set('cargos');
    app.wizard.set('cargo');
    app.charge={motivoCobroId:3,monto:12.25};
    app.toggle(5,true);
    await app.submitCharge();
    expect(api.send).toHaveBeenCalledWith('POST','/cargos',expect.objectContaining({puestoId:5,motivoCobroId:3,monto:12.25}));
    app.wizard.set('cargo');
    app.toggle(6,true);
    await app.submitCharge();
    expect(api.send).toHaveBeenCalledWith('POST','/cargos/generacion-masiva',expect.objectContaining({puestoIds:[5,6],motivoCobroId:3,monto:12.25}));
  });

  it('calcula el total de cargos completos y no envía un importe parcial a la API de pagos',async()=>{
    const app=TestBed.createComponent(AppComponent).componentInstance;
    app.tab.set('pagos');
    app.wizard.set('pago');
    app.payment={usuarioId:4,metodoPago:'TRANSFERENCIA'};
    const cargos:Cargo[]=[
      {cargoId:8,codigoPuesto:'A001',motivo:'Servicio',estado:'PENDIENTE',monto:0.1},
      {cargoId:9,codigoPuesto:'A002',motivo:'Mantenimiento',estado:'PENDIENTE',monto:0.2},
    ];
    app.pending.set(cargos);
    app.toggle(8,true);
    app.toggle(9,true);
    app.toggle(9,true);
    expect(app.pagoTotal).toBe(0.3);
    await app.submitPayment();
    expect(api.send).not.toHaveBeenCalled();
    expect(app.error()).toContain('Número de operación');
    app.payment['numeroOperacion']='OPE-42';
    api.send.mockResolvedValue({pagoId:1,numeroComprobante:'GF-001',montoTotal:0.3});
    await app.submitPayment();
    expect(api.send).toHaveBeenCalledWith('POST','/pagos',{
      usuarioId:4,metodoPago:'TRANSFERENCIA',numeroOperacion:'OPE-42',observaciones:null,cargoIds:[8,9],
    });
    expect(app.registered()?.numeroComprobante).toBe('GF-001');
  });
});
