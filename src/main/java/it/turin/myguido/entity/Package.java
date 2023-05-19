package it.turin.myguido.entity;

import java.util.Set;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import org.hibernate.annotations.NaturalId;

import it.turin.myguido.entity.audit.DateAudit;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "PACKAGE")
@Getter @Setter @AllArgsConstructor @NoArgsConstructor @EqualsAndHashCode(callSuper = false)
public class Package extends DateAudit{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "PACKAGE_ID")
	private Long packageId;
	
	@NaturalId
	@Column(name = "PACKAGE_TITLE", nullable = false, unique = true)
	private String packageTitle;
	
	@Column(name = "PACKAGE_DESCRIPTION", nullable = true)
	private String packageDescription = "";
	
	@Column(name = "IS_ACTIVE")
	private boolean isActive = false;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "CITY",nullable = false)
	private City city;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "PACKAGE_OWNER", nullable = false)
	private User packageOwner;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "PACKAGE_COST", nullable = false)
	private PackageCost packageCost;
	
	@ManyToMany(fetch = FetchType.EAGER)
	@JoinTable(name = "PACKAGE_TAGS",
	joinColumns = { @JoinColumn (name = "PACKAGE_ID", referencedColumnName = "PACKAGE_ID")},
	inverseJoinColumns = { @JoinColumn (name = "TAG_ID", referencedColumnName = "TAG_ID")})
	private Set<Tag> tags;
	
	@ManyToMany(fetch = FetchType.EAGER)
	@JoinTable(name = "PACKAGE_COORDINATES",
			joinColumns = { @JoinColumn (name = "PACKAGE_ID", referencedColumnName = "PACKAGE_ID")},
			inverseJoinColumns = { @JoinColumn (name = "COORDINATE_ID", referencedColumnName = "COORDINATE_ID")})
	Set<Coordinate> coordinates;
}
