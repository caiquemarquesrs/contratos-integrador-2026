package br.com.plataforma.contratos.contrato;

import java.time.OffsetDateTime;
import java.util.UUID;

/** Item do GET /api/contratos/contratos/{id}/historico (schema HistoricoContrato do contratos.yaml). */
public record HistoricoDto(
        UUID id,
        UUID contratoId,
        String campo,
        String valorAnterior,
        String valorNovo,
        UUID usuarioId,
        String usuarioNome,         // nunca gravado: vem do identity na resposta; null se indisponível
        OffsetDateTime ocorridoEm) {

    static HistoricoDto de(HistoricoContrato h) {
        return new HistoricoDto(h.getId(), h.getContratoId(), h.getCampo(), h.getValorAnterior(),
                h.getValorNovo(), h.getUsuarioId(), null, h.getOcorridoEm());
    }

    HistoricoDto comUsuarioNome(String nome) {
        return new HistoricoDto(id, contratoId, campo, valorAnterior, valorNovo, usuarioId, nome, ocorridoEm);
    }
}
