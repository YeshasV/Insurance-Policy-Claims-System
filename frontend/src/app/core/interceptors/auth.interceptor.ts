
import { HttpInterceptorFn } from '@angular/common/http';
import { defer, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';

export const authInterceptor: HttpInterceptorFn = (req, next) => {

  return defer(() => {

    const token = localStorage.getItem('token');

    let authReq = req;

    if (token && req.url.startsWith('http://localhost:8080/')) {
      authReq = req.clone({
        setHeaders: {
          Authorization: `Bearer ${token}`
        }
      });
    }

    return next(authReq).pipe(
      catchError(error => {
        console.error('HTTP Request Failed:', {
          url: req.url,
          status: error.status,
          message: error.message,
          response: error.error
        });

        return throwError(() => error);
      })
    );

  });
};
