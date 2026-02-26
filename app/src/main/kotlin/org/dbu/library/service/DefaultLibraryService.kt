package org.dbu.library.service

import org.dbu.library.model.Book
import org.dbu.library.repository.LibraryRepository

class DefaultLibraryService(
    private val repository: LibraryRepository
) : LibraryService {

    override fun addBook(book: Book): Boolean {
        val result = repository.addBook(book)
        return result.isSuccess
    }

    override fun borrowBook(patronId: String, isbn: String): BorrowResult {
        val patron = repository.findPatron(patronId)
            ?: return BorrowResult.PATRON_NOT_FOUND
        
        val book = repository.findBook(isbn)
            ?: return BorrowResult.BOOK_NOT_FOUND
        
        if (patron.borrowedBooks.size >= 3) {
            return BorrowResult.LIMIT_REACHED
        }
        
        if (!book.isAvailable) {
            return BorrowResult.NOT_AVAILABLE
        }
        
        // Create immutable copies with updated state
        val updatedBook = book.copy(isAvailable = false)
        val updatedBorrowedBooks = patron.borrowedBooks + isbn
        val updatedPatron = patron.copy(borrowedBooks = updatedBorrowedBooks)
        
        repository.updateBook(updatedBook)
        repository.updatePatron(updatedPatron)
        
        return BorrowResult.SUCCESS
    }

    override fun returnBook(patronId: String, isbn: String): Boolean {
        val patron = repository.findPatron(patronId)
            ?: return false
        
        val book = repository.findBook(isbn)
            ?: return false
        
        if (!patron.borrowedBooks.contains(isbn)) {
            return false
        }
        
        // Create immutable copies with updated state
        val updatedBook = book.copy(isAvailable = true)
        val updatedBorrowedBooks = patron.borrowedBooks - isbn
        val updatedPatron = patron.copy(borrowedBooks = updatedBorrowedBooks)
        
        repository.updateBook(updatedBook)
        repository.updatePatron(updatedPatron)
        
        return true
    }

    override fun search(query: String): List<Book> {
        val allBooks = repository.getAllBooks()
        val lowerQuery = query.lowercase()
        
        return allBooks.filter { 
            it.title.lowercase().contains(lowerQuery) || 
            it.author.lowercase().contains(lowerQuery)
        }
    }
}