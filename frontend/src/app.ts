import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DomSanitizer, SafeResourceUrl } from '@angular/platform-browser';
import { ApiService, Cargo, Motivo, Page, Pago, Puesto, Row, Usuario } from './api';
import { Action, Column, Field, FieldsComponent, Option, TableComponent, money } from './ui';

type Tab = 'inicio'|'usuarios'|'puestos'|'motivos-cobro'|'cargos'|'pagos'|'reportes'|'portal/mis-puestos'|'portal/mis-cargos'|'portal/mis-pagos'|'portal/mis-deudas/resumen';
type Editor = {title:string; path:string; method:'POST'|'PUT'|'PATCH'; fields:Field[]; values:Row};
type Detail = {title:string; data?:Row; rows?:Row[]; columns?:Column[]; html?:SafeResourceUrl};

const states: Option[] = [{value:'ACTIVO',label:'Activo'},{value:'INACTIVO',label:'Inactivo'}];
const places: Option[] = [{value:'OCUPADO',label:'Ocupado'},{value:'DESOCUPADO',label:'Desocupado'}];
const debts: Option[] = [{value:'PENDIENTE',label:'Pendiente'},{value:'PAGADO',label:'Pagado'}];
const roles: Option[] = [{value:1,label:'Administrador'},{value:2,label:'Propietario'}];
const methods: Option[] = [{value:'EFECTIVO',label:'Efectivo'},{value:'TRANSFERENCIA',label:'Transferencia'},{value:'DEPOSITO',label:'Depósito'},{value:'OTRO',label:'Otro'}];

const identity:Field[] = [{key:'nombres',label:'Nombres',maxlength:100},{key:'apellidos',label:'Apellidos',maxlength:100},
 {key:'tipoDocumento',label:'Tipo de documento',maxlength:20},{key:'numeroDocumento',label:'Número de documento',maxlength:25},
 {key:'telefono',label:'Teléfono',type:'tel',maxlength:30},{key:'correo',label:'Correo',type:'email',maxlength:150},{key:'direccion',label:'Dirección',maxlength:250}];
const puestoFields: Field[] = [{key:'descripcion',label:'Descripción',maxlength:250},{key:'ubicacion',label:'Ubicación',maxlength:150}];
const motivoFields: Field[] = [{key:'nombre',label:'Nombre',required:true,maxlength:120},{key:'descripcion',label:'Descripción',maxlength:250},{key:'precioSugerido',label:'Precio sugerido (S/)',type:'number',required:true,min:0.01,max:99999999.99}];

const c = (key:string,label:string,format?:Column['format']): Column => ({key,label,format});
const usuarioCols = [c('nombreUsuario','Usuario'),c('nombres','Nombres'),c('apellidos','Apellidos'),c('numeroDocumento','Documento'),c('rol','Rol'),c('estado','Estado','status')];
const puestoCols = [c('codigo','Código'),c('descripcion','Descripción'),c('ubicacion','Ubicación'),c('propietario','Propietario'),c('estado','Estado','status')];
const motivoCols = [c('nombre','Nombre'),c('descripcion','Descripción'),c('precioSugerido','Precio sugerido','money'),c('estado','Estado','status')];
const cargoCols = [c('cargoId','Cargo'),c('codigoPuesto','Puesto'),c('motivo','Motivo'),c('propietario','Propietario'),c('monto','Importe','money'),c('fechaCargo','Fecha','date'),c('estado','Estado','status')];
const pagoCols = [c('numeroComprobante','Comprobante'),c('propietario','Propietario'),c('metodoPago','Método'),c('fechaPago','Fecha','date'),c('montoTotal','Total','money')];
const historialCols = [c('codigoPuesto','Puesto'),c('propietario','Propietario'),c('fechaInicio','Inicio','date'),c('fechaFin','Fin','date'),c('observacion','Observación')];
const pagoDetalleCols = [c('cargoId','Cargo'),c('codigoPuesto','Puesto'),c('descripcionCargo','Descripción'),c('montoPagado','Importe','money')];
const tabColumns: Partial<Record<Tab, Column[]>> = {usuarios:usuarioCols,puestos:puestoCols,'motivos-cobro':motivoCols,cargos:cargoCols,pagos:pagoCols,'portal/mis-puestos':puestoCols,'portal/mis-cargos':cargoCols,'portal/mis-pagos':pagoCols};

