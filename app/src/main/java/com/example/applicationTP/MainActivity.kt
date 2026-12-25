package com.example.applicationTP

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class Product(val name: String, val price: Double)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ProductScreen()
        }
    }
}

@Composable
fun ProductScreen() {
    val products = remember {
        val liste = mutableStateListOf<Product>()
        for (i in 1..30) {
            liste.add(Product("Produit $i", i * 10.0))
        }
        liste
    }

    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    var editName by remember { mutableStateOf("") }   // vide = pas de modification en cours
    var newPrice by remember { mutableStateOf("") }

    val filtered = products.filter { it.name.contains(search.trim(), ignoreCase = true) }

    Column(modifier = Modifier.statusBarsPadding().padding(16.dp)) {

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nom") }
        )
        OutlinedTextField(
            value = price,
            onValueChange = { price = it },
            label = { Text("Prix") }
        )
        Button(onClick = {
            val p = price.toDoubleOrNull()
            if (name == "" || p == null || p <= 0) {
                message = "Nom ou prix invalide"
            } else {
                products.add(Product(name, p))
                name = ""
                price = ""
                message = "Produit ajouté"
            }
        }) {
            Text("Ajouter")
        }

        if (editName != "") {
            Text("Modifier le prix de : $editName")
            OutlinedTextField(
                value = newPrice,
                onValueChange = { newPrice = it },
                label = { Text("Nouveau prix") }
            )
            Row {
                Button(onClick = {
                    val p = newPrice.toDoubleOrNull()
                    val index = products.indexOfFirst { it.name == editName }
                    if (p == null || p <= 0) {
                        message = "Prix invalide"
                    } else if (index == -1) {
                        message = "Produit introuvable"
                    } else {
                        products[index] = Product(editName, p)
                        message = "Prix modifié"
                        editName = ""
                    }
                }) {
                    Text("Enregistrer")
                }
                Button(onClick = { editName = "" }) {
                    Text("Annuler")
                }
            }
        }

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            label = { Text("Rechercher") }
        )

        Text("Nombre de produits : ${products.size}")
        Text(message)

        if (filtered.isEmpty()) {
            Text("Aucun produit ne correspond")
        } else {
            LazyColumn {
                items(filtered) { product ->
                    Column {
                        Text("${product.name} : ${product.price} MAD")
                        Row {
                            Button(onClick = {
                                editName = product.name
                                newPrice = product.price.toString()   // champ prérempli
                            }) {
                                Text("Modifier")
                            }
                            Button(onClick = { products.remove(product) }) {
                                Text("Supprimer")
                            }
                        }
                    }
                }
            }
        }
    }
}