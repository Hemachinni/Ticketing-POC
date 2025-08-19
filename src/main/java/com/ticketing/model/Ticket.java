package com.ticketing.model;

import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;

import javax.persistence.*;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "ticket_ticket")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name ="ticket_id")
    private int id;

    @NotNull(message = "Title cannot be null.")
    @NotEmpty(message = "Title cannot be null.")
    @Size(min=1, max=1000, message = "Title too long (max 1000 characters)")
    private String title;

    @NotNull(message = "Description cannot be null.")
    @NotEmpty(message = "Description cannot be null.")
    @Size(min=1, max=1000, message = "Description too long (max 1000 characters)")
    @Column(name ="description_name")
    private String description;    
    
    private String commentMessage;

    @CreatedDate
    @Temporal(TemporalType.TIMESTAMP)
    private Date dateOpened;

    private Date dateClosed;

    @UpdateTimestamp
    @Temporal(TemporalType.TIMESTAMP)
    private Date lastUpdated;

    @ManyToMany(cascade=CascadeType.ALL)
    @JoinTable(name="ticket_ticket_status", joinColumns=@JoinColumn(name="ticket_id"), inverseJoinColumns=@JoinColumn(name="status_id"))
    private List<Status> updates;

    @ManyToOne(fetch = FetchType.LAZY, targetEntity = User.class)
   	@JoinColumn(name = "created_by_id", referencedColumnName = "id")
    private User createdBy;

    @ManyToOne(fetch = FetchType.LAZY, targetEntity = User.class)
	@JoinColumn(name = "assigned_to_id", referencedColumnName = "id")
    private User assignedTo;
    
    @ManyToMany(cascade=CascadeType.ALL)
    @JoinTable(name="ticket_image_ids", joinColumns=@JoinColumn(name="ticket_id"), inverseJoinColumns=@JoinColumn(name="image_model_id"))
    private List<ImageModel> images;

    private Stage stage;
    
    @Column(name ="priority_name")
    private String priority;
    
    private String ticketType;
    
    @ManyToMany(cascade=CascadeType.ALL)
    @JoinTable(name="ticket_ticket_comments", joinColumns=@JoinColumn(name="ticket_id"), inverseJoinColumns=@JoinColumn(name="comments_id"))
    private List<Comments> comments;

    public Ticket() {
        this.stage = Stage.OPEN;
    }

    public Ticket(String title, String description, User createdBy) {
        this.title = title;
        this.description = description;
        this.createdBy = createdBy;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Date getDateOpened() {
        return dateOpened;
    }

    public void setDateOpened(Date dateOpened) {
        this.dateOpened = dateOpened;
    }

    public Date getDateClosed() {
        return dateClosed;
    }

    public void setDateClosed(Date dateClosed) {
        this.dateClosed = dateClosed;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }

    public User getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(User assignedTo) {
        this.assignedTo = assignedTo;
    }

    public List<Status> getUpdates() {
        return updates;
    }

    public void setUpdates(List<Status> updates) {
        this.updates = updates;
    }

    public void addUpdate(Status update){
        updates.add(update);
    }

    public Date getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(Date lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

	public List<Comments> getComments() {
		return comments;
	}

	public void setComments(List<Comments> comments) {
		this.comments = comments;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getCommentMessage() {
		return commentMessage;
	}

	public void setCommentMessage(String commentMessage) {
		this.commentMessage = commentMessage;
	}

	public String getPriority() {
		return priority;
	}

	public void setPriority(String priority) {
		this.priority = priority;
	}

	public String getTicketType() {
		return ticketType;
	}

	public void setTicketType(String ticketType) {
		this.ticketType = ticketType;
	}

	public List<ImageModel> getImages() {
		return images;
	}

	public void setImages(List<ImageModel> images) {
		this.images = images;
	}

}
