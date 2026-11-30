package ru.stellarburgers.tests;

import io.restassured.response.Response;
import org.junit.Test;
import io.qameta.allure.junit4.DisplayName;
import io.qameta.allure.Description;
import ru.stellarburgers.models.UserRegisterResponseModel;

import static org.apache.http.HttpStatus.*;
import static org.junit.Assert.*;
import static ru.stellarburgers.data.UserData.*;
import static ru.stellarburgers.steps.UserSteps.*;

public class UserRegistrationTest {

    @Test
    @DisplayName("Check a user can be registered")
    @Description("Basic test for /api/auth/register endpoint")
    public void registerUserSuccessTest() {
        Response response = registerUser(EMAIL, PASSWORD, NAME);
        UserRegisterResponseModel userRegistered = response.as(UserRegisterResponseModel.class);

        response.then().log().all().statusCode(SC_CREATED);
        assertTrue("The success field is not true", userRegistered.isSuccess());
        assertEquals("The email in the response is different", EMAIL, userRegistered.getUser().getEmail());
        assertEquals("The name in the response is different", NAME, userRegistered.getUser().getName());
        assertNotNull("AccessToken is null", userRegistered.getAccessToken());
        assertNotNull("RefreshToken is null", userRegistered.getRefreshToken());
    }
}
