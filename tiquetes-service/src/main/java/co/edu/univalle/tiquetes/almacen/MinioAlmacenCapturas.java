package co.edu.univalle.tiquetes.almacen;

import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.GetObjectResponse;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import java.io.ByteArrayInputStream;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** SCRUM-36 (RF-02): guarda las capturas en el bucket de MinIO. */
@Component
public class MinioAlmacenCapturas implements AlmacenCapturas {

    private final MinioClient cliente;
    private final String bucket;

    /** Se vuelve true cuando ya se comprobó (o creó) el bucket. */
    private boolean bucketListo = false;

    public MinioAlmacenCapturas(
            @Value("${minio.url:http://localhost:9000}") String url,
            @Value("${minio.usuario:minio}") String usuario,
            @Value("${minio.clave:minio12345}") String clave,
            @Value("${minio.bucket:capturas}") String bucket) {
        // Crear el cliente no se conecta todavía; se conecta al subir o bajar un archivo
        this.cliente = MinioClient.builder()
                .endpoint(url)
                .credentials(usuario, clave)
                .build();
        this.bucket = bucket;
    }

    @Override
    public void guardar(String clave, byte[] contenido, String tipoContenido) {
        try {
            crearBucketSiNoExiste();
            cliente.putObject(PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(clave)
                    .stream(new ByteArrayInputStream(contenido), contenido.length, -1)
                    .contentType(tipoContenido)
                    .build());
        } catch (Exception ex) {
            throw new AlmacenNoDisponibleException("No se pudo guardar la captura en MinIO", ex);
        }
    }

    @Override
    public byte[] leer(String clave) {
        try (GetObjectResponse respuesta = cliente.getObject(GetObjectArgs.builder()
                .bucket(bucket)
                .object(clave)
                .build())) {
            return respuesta.readAllBytes();
        } catch (Exception ex) {
            throw new AlmacenNoDisponibleException("No se pudo leer la captura de MinIO", ex);
        }
    }

    /**
     * Crea el bucket la primera vez. Antes lo hacía el contenedor minio-init con
     * la imagen minio/mc, que MinIO retiró de Docker Hub.
     */
    private void crearBucketSiNoExiste() throws Exception {
        if (bucketListo) {
            return;
        }
        boolean existe = cliente.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
        if (!existe) {
            cliente.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
        }
        bucketListo = true;
    }
}
