import { HttpErrorResponse } from '@angular/common/http';

/** Texto para mostrar a partir de la respuesta de error de la API. */
export function errorMessage(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    if (error.status === 0) {
      return 'No se pudo conectar con el servidor';
    }
    return error.error?.detail ?? `Error ${error.status}`;
  }
  return 'Ocurrio un error inesperado';
}
