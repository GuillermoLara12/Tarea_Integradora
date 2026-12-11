package mx.tienda.service;

import java.math.BigDecimal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class DescuentoCliente {

    private static final Logger log = LoggerFactory.getLogger(DescuentoCliente.class);

    public record Descuento(BigDecimal porcentaje, BigDecimal precioFinal) {
    }

    private final RestTemplate restTemplate;
    private final String auxUrl;

    public DescuentoCliente(@Value("${aux.url}") String auxUrl) {
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(5000);
        fabrica.setReadTimeout(8000);
        this.restTemplate = new RestTemplate(fabrica);
        this.auxUrl = auxUrl.replaceAll("/+$", "");
    }

    public Descuento consultar(BigDecimal precio, String categoria) {
        try {
            return restTemplate.getForObject(
                    auxUrl + "/api/descuento?precio={precio}&categoria={categoria}",
                    Descuento.class, precio, categoria);
        } catch (Exception e) {
            log.warn("El servicio de descuentos no respondio: {}", e.getMessage());
            return null;
        }
    }
}
