package com.booksphere.controller;

import com.booksphere.service.AuthorService;
import com.booksphere.service.BookService;
import com.booksphere.service.BorrowRecordService;
import com.booksphere.service.StudentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private static final Logger LOG = LoggerFactory.getLogger(HomeController.class);

    @Autowired
    private StudentService studentService;
    @Autowired
    private BookService bookService;
    @Autowired
    private BorrowRecordService borrowRecordService;
    @Autowired
    private AuthorService authorService;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        LOG.info("BookSphere :: Entering HomeController.dashboard()");

        model.addAttribute("totalStudents", studentService.countAll());
        model.addAttribute("totalBooks", bookService.countAll());
        model.addAttribute("activeBorrows", borrowRecordService.countActive());
        model.addAttribute("totalAuthors", authorService.count());
        model.addAttribute("recentBorrows", borrowRecordService.findRecent(5));
        model.addAttribute("activePage", "dashboard");

        return "home/dashboard";
    }
}
