package it.turin.myguido.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import it.turin.myguido.entity.audit.DateAudit;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "TAG")
@AllArgsConstructor @NoArgsConstructor @EqualsAndHashCode(callSuper = false) @Getter @Setter
public class Tag extends DateAudit{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "TAG_ID")
	private Long tagId;
	
	@Column(name = "TAG_NAME",nullable = false,updatable = true)
	private String tagName;
	
	@Column(name = "IS_ACTIVE")
	private Boolean isActive = true;
	
	
}
