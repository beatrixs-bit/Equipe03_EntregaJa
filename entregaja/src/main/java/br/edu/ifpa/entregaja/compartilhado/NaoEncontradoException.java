package br.edu.ifpa.entregaja.compartilhado;

/** O recurso pedido não existe. Vira HTTP 404 no TratadorDeErros. */
public class NaoEncontradoException extends RuntimeException {

    public NaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
