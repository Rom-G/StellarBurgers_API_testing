package ru.stellarburgers.models;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OwnerModel {

    private String name;
    private String email;
    private String createdAt;
    private String updatedAt;
}
