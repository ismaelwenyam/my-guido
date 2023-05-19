package it.turin.myguido.entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "MEDIA")
@Setter @Getter @AllArgsConstructor @NoArgsConstructor
public class Media {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "FILE_ID",nullable = true)
	private Long fileId;

	@Column(name = "FILE_EXTENTION", nullable = false)
	private String fileExtention;
	
	@Column(name = "FILE_NAME", nullable = false)
	private String fileName;
	
	@Column(name="CREATED_AT", 
			updatable=false, insertable=false, nullable=false,
			columnDefinition="TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
	private Date createdAt;
}
