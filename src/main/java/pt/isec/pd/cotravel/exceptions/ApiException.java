package pt.isec.pd.cotravel.exceptions;

import org.springframework.http.HttpStatus;

/** Erro com código HTTP. O GlobalExceptionHandler transforma-o no corpo {"status", "message"} do contrato. */
public class ApiException extends RuntimeException {
    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }

    /** O que cada endpoint ainda não feito lança (enunciado: 501 Not Implemented). */
    public static ApiException notImplemented() {
        return new ApiException(HttpStatus.NOT_IMPLEMENTED, "Endpoint not implemented yet.");
    }
}
