package ru.stellarburgers.tests;

import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import static ru.stellarburgers.data.UserData.*;

@RunWith(Parameterized.class)
public class UserRegistrationEmptyFieldTest {

    private final String email;
    private final String password;
    private final String name;

    public UserRegistrationEmptyFieldTest(String email, String password, String name) {
        this.email = email;
        this.password = password;
        this.name = name;
    }

    @Parameterized.Parameters
    public static Object[][] getUserData() {
        return new Object[][] {
                { null, PASSWORD, NAME },
                { NAME, null, NAME },
                { NAME, PASSWORD, null }
        };
    }
}
