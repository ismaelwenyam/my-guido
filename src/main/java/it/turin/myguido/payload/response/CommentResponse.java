package it.turin.myguido.payload.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@AllArgsConstructor @NoArgsConstructor @Getter
public class CommentResponse {

	private Long commentId;
	
	private String comment;
	
	private Long commentAuthor;
	
	
}
