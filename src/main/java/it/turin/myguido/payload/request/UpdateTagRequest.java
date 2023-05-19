package it.turin.myguido.payload.request;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor @AllArgsConstructor @Getter
public class UpdateTagRequest {

	@NotNull
	private Long tagId;
	
	@NotBlank @NotBlank @NotEmpty
	private String tagName;
}
