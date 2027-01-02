import { Component, input, computed } from '@angular/core';
import { TitleCasePipe } from '@angular/common';
import { Account } from '@features/account/model/account';
import { ProfileAvatarComponent } from '@features/account/shared/profile-avatar/profile-avatar.component';

@Component({
  imports: [ProfileAvatarComponent, TitleCasePipe],
  selector: 'header[app-account-header]',
  host: {
    class: 'account-header flex items-center gap-2 mb-4 ',
  },
  styleUrl: './account-header.component.css',
  templateUrl: './account-header.component.html',
})
export class AccountHeaderComponent {

  readonly account = input<Account>();

  readonly fullName = computed(() => {
    const account = this.account();
    return account ? `${account.firstName} ${account.lastName}` : '';
  });
}