const adminTabs: {id:Tab;label:string;hint:string}[] = [
 {id:'inicio',label:'Inicio',hint:'Accede a los módulos de gestión de la galería.'},
 {id:'usuarios',label:'Usuarios',hint:'Administra cuentas, roles y datos de propietarios.'},
 {id:'puestos',label:'Puestos',hint:'Consulta los puestos y sus asignaciones.'},
 {id:'motivos-cobro',label:'Motivos de cobro',hint:'Define el catálogo y los importes sugeridos.'},
 {id:'cargos',label:'Cargos',hint:'Genera y consulta las obligaciones por puesto.'},
 {id:'pagos',label:'Pagos',hint:'Registra pagos completos y consulta comprobantes.'},
 {id:'reportes',label:'Reportes',hint:'Consulta la caja diaria y las deudas por propietario.'},
];
const portalTabs: typeof adminTabs = [
 {id:'portal/mis-deudas/resumen',label:'Resumen',hint:'Consulta el estado de tus obligaciones.'},
 {id:'portal/mis-puestos',label:'Mis puestos',hint:'Puestos asignados actualmente a tu cuenta.'},
 {id:'portal/mis-cargos',label:'Mis cargos',hint:'Consulta tus cargos pendientes y pagados.'},
 {id:'portal/mis-pagos',label:'Mis pagos',hint:'Consulta tu historial de pagos y comprobantes.'},
];

const detailAction: Action = {id:'ver',label:'Ver'};
const editAction: Action = {id:'editar',label:'Editar'};
const stateAction: Action = {id:'estado',label:'Cambiar estado'};
const receiptAction: Action = {id:'comprobante',label:'Comprobante'};
const userLabel = (u:Usuario) => [u.nombres,u.apellidos].filter(Boolean).join(' ') || u.nombreUsuario;

@Component({
  selector:'app-root',
  imports:[FormsModule,FieldsComponent,TableComponent],
  templateUrl:'./app.html',
})
export class AppComponent implements OnInit {
  readonly api = inject(ApiService);
  private readonly sanitizer = inject(DomSanitizer);
  readonly initializing=signal(true);
  readonly tab=signal<Tab>('inicio');
  readonly rows=signal<Row[]>([]);
  readonly metrics=signal<Partial<Record<Tab,number>>>({});
  readonly state=signal<Row>({});
  readonly count=signal(0);
  readonly page=signal(1);
  readonly pageSize=20;
  readonly pageTabs: Tab[]=['usuarios','puestos','cargos','pagos','portal/mis-pagos'];
  private listSeq=0;
  readonly loading=signal(false);
  readonly busy=signal(false);
  readonly error=signal('');
  readonly success=signal('');
  readonly editor=signal<Editor|null>(null);
  readonly detail=signal<Detail|null>(null);
  readonly wizard=signal<'cargo'|'pago'|null>(null);
  readonly owners=signal<Usuario[]>([]);
  readonly selectedIds=signal<number[]>([]);
  readonly registered=signal<Pago|null>(null);
  readonly chargePlaces=signal<Puesto[]>([]);
  readonly chargeMotives=signal<Motivo[]>([]);
  readonly pending=signal<Cargo[]>([]);
  readonly pendingLoading=signal(false);
  readonly reportKind=signal<'caja'|'deudas'>('caja');
  readonly reportCaja=signal<Row|null>(null);
  readonly reportDeudas=signal<Row[]|null>(null);
  readonly money=money;
  get methods(){return this.api.esAdmin()?methods:methods.filter(m=>m.value==='TRANSFERENCIA'||m.value==='DEPOSITO');}
  readonly debts=debts;
  readonly pagoCols=pagoCols;
  readonly cargoCols=cargoCols;
  loginUser='';
  loginPassword='';
  filters: Row={};
  reportFilters: Row={fecha:today(),estado:'PENDIENTE'};
  charge: Row={};
  payment: Row={};
  private pendingSeq=0;

