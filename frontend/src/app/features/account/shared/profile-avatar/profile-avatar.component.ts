import { Component, input  } from '@angular/core';

@Component({
  imports: [],
  selector: 'figure[app-profile-avatar]',
  host: {
    class:
      "shrink-0 aspect-square w-18 rounded-full border border-gray-300 bg-[url('/assets/profile_avatar.svg')] bg-center bg-cover bg-no-repeat overflow-hidden",
  },
  templateUrl: './profile-avatar.component.html',
})
export class ProfileAvatarComponent {
  readonly profileUrl = input<String>();
  readonly profileAlt = input<String>();
}
