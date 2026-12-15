package br.edu.ifpa.entregaja.compartilhado;

/** Uma regra do negócio foi violada. Vira HTTP 422 no TratadorDeErros. */
public class RegraDeNegocioException extends RuntimeException {

    public RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }
}
