# BookSphere Frontend Design

## Overview
The BookSphere frontend uses a **Template Layout Pattern** (Master Page Pattern) implemented with FreeMarker as the template engine. This design promotes code reuse, maintainability, and consistency across all views.

---

## Design Pattern: Template Layout Pattern

### What is it?
The Template Layout Pattern is a server-side template composition technique where:
- A **master template** defines the overall page structure (header, sidebar, footer)
- **Child templates** inherit from the master and inject their own content
- The template engine stitches them together into a complete HTML page

This is equivalent to:
- Apache Tiles layout composition
- Thymeleaf Layout Dialect
- ASP.NET Master Pages
- Django template inheritance

---

## How It Works in BookSphere

### 1. Master Template: `layout.ftlh`
Located at: `src/main/webapp/WEB-INF/views/common/layout.ftlh`

```freemarker
<#macro page title="BookSphere" activePage="">
    <!DOCTYPE html>
    <html lang="en">
    <head>
        <!-- Global CSS (Bootstrap, Icons) -->
    </head>
    <body>
        <!-- TOP NAVBAR -->
        <!-- sidebar with navigation -->
        <!-- MAIN CONTENT AREA -->
        <main>
            <#nested/>  <!-- Child template content injected here -->
        </main>
        <!-- FOOTER -->
        <!-- Global JavaScript -->
    </body>
    </html>
</#macro>
```

**Key Components:**
- `<#macro page>` - Defines a reusable template block
- `<#nested/>` - Placeholder where child content is inserted
- `activePage` - Dynamically highlights active navigation link
- Bootstrap 5 for styling
- Bootstrap Icons for UI elements

### 2. Child Templates (Form & List Views)

#### Example: `students/form.ftlh`
```freemarker
<#import "/common/layout.ftlh" as layout/>

<@layout.page title="${(student.id??)?then('Edit','Add')} Student" activePage="students">
    <!-- Page-specific HTML -->
    <h2>Add/Edit Student</h2>
    <form method="POST" action="${ctx}/students/save">
        <!-- Form fields, validation, etc. -->
    </form>
</@layout.page>
```

**Flow:**
1. Import the master layout as `layout`
2. Use `<@layout.page>` macro to wrap page content
3. Pass `title` and `activePage` parameters
4. FreeMarker replaces `<#nested/>` with content between tags
5. Complete HTML page is rendered

---

## Views Folder Structure

```
src/main/webapp/WEB-INF/views/
├── common/
│   └── layout.ftlh              ← Master template macro
├── students/
│   ├── form.ftlh                ← Create/Edit student form
│   └── list.ftlh                ← List all students
├── books/
│   ├── form.ftlh                ← Create/Edit book form
│   └── list.ftlh                ← List all books
├── authors/
│   ├── form.ftlh
│   └── list.ftlh
├── categories/
│   ├── form.ftlh
│   └── list.ftlh
├── borrows/
│   ├── form.ftlh
│   └── list.ftlh
├── auth/                        ← Authentication pages
├── home/                        ← Home/Dashboard pages
└── error/                       ← Error pages
```

### Naming Convention
- **form.ftlh** - Create/Edit form for an entity
- **list.ftlh** - List/Table view of all entities

---

## Master Template Features

### 1. Navigation & Sidebar
```freemarker
<span class="bs-nav-section nav-section">Students</span>
<ul class="nav flex-column">
    <li class="nav-item">
        <a class="nav-link ${(activePage=='students')?then('active','')}" 
           href="${ctx}/students">
            <i class="bi bi-people me-2"></i>All Students
        </a>
    </li>
</ul>
```
- Dynamic active link highlighting based on `activePage` parameter
- Bootstrap Icons for visual consistency

### 2. User Info & Logout
```freemarker
<#if loggedInUser??>
    <span class="text-light small">
        <i class="bi bi-person-circle me-1 text-primary"></i>${loggedInUser.fullName?html}
        <span class="badge bg-secondary ms-1">${loggedInUser.role?html}</span>
    </span>
    <a href="${ctx}/logout" class="btn btn-sm btn-outline-danger">
        <i class="bi bi-box-arrow-right me-1"></i>Logout
    </a>
</#if>
```

### 3. Flash Messages (Success/Error)
```freemarker
<#if successMessage??>
    <script>
        window.onload = function() {
            alert("${successMessage?js_string}");
        };
    </script>
</#if>
```
- Server sends flash messages via `RedirectAttributes`
- Displayed as browser alerts on page load

