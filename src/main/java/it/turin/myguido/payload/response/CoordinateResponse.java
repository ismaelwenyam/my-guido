package it.turin.myguido.payload.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor @NoArgsConstructor @Getter @Setter
public class CoordinateResponse {

	private Long coordinateId;
	
	private String latitude;
	
	private String longitude;
}
