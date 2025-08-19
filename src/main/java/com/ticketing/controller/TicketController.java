package com.ticketing.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.HttpHeaders;

import java.util.stream.Collectors;
import com.ticketing.forms.FileInfo;
import com.ticketing.forms.Users;
import com.ticketing.model.Application;
import com.ticketing.model.Comments;
import com.ticketing.model.ImageModel;
import com.ticketing.model.Priority;
import com.ticketing.model.Stage;
import com.ticketing.model.Status;
import com.ticketing.model.Ticket;
import com.ticketing.model.User;
import com.ticketing.repository.ImageRepository;
import com.ticketing.repository.StatusRepository;
import com.ticketing.repository.TicketRepository;
import com.ticketing.repository.UserRepository;
import com.ticketing.service.UserService;
import org.springframework.web.servlet.mvc.method.annotation.MvcUriComponentsBuilder;

@Controller
@RequestMapping("/ticket")
public class TicketController {

	@Autowired
	UserService userService;

	@Autowired
	TicketRepository ticketRepository;

	@Autowired
	StatusRepository statusRepository;

	@Autowired
	ImageRepository imageRepository;

	@Autowired
	private UserRepository userRepository;

	// this allows the "logged in user" to have information populated into the
	// methods, i.e. id, etc. I'm not entirely
	// sure it's necessary, but I haven't researched how to change it or where to
	// move it so it isn't reused so often.
	@ModelAttribute("loggedInUser")
	public User populateUserDetails(Model model) {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		User loggedInUser = userService.findUserByEmail(auth.getName());
		model.addAttribute("isUser", userService.isUser(loggedInUser));
		model.addAttribute("isAdmin", userService.isAdmin(loggedInUser));
		model.addAttribute("isMis", userService.isMis(loggedInUser));
		return loggedInUser;
	}

	// Opens the main ticket page, showing a list of all tickets and tickets
	// assigned
	@RequestMapping
	public String ticketIndex(Model model, @ModelAttribute User loggedInUser) {
		List<User> allUsers = userRepository.findAll();
		model.addAttribute("allUsers", allUsers);
		List<Ticket> openTickets = ticketRepository.findAll();
		model.addAttribute("openTickets", openTickets);
		return "ticket/all-tickets";
	}

	@RequestMapping(value = "all")
	public String ticketListAll(Model model, @ModelAttribute("loggedInUser") User loggedInUser) {

		// find all users if logged in user is admin
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		User user = userService.findUserByEmail(auth.getName());
		List<Ticket> openTickets = new ArrayList<>();
		if (userService.isAdmin(loggedInUser)) {
			openTickets = ticketRepository.findAllTickets();
			Users users = new Users();
			List<Users> allUsers = users.getUsers(userRepository.findUsers());
			model.addAttribute("allUsers", allUsers);
		} else if (userService.isUser(loggedInUser) && userService.isMis(user)) {
			if (loggedInUser.getDepartment() != null && loggedInUser.getDepartment().getDepartmentName() != null
					&& loggedInUser.getDepartment().getDepartmentName().equalsIgnoreCase("MIS")) {
				openTickets = ticketRepository.findAllTickets();
			}
		} else if (loggedInUser.getDepartment() != null && loggedInUser.getDepartment().getDepartmentName() != null
				&& loggedInUser.getDepartment().getDepartmentName().equalsIgnoreCase("USER")) {
			openTickets = ticketRepository.findAllUserTickets(loggedInUser.getId());
		}

		Collections.reverse(openTickets); // openTickets.stream().
		model.addAttribute("openTickets", openTickets);
		model.addAttribute("ticketTypes", Application.values());
		return "ticket/all-tickets";
	}

