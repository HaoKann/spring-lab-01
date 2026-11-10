package kz.iitu.spring_lab_01.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class BookController {

    @GetMapping("/books")
    public String booksPage() {
        return "books/index"; // Открывает templates/books/index.html
    }
}
