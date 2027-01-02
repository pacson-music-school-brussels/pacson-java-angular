import { environment } from '@env/environment';
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { catchError, map, throwError, Observable } from 'rxjs';
import { HttpParams } from '@angular/common/http';
import { Account, AccountRequest } from '@features/account/model/account';

// Plain Service — you call it yourself
@Injectable({
  providedIn: 'root',
}) // Inject this class globaly.
export class AuthService {
  private _httpClient = inject(HttpClient);
  private _apiUrl = environment.apiUrl;

   /* //////////////////////////////// POST //////////////////////////////// */
  // Register.
  createAccount(account:AccountRequest): Observable<AccountRequest>{
    console.log("CREATE ACCOUNT REQUEST");
    // post(url, body, options)
    return this._httpClient
      .post<AccountRequest>(`${this._apiUrl}account`,account )
      .pipe(
        catchError((err) => throwError(() => err.error.error)
        ));
     /*  .pipe(
        map((response) => response.token),
        catchError((err) => throwError(() => err.error.error)
        )); */
  }
  
}