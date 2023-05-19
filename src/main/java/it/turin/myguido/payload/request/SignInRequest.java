package it.turin.myguido.payload.request;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data @AllArgsConstructor
public class SignInRequest {

	@NotBlank @NotEmpty @NotNull
	private String usernameOrEmail;
	
	@NotBlank @NotEmpty @NotNull
	private String password;
}
