package br.com.plataforma.contratos.contrato;

import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.plataforma.contratos.api.Pagina;
import br.com.plataforma.contratos.api.Resposta;
import br.com.plataforma.contratos.captcha.RecaptchaVerifier;
import br.com.plataforma.contratos.crm.ClienteCrm;
import br.com.plataforma.contratos.identity.ClienteIdentity;
import br.com.plataforma.contratos.seguranca.Usuarios;
import jakarta.validation.Valid;

/**
 * Contratos (RF-01). Toda operação verifica permissão no back-end (Contrato §5.2): esconder botão
 * no front é usabilidade; quem chamar a API sem a permissão recebe 403.
 */
@RestController
@RequestMapping("/api/contratos/contratos")
public class ContratoController {

    private final ContratoServico servico;
    private final ClienteCrm crm;
    private final ClienteIdentity identity;
    private final RecaptchaVerifier recaptcha;

    public ContratoController(ContratoServico servico, ClienteCrm crm, ClienteIdentity identity,
                              RecaptchaVerifier recaptcha) {
        this.servico = servico;
        this.crm = crm;
        this.identity = identity;
        this.recaptcha = recaptcha;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('contratos.contrato.ver')")
    public Resposta<Pagina<ContratoDto>> listar(@RequestParam(defaultValue = "0") int pagina,
                                                @RequestParam(defaultValue = "20") int tamanho,
                                                @RequestParam(required = false) String q,
                                                @RequestParam(required = false) UUID empresaId,
                                                @RequestParam(required = false) StatusContrato status,
                                                @RequestParam(defaultValue = "criadoEm,desc") String ordenar,
                                                @AuthenticationPrincipal Jwt jwt) {
        Pagina<ContratoDto> p = servico.listar(q, empresaId, status, ordenar,
                Math.max(pagina, 0), Math.clamp(tamanho, 1, 100));
        // Um nome por responsável, mesmo que ele apareça em vários contratos da página.
        Map<UUID, Optional<String>> nomes = new HashMap<>();
        List<ContratoDto> itens = p.itens().stream()
                .map(c -> c.comResponsavelNome(
                        nomes.computeIfAbsent(c.responsavelId(), id -> nomeDo(id, jwt)).orElse(null)))
                .toList();
        return Resposta.ok(new Pagina<>(itens, p.pagina(), p.tamanho(), p.total()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('contratos.contrato.ver')")
    public Resposta<ContratoDto> ver(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        return Resposta.ok(comNome(servico.buscar(id), jwt));
    }

    private ContratoDto comNome(ContratoDto contrato, Jwt jwt) {
        return contrato.comResponsavelNome(nomeDo(contrato.responsavelId(), jwt).orElse(null));
    }

    private Optional<String> nomeDo(UUID usuarioId, Jwt jwt) {
        return usuarioId == null ? Optional.empty() : identity.nomeDoUsuario(usuarioId, jwt.getTokenValue());
    }

    @PostMapping
    @PreAuthorize("hasAuthority('contratos.contrato.criar')")
    public ResponseEntity<Resposta<ContratoDto>> criar(@Valid @RequestBody NovoContrato corpo,
                                                       @AuthenticationPrincipal Jwt jwt,
                                                       @RequestHeader(name = "X-Recaptcha-Token", required = false)
                                                       String recaptchaToken) {
        recaptcha.validar(recaptchaToken);
        String empresaNome = crm.razaoSocial(corpo.empresaId(), jwt.getTokenValue()).orElse(null);
        ContratoDto contrato = servico.criar(corpo, Usuarios.idDe(jwt), empresaNome);
        return ResponseEntity.created(URI.create("/api/contratos/contratos/" + contrato.id()))
                .body(Resposta.ok(comNome(contrato, jwt)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('contratos.contrato.editar')")
    public Resposta<ContratoDto> editar(@PathVariable UUID id, @Valid @RequestBody EdicaoContrato corpo,
                                        @AuthenticationPrincipal Jwt jwt) {
        return Resposta.ok(comNome(servico.editar(id, corpo, Usuarios.idDe(jwt)), jwt));
    }

    @GetMapping("/{id}/historico")
    @PreAuthorize("hasAuthority('contratos.contrato.ver')")
    public Resposta<Pagina<HistoricoDto>> historico(@PathVariable UUID id,
                                                    @RequestParam(defaultValue = "0") int pagina,
                                                    @RequestParam(defaultValue = "20") int tamanho,
                                                    @AuthenticationPrincipal Jwt jwt) {
        Pagina<HistoricoDto> p = servico.historico(id, Math.max(pagina, 0), Math.clamp(tamanho, 1, 100));
        Map<UUID, Optional<String>> nomes = new HashMap<>();
        List<HistoricoDto> itens = p.itens().stream()
                .map(h -> h.comUsuarioNome(
                        nomes.computeIfAbsent(h.usuarioId(), uid -> nomeDo(uid, jwt)).orElse(null)))
                .toList();
        return Resposta.ok(new Pagina<>(itens, p.pagina(), p.tamanho(), p.total()));
    }

    @PostMapping("/{id}/aprovar")
    @PreAuthorize("hasAuthority('contratos.contrato.aprovar')")
    public Resposta<ContratoDto> aprovar(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        return Resposta.ok(comNome(servico.aprovar(id, Usuarios.idDe(jwt)), jwt));
    }

    @PostMapping("/{id}/assinar")
    @PreAuthorize("hasAuthority('contratos.contrato.assinar')")
    public Resposta<ContratoDto> assinar(@PathVariable UUID id, @Valid @RequestBody RegistroAssinatura corpo,
                                         @AuthenticationPrincipal Jwt jwt) {
        return Resposta.ok(comNome(servico.assinar(id, corpo, Usuarios.idDe(jwt)), jwt));
    }
}
