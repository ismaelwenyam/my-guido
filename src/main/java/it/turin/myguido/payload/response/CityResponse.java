package it.turin.myguido.payload.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @AllArgsConstructor @NoArgsConstructor
public class CityResponse {

	private Long cityId;
	
	private String cityName;

	private String countryName;
	
	private String countryCode;
}
