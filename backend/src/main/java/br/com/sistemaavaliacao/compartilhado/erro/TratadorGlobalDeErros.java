package br.com.sistemaavaliacao.compartilhado.erro;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Converte exceções em respostas HTTP no formato <b>Problem Details (RFC 9457)</b>,
 * como definido em docs/api.md ("Convenções").
 *
 * <p><b>Conceito — @RestControllerAdvice:</b> um "conselheiro" que vale para todos os
 * controllers. Quando um controller lança uma exceção, o Spring procura aqui um método
 * {@code @ExceptionHandler} para aquele tipo e usa a resposta que ele devolver.
 * Assim os controllers ficam limpos, sem try/catch.
 *
 * <p>Estendemos {@link ResponseEntityExceptionHandler}, que já trata os erros padrão do
 * Spring MVC (JSON malformado, método HTTP errado…) devolvendo {@link ProblemDetail}.
 */
@RestControllerAdvice
public class TratadorGlobalDeErros extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(TratadorGlobalDeErros.class);

    /** Nome da propriedade extra com a lista de campos inválidos (ver docs/api.md). */
    static final String PROPRIEDADE_ERROS = "erros";

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    ProblemDetail tratarNaoEncontrado(RecursoNaoEncontradoException ex) {
        return problema(HttpStatus.NOT_FOUND, "Não encontrado", ex.getMessage());
    }

    @ExceptionHandler(NaoAutenticadoException.class)
    ProblemDetail tratarNaoAutenticado(NaoAutenticadoException ex) {
        return problema(HttpStatus.UNAUTHORIZED, "Não autenticado", ex.getMessage());
    }

    @ExceptionHandler(ConflitoException.class)
    ProblemDetail tratarConflito(ConflitoException ex) {
        return problema(HttpStatus.CONFLICT, "Conflito", ex.getMessage());
    }

    @ExceptionHandler(RegraDeNegocioException.class)
    ProblemDetail tratarRegraDeNegocio(RegraDeNegocioException ex) {
        ProblemDetail problema = problema(HttpStatus.BAD_REQUEST, "Dados inválidos", ex.getMessage());
        problema.setProperty(PROPRIEDADE_ERROS, ex.getErros());
        return problema;
    }

    /**
     * Rede de segurança: qualquer erro inesperado vira 500 com mensagem genérica.
     * O detalhe técnico vai só para o log — nunca para o cliente (não vazar informação).
     */
    @ExceptionHandler(Exception.class)
    ProblemDetail tratarErroInesperado(Exception ex) {
        log.error("Erro inesperado", ex);
        return problema(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno",
                "Ocorreu um erro inesperado. Tente novamente.");
    }

    /**
     * Chamado quando um DTO anotado com {@code @Valid} falha na validação.
     * Sobrescrevemos para devolver a lista "erros" com campo + mensagem.
     */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        List<ErroDeCampo> erros = ex.getBindingResult().getFieldErrors().stream()
                .map(erro -> new ErroDeCampo(erro.getField(), erro.getDefaultMessage()))
                .toList();

        ProblemDetail problema = problema(HttpStatus.BAD_REQUEST, "Dados inválidos",
                "Um ou mais campos são inválidos.");
        problema.setProperty(PROPRIEDADE_ERROS, erros);
        return ResponseEntity.badRequest().body(problema);
    }

    private static ProblemDetail problema(HttpStatus status, String titulo, String detalhe) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, detalhe);
        problema.setTitle(titulo);
        return problema;
    }
}
