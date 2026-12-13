package com.example.finalproject.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalproject.data.Category
import com.example.finalproject.data.FinanceDatabase
import com.example.finalproject.data.Transaction
import com.example.finalproject.data.TransactionType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class FinanceViewModel(application: Application) : AndroidViewModel(application) {

    private val database = FinanceDatabase.getDatabase(application)
    private val transactionDao = database.transactionDao()
    private val categoryDao = database.categoryDao()

    val categories: StateFlow<List<Category>> = categoryDao.getAllCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTransactions: StateFlow<List<Transaction>> = transactionDao.getAllTransactions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedCategoryId = MutableStateFlow<Long?>(null)
    val selectedCategoryId: StateFlow<Long?> = _selectedCategoryId.asStateFlow()

    val filteredTransactions: StateFlow<List<Transaction>> = _selectedCategoryId
        .flatMapLatest { id ->
            if (id == null) transactionDao.getAllTransactions()
            else transactionDao.getTransactionsByCategory(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalIncome: StateFlow<Double> = allTransactions
        .map { list -> list.filter { it.type == TransactionType.INCOME }.sumOf { it.amount } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalExpenses: StateFlow<Double> = allTransactions
        .map { list -> list.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val balance: StateFlow<Double> = allTransactions
        .map { list ->
            list.sumOf { if (it.type == TransactionType.INCOME) it.amount else -it.amount }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    fun setCategoryFilter(categoryId: Long?) {
        _selectedCategoryId.value = categoryId
    }

    // Transactions
    fun addTransaction(transaction: Transaction) {
        viewModelScope.launch { transactionDao.insertTransaction(transaction) }
    }

    fun updateTransaction(transaction: Transaction) {
        viewModelScope.launch { transactionDao.updateTransaction(transaction) }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch { transactionDao.deleteTransaction(transaction) }
    }

    fun loadTransaction(id: Long, onLoaded: (Transaction?) -> Unit) {
        viewModelScope.launch { onLoaded(transactionDao.getTransactionById(id)) }
    }

    // Categories
    fun addCategory(category: Category) {
        viewModelScope.launch { categoryDao.insertCategory(category) }
    }

    fun updateCategory(category: Category) {
        viewModelScope.launch { categoryDao.updateCategory(category) }
    }

    // Calls onResult(false) if the category has transactions and can't be deleted
    fun deleteCategory(category: Category, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val hasTransactions =
                transactionDao.getTransactionsByCategory(category.id).first().isNotEmpty()
            if (hasTransactions) {
                onResult(false)
            } else {
                categoryDao.deleteCategory(category)
                onResult(true)
            }
        }
    }
}