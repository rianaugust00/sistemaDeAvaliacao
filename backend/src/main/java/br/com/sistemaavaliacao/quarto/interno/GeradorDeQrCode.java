package br.com.sistemaavaliacao.quarto.interno;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;

import javax.imageio.ImageIO;

import org.springframework.stereotype.Component;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

/**
 * Gera o QR code de um texto (a URL do quarto) em PNG ou SVG.
 *
 * <p>O ZXing devolve uma {@link BitMatrix}: uma grade de "quadradinhos" pretos e brancos.
 * Aqui só desenhamos essa grade. SVG é vetorial (imprime nítido em qualquer tamanho);
 * PNG é mais prático para visualizar na tela.
 */
@Component
public class GeradorDeQrCode {

    static final int TAMANHO_PNG = 600;
    private static final int MARGEM = 2;

    public byte[] png(String conteudo) {
        BitMatrix matriz = matriz(conteudo, TAMANHO_PNG);
        BufferedImage imagem = new BufferedImage(matriz.getWidth(), matriz.getHeight(), BufferedImage.TYPE_INT_RGB);
        for (int x = 0; x < matriz.getWidth(); x++) {
            for (int y = 0; y < matriz.getHeight(); y++) {
                imagem.setRGB(x, y, matriz.get(x, y) ? 0x000000 : 0xFFFFFF);
            }
        }
        try (ByteArrayOutputStream saida = new ByteArrayOutputStream()) {
            ImageIO.write(imagem, "png", saida);
            return saida.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("Falha ao gerar o PNG do QR code", e);
        }
    }

    public String svg(String conteudo) {
        // Tamanho 0 = o ZXing usa o menor tamanho possível (1 unidade por quadradinho).
        BitMatrix matriz = matriz(conteudo, 0);
        StringBuilder caminho = new StringBuilder();
        for (int y = 0; y < matriz.getHeight(); y++) {
            for (int x = 0; x < matriz.getWidth(); x++) {
                if (matriz.get(x, y)) {
                    caminho.append('M').append(x).append(',').append(y).append("h1v1h-1z");
                }
            }
        }
        return """
                <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 %1$d %2$d" shape-rendering="crispEdges">\
                <rect width="%1$d" height="%2$d" fill="#fff"/><path fill="#000" d="%3$s"/></svg>"""
                .formatted(matriz.getWidth(), matriz.getHeight(), caminho);
    }

    private static BitMatrix matriz(String conteudo, int tamanho) {
        try {
            return new QRCodeWriter().encode(conteudo, BarcodeFormat.QR_CODE, tamanho, tamanho, Map.of(
                    // Nível M: o QR continua legível mesmo com ~15% danificado (adesivo arranhado).
                    EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M,
                    EncodeHintType.MARGIN, MARGEM,
                    EncodeHintType.CHARACTER_SET, "UTF-8"));
        } catch (WriterException e) {
            throw new IllegalArgumentException("Conteúdo inválido para QR code", e);
        }
    }
}
