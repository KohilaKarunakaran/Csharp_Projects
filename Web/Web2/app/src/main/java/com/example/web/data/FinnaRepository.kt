package com.example.web.data

class FinnaRepository(
    private val api: FinnaApi = FinnaApi.create()
) {
    // Your task: books only
    suspend fun searchBooksByTerm(term: String): FinnaResponse =
        api.search(
            lookfor = if (term.isBlank()) "*" else term, // wildcard for "all"
            limit = 20,
            filters = listOf("~format:0/Book/")          // keep results to books
        )
}
