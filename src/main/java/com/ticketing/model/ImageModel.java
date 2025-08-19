package com.ticketing.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

@Entity
@Table(name = "ticket_image_model")
public class ImageModel {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Column(name = "image_model_id")
	private Long id;

	@Column(name = "name")
	private String name;

	@Column(name = "mimetype")
	private String mimetype;
	
	@ManyToOne(fetch = FetchType.LAZY, targetEntity = User.class)
   	@JoinColumn(name = "created_by_id", referencedColumnName = "id")
	private User createdBy;

	@Lob
	@Column(name = "pic")
	private byte[] pic;

	public ImageModel() {
	}

	public ImageModel(String name, String mimetype, byte[] pic) {
		this.name = name;
		this.mimetype = mimetype;
		this.pic = pic;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getMimetype() {
		return mimetype;
	}

	public void setMimetype(String mimetype) {
		this.mimetype = mimetype;
	}

	public byte[] getPic() {
		return pic;
	}

	public void setPic(byte[] pic) {
		this.pic = pic;
	}

	public User getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(User createdBy) {
		this.createdBy = createdBy;
	}

}
