package ru.stellarburgers.models;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserRegisterResponseModel {

    private boolean success;
    private UserEmailNameModel user;
    private String accessToken;
    private String refreshToken;
}
