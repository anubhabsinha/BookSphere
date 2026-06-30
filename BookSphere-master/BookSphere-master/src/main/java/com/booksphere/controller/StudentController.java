package com.booksphere.controller;

import com.booksphere.model.Student;
import com.booksphere.service.StudentService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/students")
public class StudentController {

    private static final Logger LOG = LoggerFactory.getLogger(StudentController.class);

    private static final List<String> DEPARTMENTS = List.of(
            "Computer Science", "Engineering", "Business Administration",
            "Mathematics", "Physics", "Chemistry", "Biology",
            "Literature", "History", "Psychology", "Economics"
    );

    @Autowired private StudentService studentService;

    /** LIST with search + pagination */
    @GetMapping
    public String list(@RequestParam(name = "keyword", defaultValue = "") String keyword,
                       @RequestParam(name = "page",    defaultValue = "1") int page,
                       @RequestParam(name = "pageSize",defaultValue = "10") int pageSize,
                       Model model) {

        LOG.info("BookSphere :: StudentController.list(keyword='{}', page={})", keyword, page);
        long total = studentService.count(keyword);
        int totalPages = (int) Math.ceil((double) total / pageSize);

        model.addAttribute("students",    studentService.findAll(keyword, page, pageSize));
        model.addAttribute("keyword",     keyword);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages",  totalPages);
        model.addAttribute("pageSize",    pageSize);
        model.addAttribute("totalCount",  total);
        model.addAttribute("activePage",  "students");
        return "students/list";
    }

    /** SHOW FORM — new student */
    @GetMapping("/new")
    public String showNewForm(Model model) {
        model.addAttribute("student",     new Student());
        model.addAttribute("departments", DEPARTMENTS);
        model.addAttribute("activePage",  "student-add");
        return "students/form";
    }

    /** SHOW FORM — edit existing student */
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("student",     studentService.findById(id));
        model.addAttribute("departments", DEPARTMENTS);
        model.addAttribute("activePage",  "students");
        return "students/form";
    }

    /** SAVE — create or update (PRG pattern: redirect after POST) */
    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("student") Student student,
                       BindingResult bindingResult,
                       Model model,
                       RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("departments", DEPARTMENTS);
            model.addAttribute("activePage",  "students");
            return "students/form";  // re-render form with inline errors
        }

        // Special check for new student: ensure email is unique
        if (student.getId() == null) {
            Student existingStudent = studentService.findByEmail(student.getEmail());
            if (existingStudent != null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Email already exists");
                return "redirect:/students/new";
            }
        }

        studentService.save(student);
        redirectAttributes.addFlashAttribute("successMessage",
                "Student '" + student.getFullName() + "' saved successfully.");
        return "redirect:/students";
    }

    /** DELETE — confirm via JS dialog before calling this endpoint */
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        LOG.info("BookSphere :: delete student {}", id);
        Student student = studentService.findById(id);
        String name = student != null ? student.getFullName() : String.valueOf(id);
        studentService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Student '" + name + "' deleted.");
        return "redirect:/students";
    }
}
