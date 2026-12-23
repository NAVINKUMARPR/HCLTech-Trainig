package com.hcl.books.controller;

import com.hcl.books.dto.ApiProblemResponse;
import com.hcl.books.dto.BookResponse;
import com.hcl.books.dto.CreateBookRequest;
import com.hcl.books.dto.PatchBookRequest;
import com.hcl.books.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/books")
@Tag(name = "Books", description = "CRUD and search endpoints for managing library books")
public class BookController {

    private static final String VALIDATION_ERROR_EXAMPLE = """
            {
              "type": "urn:problem-type:validation-error",
              "title": "Validation Error",
              "status": 400,
              "detail": "Request validation failed",
              "instance": "http://127.0.0.1:8080/api/books",
              "timestamp": "2026-12-23T03:20:00Z",
              "errors": [
                {
                  "field": "isbn",
                  "rejectedValue": "123-INVALID",
                  "message": "must be a valid ISBN-10 or ISBN-13"
                }
              ]
            }
            """;

    private static final String NOT_FOUND_EXAMPLE = """
            {
              "type": "urn:problem-type:book-not-found",
              "title": "Book Not Found",
              "status": 404,
              "detail": "Book not found with id: 999",
              "instance": "http://127.0.0.1:8080/api/books/999",
              "timestamp": "2026-12-23T03:20:00Z"
            }
            """;

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    @Operation(
            summary = "List or search books",
            description = "Returns all books or filters by optional title, author, and availability query parameters.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Matching books returned"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid query parameter type",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ApiProblemResponse.class),
                            examples = @ExampleObject(name = "ValidationError", value = VALIDATION_ERROR_EXAMPLE)))
    })
    public List<BookResponse> getBooks(
            @Parameter(description = "Case-insensitive title substring", example = "spring")
            @RequestParam(required = false) String title,
            @Parameter(description = "Case-insensitive author substring", example = "Nair")
            @RequestParam(required = false) String author,
            @Parameter(description = "Filter by availability", example = "true")
            @RequestParam(required = false) Boolean available) {
        return bookService.search(title, author, available);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a book by ID", description = "Fetches a single book resource by its unique ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book found"),
            @ApiResponse(
                    responseCode = "404",
                    description = "Book not found",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ApiProblemResponse.class),
                            examples = @ExampleObject(name = "BookNotFound", value = NOT_FOUND_EXAMPLE)))
    })
    public ResponseEntity<BookResponse> getBookById(
            @Parameter(description = "Book ID", example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(bookService.findById(id));
    }

    @PostMapping
    @Operation(
            summary = "Create a new book",
            description = "Validates the request DTO (including @ValidIsbn) and creates a new book with a Location header.")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Book created",
                    headers = @Header(
                            name = "Location",
                            description = "URI of the created book",
                            schema = @Schema(type = "string", example = "http://127.0.0.1:8080/api/books/4"))),
            @ApiResponse(
                    responseCode = "400",
                    description = "Validation error",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ApiProblemResponse.class),
                            examples = @ExampleObject(name = "ValidationError", value = VALIDATION_ERROR_EXAMPLE)))
    })
    public ResponseEntity<BookResponse> createBook(@Valid @RequestBody CreateBookRequest request) {
        BookResponse created = bookService.create(request);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Replace an existing book", description = "Validates and replaces all fields of an existing book.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book updated"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Validation error",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ApiProblemResponse.class),
                            examples = @ExampleObject(name = "ValidationError", value = VALIDATION_ERROR_EXAMPLE))),
            @ApiResponse(
                    responseCode = "404",
                    description = "Book not found",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ApiProblemResponse.class),
                            examples = @ExampleObject(name = "BookNotFound", value = NOT_FOUND_EXAMPLE)))
    })
    public ResponseEntity<BookResponse> updateBook(
            @Parameter(description = "Book ID", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody CreateBookRequest request) {
        return ResponseEntity.ok(bookService.update(id, request));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Partially update a book", description = "Updates only non-null fields provided in the payload.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book patched"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Validation error",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ApiProblemResponse.class),
                            examples = @ExampleObject(name = "ValidationError", value = VALIDATION_ERROR_EXAMPLE))),
            @ApiResponse(
                    responseCode = "404",
                    description = "Book not found",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ApiProblemResponse.class),
                            examples = @ExampleObject(name = "BookNotFound", value = NOT_FOUND_EXAMPLE)))
    })
    public ResponseEntity<BookResponse> patchBook(
            @Parameter(description = "Book ID", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody PatchBookRequest request) {
        return ResponseEntity.ok(bookService.patch(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a book", description = "Removes a book by ID and returns 204 No Content.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Book deleted"),
            @ApiResponse(
                    responseCode = "404",
                    description = "Book not found",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ApiProblemResponse.class),
                            examples = @ExampleObject(name = "BookNotFound", value = NOT_FOUND_EXAMPLE)))
    })
    public ResponseEntity<Void> deleteBook(
            @Parameter(description = "Book ID", example = "1")
            @PathVariable Long id) {
        bookService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
