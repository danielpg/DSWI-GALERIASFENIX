package com.fenix;

import java.net.URI;
import java.net.http.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("demo")
class GaleriasfenixApplicationTests {
    @LocalServerPort int port;
    @Autowired ObjectMapper json;
    private final HttpClient http = HttpClient.newHttpClient();

    @Test
    void sesionesRolesYFiltros() throws Exception {
        assertEquals(401,request("GET","/usuarios",null,null).statusCode());
        var admin = login("admin","FenixAdmin2026!");
        var propietario = login("propietario","FenixSocio2026!");
        assertEquals("ADMINISTRADOR",get("/auth/me",admin).path("rol").asText());
        assertEquals(403,request("GET","/usuarios",propietario,null).statusCode());
        assertEquals(403,request("GET","/cargos?usuarioId=3",propietario,null).statusCode());
        assertEquals(2,get("/portal/mis-puestos",propietario).size());
        assertTrue(get("/portal/mis-pagos",propietario).isArray());
        assertEquals(1,get("/puestos?codigo=A00&page=2&pageSize=1",admin).path("items").size());
        assertEquals(400,request("GET","/puestos?pageSize=101",admin,null).statusCode());
        assertEquals(200,request("POST","/auth/logout",admin,null).statusCode());
        assertEquals(401,request("GET","/auth/me",admin,null).statusCode());
    }

    @Test
    void asignacionHistorialCargosPagoYReportes() throws Exception {
        String admin=login("admin","FenixAdmin2026!");
        var puesto=post("/puestos",admin,"{\"codigo\":\"QA010\",\"descripcion\":\"Puesto de prueba\"}",201).path("puestoId").asLong();
        var ruta = "/puestos/"+puesto;
        var motivo=post("/motivos-cobro",admin,"{\"nombre\":\"Mantenimiento QA\",\"precioSugerido\":12.50}",201).path("motivoCobroId").asLong();
        String cargoJson = "{\"puestoId\":"+puesto+",\"motivoCobroId\":"+motivo+",\"monto\":12.50}";
        post("/cargos",admin,cargoJson,409);
        post(ruta+"/asignar",admin,"{\"usuarioId\":2,\"observacion\":\"Asignación de prueba\"}",200);
        post(ruta+"/asignar",admin,"{\"usuarioId\":3}",409);
        var cargo=post("/cargos",admin,cargoJson,201).path("cargoId").asLong();
        post(ruta+"/cambiar-propietario",admin,"{\"nuevoUsuarioId\":3}",200);
        assertEquals(2,get("/cargos/"+cargo,admin).path("usuarioId").asLong());
        var historial=get(ruta+"/historial",admin);
        assertEquals(2,historial.size());
        assertFalse(historial.get(1).path("fechaFin").isNull());

        post("/pagos",admin,"{\"usuarioId\":3,\"metodoPago\":\"EFECTIVO\",\"cargoIds\":["+cargo+"]}",409);
        String cobrar="{\"usuarioId\":2,\"metodoPago\":\"EFECTIVO\",\"cargoIds\":["+cargo+"]}";
        post("/pagos",admin,"{\"usuarioId\":2,\"metodoPago\":\"EFECTIVO\",\"cargoIds\":["+cargo+","+cargo+"]}",409);
        var pago=post("/pagos",admin,cobrar,201);
        long pagoId=pago.path("pagoId").asLong();
        assertEquals(12.5,pago.path("montoTotal").asDouble());
        assertEquals(1,pago.path("detalles").size());
        post("/pagos",admin,cobrar,409);
        assertEquals("PAGADO",get("/cargos/"+cargo,admin).path("estado").asText());
        assertEquals(409,request("PATCH","/cargos/"+cargo+"/estado",admin,"{\"estado\":\"PENDIENTE\"}").statusCode());
        String otro=login("socio2","FenixSocio2026!");
        assertEquals(403,request("GET","/pagos/"+pagoId+"/comprobante",otro,null).statusCode());
        String propietario=login("propietario","FenixSocio2026!");
        assertTrue(request("GET","/pagos/"+pagoId+"/comprobante",propietario,null).body().contains(pago.path("numeroComprobante").asText()));
        String hoy=LocalDate.now(ZoneId.of("America/Lima")).toString();
        assertTrue(get("/reportes/caja-diaria?fecha="+hoy,admin).path("totalRecaudado").asDouble()>=12.50);
        assertTrue(get("/reportes/deudas-por-propietario",admin).isArray());
        post(ruta+"/desocupar",admin,null,200);
        assertEquals("DESOCUPADO",get(ruta,admin).path("estado").asText());
    }

