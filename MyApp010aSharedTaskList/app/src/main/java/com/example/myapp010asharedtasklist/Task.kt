package com.example.myapp010asharedtasklist

import com.google.firebase.firestore.DocumentId

// Jeden úkol = jeden dokument v kolekci Firestore.
// Všechny hodnoty musí mít výchozí hodnotu, jinak je toObjects() neumí vytvořit.
data class Task(
    @DocumentId val id: String = "", // ID dokumentu, Firestore ho doplní sám při čtení
    val title: String = "",
    val completed: Boolean = false,
    val priority: Int = 2            // navazující úkol: 1 = nízká, 2 = střední, 3 = vysoká
)