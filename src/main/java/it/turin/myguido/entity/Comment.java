package it.turin.myguido.entity;

import java.util.Date;
import java.util.HashSet;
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

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "COMMENT")
@EqualsAndHashCode(callSuper = false) @AllArgsConstructor @NoArgsConstructor @Setter @Getter
public class Comment {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "COMMENT_ID")
	private Long commentId;
	
	@Column(name = "COMMENT",nullable = false)
	private String comment;
	
	@Column(name = "IS_ACTIVE")
	private Boolean isActive = true;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "COMMENT_AUTHOR",nullable = false)
	private User commentAuthor;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "PACKAGE",nullable = false)
	private Package pack;
	
	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(name = "COMMENT_REFERS_TO",
		joinColumns = {@JoinColumn(name = "CHILD",referencedColumnName = "COMMENT_ID")},
		inverseJoinColumns = {@JoinColumn(name = "FATHER",referencedColumnName = "COMMENT_ID")}
			)
	private Set<Comment> commentRefersTo = new HashSet<>();

	@Column(name="CREATED_AT", 
			updatable=false, insertable=false, nullable=false,
			columnDefinition="TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
	private Date createdAt;
}