  async ngOnInit() {
    await this.api.restore();
    this.initializing.set(false);
    if (this.api.usuario()) this.open(this.api.esAdmin() ? 'inicio' : 'portal/mis-deudas/resumen');
  }
  get nav(){return this.api.esAdmin() ? adminTabs : portalTabs;}
  get shortcuts(){return adminTabs.filter(n=>n.id!=='inicio');}
  get section(){return this.nav.find(n=>n.id===this.tab());}
  get columns(){return tabColumns[this.tab()] || [];}
  get ownerOptions(): Option[] {return this.owners().map(u=>({value:u.usuarioId,label:userLabel(u)}));}
  get activeOwnerOptions(): Option[] {return this.owners().filter(u=>u.estado==='ACTIVO').map(u=>({value:u.usuarioId,label:userLabel(u)}));}
  get reportPage(){return this.reportKind()==='deudas' ? Number(this.reportFilters['page'] || 1) : 1;}
  get isPaged(){return this.pageTabs.includes(this.tab());}
  get hasNext(){return this.tab()==='portal/mis-pagos' ? this.rows().length===this.pageSize : this.page()*this.pageSize<this.count();}
  get pagoTotal(){return this.pending().filter(c=>this.selectedIds().includes(c.cargoId)).reduce((sum,c)=>sum+Math.round(100*Number(c.monto)),0)/100;}
  get cargoTotal(){return Math.round(Number(this.charge['monto'] || 0)*100)*this.selectedIds().length/100;}
  get filtersForTab():Field[] {
    const owner:Field={key:'usuarioId',label:'Propietario',options:this.ownerOptions};
    const desde:Field={key:'fechaDesde',label:'Desde',type:'date'};
    const hasta:Field={key:'fechaHasta',label:'Hasta',type:'date'};
    switch(this.tab()){
      case 'usuarios': return [{key:'rolId',label:'Rol',options:roles},{key:'estado',label:'Estado',options:states}];
      case 'puestos': return [{key:'codigo',label:'Código'},{key:'estado',label:'Ocupación',options:places},owner];
      case 'motivos-cobro': return [{key:'estado',label:'Estado',options:states}];
      case 'cargos': return [owner,{key:'puestoId',label:'ID del puesto',type:'number',min:1},{key:'estado',label:'Estado',options:debts},desde,hasta];
      case 'pagos': return [owner,desde,hasta];
      case 'portal/mis-cargos': return [{key:'estado',label:'Estado',options:debts}];
      default:return [];
    }
  }
  get actions():Action[] {
    switch(this.tab()){
      case 'usuarios': return [detailAction,editAction,stateAction,{id:'historial',label:'Historial de puestos',when:r=>r['rol']==='PROPIETARIO'}];
      case 'puestos': return [detailAction,editAction,{id:'historial',label:'Historial'},
                            {id:'asignar',label:'Asignar',when:r=>r['estado']==='DESOCUPADO'},
                            {id:'cambiar-propietario',label:'Cambiar propietario',when:r=>r['estado']==='OCUPADO'},
                            {id:'desocupar',label:'Desocupar',when:r=>r['estado']==='OCUPADO'}];
      case 'motivos-cobro': return [detailAction,editAction,stateAction];
      case 'cargos': return [detailAction,stateAction];
      case 'portal/mis-cargos': return [detailAction];
      case 'portal/mis-puestos':return [detailAction];
      case 'pagos':
      case 'portal/mis-pagos': return [detailAction,receiptAction];
      default:return [];
    }
  }
  get primaryLabel(){
    switch(this.tab()){
      case 'usuarios':return 'Nuevo usuario';
      case 'puestos':return 'Nuevo puesto';
      case 'motivos-cobro':return 'Nuevo motivo';
      case 'cargos':return 'Generar cargos';
      case 'pagos':
      case 'portal/mis-cargos':
      case 'portal/mis-pagos':return 'Registrar pago';
      default:return '';
    }
  }
  async signIn(){
    this.error.set('');
    if(!this.loginUser.trim() || !this.loginPassword){this.error.set('Ingresa tu usuario y contraseña.');return;}
    this.busy.set(true);
    try{
      await this.api.login(this.loginUser.trim(),this.loginPassword);
      this.loginPassword='';
      this.owners.set([]);
      this.open(this.api.esAdmin()?'inicio':'portal/mis-deudas/resumen');
    }catch(e){this.showError(e);}
    finally{this.busy.set(false);}
  }
  async signOut(){
    this.busy.set(true);
    try{await this.api.logout();}
    catch { /* La sesión local se limpia aunque la API ya no responda. */ }
    finally{this.busy.set(false);this.owners.set([]);this.close();this.error.set('');this.success.set('');}
  }
  open(tab:Tab){
    this.tab.set(tab);
    this.filters={};
    this.page.set(1);
    this.state.set({});
    this.metrics.set({});
    this.rows.set([]);
    this.count.set(0);
    this.success.set('');
    this.close();
    if(tab==='reportes') void this.loadReport();
    else void this.load();
    if(this.api.esAdmin()&&['puestos','cargos','pagos','reportes'].includes(tab)&&!this.owners().length) void this.loadOwners().catch(()=>undefined);
  }
  async load(){
    const stamp=++this.listSeq,t=this.tab();
    this.error.set('');this.loading.set(true);
    try{
      if(this.filters['fechaDesde'] && this.filters['fechaHasta'] && String(this.filters['fechaDesde'])>String(this.filters['fechaHasta'])) throw new Error('La fecha inicial no puede ser posterior a la fecha final.');
      if(t==='inicio'){
        const metrics=await Promise.all([
          this.api.get<Page<Row>>('/usuarios',{rolId:2,page:1,pageSize:1}),
          this.api.get<Page<Row>>('/puestos',{page:1,pageSize:1}),
          this.api.get<Page<Row>>('/cargos',{estado:'PENDIENTE',page:1,pageSize:1}),
          this.api.get<Page<Row>>('/pagos',{page:1,pageSize:1}),
        ]);
        if(stamp===this.listSeq&&t===this.tab()) this.metrics.set({usuarios:metrics[0].total,puestos:metrics[1].total,cargos:metrics[2].total,pagos:metrics[3].total});
      }else if(t==='portal/mis-deudas/resumen'){
        const summary=await this.api.get<Row>('/'+t);
        if(stamp===this.listSeq&&t===this.tab()) this.state.set(summary);
      }else{
        const query:Row={...this.filters};
        if(this.isPaged){query['page']=this.page();query['pageSize']=this.pageSize;}
        const result=await this.api.get<Row[]|Page<Row>>('/'+t,query);
        if(stamp===this.listSeq&&t===this.tab()){
          const list=Array.isArray(result)?result:(result.items || []);
          this.rows.set(list);
          this.count.set(Array.isArray(result)?list.length:result.total);
        }
      }
    }catch(e){if(stamp===this.listSeq&&t===this.tab()) this.showError(e);}
    finally{if(stamp===this.listSeq)this.loading.set(false);}
  }
  applyFilters(){this.page.set(1);void this.load();}
  clearFilters(){this.filters={};this.applyFilters();}
  changePage(delta:number){this.page.set(this.page()+delta);void this.load();}
  async loadOwners(){
    const result=await this.allPages<Usuario>('/usuarios',{rolId:2});
    if(this.api.usuario()) this.owners.set(result);
  }
  private async allPages<T>(path:string,filters:Row):Promise<T[]> {
    const result:T[]=[];
    for(let page=1; ; page++){
      const batch=await this.api.get<Page<T>>(path,{...filters,page,pageSize:100});
      result.push(...batch.items);
      if(!batch.items.length || result.length>=batch.total) return result;
    }
  }