	// To show closed Tickets for each user
	@RequestMapping(value = "close")
	public String closeTicketList(Model model, @ModelAttribute("loggedInUser") User loggedInUser) {
		List<Ticket> closedTickets = null;
		Users users = new Users();
		List<Users> allUsers = users.getUsers(userRepository.findUsers());

		if (userService.isAdmin(loggedInUser)) {
			closedTickets = ticketRepository.findAllClosedTickets();
		} else if (loggedInUser.getDepartment().getDepartmentName().equalsIgnoreCase("MIS")) {
			closedTickets = ticketRepository.findAllClosedTickets();
		} else if (loggedInUser.getDepartment().getDepartmentName().equalsIgnoreCase("USER")) {
			closedTickets = ticketRepository.findAllClosed(loggedInUser.getId());
		}
		model.addAttribute("allUsers", allUsers);
		model.addAttribute("closedTickets", closedTickets);

		return "ticket/close";
	}

	// To show open tickets for each user
	@RequestMapping(value = "your")
	public String getUserTickets(Model model, @ModelAttribute("loggedInUser") User loggedInUser) {
		List<Ticket> userTickets = ticketRepository.findAllTicketsForDepartment(loggedInUser.getId());
		model.addAttribute("userTickets", userTickets);
		return "ticket/your";
	}

	// updating ticket with user assigned details
	@PostMapping(value = "/assignTicket")
	public String updateTicketWithAssigned(Model model, @RequestParam Integer id, @RequestParam Integer ticketId,
			HttpServletRequest request, HttpServletResponse response) {
		Optional<Ticket> ticket = ticketRepository.findById(ticketId);
		ticket.get().setStage(Stage.ASSIGNED);
		ticketRepository.assignTicket(id, ticketId);
		List<Ticket> openTickets = ticketRepository.findAllTickets();
		model.addAttribute("openTickets", openTickets);
		return "ticket/all-tickets";
	}

	// shows form to create new tickets
	@GetMapping(value = "new")
	public String createNewTicket(Model model) {
		Ticket newTicket = new Ticket();
		model.addAttribute(newTicket);
		model.addAttribute("prioritys", Priority.values());
		model.addAttribute("ticketTypes", Application.values());
		return "ticket/new";
	}

	// sends ticket creation form, and forwards to the newly created page for the
	// individual ticket
	@PostMapping(value = "new")
	public String processTicketCreation(Model model, @RequestParam("files") MultipartFile[] files,
			@Valid Ticket newTicket, Errors errors) throws IOException {
		if (errors.hasErrors()) {
			return "ticket/new";
		}
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		User loggedInUser = userService.findUserByEmail(auth.getName());

		List<ImageModel> saveImages = uploadFiles(files, loggedInUser);
		Date currentDate = new Date();
		newTicket.setDateOpened(currentDate);
		newTicket.setCreatedBy(loggedInUser);
		newTicket.setImages(saveImages);
		ticketRepository.save(newTicket);

		return "redirect:/ticket/" + newTicket.getId();
	}

	private List<ImageModel> uploadFiles(MultipartFile[] files, User loggedInUser) throws IOException {
		List<String> fileNames = new ArrayList<String>();

		List<ImageModel> saveImages = new ArrayList<ImageModel>();
		for (MultipartFile file : files) {
			ImageModel imageModel = imageRepository.findByName(file.getOriginalFilename());
			if (imageModel != null) {
				// update new contents
				imageModel.setPic(file.getBytes());
			} else {
				imageModel = new ImageModel(file.getOriginalFilename(), file.getContentType(), file.getBytes());
			}
			fileNames.add(file.getOriginalFilename());
			imageModel.setCreatedBy(loggedInUser);
			saveImages.add(imageModel);
		}
		imageRepository.saveAll(saveImages);
		return saveImages;
	}

	// handles handles the viewing of an individual ticket
	@RequestMapping(value = "{id}")
	public String ticketIndexSingle(Model model, @PathVariable("id") int id) {
		Ticket activeTicket = ticketRepository.findById(id);
		List<Status> updates = activeTicket.getUpdates();
		Collections.reverse(updates);
		List<Comments> commentsList = activeTicket.getComments();
		Collections.reverse(commentsList);
		model.addAttribute("ticket", activeTicket);
		model.addAttribute("statuses", activeTicket.getUpdates());
		model.addAttribute("status", updates);
		model.addAttribute("stages", Stage.values());
		model.addAttribute("ticketTypes", Application.values());
		model.addAttribute("comments", commentsList);
		model.addAttribute("isClosedTicket", activeTicket.getStage().getName().equals("Closed") ? true : false);
		List<FileInfo> fileInfos = getFileList(activeTicket);
		model.addAttribute("files", fileInfos);
		return "ticket/ticket-detail";
	}

