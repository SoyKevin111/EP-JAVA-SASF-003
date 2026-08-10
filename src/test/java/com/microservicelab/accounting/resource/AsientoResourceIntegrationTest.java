package com.microservicelab.accounting.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.is;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;

/**
 * Integration test: flujo HTTP completo contra Postgres real (Dev Services
 * levanta un contenedor descartable), sobre los datos sembrados por import.sql.
 * Mismo enfoque que ProductResourceIntegrationTest en product-service.
 */
@QuarkusTest
class AsientoResourceIntegrationTest {

    private Long primerDepartamentoId() {
        return given().when().get("/departamentos").then().statusCode(200).extract().jsonPath()
                .getLong("[0].dptoId");
    }

    private List<Long> dosCuentasElegibles() {
        return given().when().get("/cuentas/elegibles").then().statusCode(200).extract().jsonPath()
                .getList("cuentaId", Long.class).subList(0, 2);
    }

    @Test
    void crearAsiento_persisteCabeceraYMovimientos() {
        Long dptoId = primerDepartamentoId();
        List<Long> cuentas = dosCuentasElegibles();

        String body = """
                {"dptoId":%d,"descripcion":"Registro de prueba",
                 "movimientos":[
                    {"cuentaId":%d,"valor":10.00,"tipo":"DEBITO"},
                    {"cuentaId":%d,"valor":10.00,"tipo":"CREDITO","descripcion":"detalle propio"}
                 ]}
                """.formatted(dptoId, cuentas.get(0), cuentas.get(1));

        int id = given().contentType(ContentType.JSON).body(body)
                .when().post("/asientos")
                .then().statusCode(200).body("cuadrado", is(true)).body("movimientos.size()", is(2))
                .extract().path("id");

        given().when().get("/asientos/" + LocalDate.now() + "/" + id)
                .then().statusCode(200).body("descripcion", is("Registro de prueba"))
                // el movimiento sin descripción propia hereda la del asiento
                .body("movimientos.find { it.cuentaId == " + cuentas.get(0) + " }.descripcion",
                        is("Registro de prueba"))
                .body("movimientos.find { it.cuentaId == " + cuentas.get(1) + " }.descripcion", is("detalle propio"));
    }

    @Test
    void crearAsiento_devuelveConflict_cuandoDescuadrado() {
        Long dptoId = primerDepartamentoId();
        List<Long> cuentas = dosCuentasElegibles();

        String body = """
                {"dptoId":%d,"descripcion":"Descuadrado",
                 "movimientos":[
                    {"cuentaId":%d,"valor":10.00,"tipo":"DEBITO"},
                    {"cuentaId":%d,"valor":5.00,"tipo":"CREDITO"}
                 ]}
                """.formatted(dptoId, cuentas.get(0), cuentas.get(1));

        given().contentType(ContentType.JSON).body(body)
                .when().post("/asientos")
                .then().statusCode(409);
    }

    @Test
    void crearAsiento_devuelveBadRequest_cuandoMenosDeDosMovimientos() {
        Long dptoId = primerDepartamentoId();
        List<Long> cuentas = dosCuentasElegibles();

        String body = """
                {"dptoId":%d,"descripcion":"Incompleto",
                 "movimientos":[{"cuentaId":%d,"valor":10.00,"tipo":"DEBITO"}]}
                """.formatted(dptoId, cuentas.get(0));

        given().contentType(ContentType.JSON).body(body)
                .when().post("/asientos")
                .then().statusCode(400);
    }

    @Test
    void buscarAsientos_filtraPorFechaActual() {
        Long dptoId = primerDepartamentoId();
        List<Long> cuentas = dosCuentasElegibles();
        String body = """
                {"dptoId":%d,"descripcion":"Para busqueda",
                 "movimientos":[
                    {"cuentaId":%d,"valor":2.00,"tipo":"DEBITO"},
                    {"cuentaId":%d,"valor":2.00,"tipo":"CREDITO"}
                 ]}
                """.formatted(dptoId, cuentas.get(0), cuentas.get(1));
        given().contentType(ContentType.JSON).body(body).when().post("/asientos").then().statusCode(200);

        given().when().get("/asientos?fecha=" + LocalDate.now())
                .then().statusCode(200).body("size()", greaterThanOrEqualTo(1));
    }
}