  async newRecord(){
    this.error.set('');this.success.set('');
    switch(this.tab()){
      case 'usuarios':
        this.setEditor('Nuevo usuario','/usuarios','POST',[{key:'nombreUsuario',label:'Usuario',required:true,maxlength:80},{key:'password',label:'Contraseña',type:'password',required:true,maxlength:72},{key:'rolId',label:'Rol',options:roles,required:true},...identity],{rolId:2});break;
      case 'puestos':
        this.setEditor('Registrar puesto','/puestos','POST',[{key:'codigo',label:'Código único',required:true,maxlength:20},...puestoFields]);break;
      case 'motivos-cobro':
        this.setEditor('Nuevo motivo de cobro','/motivos-cobro','POST',motivoFields);break;
      case 'cargos':
        await this.beginCharge();break;
      case 'pagos':
      case 'portal/mis-cargos':
      case 'portal/mis-pagos':
        await this.beginPayment();break;
    }
  }

  async action({id,row}: {id:string;row:Row}){
    this.error.set('');
    const tab=this.tab();
    const bucket=tab.endsWith('puestos')?'puestos':tab.endsWith('cargos')?'cargos':tab.endsWith('pagos')?'pagos':tab;
    const key:Record<string,string>={usuarios:'usuarioId',puestos:'puestoId','motivos-cobro':'motivoCobroId',cargos:'cargoId',pagos:'pagoId'};
    const path='/'+bucket+'/'+row[key[bucket]];
    this.busy.set(true);
    try{
      if(id==='comprobante'){await this.receipt(Number(row['pagoId']));return;}
      if(id==='historial'){
        const target=tab==='usuarios'?path+'/historial-puestos':path+'/historial';
        this.detail.set({title:'Historial de asignaciones',rows:await this.api.get<Row[]>(target),columns:historialCols});
      }else if(id==='ver'){
        const data=await this.api.get<Row>(path);
        const rows=bucket==='pagos'?(data['detalles'] as Row[] || []):undefined;
        this.detail.set({title:'Detalle del registro',data,rows,columns:rows?pagoDetalleCols:undefined});
      }else if(id==='editar'){
        const data=await this.api.get<Row>(path);
        const fields=bucket==='usuarios'?identity:bucket==='puestos'?[...puestoFields,{key:'observaciones',label:'Observaciones',maxlength:300}]:motivoFields;
        this.setEditor('Editar registro',path,'PUT',fields,data);
      }else if(id==='estado'){
        const options=bucket==='cargos'?debts:states;
        this.setEditor('Cambiar estado',path+'/estado','PATCH',[{key:'estado',label:'Estado',options,required:true}],row);
      }else if(id==='asignar'||id==='cambiar-propietario'){
        if(!this.owners().length) await this.loadOwners();
        const items=this.activeOwnerOptions.filter(o=>o.value!==row['usuarioId']);
        if(!items.length) throw new Error('No hay propietarios activos disponibles. Registra uno primero.');
        this.setEditor(id==='asignar'?'Asignar propietario':'Cambiar propietario',path+'/'+id,'POST',[
          {key:id==='asignar'?'usuarioId':'nuevoUsuarioId',label:'Propietario',required:true,options:items},
          {key:'observacion',label:'Observación',maxlength:300}
        ]);
      }else if(id==='desocupar'){
        this.setEditor('Desocupar puesto '+row['codigo'],path+'/desocupar','POST',[{key:'observacion',label:'Observación',maxlength:300}]);
      }
    }catch(e){this.showError(e);}
    finally{this.busy.set(false);}
  }

