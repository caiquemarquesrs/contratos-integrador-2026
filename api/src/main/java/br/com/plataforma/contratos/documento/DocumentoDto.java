package br.com.plataforma.contratos.documento;

import java.time.OffsetDateTime;
import java.util.UUID;

/** Schema Documento do contratos.yaml. Nunca devolve a entidade, e nunca o conteúdo do arquivo. */
public record DocumentoDto(
        UUID id,
        UUID contratoId,
        String contratoNumero,      // preenchido só na listagem geral; nulo nas demais
        String nome,
        String tipoArquivo,
        long tamanhoBytes,
        String urlDownload,
        OffsetDateTime criadoEm,
        UUID criadoPor) {

    static DocumentoDto de(Documento d) {
        return new DocumentoDto(d.getId(), d.getContratoId(), null, d.getNome(), d.getTipoArquivo(), d.getTamanhoBytes(),
                "/api/contratos/documentos/" + d.getId() + "/download", d.getCriadoEm(), d.getCriadoPor());
    }

    DocumentoDto comContratoNumero(String numero) {
        return new DocumentoDto(id, contratoId, numero, nome, tipoArquivo, tamanhoBytes, urlDownload, criadoEm, criadoPor);
    }
}
