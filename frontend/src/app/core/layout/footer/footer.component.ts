import { Component } from '@angular/core';
import menuConfig from '@core/layout/menu.config.json';
import { KeyValuePipe } from '@angular/common';
import { NewsletterComponent } from '@shared/ui/newsletter/newsletter.component';

interface MenuItem {
  title: string;
  url: string;
  icon?: string;
}

@Component({
  imports: [NewsletterComponent, KeyValuePipe],
  selector: 'app-footer',
  styleUrl: './footer.component.css',
  templateUrl: './footer.component.html',
})
export class FooterComponent {
  protected menu = menuConfig.footer;
  ngOnInit() {
    // console.log(this.menu);
  }
  // TODO : put on utils
  getCurrentYear(): number {
    return new Date().getFullYear();
  }
  isArray(value: unknown): value is MenuItem[] {
    return Array.isArray(value);
  }
  isString(value: unknown): boolean {
    return typeof value === 'string';
  }
  isObject(value: unknown): boolean {
    return value !== null && typeof value === 'object' && !Array.isArray(value);
  }
  sectionFormat(str: string): string {
    const strSpc = str.replaceAll('-', ' ');
    return strSpc.charAt(0).toUpperCase() + strSpc.substring(1);
  }
}
