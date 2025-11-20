import { inject } from '@angular/core';
import { HttpInterceptorFn, HttpRequest, HttpHandlerFn } from '@angular/common/http';
import { Observable, throwError, switchMap, catchError } from 'rxjs';
import { AuthService } from './auth-service';

export const authInterceptor: HttpInterceptorFn = (
  req: HttpRequest<any>,
  next: HttpHandlerFn
): Observable<any> => {
  const authService = inject(AuthService);

  // Skip login and refresh endpoints
  const excludedUrls = ['/api/login', '/api/refresh-token'];
  if (excludedUrls.some((url) => req.url.includes(url))) {
    return next(req);
  }

  const token = localStorage.getItem('accessToken');
  let authReq = req;

  if (token) {
    authReq = req.clone({
      setHeaders: { Authorization: `Bearer ${token}` },
    });
  }

  return next(authReq).pipe(
    catchError((err) => {
      if (err.status === 401) {
        const refreshToken = localStorage.getItem('refreshToken');
        if (!refreshToken) return throwError(() => err);

        return authService.refreshToken(refreshToken).pipe(
          switchMap((newToken: string) => {
            localStorage.setItem('accessToken', newToken);

            const retryReq = req.clone({
              setHeaders: { Authorization: `Bearer ${newToken}` },
            });
            return next(retryReq);
          })
        );
      }
      return throwError(() => err);
    })
  );
};
