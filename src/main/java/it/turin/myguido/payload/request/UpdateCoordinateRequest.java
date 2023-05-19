package it.turin.myguido.payload.request;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor @AllArgsConstructor @Getter
public class UpdateCoordinateRequest {
	
	private Long coordinateId;
	
	@NotNull
	private Boolean delete;
	
	@NotNull
	private Boolean update;
	
	@NotNull
	private Boolean newCoordinate;
	
	@NotNull @NotEmpty @NotBlank
	private String latitude;
	
	@NotNull @NotEmpty @NotBlank
	private String longitude;
}
