package org.dbu.library.ui

import org.dbu.library.model.Book
import org.dbu.library.model.Patron
import org.dbu.library.repository.LibraryRepository
import org.dbu.library.service.BorrowResult
import org.dbu.library.service.LibraryService
import org.dbu.library.util.display

fun handleMenuAction(
    choice: String,
    service: LibraryService,
    repository: LibraryRepository
): Boolean {

    return when (choice) {

        "1" -> {
            addBook(service)
            true
        }

        "2" -> {
            registerPatron(repository)
            true
        }

        "3" -> {
            borrowBook(service)
            true
        }

        "4" -> {
            returnBook(service)
            true
        }

        "5" -> {
            search(service)
            true
        }

        "6" -> {
            listAllBooks(repository)
            true
        }

        "7" -> {
            viewPatrons(repository)
            true
        }

        "0" -> false

        else -> {
            println("Invalid option")
            true
        }
    }
}

fun addBook(service: LibraryService) {
    println("\n--- Add Book ---")
    
    print("Enter ISBN: ")
    val isbn = readln().trim()
    
    print("Enter Title: ")
    val title = readln().trim()
    
    print("Enter Author: ")
    val author = readln().trim()
    
    print("Enter Year: ")
    val yearInput = readln().trim()
    
    if (isbn.isBlank() || title.isBlank() || author.isBlank()) {
        println("❌ Error: ISBN, title, and author cannot be empty")
        return
    }
    
    val year = yearInput.toIntOrNull()
    if (year == null || year <= 0) {
        println("❌ Error: Year must be a positive number")
        return
    }
    
    val book = Book(isbn, title, author, year)
    val success = service.addBook(book)
    
    if (success) {
        println("✅ Book added successfully!")
    } else {
        println("❌ Error: Book with ISBN $isbn already exists")
    }
}

fun registerPatron(repository: LibraryRepository) {
    println("\n--- Register Patron ---")
    
    print("Enter Patron ID: ")
    val id = readln().trim()
    
    print("Enter Name: ")
    val name = readln().trim()
    
    if (id.isBlank() || name.isBlank()) {
        println("❌ Error: ID and name cannot be empty")
        return
    }
    
    val patron = Patron(id, name)
    val result = repository.addPatron(patron)
    
    if (result.isSuccess) {
        println("✅ Patron registered successfully!")
    } else {
        println("❌ Error: Patron with ID $id already exists")
    }
}

fun borrowBook(service: LibraryService) {
    println("\n--- Borrow Book ---")
    
    print("Enter Patron ID: ")
    val patronId = readln().trim()
    
    print("Enter Book ISBN: ")
    val isbn = readln().trim()
    
    if (patronId.isBlank() || isbn.isBlank()) {
        println("❌ Error: Patron ID and ISBN cannot be empty")
        return
    }
    
    val result = service.borrowBook(patronId, isbn)
    
    when (result) {
        BorrowResult.SUCCESS -> println("✅ Book borrowed successfully!")
        BorrowResult.BOOK_NOT_FOUND -> println("❌ Error: Book with ISBN $isbn not found")
        BorrowResult.PATRON_NOT_FOUND -> println("❌ Error: Patron with ID $patronId not found")
        BorrowResult.NOT_AVAILABLE -> println("❌ Error: Book is currently not available")
        BorrowResult.LIMIT_REACHED -> println("❌ Error: Patron has reached the borrowing limit of 3 books")
    }
}

fun returnBook(service: LibraryService) {
    println("\n--- Return Book ---")
    
    print("Enter Patron ID: ")
    val patronId = readln().trim()
    
    print("Enter Book ISBN: ")
    val isbn = readln().trim()
    
    if (patronId.isBlank() || isbn.isBlank()) {
        println("❌ Error: Patron ID and ISBN cannot be empty")
        return
    }
    
    val success = service.returnBook(patronId, isbn)
    
    if (success) {
        println("✅ Book returned successfully!")
    } else {
        println("❌ Error: Unable to return book. Please check Patron ID and ISBN")
    }
}

fun search(service: LibraryService) {
    println("\n--- Search Books ---")
    
    print("Enter search query (title or author): ")
    val query = readln().trim()
    
    if (query.isBlank()) {
        println("❌ Error: Search query cannot be empty")
        return
    }
    
    val results = service.search(query)
    
    if (results.isEmpty()) {
        println("No books found matching '$query'")
    } else {
        println("\nSearch Results (${results.size} found):")
        results.forEach { book ->
            val status = if (book.isAvailable) "Available" else "Borrowed"
            println("  [${book.isbn}] ${book.display()} - $status")
        }
    }
}

fun listAllBooks(repository: LibraryRepository) {
    println("\n--- All Books ---")
    
    val books = repository.getAllBooks()
    
    if (books.isEmpty()) {
        println("No books in the library")
    } else {
        println("\nTotal Books: ${books.size}")
        books.forEach { book ->
            val status = if (book.isAvailable) "✓ Available" else "✗ Borrowed"
            println("  [${book.isbn}] ${book.display()} - $status")
        }
    }
}

fun viewPatrons(repository: LibraryRepository) {
    println("\n--- All Patrons ---")
    
    val patrons = repository.getAllPatrons()
    
    if (patrons.isEmpty()) {
        println("No patrons registered")
    } else {
        println("\nTotal Patrons: ${patrons.size}")
        patrons.forEach { patron ->
            println("  [${patron.id}] ${patron.name}")
            if (patron.borrowedBooks.isEmpty()) {
                println("    No borrowed books")
            } else {
                println("    Borrowed books (${patron.borrowedBooks.size}/3):")
                patron.borrowedBooks.forEach { isbn ->
                    val book = repository.findBook(isbn)
                    if (book != null) {
                        println("      - [${book.isbn}] ${book.display()}")
                    } else {
                        println("      - [$isbn] (Book not found)")
                    }
                }
            }
        }
    }
}