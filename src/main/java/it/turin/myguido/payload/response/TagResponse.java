package it.turin.myguido.payload.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@AllArgsConstructor @NoArgsConstructor @Getter
public class TagResponse {

	private Long tagId;
	
	private String tagName;
}
