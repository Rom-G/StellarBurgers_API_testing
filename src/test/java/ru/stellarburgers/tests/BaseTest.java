package ru.stellarburgers.tests;

import org.junit.After;
import org.junit.ClassRule;
import ru.stellarburgers.models.UserAuthResponseModel;
import ru.stellarburgers.utils.AllureEnvironmentWriter;

import static ru.stellarburgers.data.UserData.EMAIL;
import static ru.stellarburgers.data.UserData.PASSWORD;
import static ru.stellarburgers.steps.UserSteps.deleteUser;
import static ru.stellarburgers.steps.UserSteps.loginUser;

public abstract class BaseTest {

    @ClassRule
    public static AllureEnvironmentWriter classRule = AllureEnvironmentWriter.INSTANCE;

     @After
     public void tearDown() {
         UserAuthResponseModel userAuthed = loginUser(EMAIL, PASSWORD).as(UserAuthResponseModel.class);

         if (userAuthed.isSuccess()) {
             deleteUser(userAuthed.getAccessToken());
         }
     }
}