  private setEditor(title:string,path:string,method:Editor['method'],fields:Field[],data:Row={}) {
    const values:Row={};
    for(const f of fields) values[f.key]=data[f.key] ?? (f.options?null:'');
    this.editor.set({title,path,method,fields,values});
  }
  private validated(fields:Field[],values:Row):Row {
    const body:Row={};
    for(const f of fields){
      const v=values[f.key];
      const normalized=typeof v==='string'&&f.type!=='password'?v.trim():v;
      if(normalized===undefined||normalized===null||normalized===''){
        if(f.required) throw new Error('Completa: '+f.label+'.');
        if(!f.options) body[f.key]=null;
        continue;
      }
      if(f.maxlength && String(normalized).length>f.maxlength) throw new Error('El valor de '+f.label+' es demasiado largo.');
      if(f.type==='email'&&!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(String(normalized))) throw new Error('Ingresa un correo válido.');
      if(f.type==='number'){
        const amount=Number(normalized);
        if(!Number.isFinite(amount)||amount<(f.min ?? -Infinity)||amount>(f.max ?? Infinity)||Math.abs(amount*100-Math.round(amount*100))>1e-5) throw new Error('Verifica el importe de '+f.label+'; usa hasta dos decimales.');
        body[f.key]=amount;
      }else body[f.key]=normalized;
    }
    return body;
  }
  async saveEditor(){
    const editor=this.editor();
    if(!editor||this.busy()) return;
    this.error.set('');this.busy.set(true);
    try{
      await this.api.send(editor.method,editor.path,this.validated(editor.fields,editor.values));
      this.editor.set(null);
      this.success.set('Cambios guardados.');
      if(this.tab()==='usuarios') this.owners.set([]);
      await this.load();
    }catch(e){this.showError(e);}
    finally{this.busy.set(false);}
  }
  private async beginCharge(){
    this.busy.set(true);
    try{
      const [places,motives]=await Promise.all([this.allPages<Puesto>('/puestos',{estado:'OCUPADO'}),this.api.get<Motivo[]>('/motivos-cobro',{estado:'ACTIVO'})]);
      if(!places.length||!motives.length) throw new Error('Para generar cargos se necesita un puesto ocupado y un motivo activo.');
      this.chargePlaces.set(places);
      this.chargeMotives.set(motives);
      this.selectedIds.set([]);
      this.charge={motivoCobroId:null,monto:null};
      this.wizard.set('cargo');
    }catch(e){this.showError(e);}
    finally{this.busy.set(false);}
  }
  private async beginPayment(){
    this.busy.set(true);
    try{
      const isAdmin=this.api.esAdmin();
      if(isAdmin){
        await this.loadOwners();
        if(!this.owners().length) throw new Error('No hay propietarios registrados.');
      }
      const usuarioId=isAdmin?null:this.api.usuario()?.usuarioId ?? null;
      this.pending.set([]);
      this.payment={usuarioId,metodoPago:isAdmin?'EFECTIVO':'TRANSFERENCIA'};
      this.selectedIds.set([]);
      this.wizard.set('pago');
      if(!isAdmin) await this.chooseOwner(usuarioId);
    }catch(e){this.showError(e);}
    finally{this.busy.set(false);}
  }
  chooseMotivo(id:number){
    const item=this.chargeMotives().find(m=>m.motivoCobroId===id);
    this.charge['monto']=item?.precioSugerido ?? null;
  }
  get allChargePlacesSelected(){
    return this.chargePlaces().length>0 && this.selectedIds().length===this.chargePlaces().length;
  }
  toggleAllChargePlaces(enable:boolean){
    this.selectedIds.set(enable?this.chargePlaces().map(p=>p.puestoId):[]);
  }
  toggle(id:number,enable:boolean){
    this.selectedIds.update(list=>enable?[...new Set([...list,id])]:list.filter(value=>value!==id));
  }
  async chooseOwner(id:number|null){
    const stamp=++this.pendingSeq;
    this.error.set('');this.selectedIds.set([]);this.pending.set([]);
    if(!id){this.pendingLoading.set(false);return;}
    this.pendingLoading.set(true);
    try{
      const data=this.api.esAdmin()
        ? await this.allPages<Cargo>('/cargos',{usuarioId:id,estado:'PENDIENTE'})
        : await this.api.get<Cargo[]>('/portal/mis-cargos',{estado:'PENDIENTE'});
      if(stamp===this.pendingSeq) this.pending.set(data);
    }catch(e){if(stamp===this.pendingSeq)this.showError(e);}
    finally{if(stamp===this.pendingSeq)this.pendingLoading.set(false);}
  }
  async submitCharge(){
    if(this.busy()) return;
    this.error.set('');this.busy.set(true);
    try{
      const puestoIds=this.selectedIds();
      if(!puestoIds.length) throw new Error('Selecciona al menos un puesto ocupado.');
      const data=this.validated([
        {key:'motivoCobroId',label:'Motivo',required:true},
        {key:'monto',label:'Importe por puesto',type:'number',min:0.01,max:99999999.99,required:true},
        {key:'descripcion',label:'Descripción',maxlength:250},{key:'observaciones',label:'Observaciones',maxlength:300}
      ],this.charge);
      if(puestoIds.length===1) await this.api.send('POST','/cargos',{...data,puestoId:puestoIds[0]});
      else await this.api.send('POST','/cargos/generacion-masiva',{...data,puestoIds});
      this.wizard.set(null);
      this.success.set(puestoIds.length===1?'Cargo generado.':puestoIds.length+' cargos generados.');
      await this.load();
    }catch(e){this.showError(e);}
    finally{this.busy.set(false);}
  }
  async submitPayment(){
    if(this.busy()||this.pendingLoading()) return;
    this.error.set('');this.busy.set(true);
    try{
      const cargoIds=this.selectedIds();
      if(!cargoIds.length) throw new Error('Selecciona al menos un cargo pendiente.');
      const needsRef=['TRANSFERENCIA','DEPOSITO'].includes(String(this.payment['metodoPago']));
      const data=this.validated([
        {key:'usuarioId',label:'Propietario',required:true},
        {key:'metodoPago',label:'Método de pago',required:true},
        {key:'numeroOperacion',label:'Número de operación',required:needsRef,maxlength:80},
        {key:'observaciones',label:'Observaciones',maxlength:300}
      ],this.payment);
      const receipt=await this.api.send<Pago>('POST','/pagos',{...data,cargoIds});
      this.wizard.set(null);
      this.registered.set(receipt);
      this.success.set('Pago registrado. Comprobante: '+receipt.numeroComprobante);
      await this.load();
    }catch(e){this.showError(e);}
    finally{this.busy.set(false);}
  }
  async receipt(pagoId:number){
    try{
      const html=await this.api.html('/pagos/'+pagoId+'/comprobante');
      // El iframe tiene sandbox sin scripts ni permisos de navegación.
      const safeUrl=this.sanitizer.bypassSecurityTrustResourceUrl('data:text/html;charset=utf-8,'+encodeURIComponent(
        '<meta http-equiv="Content-Security-Policy" content="default-src \'none\'; img-src data:; style-src \'unsafe-inline\'">' + html
      ));
      this.detail.set({title:'Comprobante',html:safeUrl});
    }catch(e){this.showError(e);}
  }
  chooseReport(kind:'caja'|'deudas'){
    this.reportKind.set(kind);
    void this.loadReport(1);
  }
  async loadReport(page=1){
    const stamp=++this.listSeq;
    const kind=this.reportKind();
    this.error.set('');this.loading.set(true);
    try{
      if(kind==='caja'){
        const fecha=this.reportFilters['fecha'];
        if(!fecha) throw new Error('Indica la fecha de caja.');
        const result=await this.api.get<Row>('/reportes/caja-diaria',{fecha});
        if(stamp===this.listSeq) this.reportCaja.set(result);
      }else{
        const rows=await this.api.get<Row[]>('/reportes/deudas-por-propietario',{
          usuarioId:this.reportFilters['usuarioId'],estado:this.reportFilters['estado'],page,pageSize:this.pageSize});
        if(stamp===this.listSeq){this.reportFilters['page']=page;this.reportDeudas.set(rows);}
      }
    }catch(e){if(stamp===this.listSeq)this.showError(e);}
    finally{if(stamp===this.listSeq)this.loading.set(false);}
  }
  detailFields(data:Row):{label:string;value:string}[] {
    const labels:Record<string,string>={usuarioId:'ID de usuario',puestoId:'ID de puesto',cargoId:'ID de cargo',pagoId:'ID de pago',
      motivoCobroId:'ID del motivo',nombres:'Nombres',apellidos:'Apellidos',tipoDocumento:'Tipo de documento',numeroDocumento:'Documento',
      telefono:'Teléfono',correo:'Correo',direccion:'Dirección',nombreUsuario:'Usuario',rol:'Rol',estado:'Estado',fechaRegistro:'Fecha de registro',
      codigo:'Código',codigoPuesto:'Puesto',descripcion:'Descripción',ubicacion:'Ubicación',propietario:'Propietario',nombre:'Nombre',
      precioSugerido:'Precio sugerido',motivo:'Motivo',monto:'Importe',fechaCargo:'Fecha del cargo',numeroComprobante:'Comprobante',
      fechaPago:'Fecha del pago',metodoPago:'Método',montoTotal:'Total',numeroOperacion:'N.º de operación',observaciones:'Observaciones'};
    return Object.entries(data).filter(([key,v])=>key in labels && v!==null&&v!==''&&typeof v!=='object').map(([key,v])=>({
      label:labels[key],value:['monto','montoTotal','precioSugerido'].includes(key)?money(Number(v)):String(v)
    }));
  }
  items(value:unknown):Row[]{return Array.isArray(value)?value as Row[]:[];}
  num(value:unknown){return Number(value || 0);}
  close(){
    this.editor.set(null);this.detail.set(null);this.wizard.set(null);this.registered.set(null);
    this.pendingSeq++;this.pendingLoading.set(false);
  }
  dismiss(){this.close();this.error.set('');}
  private showError(error:unknown){this.error.set(error instanceof Error?error.message:'No se pudo completar la operación.');}
}
function today(){return new Intl.DateTimeFormat('en-CA',{timeZone:'America/Lima',year:'numeric',month:'2-digit',day:'2-digit'}).format(new Date());}
