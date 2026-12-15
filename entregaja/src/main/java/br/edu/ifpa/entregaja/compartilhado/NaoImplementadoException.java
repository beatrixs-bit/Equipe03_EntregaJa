package br.edu.ifpa.entregaja.compartilhado;

/** Funcionalidade que a equipe ainda vai implementar. Vira HTTP 501 no TratadorDeErros. */
public class NaoImplementadoException extends RuntimeException {

    public NaoImplementadoException(String mensagem) {
        super(mensagem);
    }
}
