package com.ticketing.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ticketing.model.Ticket;

@Repository
@Transactional
public interface TicketRepository extends JpaRepository<Ticket, Integer> {
    Ticket findById(int id);

    List<Ticket> findByAssignedToId(int id);
    
    @Query(value = "SELECT * FROM ticket_ticket WHERE stage = 5", nativeQuery = true) 
    List<Ticket> findAllClosedTickets();
    
    @Query(value = "SELECT * FROM ticket_ticket WHERE stage != 5", nativeQuery = true) 
    List<Ticket> findAllTickets();
    
    @Modifying
    @Query("update Ticket set assignedTo.id = :userId where id = :ticketId")
    void assignTicket( int userId, int ticketId);
    
    
    @Query(value = "SELECT * FROM ticket_ticket WHERE (created_by_id = :id or assigned_to_id = :id) and stage != 5", nativeQuery = true) 
    List<Ticket> findAllUserTickets(int id);
    
    @Query(value = "SELECT * FROM ticket_ticket WHERE assigned_to_id = :userId and stage != 5", nativeQuery = true) 
    List<Ticket> findAllTicketsForDepartment(int userId);
    
    @Query(value = "SELECT * FROM ticket_ticket  WHERE stage = 5 AND assigned_to_id = :userId", nativeQuery = true) 
    List<Ticket> findAllClosed(int userId);
    
    @Query(value = "SELECT * FROM ticket_ticket  WHERE stage != 5 AND ticket_type = :project", nativeQuery = true) 
    List<Ticket> findAllTicketsByProjectName(String project);
    
    
    @Query(value = "SELECT * FROM ticket_ticket WHERE (created_by_id = :id or assigned_to_id = :id) and stage != 5 AND ticket_type = :project", nativeQuery = true) 
    List<Ticket> findTicketsByProjectName(int id,String project);
    
}
