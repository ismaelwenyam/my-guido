package it.turin.myguido.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "COORDINATE")
@Data @NoArgsConstructor
public class Coordinate {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "COORDINATE_ID")
	private Long coordinateId;
	
	@Column(name = "LONGITUDE",nullable = false)
	private String longitude;
	
	@Column(name = "LATITUDE",nullable = false)
	private String latitude;
	
	@Column(name = "IS_VALID")
	private boolean isValid = true;
	
	/*
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "MEDIA", nullable = true)
	private Media media;*/
	

	public Coordinate(String latitude, String longitude) {
		super();
		this.latitude = latitude;
		this.longitude = longitude;
	}
	
}
