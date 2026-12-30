import { ArgumentsHost, Catch, ExceptionFilter, HttpException, HttpStatus, Logger } from '@nestjs/common';
import { Request, Response } from 'express';

/**
 * Erreurs au format ProblemDetail (RFC 7807), comme les microservices Spring :
 * { type, title, status, detail, instance }
 */
@Catch()
export class ProblemDetailFilter implements ExceptionFilter {
  private readonly log = new Logger('Erreur');

  catch(exception: unknown, host: ArgumentsHost) {
    const ctx = host.switchToHttp();
    const res = ctx.getResponse<Response>();
    const req = ctx.getRequest<Request>();
    let status = HttpStatus.INTERNAL_SERVER_ERROR;
    let detail = 'Erreur interne';
    if (exception instanceof HttpException) {
      status = exception.getStatus();
      const body: any = exception.getResponse();
      const msg = typeof body === 'string' ? body : body?.message;
      detail = Array.isArray(msg) ? msg.join(' ; ') : msg ?? exception.message;
      if (status === 401) detail = 'Jeton JWT absent ou invalide';
    } else {
      this.log.error((exception as Error)?.stack ?? String(exception));
    }
    res.status(status).type('application/problem+json').json({
      type: 'about:blank',
      title: HttpStatus[status]?.replace(/_/g, ' ') ?? 'Error',
      status,
      detail,
      instance: req.url,
    });
  }
}
