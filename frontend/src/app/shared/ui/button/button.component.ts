import { Component, input } from '@angular/core';

@Component({
  imports: [],
  selector: 'button[app-button]',
  host: {
    class:
      'w-fit rounded bg-amber-300 hover:bg-amber-400 focus:bg-amber-400 focus-within:bg-amber-400  text-pacson-950 px-2 py-1 cursor-pointer transition-colors',
  },
  template: '<ng-content />',
})
export class ButtonComponent {
}
