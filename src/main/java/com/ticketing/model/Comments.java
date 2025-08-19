package com.ticketing.model;


import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "ticket_comments")
public class Comments implements Comparable<Comments>{
    @Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Column(name="comments_id")
	private int id;
	
    private String description;
	
    @UpdateTimestamp
    @Column(name ="comment_date")
	private LocalDateTime date;
	
    
    @ManyToOne(fetch = FetchType.LAZY, targetEntity = User.class)
   	@JoinColumn(name = "created_by_id", referencedColumnName = "id")
	private User createdBy;
    
	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}


	public User getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(User createdBy) {
		this.createdBy = createdBy;
	}

	@Override
	public int compareTo(Comments comments) {
		 if (getDate() == null || comments.getDate() == null){
	            return 0;
	        }
		 return getDate().compareTo(comments.getDate());
	}

	public LocalDateTime getDate() {
		return date;
	}

	public void setDate(LocalDateTime date) {
		this.date = date;
	}

	

}
