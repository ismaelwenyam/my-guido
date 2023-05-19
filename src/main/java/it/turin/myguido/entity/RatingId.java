package it.turin.myguido.entity;

import java.io.Serializable;

import javax.persistence.Embeddable;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@AllArgsConstructor @NoArgsConstructor @EqualsAndHashCode(callSuper = false) @Getter @Setter
public class RatingId implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "RATER",nullable = false)
	private User rater;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "PACKAGE",nullable = false)
	private Package pack;
}
