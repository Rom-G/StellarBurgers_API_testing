package ru.stellarburgers.tests;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Test;
import ru.stellarburgers.models.UserRegisterResponseModel;

import static org.apache.http.HttpStatus.*;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.*;
import static ru.stellarburgers.data.UserData.*;
import static ru.stellarburgers.steps.UserSteps.*;

@Epic("User management")
@Feature("Registration")
public class UserRegistrationTest {

    @Test
    @DisplayName("Check a user can be registered")
    @Description("Basic test for /api/auth/register endpoint")
    @Story("Successful registration")
    public void registerUserSuccessTest() {
        Response response = registerUser(EMAIL, PASSWORD, NAME);
        UserRegisterResponseModel userRegistered = response.as(UserRegisterResponseModel.class);

        //docs ambiguous; actual API contract returns 200 for resource creation
        response.then().log().all().statusCode(SC_OK);
        assertTrue("The success field is not true", userRegistered.isSuccess());
        assertEquals("The email in the response is different", EMAIL, userRegistered.getUser().getEmail());
        assertEquals("The name in the response is different", NAME, userRegistered.getUser().getName());
        assertNotNull("AccessToken is null", userRegistered.getAccessToken());
        assertNotNull("RefreshToken is null", userRegistered.getRefreshToken());
    }

    @Test
    @DisplayName("Check the existing user cannot be registered")
    @Description("The test verifies that it is impossible to create duplicates of users")
    @Story("Registration of existing user is rejected")
    public void registerExistingUserFailsTest() {
        registerUser(EMAIL, PASSWORD, NAME);
        registerUser(EMAIL, PASSWORD, NAME)
                .then()
                .log().all()
                .statusCode(SC_FORBIDDEN)
                .body("success", is(false))
                .body("message", equalTo(USER_ALREADY_EXISTS));
    }

    @After
    public void tearDown() {
        tearDownUser();
    }
}
