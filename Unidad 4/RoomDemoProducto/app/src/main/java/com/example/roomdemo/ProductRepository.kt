package com.example.roomdemo

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import kotlinx.coroutines.*

class ProductRepository(private val productDao: ProductDao) {

    val allProducts: LiveData<List<Persona>> = productDao.getAllProducts()
    val searchResults = MutableLiveData<List<Persona>>()
    private val coroutineScope = CoroutineScope(Dispatchers.Main)

    fun insertProduct(newPersona: Persona) {
        coroutineScope.launch(Dispatchers.IO) {
            productDao.insertProduct(newPersona)
        }
    }

    fun deleteProduct(name: String) {
        coroutineScope.launch(Dispatchers.IO) {
            productDao.deleteProduct(name)
        }
    }

    fun findProduct(name: String) {
        coroutineScope.launch(Dispatchers.Main) {
            searchResults.value = asyncFind(name).await()
        }
    }

    private fun asyncFind(name: String): Deferred<List<Persona>?> =
        coroutineScope.async(Dispatchers.IO) {
            return@async productDao.findProduct(name)
        }
}