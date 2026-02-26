package org.dbu.library.repository

import org.dbu.library.model.Book
import org.dbu.library.model.Patron
import java.util.concurrent.ConcurrentHashMap

class InMemoryLibraryRepository : LibraryRepository {
    private val books = ConcurrentHashMap<String, Book>()
    private val patrons = ConcurrentHashMap<String, Patron>()

    override fun addBook(book: Book): Result<Unit> {
        return if (books.containsKey(book.isbn)) {
            Result.failure(IllegalArgumentException("Book with ISBN ${book.isbn} already exists"))
        } else {
            books[book.isbn] = book
            Result.success(Unit)
        }
    }

    override fun findBook(isbn: String): Book? = books[isbn]

    override fun updateBook(book: Book): Result<Unit> {
        return if (books.containsKey(book.isbn)) {
            books[book.isbn] = book
            Result.success(Unit)
        } else {
            Result.failure(IllegalArgumentException("Book with ISBN ${book.isbn} not found"))
        }
    }

    override fun getAllBooks(): List<Book> = books.values.toList()

    override fun addPatron(patron: Patron): Result<Unit> {
        return if (patrons.containsKey(patron.id)) {
            Result.failure(IllegalArgumentException("Patron with ID ${patron.id} already exists"))
        } else {
            patrons[patron.id] = patron
            Result.success(Unit)
        }
    }

    override fun findPatron(id: String): Patron? = patrons[id]

    override fun updatePatron(patron: Patron): Result<Unit> {
        return if (patrons.containsKey(patron.id)) {
            patrons[patron.id] = patron
            Result.success(Unit)
        } else {
            Result.failure(IllegalArgumentException("Patron with ID ${patron.id} not found"))
        }
    }

    override fun getAllPatrons(): List<Patron> = patrons.values.toList()
}