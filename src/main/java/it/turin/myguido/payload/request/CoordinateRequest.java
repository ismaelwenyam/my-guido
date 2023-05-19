package it.turin.myguido.payload.request;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import org.springframework.web.multipart.MultipartFile;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor @NoArgsConstructor @Data
public class CoordinateRequest {

	@NotNull @NotEmpty @NotBlank 
	private String latitude;
	
	@NotNull @NotEmpty @NotBlank 
	private String longitude;
	
}
