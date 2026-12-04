package com.example.catalogo.infra.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@RestControllerAdvice
public class TratadorDeErros {

    // 409 Conflict - E-mail já cadastrado
    @ExceptionHandler(EmailDuplicadoException.class)
    public ResponseEntity<ErroResposta> tratarEmailDuplicado(EmailDuplicadoException ex) {
        ErroResposta erro = new ErroResposta(
                ex.getMessage(),
                HttpStatus.CONFLICT.value(),
                LocalDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(erro);
    }

    // 404 Not Found - Perfume, item do carrinho ou pedido não encontrado
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErroResposta> tratarRecursoNaoEncontrado(IllegalArgumentException ex) {
        ErroResposta erro = new ErroResposta(
                ex.getMessage(),
                HttpStatus.NOT_FOUND.value(),
                LocalDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(erro);
    }

    // 400 Bad Request - Erros de validação dos DTOs (@Valid)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResposta> tratarErroValidacao(MethodArgumentNotValidException ex) {
        String mensagem = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining(" | "));

        ErroResposta erro = new ErroResposta(
                mensagem,
                HttpStatus.BAD_REQUEST.value(),
                LocalDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erro);
    }

    // 400 Bad Request - Regras de negócio (estoque insuficiente, carrinho vazio, etc.)
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErroResposta> tratarRegraDeNegocio(RuntimeException ex) {
        ErroResposta erro = new ErroResposta(
                ex.getMessage(),
                HttpStatus.BAD_REQUEST.value(),
                LocalDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erro);
    }
}