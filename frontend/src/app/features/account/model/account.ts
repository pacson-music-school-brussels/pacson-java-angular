export type Role = 'STUDENT' | 'TEACHER' | 'ADMIN';
export type StudentType = 'ADULT' | 'CHILD';

export interface Account {
  accountId: number;
  email: string;
  emailVerifiedAt?: string;
  firstName: string;
  lastName: string;
  password?: string;
  telephone: string;
  profileUrl?: string;
  role?: Role;
  active: boolean;
  createdAt?: string | null;
  updatedAt?: string | null;
  lastLoginAt?: string | null;
  anonymizedAt?: string | null;
  privacyPolicyAcceptedAt?: string;
  privacyPolicyVersion?: string;
}

export interface Student extends Account {
  studentId: number;
  role: 'STUDENT';
  studentType: StudentType;
}
export interface Teacher extends Account {
  teacherId: number;
  role: 'TEACHER';
  bio: string;
  profileConsentAt: string;
}

// REQUEST
export interface AccountRequest {
  email: string;
  firstName: string;
  lastName: string;
  password: string;
  telephone: string;
  role: Role;
}

