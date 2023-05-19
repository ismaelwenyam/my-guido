package it.turin.myguido.payload.request;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@AllArgsConstructor @NoArgsConstructor @Getter
public class CommentRequest {

	@NotNull @NotEmpty @NotBlank
	private String comment;
	
	@NotNull
	private Long refersTo;
	
	@NotNull
	private Long packageId;
}
