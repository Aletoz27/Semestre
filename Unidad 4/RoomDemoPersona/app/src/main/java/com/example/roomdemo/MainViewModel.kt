package com.example.roomdemo

import android.app.Application
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class MainViewModel(application: Application) : ViewModel() {

    val allProducts: LiveData<List<Persona>>
    private val repository: ProductRepository
    val searchResults: MutableLiveData<List<Persona>>

    init {
        val productDb = ProductRoomDatabase.getInstance(application)
        val productDao = productDb.productDao()
        repository = ProductRepository(productDao)

        allProducts = repository.allProducts
        searchResults = repository.searchResults
    }

    fun insertProduct(persona: Persona) {
        repository.insertProduct(persona)
    }

    fun findProduct(curp: String) {
        repository.findProduct(curp)
    }

    fun deleteProduct(curp: String) {
        repository.deleteProduct(curp)
    }

}