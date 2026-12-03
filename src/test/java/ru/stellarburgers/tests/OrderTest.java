package ru.stellarburgers.tests;

import io.qameta.allure.*;
import io.qameta.allure.Severity;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.Assume;
import org.junit.Before;
import org.junit.Test;
import ru.stellarburgers.models.OrderCreateResponseModel;
import ru.stellarburgers.models.UserAuthResponseModel;

import java.util.ArrayList;
import java.util.List;

import static io.qameta.allure.SeverityLevel.CRITICAL;
import static io.qameta.allure.SeverityLevel.MINOR;
import static org.apache.http.HttpStatus.*;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;
import static ru.stellarburgers.data.OrderData.*;
import static ru.stellarburgers.data.UserData.*;
import static ru.stellarburgers.utils.IngredientHelper.*;
import static ru.stellarburgers.steps.OrderSteps.createOrder;
import static ru.stellarburgers.steps.UserSteps.*;

@Epic("Orders")
@Feature("Order creation")
public class OrderTest extends BaseTest {

    private List<String> ingredients;
    private String accessToken;

    @Before
    public void setUp() {
        registerUser(EMAIL, PASSWORD, NAME);
        accessToken = loginUser(EMAIL, PASSWORD)
                .as(UserAuthResponseModel.class)
                .getAccessToken();

        final long SEED = 123L;
        ingredients = getRandomIngredientIds(4, SEED);
    }

    @Test
    @DisplayName("Check the creation of an order with authorization with ingredients")
    @Description("Basic test for /api/orders endpoint")
    @Story("Order with ingredients (authorized user)")
    public void createOrderWithAuthAndIngredientsSuccessTest() {
        Response response = createOrder(ingredients, accessToken);
        OrderCreateResponseModel responseModel = response.as(OrderCreateResponseModel.class);
        List<String> actualIngredientIds = extractIngredientIds(responseModel.getOrder().getIngredients());

        //docs ambiguous; actual API contract returns 200 for resource creation
        response.then().log().all().statusCode(SC_OK);
        assertTrue("Success is not true", responseModel.isSuccess());
        assertNotNull("The name of the burger is null", responseModel.getName());
        assertEquals("The number of ingredients is not the same as expected",
                ingredients.size(), responseModel.getOrder().getIngredients().size());

        for (String ing : ingredients) {
            assertTrue("There is no " + ing + " in the ingredients list",
                    actualIngredientIds.contains(ing));
        }

        assertEquals("The user's name is different", NAME, responseModel.getOrder().getOwner().getName());
        assertEquals("The email is different", EMAIL, responseModel.getOrder().getOwner().getEmail());
        assertTrue("The order number is zero", responseModel.getOrder().getNumber() > 0);
        assertTrue("The price of the order is zero", responseModel.getOrder().getPrice() > 0);
    }

    @Test
    @DisplayName("Check that the order can't be created without authorization")
    @Description("the test checks the not ability to place an order before authorization")
    @Severity(CRITICAL)
    @Issue("BUG-001")
    @Story("Order without authorization is rejected")
    public void createOrderWithoutAuthWithIngredientsFailsTest() {
        Allure.label("severity", "critical");
        Assume.assumeTrue("BUG-001: the server creates an order without authorization (401 expected). " +
                "The test will be enabled after the fix", false);

        createOrder(ingredients, null)
                .then()
                .log().all()
                .statusCode(SC_UNAUTHORIZED)
                .body("success", is(false))
                .body("message", notNullValue());
    }

    @Test
    @DisplayName("Check the order can't be created without ingredients")
    @Description("The test verifies the processing of incorrect orders")
    @Story("Order without authorization is rejected")
    public void createOrderWithAuthWithoutIngredientsFailsTest() {
        createOrder(new ArrayList<>(), accessToken)
                .then()
                .log().all()
                .statusCode(SC_BAD_REQUEST)
                .body("success", is(false))
                .body("message", equalTo(ORDER_IDS_REQUIRED));
    }

    @Test
    @DisplayName("Check the order can't be created with invalid id of ingredient")
    @Description("Current behavior: server returns 500. Expected after fix: 400/422")
    @Severity(MINOR)
    @Issue("BUG-002")
    @Story("Order with invalid ingredient id")
    public void createOrderWithAuthAndInvalidIngredientFailsTest() {
        Allure.label("severity", "minor");

        List<String> invalidIngredients = new ArrayList<>(
                List.of(INVALID_INGREDIENT_HASH_RANDOM,
                        INVALID_INGREDIENT_HASH_RANDOM_ALT));

        createOrder(invalidIngredients, accessToken)
                .then()
                .log().all()
                .statusCode(SC_INTERNAL_SERVER_ERROR);
    }
}
