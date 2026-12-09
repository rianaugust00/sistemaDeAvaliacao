package br.com.sistemaavaliacao.quarto.web;

import java.net.URI;
import java.util.List;

import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.sistemaavaliacao.compartilhado.erro.RegraDeNegocioException;
import br.com.sistemaavaliacao.quarto.interno.GeradorDeQrCode;
import br.com.sistemaavaliacao.quarto.interno.GestaoDeQuartosService;
import br.com.sistemaavaliacao.quarto.interno.PropriedadesUrlPublica;
import br.com.sistemaavaliacao.quarto.interno.Quarto;
import jakarta.validation.Valid;

/** Cadastro de quartos e QR codes (docs/api.md, seção 3). Exige login (ADMIN ou GERENTE). */
@RestController
@RequestMapping("/api/admin/quartos")
class QuartoController {

    private final GestaoDeQuartosService gestao;
    private final GeradorDeQrCode geradorDeQrCode;
    private final String urlPublica;

    QuartoController(GestaoDeQuartosService gestao, GeradorDeQrCode geradorDeQrCode,
            PropriedadesUrlPublica propriedades) {
        this.gestao = gestao;
        this.geradorDeQrCode = geradorDeQrCode;
        this.urlPublica = propriedades.urlPublica();
    }

    @GetMapping
    List<QuartoResponse> listar() {
        return gestao.listar().stream().map(this::paraResposta).toList();
    }

    /** 201 Created + cabeçalho Location apontando para o recurso criado (padrão REST). */
    @PostMapping
    ResponseEntity<QuartoResponse> criar(@Valid @RequestBody QuartoRequest pedido) {
        Quarto quarto = gestao.criar(pedido.numero(), pedido.descricao());
        return ResponseEntity.created(URI.create("/api/admin/quartos/" + quarto.getId()))
                .body(paraResposta(quarto));
    }

    @PutMapping("/{id}")
    QuartoResponse atualizar(@PathVariable Long id, @Valid @RequestBody AtualizarQuartoRequest pedido) {
        return paraResposta(gestao.atualizar(id, pedido.numero(), pedido.descricao(), pedido.ativo()));
    }

    @PostMapping("/{id}/novo-token")
    QuartoResponse novoToken(@PathVariable Long id) {
        return paraResposta(gestao.gerarNovoToken(id));
    }

    /** Imagem do QR code que leva o hóspede para {@code /q/{token}}. */
    @GetMapping("/{id}/qrcode")
    ResponseEntity<?> qrcode(@PathVariable Long id, @RequestParam(defaultValue = "png") String formato) {
        String url = paraResposta(gestao.buscar(id)).urlQrcode();
        ResponseEntity.BodyBuilder resposta = ResponseEntity.ok().cacheControl(CacheControl.noStore());
        return switch (formato.toLowerCase()) {
            case "png" -> resposta.contentType(MediaType.IMAGE_PNG).body(geradorDeQrCode.png(url));
            case "svg" -> resposta.contentType(MediaType.valueOf("image/svg+xml")).body(geradorDeQrCode.svg(url));
            default -> throw new RegraDeNegocioException("Formato inválido: use png ou svg.");
        };
    }

    private QuartoResponse paraResposta(Quarto quarto) {
        return QuartoResponse.de(quarto, urlPublica);
    }
}
