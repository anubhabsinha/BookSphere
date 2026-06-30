package com.booksphere.controller;

import com.booksphere.service.BookService;
import com.booksphere.service.BorrowRecordService;
import com.booksphere.service.StudentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/borrows")
public class BorrowController {

    private static final Logger LOG = LoggerFactory.getLogger(BorrowController.class);

    @Autowired private BorrowRecordService borrowRecordService;
    @Autowired private StudentService      studentService;
    @Autowired private BookService         bookService;

    @GetMapping
    public String list(@RequestParam(name = "page",    defaultValue = "1") int page,
                       @RequestParam(name = "pageSize",defaultValue = "15") int pageSize,
                       Model model) {

        long total = borrowRecordService.countActive();
        model.addAttribute("records",     borrowRecordService.findAll(page, pageSize));
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages",  (int) Math.ceil((double) total / pageSize));
        model.addAttribute("activePage",  "borrows");
        return "borrows/list";
    }

    /** Show the borrow form — optionally pre-select a book via query param */
    @GetMapping("/new")
    public String showBorrowForm(@RequestParam(name = "bookId", required = false) Long bookId, Model model) {
        model.addAttribute("students",   studentService.findAll("", 1, 500));
        model.addAttribute("books",      bookService.findAll("", 1, 500));
        model.addAttribute("bookId",     bookId);
        model.addAttribute("activePage", "borrows");
        return "borrows/form";
    }

    @PostMapping("/borrow")
    public String borrow(@RequestParam(name = "studentId") Long studentId,
                         @RequestParam(name = "bookId")    Long bookId,
                         RedirectAttributes redirectAttributes) {
        LOG.info("BookSphere :: borrow(student={}, book={})", studentId, bookId);
        borrowRecordService.borrow(studentId, bookId);
        redirectAttributes.addFlashAttribute("successMessage", "Book borrowed successfully!");
        return "redirect:/borrows";
    }

    @PostMapping("/return/{id}")
    public String returnBook(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        LOG.info("BookSphere :: returnBook(record={})", id);
        borrowRecordService.returnBook(id);
        redirectAttributes.addFlashAttribute("successMessage", "Book returned successfully!");
        return "redirect:/borrows";
    }
}