    @Test
    void dosSolicitudesNoPaganElMismoCargo() throws Exception {
        String admin=login("admin","FenixAdmin2026!");
        long cargo=post("/cargos",admin,"{\"puestoId\":1,\"motivoCobroId\":1,\"monto\":19.25}",201).path("cargoId").asLong();
        String body="{\"usuarioId\":2,\"metodoPago\":\"EFECTIVO\",\"cargoIds\":["+cargo+"]}";
        var a=http.sendAsync(solicitud("POST","/pagos",admin,body),HttpResponse.BodyHandlers.ofString());
        var b=http.sendAsync(solicitud("POST","/pagos",admin,body),HttpResponse.BodyHandlers.ofString());
        CompletableFuture.allOf(a,b).join();
        assertEquals(java.util.Set.of(201,409),java.util.Set.of(a.join().statusCode(),b.join().statusCode()));
    }

    @Test
    void respondeDiezConsultasSimultaneas() throws Exception {
        String admin=login("admin","FenixAdmin2026!");
        var consultas=java.util.stream.IntStream.range(0,10).mapToObj(i ->
            http.sendAsync(solicitud("GET","/cargos?page=1&pageSize=2",admin,null),HttpResponse.BodyHandlers.ofString())).toList();
        CompletableFuture.allOf(consultas.toArray(CompletableFuture[]::new)).join();
        for (var consulta : consultas) assertEquals(200,consulta.join().statusCode());
    }

    @Test
    void propietarioRegistraSoloSusCargos() throws Exception {
        String admin=login("admin","FenixAdmin2026!");
        String propietario=login("propietario","FenixSocio2026!");
        String otro=login("socio2","FenixSocio2026!");
        long cargo=post("/cargos",admin,"{\"puestoId\":1,\"motivoCobroId\":1,\"monto\":28.75}",201).path("cargoId").asLong();
        long ajeno=post("/cargos",admin,"{\"puestoId\":3,\"motivoCobroId\":1,\"monto\":47.50}",201).path("cargoId").asLong();
        String transferencia="{\"usuarioId\":2,\"metodoPago\":\"TRANSFERENCIA\",\"numeroOperacion\":\"QA-OPER-01\",\"cargoIds\":["+cargo+"]}";
        post("/pagos",null,transferencia,401);
        post("/pagos",otro,transferencia,403);
        post("/pagos",propietario,transferencia.replace("\"usuarioId\":2","\"usuarioId\":3"),403);
        post("/pagos",propietario,transferencia.replace("["+cargo+"]","["+cargo+","+ajeno+"]"),403);
        post("/pagos",propietario,transferencia.replace("["+cargo+"]","[999999]"),403);
        post("/pagos",propietario,transferencia.replace("\"numeroOperacion\":\"QA-OPER-01\",",""),400);
        post("/pagos",propietario,transferencia.replace("TRANSFERENCIA","EFECTIVO"),400);
        assertEquals("PENDIENTE",get("/cargos/"+cargo,admin).path("estado").asText());
        assertEquals("PENDIENTE",get("/cargos/"+ajeno,admin).path("estado").asText());
        var pago=post("/pagos",propietario,transferencia,201);
        long pagoId=pago.path("pagoId").asLong();
        assertEquals(28.75,pago.path("montoTotal").asDouble());
        assertEquals("PAGADO",get("/cargos/"+cargo,propietario).path("estado").asText());
        assertEquals(pago.path("numeroComprobante").asText(),get("/pagos/"+pagoId,admin).path("numeroComprobante").asText());
        assertTrue(request("GET","/pagos/"+pagoId+"/comprobante",propietario,null).body().contains(pago.path("numeroComprobante").asText()));
        assertEquals(403,request("GET","/pagos/"+pagoId+"/comprobante",otro,null).statusCode());
        post("/pagos",propietario,transferencia,409);
    }

    private String login(String user,String password) throws Exception {
        return post("/auth/login",null,"{\"nombreUsuario\":\""+user+"\",\"password\":\""+password+"\"}",200).path("accessToken").asText();
    }
    private JsonNode get(String path,String token) throws Exception {
        var resultado=request("GET",path,token,null);
        assertEquals(200,resultado.statusCode(),resultado.body());
        return json.readTree(resultado.body());
    }
    private JsonNode post(String path,String token,String body,int esperado) throws Exception {
        var resultado=request("POST",path,token,body);
        assertEquals(esperado,resultado.statusCode(),resultado.body());
        return resultado.body().isBlank()?json.createObjectNode():json.readTree(resultado.body());
    }
    private HttpResponse<String> request(String method,String path,String token,String body) throws Exception {
        return http.send(solicitud(method,path,token,body),HttpResponse.BodyHandlers.ofString());
    }
    private HttpRequest solicitud(String method,String path,String token,String body) {
        var builder=HttpRequest.newBuilder(URI.create("http://127.0.0.1:"+port+"/api/v1"+path));
        if (token!=null) builder.header("Authorization","Bearer "+token);
        if (body!=null) builder.header("Content-Type","application/json");
        return builder.method(method,body==null?HttpRequest.BodyPublishers.noBody():HttpRequest.BodyPublishers.ofString(body)).build();
    }
}
