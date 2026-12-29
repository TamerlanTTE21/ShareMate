package com.sharemate.gateway.user;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserUpdateDto {
    private String name;

    @Email(message = "Некорректный формат email")
    private String email;

    @JsonIgnore
    @AssertTrue(message = "Имя не может быть пустым")
    public boolean isNameValid() {
        return name == null || !name.isBlank();
    }

    @JsonIgnore
    @AssertTrue(message = "Почта не может быть пустой")
    public boolean isEmailValid() {
        return email == null || !email.isBlank();
    }
}