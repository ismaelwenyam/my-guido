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

import it.turin.myguido.entity.audit.DateAudit;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "BOOKMARK")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Bookmark extends DateAudit{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "BOOKMARK_ID")
	private Long bookmarkId;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "PACK", nullable = false)
	private Package pack;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "USER", nullable = false)
	private User user;
	
	@Column(name = "IS_ACTIVE", nullable = false)
	private boolean isActive = true;
}
