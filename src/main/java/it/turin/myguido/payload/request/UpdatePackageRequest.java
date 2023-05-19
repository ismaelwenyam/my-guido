package it.turin.myguido.payload.request;

import java.math.BigDecimal;
import java.util.Set;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor @AllArgsConstructor @Getter
public class UpdatePackageRequest {

	@NotNull
	private Long packageId;
	
	//if packageTitle is the same, the front end will use the present packageTitle, otherwise update
	@NotNull @NotEmpty @NotBlank
	private String packageTitle;
	
	//if packageDescription is the same, the front end will use the present packageDescription, otherwise update
	@NotNull @NotEmpty @NotBlank
	private String packageDescription;

	//if package cost is the same, the front end will use the present cost, otherwise update
	@NotNull
	private BigDecimal packageCost;
	
	@NotNull
	private Boolean tagsChanged;
	
	@NotNull
	Set<UpdateTagRequest> tags;
	
	@NotNull
	private Boolean coordinatesChanged;
	
	//if coordinates are the same, the front end will use the present coordinates, otherwise update
	@NotEmpty
	Set<UpdateCoordinateRequest> coordinates;
	
}