### 4. Global Styling
- **CSS Framework**: Bootstrap 5.3.3
- **Icons**: Bootstrap Icons 1.11.3
- **Color Scheme**: Dark sidebar (#1a1d20), light main content (#f8f9fa)
- **Layout**: Responsive 2-column layout (sidebar + main content)

### 5. Delete Confirmation
```javascript
function confirmDelete(form, name) {
    if (confirm('Delete "' + name + '"? This cannot be undone.')) 
        form.submit();
}
```

---

## Benefits of This Design Pattern

### ✅ DRY Principle
- HTML structure defined once in `layout.ftlh`
- No duplication of navbar, sidebar, footer across pages

### ✅ Consistency
- All pages share same header, navigation, styling
- User experience remains uniform

### ✅ Maintainability
- Update navbar → all pages reflect change automatically
- CSS/JS changes in one place affect entire site

### ✅ Scalability
- Adding new module/entity = create `form.ftlh` + `list.ftlh`
- No need to recreate layout code

### ✅ Separation of Concerns
- Master template handles structure
- Child templates focus on content
- Backend (Spring MVC) provides data

---

## Technology Stack

| Component | Technology | Version |
|-----------|-----------|---------|
| Template Engine | FreeMarker | 2.3.33 |
| CSS Framework | Bootstrap | 5.3.3 |
| Icon Library | Bootstrap Icons | 1.11.3 |
| Backend | Spring MVC | 6.2.7 |
| ORM | Hibernate | 6.6.4 |

---

## How Controllers Integrate

### Example: StudentController
```java
@GetMapping("/students/new")
public String newStudent(Model model) {
    model.addAttribute("student", new Student());
    model.addAttribute("departments", departmentList);
    return "students/form";  // → students/form.ftlh
}
```

The view name `"students/form"` maps to:
`src/main/webapp/WEB-INF/views/students/form.ftlh`

Spring automatically:
1. Loads `form.ftlh`
2. Resolves model attributes (student, departments)
3. Renders with FreeMarker
4. Returns complete HTML

---

## FreeMarker Directives Used

| Directive | Purpose |
|-----------|---------|
| `<#macro>` | Define reusable template block |
| `<#nested/>` | Insert child content into macro |
| `<#import>` | Import macros from another template |
| `<@name>` | Invoke a macro |
| `<#if>` | Conditional rendering |
| `<#list>` | Loop/iterate over collections |
| `${var}` | Output variable value |
| `${var?html}` | HTML escape a variable |
| `${var?js_string}` | JavaScript escape a variable |

---

## Best Practices Followed

1. ✅ **Template Inheritance** - Child templates inherit master layout
2. ✅ **DRY** - No duplicate HTML across pages
3. ✅ **Separation of Concerns** - Layout separate from content
4. ✅ **Security** - HTML/JS escaping for user data
5. ✅ **Accessibility** - Bootstrap ensures semantic HTML
6. ✅ **Responsiveness** - Bootstrap Grid System (col-md-2, col-md-10)
7. ✅ **Icon Font** - Bootstrap Icons reduce HTTP requests vs images

---

## Sample Page Flow

### User navigates to: `http://localhost:8080/students`

```
1. StudentController.listAll()
   └─ model.addAttribute("students", studentList)
   └─ return "students/list"

2. View Resolver locates: students/list.ftlh
   └─ Imports: layout.ftlh
   └─ Invokes: <@layout.page title="Students" activePage="students">
   
3. FreeMarker Engine:
   └─ Loads layout.ftlh macro
   └─ Inserts list.ftlh content at <#nested/>
   └─ Renders model data (${student.name}, etc.)
   
4. Output: Complete HTML page
   ├─ Navbar with user info
   ├─ Sidebar with active nav link (students)
   ├─ Main content area with student table
   └─ Footer
```

---

## Extending the Pattern

### Adding New Feature (e.g., Reports)

1. Create view directory:
   ```
   src/main/webapp/WEB-INF/views/reports/
   ```

2. Create templates:
   ```
   reports/form.ftlh      (Create/filter report)
   reports/list.ftlh      (View report results)
   ```

3. Import and use master layout:
   ```freemarker
   <#import "/common/layout.ftlh" as layout/>
   <@layout.page title="Reports" activePage="reports">
       <!-- Report content -->
   </@layout.page>
   ```

4. Add navigation in `layout.ftlh`:
   ```freemarker
   <span class="bs-nav-section nav-section mt-2">Reports</span>
   <ul class="nav flex-column">
       <li class="nav-item">
           <a class="nav-link" href="${ctx}/reports">
               <i class="bi bi-file-earmark-pdf me-2"></i>Reports
           </a>
       </li>
   </ul>
   ```

---

## Performance Considerations

- **Server-Side Rendering** - HTML generated on server, sent to browser
- **No Client-Side Re-rendering** - Content delivered complete
- **Minimal JavaScript** - Only Bootstrap interactivity
- **CDN Delivery** - Bootstrap/Icons loaded from CDN
- **Template Caching** - FreeMarker caches compiled templates

---

## Conclusion

BookSphere's Template Layout Pattern provides a clean, maintainable, and scalable approach to frontend development. By leveraging FreeMarker macros, the application achieves code reuse, consistency, and ease of maintenance while keeping the separation between layout infrastructure and page-specific content clear and intuitive.

