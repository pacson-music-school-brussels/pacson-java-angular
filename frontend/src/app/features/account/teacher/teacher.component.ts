import { Component } from '@angular/core';
import { ButtonComponent } from '@shared/ui/button/button.component';
import { ContainerComponent } from '@shared/ui/container/container.component';
import { AccordionComponent } from '@features/account/shared/accordion/accordion.component';
import { AccountHeaderComponent } from '@features/account/shared/account-header/account-header.component';
import { Account } from '../model/account';

@Component({
  imports: [ButtonComponent, ContainerComponent, AccountHeaderComponent, AccordionComponent],
  selector: 'app-teacher',
  styleUrl: './teacher.component.css',
  templateUrl: './teacher.component.html',
})
export class TeacherComponent {
  readonly fakeAccount:Account = {
    accountId: 1,
      email: "robert@yahoo.com",
      firstName: "Robert",
      lastName: "Poublon",
      password: "bestof",
      telephone:"+32567890543",
      profileUrl:"https://i.pinimg.com/736x/a0/26/e9/a026e94dc6915321c1e09c8c7fe663d5.jpg",
      role: 'STUDENT',
      active: true,
  }
}

