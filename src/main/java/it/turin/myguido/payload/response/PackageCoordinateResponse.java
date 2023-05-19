package it.turin.myguido.payload.response;

import java.math.BigDecimal;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor @NoArgsConstructor @Setter @Getter
public class PackageCoordinateResponse {

	private Long packageId;
	
	private String packageTitle;
	
	private String packageDescription;
	
	private double rating;
	
	private long ratingCount;
	
	private BigDecimal packageCost;
	
	private String cityName;
	
	List<CoordinateResponse> coordinates;
	
	List<TagResponse> tags;
	
	List<CommentResponse> comments;
}
