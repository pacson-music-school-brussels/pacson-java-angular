import { Component, input } from '@angular/core';
// Type.
import type { MsgType } from '@shared/model/types';

@Component({
  imports: [],
  selector: 'p[app-alert]',
  host: {
    class: 'rounded border px-2 py-3',
    '[class]': 'styles[type()]',
    '[attr.role]': "type() === 'ERROR' ? 'alert' : 'status'",
  },
  templateUrl: './alert.component.html',
})
export class AlertComponent {
  readonly type = input<MsgType>('INFO');
  readonly message = input.required<string>();
  protected readonly styles: Record<MsgType, string> = {
    SUCCESS: 'border-green-300 bg-green-50 text-green-800',
    ERROR: 'border-red-300 bg-red-50 text-red-800',
    WARNING: 'border-amber-300 bg-amber-50 text-amber-800',
    INFO: 'border-blue-300 bg-blue-50 text-blue-800',
  };
}
