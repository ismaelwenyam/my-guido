package it.turin.myguido.payload.request;

import java.util.Set;

import javax.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@AllArgsConstructor @NoArgsConstructor @Getter
public class PackageRequest {

	@NotNull
	private Long cityId;
	
	@NotNull
	private Set<Long> tags;
}
