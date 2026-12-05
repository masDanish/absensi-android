package com.example.absensi.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

class AbsensiRepository {
    private val col = FirebaseFirestore.getInstance().collection("com/example/absensi")

    fun simpan(data: Absensi, onSuccess: () -> Unit, onError: (String) -> Unit) {
        col.add(data)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it.message ?: "Gagal menyimpan") }
    }

    fun ambilRiwayat(onResult: (List<Absensi>) -> Unit): ListenerRegistration {
        return col.orderBy("waktu", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, _ ->
                val list = snap?.documents?.mapNotNull { d ->
                    d.toObject(Absensi::class.java)?.copy(id = d.id)
                } ?: emptyList()
                onResult(list)
            }
    }
}
