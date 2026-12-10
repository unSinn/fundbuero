package ch.ma3.fundbuero;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
class HelloResourceTest {

    @Test
    void hello_returnsGreeting() {
        given().when().get("/hello").then().statusCode(200).body(is("Hello Fundbüro"));
    }
}
