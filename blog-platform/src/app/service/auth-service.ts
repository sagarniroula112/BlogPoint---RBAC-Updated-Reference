import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  constructor(private http: HttpClient) {}

  refreshToken(refreshToken: string): Observable<string> {
    return this.http
      .post<{ accessToken: string }>('http://localhost:8080/api/refresh-token', { refreshToken })
      .pipe(map((res) => res.accessToken));
  }
}
