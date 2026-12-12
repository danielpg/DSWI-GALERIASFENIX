import { Component, input, output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Row } from './api';

export type Option = {label: string; value: string | number};
export type Field = {key: string; label: string; type?: string; required?: boolean; options?: Option[]; min?: number; max?: number; maxlength?: number};
export type Column = {key: string; label: string; format?: 'money'|'date'|'status'};
export type Action = {id: string; label: string; when?: (row: Row) => boolean};

@Component({
  selector:'gf-fields',
  imports:[FormsModule],
  template: '<div class="fields">@for (f of fields(); track f.key) {<label>{{f.label}} @if (f.required) { <span class="required">*</span> } @if (f.options) { <select [name]="f.key" [required]="!!f.required" [(ngModel)]="values()[f.key]"><option [ngValue]="null">{{f.required ? "Seleccionar…" : "Todos"}}</option>@for(o of f.options;track o.value){<option [ngValue]="o.value">{{o.label}}</option>}</select> } @else { <input [type]="f.type || \'text\'" [name]="f.key" [required]="!!f.required" [attr.min]="f.min ?? null" [attr.max]="f.max ?? null" [attr.maxlength]="f.maxlength ?? null" [attr.step]="f.type === \'number\' ? \'0.01\' : null" [(ngModel)]="values()[f.key]"> }</label>}</div>'
})
export class FieldsComponent {
  readonly fields=input.required<Field[]>();
  readonly values=input.required<Row>();
}

@Component({
  selector:'gf-table',
  template: '<div class="table-wrap"><table><thead><tr>@for (col of columns(); track col.key) { <th scope="col">{{col.label}}</th> } @if(actions().length){<th scope="col">Acciones</th>}</tr></thead><tbody>@for (row of rows(); track $index) {<tr>@for(col of columns();track col.key){<td>@if(col.format === "status"){<span class="badge" [class.muted]="row[col.key] === \'INACTIVO\' || row[col.key] === \'DESOCUPADO\'" [class.pending]="row[col.key] === \'PENDIENTE\'">{{cell(row[col.key],col)}}</span>}@else{ {{cell(row[col.key],col)}} }</td>}@if(actions().length){<td><div class="row-actions">@for(a of actions();track a.id){@if(!a.when || a.when(row)){<button type="button" class="secondary compact" (click)="selected.emit({id:a.id,row})">{{a.label}}</button>}}</div></td>}</tr>}@empty{<tr><td class="empty" [attr.colspan]="columns().length+(actions().length?1:0)">No hay resultados.</td></tr>}</tbody></table></div>'
})
export class TableComponent {
  readonly columns=input.required<Column[]>();
  readonly rows=input.required<Row[]>();
  readonly actions=input<Action[]>([]);
  readonly selected=output<{id:string;row:Row}>();
  cell(value: unknown,col:Column): string {
    if (value === null || value === undefined || value === '') return '—';
    if (col.format === 'money') return money(Number(value));
    if (col.format === 'date') {
      const s=String(value);
      if (/^\d{4}-\d{2}-\d{2}$/.test(s)) return s.split('-').reverse().join('/');
      const date=new Date(s);
      return Number.isNaN(date.getTime()) ? s : new Intl.DateTimeFormat('es-PE',{dateStyle:'short',timeStyle:'short'}).format(date);
    }
    return String(value);
  }
}
export const money = (value: number) => new Intl.NumberFormat('es-PE',{style:'currency',currency:'PEN'}).format(value);
