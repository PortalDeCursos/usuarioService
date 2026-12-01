package PortalTADS.usuarioService.service.storage;

import PortalTADS.usuarioService.exception.imagemInvalidaException;
import net.coobird.thumbnailator.Thumbnails;
import org.apache.tika.Tika;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Set;

@Component
public class ProcessarImagem {

    private static final Set<String> TIPOS_PERMITIDOS = Set.of("image/png", "image/jpeg");

    private final Tika tika = new Tika();

    public byte[] paraPng(MultipartFile arquivo, int lado, long maxBytes)   {

        if (lado <= 0) {
            throw new IllegalArgumentException("A dimensão deve ser positiva");
        }


        if (arquivo == null || arquivo.isEmpty()) {
            throw new imagemInvalidaException("Nenhum arquivo foi enviado");
        }
        if (arquivo.getSize() > maxBytes) {
            throw new imagemInvalidaException("Arquivo maior que o limite permitido");
        }

        String tipoReal;
        try (InputStream in = arquivo.getInputStream()) {
            tipoReal = tika.detect(in);
        } catch (IOException e) {
            throw new imagemInvalidaException("Não foi possível ler a imagem enviada", e);
        }
        if (!TIPOS_PERMITIDOS.contains(tipoReal)) {
            throw new imagemInvalidaException("Apenas PNG e JPEG são permitidos");
        }

        try (InputStream in = arquivo.getInputStream()) {
            ByteArrayOutputStream saida = new ByteArrayOutputStream();
            Thumbnails.of(in)
                    .size(lado, lado)
                    .outputFormat("png")
                    .toOutputStream(saida);
            return saida.toByteArray();
        } catch (IOException e) {

            throw new imagemInvalidaException("Não foi possível processar a imagem enviada", e);
        }
    }
}
