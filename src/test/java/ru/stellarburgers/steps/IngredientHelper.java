package ru.stellarburgers.steps;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import ru.stellarburgers.client.ApiClient;
import ru.stellarburgers.models.IngredientModel;
import ru.stellarburgers.models.IngredientsResponseModel;

import java.util.List;

import static io.restassured.RestAssured.given;
import static ru.stellarburgers.data.OrderData.INGREDIENTS_GET_PATH;

public class IngredientHelper {

    private static List<IngredientModel> cachedIngredients = null;

    @Step("Send GET request to /api/ingredients")
    public static List<IngredientModel> getCachedIngredients() {
        if (cachedIngredients == null) {
            Response response = given()
                    .spec(ApiClient.getBaseSpec())
                    .get(INGREDIENTS_GET_PATH);

            IngredientsResponseModel ingredientsResponseModel = response.as(IngredientsResponseModel.class);
            cachedIngredients = ingredientsResponseModel.getData();
        }

        return cachedIngredients;
    }
}
