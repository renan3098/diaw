package br.com.pucminas.matriculas.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/** Erro com status HTTP e mensagem para o usuário. */
public class RegraNegocioException extends ResponseStatusException {

    public RegraNegocioException(HttpStatus status, String mensagem) {
        super(status, mensagem);
    }

    public static RegraNegocioException invalido(String mensagem) {
        return new RegraNegocioException(HttpStatus.BAD_REQUEST, mensagem);
    }

    public static RegraNegocioException naoEncontrado(String recurso) {
        return new RegraNegocioException(HttpStatus.NOT_FOUND, recurso + " não encontrado(a).");
    }

    public static RegraNegocioException semPermissao() {
        return new RegraNegocioException(HttpStatus.FORBIDDEN, "Você não tem permissão para esta operação.");
    }
}
