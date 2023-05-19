package it.turin.myguido.payload.request;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor @NoArgsConstructor @Data
public class CreatePackageRequest {

	@NotNull
	private Long cityId;
	
	@NotNull
	private BigDecimal packageCost;
	
	@NotNull @NotEmpty @NotBlank 
	@Size(min = 10,max = 50)
	private String packageTitle;
	
	@NotNull @NotEmpty @NotBlank 
	@Size(max = 255)
	private String packageDescription;
	
	@NotNull @NotEmpty
	List<Long> tags;
	
	@NotNull @NotEmpty
	Set<CoordinateRequest> coordinates;
	
}
