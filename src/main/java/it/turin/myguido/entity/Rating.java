package it.turin.myguido.entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.Table;

import org.hibernate.annotations.Check;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "RATING")
@AllArgsConstructor @NoArgsConstructor @EqualsAndHashCode(callSuper = false) @Getter @Setter
@Check(constraints = "RATE > 0 AND RATE < 6")
public class Rating {

		
	@EmbeddedId
	private RatingId ratingId;
	
	@Column(name = "RATE",nullable = false,columnDefinition = "TINYINT(1)")
	private int rate;
	
	@Column(name="CREATED_AT", 
			updatable=false, insertable=false, nullable=false,
			columnDefinition="TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
	private Date createdAt;
}
