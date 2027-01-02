import { Routes } from '@angular/router';
import { ToBeErased } from './to-be-erased/to-be-erased';
// Auth.
import { RegistrationComponent } from '@features/auth/registration/registration.component';
import { LoginComponent } from '@features/auth/login/login.component';
// User.
import { AdminComponent } from '@features/account/admin/admin.component';
import { StudentComponent } from '@features/account/student/student.component';
import { TeacherComponent } from '@features/account/teacher/teacher.component';

export const routes: Routes = [
    {
        path: 'tbe',
        component: ToBeErased,
    },
    {
        path: 'auth/login',
        component: LoginComponent,
    },
    {
        path: 'auth/register',
        component: RegistrationComponent,
    },

     {
        path: 'admin',
        component: AdminComponent,
    },
     {
        path: 'teacher',
        component: TeacherComponent,
    },
     {
        path: 'student',
        component: StudentComponent,
    },
];

