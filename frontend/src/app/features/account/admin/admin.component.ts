import { Component, signal } from '@angular/core';
import { ButtonComponent } from '@shared/ui/button/button.component';
import { ContainerComponent } from '@shared/ui/container/container.component';

interface Student {
  id: number;
  name: string;
}

@Component({
  imports: [ButtonComponent, ContainerComponent],
  selector: 'app-admin',
  styleUrl: './admin.component.css',
  templateUrl: './admin.component.html',
})
export class AdminComponent {
  protected studentList = signal<Student[]>([]);
  showStudents() {
    const students: Student[] = [
      { id: 1, name: 'Noemie' },
      { id: 2, name: 'Babar' },
      { id: 3, name: 'Robert' },
      { id: 4, name: 'Alexandra' },
    ];
    this.studentList.set(students);
  }

  hideStudents() {
    this.studentList.set([]);
  }
}