	private List<FileInfo> getFileList(Ticket activeTicket) {
		List<FileInfo> fileInfos = activeTicket.getImages().stream().map(fileModel -> {
			String filename = fileModel.getName();
			String url = MvcUriComponentsBuilder
					.fromMethodName(TicketController.class, "downloadFile", fileModel.getName()).build().toString();
			return new FileInfo(filename, url);
		}).collect(Collectors.toList());
		return fileInfos;
	}

	// processes adding of a new status
	@PostMapping(value = "{id}/add")
	public String addStatusUpdate(Model model, @PathVariable("id") int id, @Valid Status newStatus,
			@ModelAttribute("loggedInUser") User loggedInUser) {
		Ticket activeTicket = ticketRepository.findById(id);
		newStatus.setAuthor(loggedInUser.getEmail());
		activeTicket.addUpdate(newStatus);
		activeTicket.setLastUpdated(new Date());
		statusRepository.save(newStatus);
		return "redirect:/ticket/" + id;
	}

	// processes the updating of specific information tied to the initial ticket
	// when it was created, i.e. the
	// description or stage
	@PostMapping(value = "{id}/update")
	public String processTicketUpdate(Model model, @RequestParam("files") MultipartFile[] files,
			@PathVariable("id") int id, @Valid Ticket ticket, Errors errors) throws IOException {

		Ticket activeTicket = ticketRepository.findById(id);
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		User user = userService.findUserByEmail(auth.getName());
		List<Comments> commentsList = activeTicket.getComments();
		if (!StringUtils.isEmpty(ticket.getCommentMessage())) {
			Comments comments = new Comments();
			comments.setDescription(ticket.getCommentMessage());
			comments.setCreatedBy(user);
			commentsList.add(comments);
		}
		activeTicket.setDescription(ticket.getDescription());
		activeTicket.setStage(ticket.getStage());
		activeTicket.setComments(commentsList);
		activeTicket.setTicketType(ticket.getTicketType());

		List<ImageModel> images = activeTicket.getImages();
		if (!StringUtils.isEmpty(files)) {
			List<ImageModel> saveImages = uploadFiles(files, user);
			images.addAll(saveImages);
		}
		activeTicket.setImages(images);
		ticketRepository.save(activeTicket);

		return "redirect:/ticket/" + id;
	}

	// To show closed Tickets for each user
	@PostMapping(value = "{id}/closeTicket")
	public String closeTicketList(Model model, @PathVariable("id") int id, @Valid Ticket ticket, Errors errors) {
		Ticket activeTicket = ticketRepository.findById(id);
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		User loggedInUser = userService.findUserByEmail(auth.getName());
		activeTicket.setStage(Stage.CLOSED);
		activeTicket.setDateClosed(new Date());
		activeTicket.setAssignedTo(loggedInUser);
		ticketRepository.save(activeTicket);
		return "redirect:/ticket/" + id;
	}

	// enables the ability to reopen tickets when they have been closed
	@PostMapping(value = "{id}/reopen")
	public String processTicketReopen(Model model, @PathVariable("id") int id, @Valid Ticket ticket, Errors errors) {
		Ticket activeTicket = ticketRepository.findById(id);
		activeTicket.setStage(Stage.OPEN);
		activeTicket.setDateClosed(null);
		ticketRepository.save(activeTicket);
		return "redirect:/ticket/" + id;
	}

	@GetMapping(value = "all/project")
	public String findAllTicketsByProjectName(@RequestParam("search") String search, Model model,
			@ModelAttribute("loggedInUser") User loggedInUser) {
		List<Ticket> openTickets = null;
		Users users = new Users();
		List<Users> allUsers = users.getUsers(userRepository.findUsers());
		if (loggedInUser.getDepartment() != null && loggedInUser.getDepartment().getDepartmentName() != null
				&& loggedInUser.getDepartment().getDepartmentName().equalsIgnoreCase("USER")) {
			openTickets = ticketRepository.findTicketsByProjectName(loggedInUser.getId(), search);
		} else {
			openTickets = ticketRepository.findAllTicketsByProjectName(search);
		}
		Collections.reverse(openTickets); // openTickets.stream().
		model.addAttribute("openTickets", openTickets);
		model.addAttribute("allUsers", allUsers);
		model.addAttribute("ticketTypes", Application.values());
		model.addAttribute("projectName", search);
		return "ticket/all-tickets";
	}

