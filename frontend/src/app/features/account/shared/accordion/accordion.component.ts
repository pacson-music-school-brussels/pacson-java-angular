import { Component, input  } from '@angular/core';

@Component({
  imports: [],
  selector: 'app-accordion',
  styleUrl: './accordion.component.css',
  templateUrl: './accordion.component.html',
})
export class AccordionComponent {
  title = input.required<string>();
}
