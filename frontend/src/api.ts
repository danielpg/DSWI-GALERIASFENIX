import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient, HttpErrorResponse, HttpHeaders, HttpParams } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';

export type Row = Record<string, unknown>;
export type Role = 'ADMINISTRADOR' | 'PROPIETARIO';
export interface Usuario extends Row { usuarioId: number; nombreUsuario: string; nombres?: string; apellidos?: string; rol: Role; estado: string }
export interface Puesto extends Row { puestoId: number; codigo: string; estado: string }
export interface Motivo extends Row { motivoCobroId: number; nombre: string; precioSugerido: number; estado: string }
export interface Cargo extends Row { cargoId: number; monto: number; codigoPuesto: string; motivo: string; estado: string }
export interface Pago extends Row { pagoId: number; numeroComprobante: string; montoTotal: number; detalles?: Row[] }
export interface Page<T> { items: T[]; page: number; pageSize: number; total: number }
interface Session { accessToken: string; tokenType: string; expiresIn: number; usuario: Usuario }

@Injectable({providedIn:'root'})
export class ApiService {
  private readonly http = inject(HttpClient);
  private readonly token = signal(sessionStorage.getItem('gf-token') || '');
  readonly usuario = signal<Usuario | null>(null);
  readonly esAdmin = computed(() => this.usuario()?.rol === 'ADMINISTRADOR');

  private authHeaders(): HttpHeaders {
    return this.token() ? new HttpHeaders({Authorization: 'Bearer ' + this.token()}) : new HttpHeaders();
  }

  async login(nombreUsuario: string, password: string) {
    const result = await this.send<Session>('POST','/auth/login',{nombreUsuario, password});
    if (!result.accessToken || !result.usuario) throw new Error('La API no devolvió una sesión válida.');
    this.token.set(result.accessToken);
    sessionStorage.setItem('gf-token',result.accessToken);
    this.usuario.set(result.usuario);
  }

  async restore() {
    if (!this.token()) return;
    try { this.usuario.set(await this.get<Usuario>('/auth/me')); }
    catch { this.clear(); }
  }

  clear() {
    this.token.set('');
    this.usuario.set(null);
    sessionStorage.removeItem('gf-token');
  }

  async logout() {
    try { await this.send('POST','/auth/logout',{}); }
    finally { this.clear(); }
  }

  async get<T>(path: string, query: Row = {}): Promise<T> {
    let params = new HttpParams();
    for (const [key,value] of Object.entries(query)) {
      if (value !== '' && value !== null && value !== undefined) params = params.set(key,String(value));
    }
    return this.request(firstValueFrom(this.http.get<T>('/api/v1'+path,{headers:this.authHeaders(),params})),path);
  }

  async send<T>(method: 'POST'|'PUT'|'PATCH',path: string,body: Row): Promise<T> {
    return this.request(firstValueFrom(this.http.request<T>(method,'/api/v1'+path,{headers:this.authHeaders(),body})),path);
  }

  async html(path: string): Promise<string> {
    return this.request(firstValueFrom(this.http.get('/api/v1'+path,{
      headers:this.authHeaders().set('Accept','text/html'),responseType:'text'
    })),path);
  }

  private async request<T>(pending: Promise<T>,path: string): Promise<T> {
    try { return await pending; }
    catch (o) {
      if (!(o instanceof HttpErrorResponse)) throw o;
      if (o.status === 401 && path !== '/auth/login') this.clear();
      const standard: Record<number,string> = {
        0: 'No hay conexión con la API de Galerías Fénix.',
        400: 'Revisa los datos ingresados.',
        401: path === '/auth/login' ? 'Usuario o contraseña incorrectos.' : 'La sesión terminó. Vuelve a ingresar.',
        403: 'Tu cuenta no tiene permiso para esta operación.',
        404: 'No se encontró el registro solicitado.',
        409: 'La operación entra en conflicto con el estado actual de los registros.',
        500: 'La API no pudo completar la operación.',
        502: 'La API local no está disponible.',
      };
      const body: unknown = o.error;
      let msg: unknown;
      if (o.status >= 400 && o.status < 500 && body && typeof body === 'object') {
        const error = body as Row;
        msg = error['mensaje'] || error['detail'] || error['message'];
      }
      if (typeof body === 'string' && o.status >= 400 && o.status < 500 && body.length < 250 && !body.includes('<')) msg = body;
      throw new Error(typeof msg === 'string' && msg ? msg : standard[o.status] || 'No se pudo completar la operación.');
    }
  }
}
