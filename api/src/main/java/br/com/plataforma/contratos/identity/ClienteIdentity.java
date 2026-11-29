package br.com.plataforma.contratos.identity;

import java.util.Optional;
import java.util.UUID;

/**
 * Consulta ao módulo identity, só para o nome de um usuário. Existe como interface para o teste
 * trocar o identity de verdade por um falso, já que o CI não tem identity no ar.
 */
public interface ClienteIdentity {

    /**
     * Nome do usuário, como o identity o conhece agora. Devolve vazio se o identity não respondeu,
     * se o token não tem a permissão identity.usuario.ver ou se o usuário não existe. Nunca lança
     * exceção: a falha de outro módulo não pode derrubar a operação (Contrato §9.6).
     *
     * @param tokenDoUsuario o mesmo token recebido na requisição, repassado como está (§9.2)
     */
    Optional<String> nomeDoUsuario(UUID usuarioId, String tokenDoUsuario);
}
