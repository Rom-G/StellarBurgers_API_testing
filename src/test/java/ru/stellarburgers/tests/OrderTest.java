package ru.stellarburgers.tests;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.Before;
import org.junit.Test;
import ru.stellarburgers.models.OrderCreateResponseModel;
import ru.stellarburgers.models.UserAuthResponseModel;

import java.util.List;

import static org.apache.http.HttpStatus.SC_CREATED;
import static org.junit.Assert.*;
import static org.junit.Assert.assertTrue;
import static ru.stellarburgers.data.UserData.*;
import static ru.stellarburgers.data.UserData.EMAIL;
import static ru.stellarburgers.steps.IngredientHelper.getRandom_idsIngredients;
import static ru.stellarburgers.steps.IngredientHelper.getResponse_idsIngredients;
import static ru.stellarburgers.steps.OrderSteps.createOrder;
import static ru.stellarburgers.steps.UserSteps.loginUser;
import static ru.stellarburgers.steps.UserSteps.registerUser;

public class OrderTest {

    private List<String> ingredients;
    private String accessToken;

    @Before
    public void setUp() {
        registerUser(EMAIL, PASSWORD, NAME);
        accessToken = loginUser(EMAIL, PASSWORD)
                .as(UserAuthResponseModel.class)
                .getAccessToken();

        ingredients =  getRandom_idsIngredients(4, 123L);
    }

    @Test
    @DisplayName("Check the creation of an order with authorization with ingredients")
    @Description("Basic test for /api/orders endpoint")
    public void createOrderWithAuthAndIngredientsSuccessTest() {
        Response response = createOrder(ingredients, accessToken);
        OrderCreateResponseModel responseModel = response.as(OrderCreateResponseModel.class);
        List<String> actual_idsIngredients = getResponse_idsIngredients(responseModel.getOrder().getIngredients());

        response.then().log().all().statusCode(SC_CREATED);
        assertTrue("Success is not true", responseModel.isSuccess());
        assertNotNull("The name of the burger is null", responseModel.getName());
        assertEquals("The number of ingredients is not the same as expected",
                ingredients.size(), responseModel.getOrder().getIngredients().size());

        for (String ing : ingredients) {
            assertTrue("There is no " + ing + " in the ingredients list",
                    actual_idsIngredients.contains(ing));
        }

        assertEquals("The user's name is different", NAME, responseModel.getOrder().getOwner().getName());
        assertEquals("The email is different", EMAIL, responseModel.getOrder().getOwner().getEmail());
        assertTrue("The order number is zero", responseModel.getOrder().getNumber() > 0);
        assertTrue("The price of the order is zero", responseModel.getOrder().getPrice() > 0.009999f);
    }
}
