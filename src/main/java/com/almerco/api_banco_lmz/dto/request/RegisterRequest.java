package com.almerco.api_banco_lmz.dto.request;


import com.almerco.api_banco_lmz.model.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {

    @NotBlank(message = "Este espacio no puede estar vacio")
    private String name;

    @NotBlank(message = "Este espacio no puede estar vacio")
    @Email(message = "El formato de correo es incorrecto")
    private String email;

    @NotBlank(message = "Este espacio no puede estar vacio")
    @Size(min = 8, max = 12)
    private String password;

    @NotBlank(message = "Este espacio no puede estar vacio")
    private String number;

    @NotNull(message = "El rol es obligatorio")
    private Role role;

}
