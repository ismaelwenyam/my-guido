package it.turin.myguido.entity;

import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "PACKAGE_COST")
@EqualsAndHashCode @Getter @Setter
public class PackageCost {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long packageCostId;
	
	@Column(name = "PRICE", nullable = false,updatable = false)
	private BigDecimal price;
	
	@Column(name="START_DATE", nullable=false,columnDefinition="DATE", updatable = false)
	private Date startDate;
	
	@Column(name = "END_DATE",nullable = false,columnDefinition = "DATE", updatable = true)
	private Date endDate;
}
