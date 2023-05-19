package it.turin.myguido.payload.response;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter @NoArgsConstructor @AllArgsConstructor @Getter
public class PackageResponse {

	private Long packageId;
	
	private String packageTitle;
	
	private String packageDescription;
	
	private BigDecimal packageCost;
	
	private String cityName;
	
	private double rate;
	
	private long ratingCount;

}
