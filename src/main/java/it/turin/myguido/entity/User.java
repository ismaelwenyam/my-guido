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
@Table(name = "USER")
@Getter @Setter @AllArgsConstructor @NoArgsConstructor @EqualsAndHashCode(callSuper = false)
public class User extends DateAudit{/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "USER_ID")
	private Long userId;
	
	@NaturalId
	@Column(name = "USER_EMAIL",nullable = false,unique = true, columnDefinition = "VARCHAR(100)")
	private String userEmail;
	
	@Column(name = "USERNAME",nullable = false,unique = true,columnDefinition = "VARCHAR(20)")
	private String userName;
	
	@Column(name = "PASSWORD",nullable = false,length = 100)
	private String password;
	
	@Column(name="IS_ENABLED", nullable=false, columnDefinition="TINYINT(1)")
	private Boolean enabled = true;
	
	@ManyToMany(fetch=FetchType.EAGER)
	@JoinTable(name="USER_AUTHORITIES",
		joinColumns = { @JoinColumn (name="USER_ID", referencedColumnName="USER_ID")},
		inverseJoinColumns = { @JoinColumn (name="AUTHORITY_ID", referencedColumnName="AUTHORITY_ID")})
	private Set<Authority> authorities;
	
	public User(String userEmail, String userName) {
		super();
		this.userEmail = userEmail;
		this.userName = userName;

	}

}
