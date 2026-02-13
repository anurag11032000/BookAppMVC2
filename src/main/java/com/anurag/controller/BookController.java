package com.anurag.controller;

import java.io.IOException;
import java.io.InputStream;
import java.net.http.HttpResponse;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.servlet.autoconfigure.MultipartAutoConfiguration;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.anurag.entity.Book;
import com.anurag.entity.User;
import com.anurag.repo.BookRepo;
import com.anurag.repo.UserRepo;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;


@Controller
public class BookController {
	
	@Autowired
	private BookRepo bookRepo;
	@Autowired
	private UserRepo userRepo;
	
	
	
	@RequestMapping("/")
	public String home() {
		return "index";
	}
	
	
	
	@PostMapping("/SearchBook")
	public String searchBook(@RequestParam String name, Model m) {
		//List<Book> b = bookRepo.findAllByNameLike("%"+name+"%");
		List<Book> b = bookRepo.findAllByNameContains(name);
		if(!b.isEmpty()) {
			m.addAttribute("books", b);
			return "PrintBooks";
		}else {
			m.addAttribute("msg", "Book Not Found!");
			return "index";
		}
	}
	
	
	
	@PostMapping("/SearchBook2")
	public String searchBook2(@RequestParam String aname, Model m) {
		List<Book> b = bookRepo.findAllByAname(aname);
		if(!b.isEmpty()) {
			m.addAttribute("books", b);
			return "PrintBooks";
		}else {
			m.addAttribute("msg", "Book Not Found!");
			return "index";
		}
	}
	
	
	
	@PostMapping("/SearchBook3")
	public String searchBook3(@RequestParam int price,@RequestParam String aname, Model m) {
		List<Book> b = bookRepo.getMyBooks(price, "%"+aname+"%");
		if(!b.isEmpty()) {
			m.addAttribute("books", b);
			return "PrintBooks";
		}else {
			m.addAttribute("msg", "Book Not Found!");
			return "index";
		}
	}
	
	
	
	@GetMapping("/GetImage")
	public void getImage(@RequestParam String name, HttpServletResponse response) throws IOException {
		Book b = bookRepo.findById(name).orElse(null);
		byte[] image = null;
		if(b.getImage()!=null) {
			image = b.getImage();
		}else {
			InputStream is = this.getClass().getClassLoader().getResourceAsStream("static/book.png");
			image = is.readAllBytes();
		}
		
		response.getOutputStream().write(image);
	}
	
	@RequestMapping("/BookDetails")
	public String bookDetails(@RequestParam String name, Model m) {
		Book b = bookRepo.findById(name).orElse(null);
		m.addAttribute("book" , b);
		return "BookDetails";
	}
	
	@GetMapping("/GetPdf")
	public void getPdf(@RequestParam String name, HttpServletResponse response) throws IOException {
		Book b = bookRepo.findById(name).orElse(null);
		byte[] pdf = b.getContent();
		response.getOutputStream().write(pdf);
	}
	
	@PostMapping("/DownloadPdf")
	public void downloadPdf(@RequestParam String name, HttpServletResponse response) throws IOException {
		Book b = bookRepo.findById(name).orElse(null);
		byte[] pdf = b.getContent();
		response.setHeader("Content-Disposition","attachment; filename=" + name+".pdf" );
		response.getOutputStream().write(pdf);
	}
	
	@GetMapping("/login")
	public String login() {
		return "login";
	}
	
	@PostMapping("/Login")
	public String login(@ModelAttribute User u , Model m, HttpSession session) {
		User user = userRepo.findById(u.getId()).orElse(null);
		if(user == null || !user.getPassword().equals(u.getPassword())) {
			m.addAttribute("error" , "Invalid Credentials!");
			return "login";
		}else {
			session.setAttribute("userName" , user.getName());
			return "redirect:/UserHome";
		}
	}
	
	@GetMapping("/UserHome")
	public String UserHome(HttpSession session, Model m) {
		String userName = (String)session.getAttribute("userName");
		if(userName == null) {
			m.addAttribute("error" , "Please Login First!");
			return "login";
		}
		return "UserHome";
	}
	
	@GetMapping("/Logout")
	public String logout(HttpSession session, Model m) {
		String userName = (String)session.getAttribute("userName");
		if(userName == null) {
			m.addAttribute("error" , "Please Login First!");
		}
		session.invalidate();
		return "login";
	}
	
	
	@PostMapping("/AddBook")
	public String addBook(@ModelAttribute Book b ,@RequestPart MultipartFile ctn, @RequestPart MultipartFile cImage,  RedirectAttributes ra) throws IOException {
		Book book = bookRepo.findById(b.getName()).orElse(null);
		if(book == null) {
			byte[] c = ctn.getBytes();
			byte[] ci = cImage.getBytes();
			if(c.length == 0) {
				c = null;
			}
			if(ci.length == 0) {
				ci = null;
			}
			b.setImage(ci);
			b.setContent(c);
			bookRepo.save(b);
			 ra.addFlashAttribute("msg", "Book Added Successfully!");
		}else {
			 ra.addFlashAttribute("msg", "Book Already Exist!");
		}
		return "redirect:/UserHome";
	}
	
}
