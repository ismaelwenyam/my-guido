package it.turin.myguido.payload.request;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data @AllArgsConstructor 
public class SignUpRequest {

	@Email @Size(min = 6,max = 100) @NotEmpty @NotBlank @NotNull
	private String email;

	@NotBlank @NotEmpty @Size(min = 6,max = 20) @NotNull
	private String username;

	@NotNull @NotBlank @NotEmpty @Size(min = 5,max = 15) @NotNull
	private String password;

}