	// To duplicate ticket with existing ticket info
	@PostMapping(value = "{id}/duplicateTicket")
	public String duplicateTicket(Model model, @PathVariable("id") int id) {

		Ticket activeTicket = ticketRepository.findById(id);
		Ticket newTicket = new Ticket();
		model.addAttribute(newTicket);
		newTicket.setTitle(activeTicket.getTitle());
		newTicket.setDescription(activeTicket.getDescription());
		newTicket.setPriority(activeTicket.getPriority());
		model.addAttribute("prioritys", Priority.values());
		model.addAttribute("ticketTypes", Application.values());
		newTicket.setTicketType(activeTicket.getTicketType());
		List<FileInfo> fileInfos = getFileList(activeTicket);
		model.addAttribute("files", fileInfos);
		List<Comments> commentsList = activeTicket.getComments();
		Collections.reverse(commentsList);
		model.addAttribute("comments", commentsList);
		model.addAttribute("ticket", newTicket);
		return "ticket/duplicate";
	}

	// To edit ticket with existing ticket info
	@RequestMapping(value = "{id}/editTicket")
	public String editTicket(Model model, @PathVariable("id") int id) {

		Ticket activeTicket = ticketRepository.findById(id);
		activeTicket.setTitle(activeTicket.getTitle());
		activeTicket.setDescription(activeTicket.getDescription());
		activeTicket.setPriority(activeTicket.getPriority());
		model.addAttribute("prioritys", Priority.values());
		model.addAttribute("ticketTypes", Application.values());
		activeTicket.setTicketType(activeTicket.getTicketType());
		List<FileInfo> fileInfos = getFileList(activeTicket);
		model.addAttribute("files", fileInfos);
		List<Comments> commentsList = activeTicket.getComments();
		Collections.reverse(commentsList);
		model.addAttribute("comments", commentsList);
		model.addAttribute("ticket", activeTicket);
		return "ticket/edit";
	}

	// To update ticket with existing ticket info
	@RequestMapping(value = "{id}/edit")
	public String updateTicket(Model model, @PathVariable("id") int id, @Valid Ticket ticket, Errors errors) {

		Ticket activeTicket = ticketRepository.findById(id);
		activeTicket.setTitle(ticket.getTitle());
		activeTicket.setDescription(ticket.getDescription());
		activeTicket.setPriority(ticket.getPriority());
		activeTicket.setTicketType(ticket.getTicketType());
		ticketRepository.save(activeTicket);
		Users users = new Users();
		List<Users> allUsers = users.getUsers(userRepository.findUsers());
		List<Ticket> openTickets = ticketRepository.findAllTickets();
		Collections.reverse(openTickets);
		model.addAttribute("openTickets", openTickets);
		model.addAttribute("allUsers", allUsers);
		return "ticket/all-tickets";
	}

	// To get upload fileList
	@GetMapping("{id}/files")
	public String getListFiles(Model model, @PathVariable("id") int id) {
		List<FileInfo> fileInfos = imageRepository.findAll().stream().map(fileModel -> {
			String filename = fileModel.getName();
			String url = MvcUriComponentsBuilder
					.fromMethodName(TicketController.class, "downloadFile", fileModel.getName()).build().toString();
			return new FileInfo(filename, url);
		}).collect(Collectors.toList());

		model.addAttribute("files", fileInfos);
		return "listfiles";
	}

	// To download files
	@GetMapping("/files/{filename}")
	public ResponseEntity<byte[]> downloadFile(@PathVariable String filename) {
		ImageModel file = imageRepository.findByName(filename);
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.getName() + "\"")
				.body(file.getPic());
	}

}
