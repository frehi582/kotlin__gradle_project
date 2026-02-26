package org.dbu.library.repository

import org.dbu.library.model.Book
import org.dbu.library.model.Patron

interface LibraryRepository {
    fun addBook(book: Book): Result<Unit>
    fun findBook(isbn: String): Book?
    fun updateBook(book: Book): Result<Unit>
    fun getAllBooks(): List<Book>
    
    fun addPatron(patron: Patron): Result<Unit>
    fun findPatron(id: String): Patron?
    fun updatePatron(patron: Patron): Result<Unit>
    fun getAllPatrons(): List<Patron>
}